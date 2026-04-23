package com.dbinsurance.discount;

/**
 * 복수 할인 적용 방식
 */
public enum DiscountPolicy {

    /**
     * 단순 합산: 모든 할인율을 더한 뒤 한 번에 적용
     * 예) 10% + 5% = 15% 할인
     */
    ADDITIVE {
        @Override
        public double apply(double basePremium, double totalRate) {
            double capped = Math.min(totalRate, MAX_TOTAL_RATE);
            return basePremium * (1.0 - capped);
        }
    },

    /**
     * 복리(순차) 적용: 각 할인율을 순서대로 곱함
     * 예) 10% 후 5% = 원금 × 0.9 × 0.95
     */
    COMPOUND {
        @Override
        public double apply(double basePremium, double totalRate) {
            // totalRate는 이미 복리 계산된 값 (1 - ∏(1-rᵢ))
            return basePremium * (1.0 - totalRate);
        }
    };

    /** 최대 합산 할인율 상한 (합산 방식에만 적용) */
    public static final double MAX_TOTAL_RATE = 0.50;

    public abstract double apply(double basePremium, double totalRate);
}
