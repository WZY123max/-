package com.campus.library.controller;

import com.campus.library.common.OperationLog;
import com.campus.library.common.PageResult;
import com.campus.library.common.R;
import com.campus.library.entity.SysDict;
import com.campus.library.entity.SysLog;
import com.campus.library.service.DictService;
import com.campus.library.service.LogService;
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
 * 系统设置与维护接口：数据字典与操作日志。
 */
@RestController
@RequestMapping("/api/system")
public class SystemController {

    private final DictService dictService;
    private final LogService logService;

    public SystemController(DictService dictService, LogService logService) {
        this.dictService = dictService;
        this.logService = logService;
    }

    @GetMapping("/dicts")
    public R<List<SysDict>> dicts(@RequestParam(required = false) String dictType) {
        return R.ok(dictType == null || dictType.isBlank()
                ? dictService.listAll()
                : dictService.listByType(dictType));
    }

    @PostMapping("/dicts")
    @OperationLog(module = "系统设置", value = "新增字典")
    public R<Void> saveDict(@RequestBody SysDict dict) {
        dictService.save(dict);
        return R.ok("新增成功", null);
    }

    @PutMapping("/dicts")
    @OperationLog(module = "系统设置", value = "修改字典")
    public R<Void> updateDict(@RequestBody SysDict dict) {
        dictService.update(dict);
        return R.ok("修改成功", null);
    }

    @DeleteMapping("/dicts/{id}")
    @OperationLog(module = "系统设置", value = "删除字典")
    public R<Void> deleteDict(@PathVariable Long id) {
        dictService.delete(id);
        return R.ok("删除成功", null);
    }

    @GetMapping("/logs")
    public R<PageResult<SysLog>> logs(@RequestParam(defaultValue = "1") long pageNum,
                                      @RequestParam(defaultValue = "10") long pageSize,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) String module) {
        return R.ok(logService.page(pageNum, pageSize, keyword, module));
    }

    @GetMapping("/logs/modules")
    public R<List<Object>> logModules() {
        return R.ok(logService.modules());
    }
}
