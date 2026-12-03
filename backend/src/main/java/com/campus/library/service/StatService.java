package com.campus.library.service;

import com.campus.library.mapper.BookMapper;
import com.campus.library.mapper.StatMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计分析服务：首页概览指标、借阅排行与分类流通量。
 */
@Service
public class StatService {

    private final StatMapper statMapper;
    private final BookMapper bookMapper;

    public StatService(StatMapper statMapper, BookMapper bookMapper) {
        this.statMapper = statMapper;
        this.bookMapper = bookMapper;
    }

    public Map<String, Object> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("bookKinds", bookMapper.selectCount(null));
        data.put("totalCopies", statMapper.countTotalCopies());
        data.put("readerCount", statMapper.countReaders());
        data.put("borrowingCount", statMapper.countBorrowing());
        data.put("todayBorrow", statMapper.countTodayBorrow());
        data.put("overdueCount", statMapper.countOverdue());
        return data;
    }

    public List<Map<String, Object>> borrowRank() {
        return statMapper.borrowRank();
    }

    public List<Map<String, Object>> categoryFlow() {
        return statMapper.categoryFlow();
    }
}
