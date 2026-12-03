package com.campus.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.library.common.BizException;
import com.campus.library.common.PageResult;
import com.campus.library.dto.BorrowDTO;
import com.campus.library.entity.Book;
import com.campus.library.entity.BorrowRecord;
import com.campus.library.entity.FineRecord;
import com.campus.library.entity.SysUser;
import com.campus.library.mapper.BookMapper;
import com.campus.library.mapper.BorrowRecordMapper;
import com.campus.library.mapper.FineRecordMapper;
import com.campus.library.mapper.SysUserMapper;
import com.campus.library.security.UserContext;
import com.campus.library.strategy.FineStrategy;
import com.campus.library.strategy.FineStrategyFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 借阅服务：借书、还书、续借、逾期扫描与罚金登记。
 * 库存与借阅记录在同一事务内维护，避免出现"扣了库存没生成记录"的脏数据。
 */
@Service
public class BorrowService {

    private static final Logger log = LoggerFactory.getLogger(BorrowService.class);
    private static final DateTimeFormatter NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final BorrowRecordMapper borrowRecordMapper;
    private final FineRecordMapper fineRecordMapper;
    private final BookMapper bookMapper;
    private final SysUserMapper userMapper;
    private final DictService dictService;
    private final FineStrategyFactory fineStrategyFactory;

    public BorrowService(BorrowRecordMapper borrowRecordMapper, FineRecordMapper fineRecordMapper,
                         BookMapper bookMapper, SysUserMapper userMapper,
                         DictService dictService, FineStrategyFactory fineStrategyFactory) {
        this.borrowRecordMapper = borrowRecordMapper;
        this.fineRecordMapper = fineRecordMapper;
        this.bookMapper = bookMapper;
        this.userMapper = userMapper;
        this.dictService = dictService;
        this.fineStrategyFactory = fineStrategyFactory;
    }

    // ---------------- 借书 ----------------

    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrow(BorrowDTO dto) {
        SysUser user = userMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new BizException("读者不存在");
        }
        if ("1".equals(user.getStatus())) {
            throw new BizException("该读者账号已停用，不能借书");
        }

