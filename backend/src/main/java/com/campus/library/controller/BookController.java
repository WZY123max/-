package com.campus.library.controller;

import com.campus.library.common.OperationLog;
import com.campus.library.common.PageResult;
import com.campus.library.common.R;
import com.campus.library.entity.Book;
import com.campus.library.entity.BookCategory;
import com.campus.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 图书与馆藏接口。
 */
@RestController
@RequestMapping("/api")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public R<PageResult<Book>> page(@RequestParam(defaultValue = "1") long pageNum,
                                    @RequestParam(defaultValue = "10") long pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Long categoryId,
                                    @RequestParam(required = false) String status) {
        return R.ok(bookService.page(pageNum, pageSize, keyword, categoryId, status));
    }

    @GetMapping("/books/available")
    public R<List<Book>> available() {
        return R.ok(bookService.listAvailable());
    }

    @GetMapping("/books/{id}")
    public R<Book> detail(@PathVariable Long id) {
        return R.ok(bookService.getById(id));
    }

    @PostMapping("/books")
    @OperationLog(module = "图书管理", value = "新增图书")
    public R<Void> save(@RequestBody @Valid Book book) {
        bookService.save(book);
        return R.ok("新增成功", null);
    }

    @PutMapping("/books")
    @OperationLog(module = "图书管理", value = "修改图书")
    public R<Void> update(@RequestBody @Valid Book book) {
        bookService.update(book);
        return R.ok("修改成功", null);
    }

    @DeleteMapping("/books/{id}")
    @OperationLog(module = "图书管理", value = "删除图书")
    public R<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return R.ok("删除成功", null);
    }

    // ---------------- 分类 ----------------

    @GetMapping("/categories")
    public R<List<BookCategory>> categories() {
        return R.ok(bookService.listCategories());
    }

    @PostMapping("/categories")
    @OperationLog(module = "图书管理", value = "新增分类")
    public R<Void> saveCategory(@RequestBody BookCategory category) {
        bookService.saveCategory(category);
        return R.ok("新增成功", null);
    }

    @PutMapping("/categories")
    @OperationLog(module = "图书管理", value = "修改分类")
    public R<Void> updateCategory(@RequestBody BookCategory category) {
        bookService.updateCategory(category);
        return R.ok("修改成功", null);
    }

    @DeleteMapping("/categories/{id}")
    @OperationLog(module = "图书管理", value = "删除分类")
    public R<Void> deleteCategory(@PathVariable Long id) {
        bookService.deleteCategory(id);
        return R.ok("删除成功", null);
    }
}
