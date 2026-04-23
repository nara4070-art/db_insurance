package com.dbinsurance.discount;

import java.util.Collections;
import java.util.List;

/**
 * 할인율 계산 결과 VO
 */
public class DiscountResult {

    private final double basePremium;
    private final double totalDiscountRate;
    private final double discountAmount;
    private final double finalPremium;
    private final List<DiscountItem> appliedItems;
    private final DiscountPolicy policy;

    DiscountResult(
        double basePremium,
        double totalDiscountRate,
        double discountAmount,
        double finalPremium,
        List<DiscountItem> appliedItems,
        DiscountPolicy policy
    ) {
        this.basePremium = basePremium;
        this.totalDiscountRate = totalDiscountRate;
        this.discountAmount = discountAmount;
        this.finalPremium = finalPremium;
        this.appliedItems = Collections.unmodifiableList(appliedItems);
        this.policy = policy;
    }

    /** 기본 보험료 (할인 전) */
    public double getBasePremium() { return basePremium; }

    /** 최종 적용 할인율 (0.0 ~ 1.0) */
    public double getTotalDiscountRate() { return totalDiscountRate; }

    /** 할인 금액 */
    public double getDiscountAmount() { return discountAmount; }

    /** 최종 보험료 (할인 후) */
    public double getFinalPremium() { return finalPremium; }

    /** 적용된 할인 항목 목록 */
    public List<DiscountItem> getAppliedItems() { return appliedItems; }

    /** 적용된 할인 정책 */
    public DiscountPolicy getPolicy() { return policy; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== 보험료 할인 계산 결과 ==========\n");
        sb.append(String.format("  적용 방식     : %s%n", policy.name()));
        sb.append(String.format("  기본 보험료   : %,.0f 원%n", basePremium));
        sb.append("  적용 할인 항목:\n");
        for (DiscountItem item : appliedItems) {
            sb.append(String.format("    - %-15s %.1f%%%n",
                item.getType().getDisplayName(), item.getRate() * 100));
        }
        sb.append(String.format("  총 할인율     : %.2f%%%n", totalDiscountRate * 100));
        sb.append(String.format("  할인 금액     : %,.0f 원%n", discountAmount));
        sb.append(String.format("  최종 보험료   : %,.0f 원%n", finalPremium));
        sb.append("==========================================");
        return sb.toString();
    }
}
