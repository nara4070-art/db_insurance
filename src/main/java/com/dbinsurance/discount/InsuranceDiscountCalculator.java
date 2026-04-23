package com.dbinsurance.discount;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 보험료 할인율 계산기
 *
 * <pre>
 * // 사용 예시
 * DiscountResult result = InsuranceDiscountCalculator.builder()
 *     .basePremium(500_000)
 *     .policy(DiscountPolicy.ADDITIVE)
 *     .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))
 *     .addDiscount(DiscountItem.of(DiscountType.ONLINE_SIGNUP))
 *     .calculate();
 * </pre>
 */
public class InsuranceDiscountCalculator {

    private final double basePremium;
    private final DiscountPolicy policy;
    private final List<DiscountItem> discountItems;

    private InsuranceDiscountCalculator(Builder builder) {
        this.basePremium = builder.basePremium;
        this.policy = builder.policy;
        this.discountItems = new ArrayList<>(builder.discountItems);
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * 할인율 계산 수행
     *
     * @return 계산 결과
     */
    public DiscountResult calculate() {
        if (basePremium <= 0) {
            throw new IllegalStateException("기본 보험료는 0보다 커야 합니다.");
        }
        if (discountItems.isEmpty()) {
            return new DiscountResult(basePremium, 0.0, 0.0, basePremium, discountItems, policy);
        }

        double totalDiscountRate = computeTotalRate();
        double discountAmount = basePremium - policy.apply(basePremium, totalDiscountRate);
        double finalPremium = basePremium - discountAmount;

        return new DiscountResult(
            basePremium,
            totalDiscountRate,
            discountAmount,
            finalPremium,
            discountItems,
            policy
        );
    }

    private double computeTotalRate() {
        if (policy == DiscountPolicy.ADDITIVE) {
            double sum = discountItems.stream()
                .mapToDouble(DiscountItem::getRate)
                .sum();
            return Math.min(sum, DiscountPolicy.MAX_TOTAL_RATE);
        }

        // COMPOUND: 1 - ∏(1 - rᵢ)
        double remaining = 1.0;
        for (DiscountItem item : discountItems) {
            remaining *= (1.0 - item.getRate());
        }
        return 1.0 - remaining;
    }

    // ------------------------------------------------------------------ //
    //  Builder
    // ------------------------------------------------------------------ //

    public static class Builder {

        private double basePremium;
        private DiscountPolicy policy = DiscountPolicy.ADDITIVE;
        private final Set<DiscountItem> discountItems = new LinkedHashSet<>();

        private Builder() {}

        /** 기본 보험료 설정 (원 단위) */
        public Builder basePremium(double basePremium) {
            if (basePremium <= 0) {
                throw new IllegalArgumentException("기본 보험료는 0보다 커야 합니다.");
            }
            this.basePremium = basePremium;
            return this;
        }

        /** 할인 적용 방식 설정 */
        public Builder policy(DiscountPolicy policy) {
            if (policy == null) throw new IllegalArgumentException("policy는 null일 수 없습니다.");
            this.policy = policy;
            return this;
        }

        /** 할인 항목 추가 (동일 유형 중복 추가 불가) */
        public Builder addDiscount(DiscountItem item) {
            if (item == null) throw new IllegalArgumentException("할인 항목은 null일 수 없습니다.");
            if (!discountItems.add(item)) {
                throw new IllegalArgumentException(
                    "이미 추가된 할인 유형입니다: " + item.getType().getDisplayName()
                );
            }
            return this;
        }

        /** 여러 할인 항목 일괄 추가 */
        public Builder addDiscounts(DiscountItem... items) {
            Arrays.stream(items).forEach(this::addDiscount);
            return this;
        }

        public DiscountResult calculate() {
            return new InsuranceDiscountCalculator(this).calculate();
        }
    }
}
