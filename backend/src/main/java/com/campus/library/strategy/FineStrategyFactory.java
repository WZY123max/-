package com.campus.library.strategy;

import com.campus.library.common.BizException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 罚金策略工厂：Spring 启动时把所有 FineStrategy 实现注入进来，
 * 按 ruleCode 建立索引，业务层只依赖"规则编码"即可获得对应算法。
 */
@Component
public class FineStrategyFactory {

    private final Map<String, FineStrategy> strategies = new HashMap<>();

    public FineStrategyFactory(List<FineStrategy> strategyList) {
        for (FineStrategy strategy : strategyList) {
            strategies.put(strategy.ruleCode(), strategy);
        }
    }

    public FineStrategy get(String ruleCode) {
        FineStrategy strategy = strategies.get(ruleCode);
        if (strategy == null) {
            throw new BizException("未找到罚金计算规则：" + ruleCode);
        }
        return strategy;
    }

    public boolean contains(String ruleCode) {
        return strategies.containsKey(ruleCode);
    }
}