        Book book = bookMapper.selectById(dto.getBookId());
        if (book == null) {
            throw new BizException("图书不存在");
        }
        if ("1".equals(book.getStatus())) {
            throw new BizException("该图书已下架，不能借阅");
        }
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new BizException("该图书已全部借出，暂无可借复本");
        }

        long borrowing = borrowRecordMapper.countBorrowingByUser(user.getId());
        int maxBorrow = user.getMaxBorrow() == null ? 5 : user.getMaxBorrow();
        if (borrowing >= maxBorrow) {
            throw new BizException("该读者在借册数已达上限（" + maxBorrow + " 册），请先归还");
        }

        long sameBook = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, user.getId())
                .eq(BorrowRecord::getBookId, book.getId())
                .in(BorrowRecord::getStatus, BorrowRecord.STATUS_BORROWED, BorrowRecord.STATUS_OVERDUE));
        if (sameBook > 0) {
            throw new BizException("该读者已借阅此书且尚未归还");
        }

        int days = dictService.getInt("borrow_rule", "默认借期（天）", 30);
        LocalDate today = LocalDate.now();

        BorrowRecord record = new BorrowRecord();
        record.setBorrowNo("BR" + LocalDateTime.now().format(NO_FORMAT)
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000)));
        record.setBookId(book.getId());
        record.setUserId(user.getId());
        record.setBorrowDate(today);
        record.setDueDate(today.plusDays(days));
        record.setRenewCount(0);
        record.setStatus(BorrowRecord.STATUS_BORROWED);
        record.setOperatorId(UserContext.require().getId());
        record.setRemark(dto.getRemark());
        record.setCreateTime(LocalDateTime.now());
        borrowRecordMapper.insert(record);

        deductStock(book.getId());
        return record;
    }

    // ---------------- 还书 ----------------

    @Transactional(rollbackFor = Exception.class)
    public FineRecord returnBook(Long borrowId, String remark) {
        BorrowRecord record = borrowRecordMapper.selectById(borrowId);
        if (record == null) {
            throw new BizException("借阅记录不存在");
        }
        if (BorrowRecord.STATUS_RETURNED.equals(record.getStatus())) {
            throw new BizException("该记录已办理归还，请勿重复操作");
        }

        LocalDate today = LocalDate.now();
        long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), today);
        if (overdueDays < 0) {
            overdueDays = 0;
        }

        record.setReturnDate(today);
        record.setStatus(BorrowRecord.STATUS_RETURNED);
        if (remark != null && !remark.isBlank()) {
            record.setRemark(remark);
        }
        borrowRecordMapper.updateById(record);

        addStock(record.getBookId());

        if (overdueDays > 0) {
            return createFine(record, (int) overdueDays);
        }
        return null;
    }

    // ---------------- 续借 ----------------

    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord renew(Long borrowId) {
        BorrowRecord record = borrowRecordMapper.selectById(borrowId);
        if (record == null) {
            throw new BizException("借阅记录不存在");
        }
        if (!BorrowRecord.STATUS_BORROWED.equals(record.getStatus())) {
            throw new BizException("仅借出中的记录可以续借，已逾期或已归还的记录不能续借");
        }
        // 定时任务每天凌晨才打逾期标记，这里按应还日期实时判断，避免"已过期但仍显示借出中"的记录被续借
        if (record.getDueDate().isBefore(LocalDate.now())) {
            record.setStatus(BorrowRecord.STATUS_OVERDUE);
            borrowRecordMapper.updateById(record);
            throw new BizException("该图书已逾期，不能续借，请先归还");
        }
        int maxRenew = dictService.getInt("borrow_rule", "续借次数上限", 1);
        int renewCount = record.getRenewCount() == null ? 0 : record.getRenewCount();
        if (renewCount >= maxRenew) {
            throw new BizException("续借次数已达上限（" + maxRenew + " 次）");
        }
        int renewDays = dictService.getInt("borrow_rule", "续借天数（天）", 15);
        record.setDueDate(record.getDueDate().plusDays(renewDays));
        record.setRenewCount(renewCount + 1);
        borrowRecordMapper.updateById(record);
        return record;
    }

    // ---------------- 查询 ----------------

    public PageResult<BorrowRecord> page(long pageNum, long pageSize, String status,
                                         Long userId, String keyword, Boolean overdueOnly) {
        Page<BorrowRecord> page = new Page<>(pageNum, pageSize);
        borrowRecordMapper.selectPageVo(page, status, userId, keyword, overdueOnly);
        LocalDate today = LocalDate.now();
        page.getRecords().forEach(r -> {
            if (!BorrowRecord.STATUS_RETURNED.equals(r.getStatus())) {
                r.setRemainDays((int) ChronoUnit.DAYS.between(today, r.getDueDate()));
            }
        });
        return PageResult.of(page);
    }

    public PageResult<FineRecord> finePage(long pageNum, long pageSize, String payStatus, String keyword) {
        Page<FineRecord> page = new Page<>(pageNum, pageSize);
        fineRecordMapper.selectPageVo(page, payStatus, keyword);
        return PageResult.of(page);
    }

    public void payFine(Long id) {
        FineRecord fine = fineRecordMapper.selectById(id);
        if (fine == null) {
            throw new BizException("罚金记录不存在");
        }
        if ("1".equals(fine.getPayStatus())) {
            throw new BizException("该罚金已缴纳，请勿重复操作");
        }
        fine.setPayStatus("1");
        fine.setPayTime(LocalDateTime.now());
        fineRecordMapper.updateById(fine);
    }

    public BigDecimal unpaidTotal(Long userId) {
        return fineRecordMapper.selectList(new LambdaQueryWrapper<FineRecord>()
                        .eq(FineRecord::getUserId, userId)
                        .eq(FineRecord::getPayStatus, "0"))
                .stream()
                .map(FineRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ---------------- 库存维护 ----------------

    private void deductStock(Long bookId) {
        int rows = bookMapper.update(null, new LambdaUpdateWrapper<Book>()
                .setSql("available_copies = available_copies - 1")
                .eq(Book::getId, bookId)
                .gt(Book::getAvailableCopies, 0));
        if (rows == 0) {
            throw new BizException("库存不足，借阅失败，请刷新后重试");
        }
    }

    private void addStock(Long bookId) {
        bookMapper.update(null, new LambdaUpdateWrapper<Book>()
                .setSql("available_copies = available_copies + 1")
                .eq(Book::getId, bookId)
                .apply("available_copies < total_copies"));
    }

    private FineRecord createFine(BorrowRecord record, int overdueDays) {
        BigDecimal rate = dictService.getDecimal("fine_rule", "每日罚金（元）", new BigDecimal("0.20"));
        BigDecimal cap = dictService.getDecimal("fine_rule", "单册罚金上限（元）", new BigDecimal("20.00"));
        String ruleCode = dictService.getValue("fine_rule", "当前计费规则", "CAPPED");

        FineStrategy strategy = fineStrategyFactory.contains(ruleCode)
                ? fineStrategyFactory.get(ruleCode)
                : fineStrategyFactory.get("DAILY");
        BigDecimal amount = strategy.calculate(overdueDays, rate, cap);

        FineRecord fine = new FineRecord();
        fine.setBorrowId(record.getId());
        fine.setUserId(record.getUserId());
        fine.setOverdueDays(overdueDays);
        fine.setAmount(amount);
        fine.setRuleCode(strategy.ruleCode());
        fine.setPayStatus("0");
        fine.setCreateTime(LocalDateTime.now());
        fineRecordMapper.insert(fine);
        log.info("生成罚金记录：借阅单 {}，逾期 {} 天，金额 {} 元", record.getBorrowNo(), overdueDays, amount);
        return fine;
    }

    /**
     * 每天凌晨扫描一次，把超过应还日期仍未归还的记录标记为逾期。
     */
    @Scheduled(cron = "0 5 0 * * ?")
    public void markOverdue() {
        int rows = borrowRecordMapper.update(null, new LambdaUpdateWrapper<BorrowRecord>()
                .set(BorrowRecord::getStatus, BorrowRecord.STATUS_OVERDUE)
                .eq(BorrowRecord::getStatus, BorrowRecord.STATUS_BORROWED)
                .lt(BorrowRecord::getDueDate, LocalDate.now()));
        if (rows > 0) {
            log.info("逾期扫描完成，本次标记 {} 条记录", rows);
        }
    }
}
