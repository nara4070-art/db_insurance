package com.dbinc.sample.discount.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 보험료 할인율 계산 요청 DTO
 * 파라미터가 4개를 초과하므로 DTO로 묶음 (.cursorrules 규칙 준수)
 */
@Getter
@NoArgsConstructor
public class DiscountRequestDto {

    /** 계약자 고객번호 */
    @NotBlank(message = "고객번호는 필수입니다.")
    private String customerNo;

    /**
     * 고객등급 (GRADE_CD)
     * 허용값: BASIC / SILVER / GOLD / VIP
     */
    @NotBlank(message = "고객등급은 필수입니다.")
    private String gradeCd;

    /**
     * 납입주기 (PAYMENT_CYCLE)
     * 허용값: M(월납) / Q(분기납) / S(반납) / Y(연납)
     */
    @NotBlank(message = "납입주기는 필수입니다.")
    private String paymentCycle;

    /** 계약 연수 (1 이상) */
    @NotNull(message = "계약 연수는 필수입니다.")
    @Min(value = 1, message = "계약 연수는 1 이상이어야 합니다.")
    private Integer contractYears;

    /** 보유 계약 건수 (1 이상) */
    @NotNull(message = "보유 계약 건수는 필수입니다.")
    @Min(value = 1, message = "보유 계약 건수는 1 이상이어야 합니다.")
    private Integer policyCount;

    /** 기준 보험료 (0 초과) */
    @NotNull(message = "기준 보험료는 필수입니다.")
    @DecimalMin(value = "0.01", message = "기준 보험료는 0보다 커야 합니다.")
    private BigDecimal basePremium;
}
