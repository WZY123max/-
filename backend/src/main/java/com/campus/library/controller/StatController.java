package com.campus.library.controller;

import com.campus.library.common.R;
import com.campus.library.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 统计分析接口。
 */
@RestController
@RequestMapping("/api/stats")
public class StatController {

    private final StatService statService;

    public StatController(StatService statService) {
        this.statService = statService;
    }

    @GetMapping("/overview")
    public R<Map<String, Object>> overview() {
        return R.ok(statService.overview());
    }

    @GetMapping("/borrow-rank")
    public R<List<Map<String, Object>>> borrowRank() {
        return R.ok(statService.borrowRank());
    }

    @GetMapping("/category-flow")
    public R<List<Map<String, Object>>> categoryFlow() {
        return R.ok(statService.categoryFlow());
    }
}
