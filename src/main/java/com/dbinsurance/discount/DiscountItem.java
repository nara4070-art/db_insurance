package com.dbinsurance.discount;

import java.util.Objects;

/**
 * 개별 할인 항목 (할인 유형 + 실제 적용 할인율)
 */
public class DiscountItem {

    private final DiscountType type;
    private final double rate; // 0.0 ~ 1.0

    /**
     * 기본 할인율로 생성
     */
    public static DiscountItem of(DiscountType type) {
        return new DiscountItem(type, type.getDefaultRate());
    }

    /**
     * 커스텀 할인율로 생성
     *
     * @param rate 할인율 (0.0 ~ 1.0)
     */
    public static DiscountItem of(DiscountType type, double rate) {
        return new DiscountItem(type, rate);
    }

    private DiscountItem(DiscountType type, double rate) {
        if (type == null) {
            throw new IllegalArgumentException("할인 유형은 null일 수 없습니다.");
        }
        if (rate < 0.0 || rate > 1.0) {
            throw new IllegalArgumentException(
                String.format("할인율은 0.0 ~ 1.0 사이여야 합니다. 입력값: %.4f", rate)
            );
        }
        this.type = type;
        this.rate = rate;
    }

    public DiscountType getType() {
        return type;
    }

    public double getRate() {
        return rate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DiscountItem)) return false;
        DiscountItem that = (DiscountItem) o;
        return type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type);
    }

    @Override
    public String toString() {
        return String.format("[%s: %.1f%%]", type.getDisplayName(), rate * 100);
    }
}
