package com.campus.library.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 按天累加罚金策略：罚金 = 每日罚金 × 逾期天数，不设上限。
 */
@Component
public class DailyFineStrategy implements FineStrategy {

    @Override
    public String ruleCode() {
        return "DAILY";
    }

    @Override
    public BigDecimal calculate(int overdueDays, BigDecimal ratePerDay, BigDecimal capAmount) {
        if (overdueDays <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return ratePerDay.multiply(BigDecimal.valueOf(overdueDays)).setScale(2, RoundingMode.HALF_UP);
    }
}
