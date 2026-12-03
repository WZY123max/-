package com.campus.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.library.common.PageResult;
import com.campus.library.entity.SysLog;
import com.campus.library.mapper.SysLogMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志服务。
 */
@Service
public class LogService {

    private final SysLogMapper logMapper;

    public LogService(SysLogMapper logMapper) {
        this.logMapper = logMapper;
    }

    public PageResult<SysLog> page(long pageNum, long pageSize, String keyword, String module) {
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<SysLog>()
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(SysLog::getUsername, keyword)
                        .or().like(SysLog::getOperation, keyword))
                .eq(module != null && !module.isBlank(), SysLog::getModule, module)
                .orderByDesc(SysLog::getCreateTime);
        return PageResult.of(logMapper.selectPage(new Page<>(pageNum, pageSize), wrapper));
    }

    public List<Object> modules() {
        return logMapper.selectObjs(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<SysLog>()
                        .select("DISTINCT module").orderByAsc("module"))
                .stream().toList();
    }

    public void save(SysLog log) {
        logMapper.insert(log);
    }
}
