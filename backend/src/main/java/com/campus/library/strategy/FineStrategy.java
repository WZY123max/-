package com.campus.library.strategy;

import java.math.BigDecimal;

/**
 * 罚金计算策略接口。
 * 不同高校的逾期收费标准不同，把"怎么算钱"从借阅流程中抽出来，
 * 新增规则时只需实现该接口，不需要修改 BorrowService，符合开闭原则。
 */
public interface FineStrategy {

    /** 规则编码，与字典 fine_rule 中的配置值对应 */
    String ruleCode();

    /**
     * 计算罚金。
     *
     * @param overdueDays 逾期天数
     * @param ratePerDay  每日罚金
     * @param capAmount   单册罚金上限
     */
    BigDecimal calculate(int overdueDays, BigDecimal ratePerDay, BigDecimal capAmount);
}
