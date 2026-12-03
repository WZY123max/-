package com.campus.library.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 封顶罚金策略：按天累加，但单册罚金不超过上限，避免长期逾期产生不合理金额。
 */
@Component
public class CappedFineStrategy implements FineStrategy {

    @Override
    public String ruleCode() {
        return "CAPPED";
    }

    @Override
    public BigDecimal calculate(int overdueDays, BigDecimal ratePerDay, BigDecimal capAmount) {
        if (overdueDays <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = ratePerDay.multiply(BigDecimal.valueOf(overdueDays));
        if (capAmount != null && total.compareTo(capAmount) > 0) {
            total = capAmount;
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
