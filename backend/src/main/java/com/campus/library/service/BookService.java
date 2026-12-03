package com.campus.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.library.common.BizException;
import com.campus.library.common.PageResult;
import com.campus.library.entity.Book;
import com.campus.library.entity.BookCategory;
import com.campus.library.entity.BorrowRecord;
import com.campus.library.mapper.BookCategoryMapper;
import com.campus.library.mapper.BookMapper;
import com.campus.library.mapper.BorrowRecordMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 图书与馆藏服务：负责图书信息维护、库存联动与分类管理。
 */
@Service
public class BookService {

    private final BookMapper bookMapper;
    private final BookCategoryMapper categoryMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public BookService(BookMapper bookMapper, BookCategoryMapper categoryMapper,
                       BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.categoryMapper = categoryMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    public PageResult<Book> page(long pageNum, long pageSize, String keyword,
                                 Long categoryId, String status) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<Book>()
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(Book::getTitle, keyword)
                        .or().like(Book::getAuthor, keyword)
                        .or().like(Book::getIsbn, keyword))
                .eq(categoryId != null, Book::getCategoryId, categoryId)
                .eq(status != null && !status.isBlank(), Book::getStatus, status)
                .orderByDesc(Book::getCreateTime);

        Page<Book> page = bookMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        fillCategoryName(page.getRecords());
        return PageResult.of(page);
    }

    public Book getById(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BizException("图书不存在或已删除");
        }
        fillCategoryName(List.of(book));
        return book;
    }

    public void save(Book book) {
        checkIsbnUnique(book.getIsbn(), null);
        int total = book.getTotalCopies() == null ? 0 : book.getTotalCopies();
        if (total <= 0) {
            throw new BizException("馆藏册数必须大于 0");
        }
        book.setTotalCopies(total);
        book.setAvailableCopies(total);
        book.setStatus(book.getStatus() == null ? "0" : book.getStatus());
        book.setCreateTime(LocalDateTime.now());
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.insert(book);
    }

    public void update(Book book) {
        Book exist = bookMapper.selectById(book.getId());
        if (exist == null) {
            throw new BizException("图书不存在或已删除");
        }
        checkIsbnUnique(book.getIsbn(), book.getId());

        int borrowed = exist.getTotalCopies() - exist.getAvailableCopies();
        int newTotal = book.getTotalCopies() == null ? exist.getTotalCopies() : book.getTotalCopies();
        int newAvailable = newTotal - borrowed;
        if (newAvailable < 0) {
            throw new BizException("馆藏册数不能小于当前已借出册数（" + borrowed + " 册）");
        }
        book.setTotalCopies(newTotal);
        book.setAvailableCopies(newAvailable);
        book.setUpdateTime(LocalDateTime.now());
        bookMapper.updateById(book);
    }

    public void delete(Long id) {
        long borrowing = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getBookId, id)
                .in(BorrowRecord::getStatus, BorrowRecord.STATUS_BORROWED,
                        BorrowRecord.STATUS_OVERDUE));
        if (borrowing > 0) {
            throw new BizException("该图书仍有未归还的借阅记录，不能删除");
        }
        bookMapper.deleteById(id);
    }

    /** 借书页面使用的图书下拉列表，仅返回在架图书 */
    public List<Book> listAvailable() {
        return bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .eq(Book::getStatus, "0")
                .gt(Book::getAvailableCopies, 0)
                .orderByAsc(Book::getTitle));
    }

    // ---------------- 图书分类 ----------------

    public List<BookCategory> listCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<BookCategory>()
                .orderByAsc(BookCategory::getSortNo));
    }

    public void saveCategory(BookCategory category) {
        if (category.getCategoryName() == null || category.getCategoryName().isBlank()) {
            throw new BizException("分类名称不能为空");
        }
        long same = categoryMapper.selectCount(new LambdaQueryWrapper<BookCategory>()
                .eq(BookCategory::getCategoryName, category.getCategoryName()));
        if (same > 0) {
            throw new BizException("分类名称已存在");
        }
        category.setStatus(category.getStatus() == null ? "0" : category.getStatus());
        category.setSortNo(category.getSortNo() == null ? 0 : category.getSortNo());
        category.setCreateTime(LocalDateTime.now());
        categoryMapper.insert(category);
    }

    public void updateCategory(BookCategory category) {
        categoryMapper.updateById(category);
    }

    public void deleteCategory(Long id) {
        long used = bookMapper.selectCount(new LambdaQueryWrapper<Book>()
                .eq(Book::getCategoryId, id));
        if (used > 0) {
            throw new BizException("该分类下仍有 " + used + " 种图书，不能删除");
        }
        categoryMapper.deleteById(id);
    }

    private void checkIsbnUnique(String isbn, Long excludeId) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<Book>().eq(Book::getIsbn, isbn);
        if (excludeId != null) {
            wrapper.ne(Book::getId, excludeId);
        }
        if (bookMapper.selectCount(wrapper) > 0) {
            throw new BizException("ISBN 已存在，请勿重复录入");
        }
    }

    private void fillCategoryName(List<Book> books) {
        if (books.isEmpty()) {
            return;
        }
        Map<Long, String> names = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(BookCategory::getId, BookCategory::getCategoryName));
        books.forEach(book -> book.setCategoryName(names.get(book.getCategoryId())));
    }
}
