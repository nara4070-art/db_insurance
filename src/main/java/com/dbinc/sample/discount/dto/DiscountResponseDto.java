package com.dbinc.sample.discount.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

/** 보험료 할인율 계산 결과 DTO */
@Getter
@Builder
public class DiscountResponseDto {

    /** 고객번호 */
    private String customerNo;

    /** 기준 보험료 */
    private BigDecimal basePremium;

    /** 고객등급 할인율 (%) */
    private BigDecimal gradeDiscountRate;

    /** 납입주기 할인율 (%) */
    private BigDecimal paymentCycleDiscountRate;

    /** 장기계약 할인율 (%) */
    private BigDecimal longTermDiscountRate;

    /** 다계약 할인율 (%) */
    private BigDecimal multiPolicyDiscountRate;

    /** 총 할인율 (%, 최대 20% 한도 적용) */
    private BigDecimal totalDiscountRate;

    /** 할인 금액 */
    private BigDecimal discountAmount;

    /** 최종 보험료 (기준 보험료 - 할인 금액) */
    private BigDecimal finalPremium;
}
