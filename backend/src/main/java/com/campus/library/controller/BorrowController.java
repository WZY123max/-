package com.campus.library.controller;

import com.campus.library.common.OperationLog;
import com.campus.library.common.PageResult;
import com.campus.library.common.R;
import com.campus.library.dto.BorrowDTO;
import com.campus.library.entity.BorrowRecord;
import com.campus.library.entity.FineRecord;
import com.campus.library.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 借阅接口：借书、还书、续借与借阅记录查询。
 */
@RestController
@RequestMapping("/api")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @GetMapping("/borrows")
    public R<PageResult<BorrowRecord>> page(@RequestParam(defaultValue = "1") long pageNum,
                                            @RequestParam(defaultValue = "10") long pageSize,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) Long userId,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Boolean overdueOnly) {
        return R.ok(borrowService.page(pageNum, pageSize, status, userId, keyword, overdueOnly));
    }

    @PostMapping("/borrows")
    @OperationLog(module = "借阅管理", value = "办理借书")
    public R<BorrowRecord> borrow(@RequestBody @Valid BorrowDTO dto) {
        BorrowRecord record = borrowService.borrow(dto);
        return R.ok("借阅成功，应还日期 " + record.getDueDate(), record);
    }

    @PostMapping("/borrows/{id}/return")
    @OperationLog(module = "借阅管理", value = "办理还书")
    public R<FineRecord> returnBook(@PathVariable Long id,
                                    @RequestParam(required = false) String remark) {
        FineRecord fine = borrowService.returnBook(id, remark);
        if (fine == null) {
            return R.ok("归还成功，无逾期罚金", null);
        }
        return R.ok("归还成功，产生逾期罚金 " + fine.getAmount() + " 元", fine);
    }

    @PostMapping("/borrows/{id}/renew")
    @OperationLog(module = "借阅管理", value = "办理续借")
    public R<BorrowRecord> renew(@PathVariable Long id) {
        BorrowRecord record = borrowService.renew(id);
        return R.ok("续借成功，新的应还日期 " + record.getDueDate(), record);
    }

    @GetMapping("/fines")
    public R<PageResult<FineRecord>> fines(@RequestParam(defaultValue = "1") long pageNum,
                                           @RequestParam(defaultValue = "10") long pageSize,
                                           @RequestParam(required = false) String payStatus,
                                           @RequestParam(required = false) String keyword) {
        return R.ok(borrowService.finePage(pageNum, pageSize, payStatus, keyword));
    }

    @PostMapping("/fines/{id}/pay")
    @OperationLog(module = "逾期处理", value = "登记罚金缴纳")
    public R<Void> payFine(@PathVariable Long id) {
        borrowService.payFine(id);
        return R.ok("已登记缴纳", null);
    }
}
