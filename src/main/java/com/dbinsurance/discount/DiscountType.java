package com.dbinsurance.discount;

/**
 * 보험료 할인 유형 열거형
 */
public enum DiscountType {

    /** 무사고 할인 */
    NO_ACCIDENT("무사고 할인", 0.10),

    /** 다자녀 할인 */
    MULTI_CHILD("다자녀 할인", 0.05),

    /** 장기 계약 할인 */
    LONG_TERM("장기 계약 할인", 0.07),

    /** 온라인 가입 할인 */
    ONLINE_SIGNUP("온라인 가입 할인", 0.03),

    /** 자동이체 할인 */
    AUTO_PAYMENT("자동이체 할인", 0.02),

    /** 블랙박스 장착 할인 (자동차보험) */
    BLACKBOX("블랙박스 할인", 0.05),

    /** 단체 가입 할인 */
    GROUP("단체 가입 할인", 0.08),

    /** 갱신 고객 할인 */
    RENEWAL("갱신 고객 할인", 0.04);

    private final String displayName;
    private final double defaultRate;

    DiscountType(String displayName, double defaultRate) {
        this.displayName = displayName;
        this.defaultRate = defaultRate;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** 기본 할인율 (0.0 ~ 1.0) */
    public double getDefaultRate() {
        return defaultRate;
    }
}
