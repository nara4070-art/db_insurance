package com.dbinc.sample.domain.claim.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 클레임(보험금 청구) 접수 요청 DTO
 *
 * - 접수 즉시 STATUS_CD = 'RECEIPT' 로 저장 (서비스 레이어에서 설정)
 * - GRADE_CD, DISCOUNT_RATE 는 접수 시점 스냅샷 (서비스 레이어에서 계약 조회 후 설정)
 * - 동일 POLICY_SEQ 에 RECEIPT 상태 클레임 존재 시 ClaimException 발생
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaimRequestDto {

    /**
     * FK — 연결 계약 PK (TB_POLICY.POLICY_SEQ)
     * 필수: 어느 계약에 대한 청구인지 식별
     */
    @NotNull(message = "계약 PK는 필수입니다.")
    private Long policySeq;

    /**
     * 사고 발생일 (CLAIM_DT)
     * 필수: 보험 사고가 실제 발생한 날짜
     */
    @NotNull(message = "사고 발생일은 필수입니다.")
    private Date claimDt;

    /**
     * 청구 금액 (CLAIM_AMT) — NUMBER(15,2)
     * 선택: 초기 접수 시 미확정일 수 있음 (NULL 허용)
     * 금액 규칙: 0 초과 BigDecimal 필수 (double/float 금지)
     */
    @DecimalMin(value = "0.01", message = "청구 금액은 0보다 커야 합니다.")
    private BigDecimal claimAmt;

    /**
     * 클레임 청구 사유 (REASON_DESC) — VARCHAR2(500)
     * 선택: 사고 경위 및 청구 사유 기술
     */
    private String reasonDesc;

    /**
     * 클레임 상태 (STATUS_CD) — 서비스 레이어에서 'RECEIPT' 로 고정 설정
     * CK_CLAIM_STATUS: RECEIPT / APPROVED / REJECTED
     */
    private String statusCd;

    /**
     * 고객 등급 스냅샷 (GRADE_CD) — 서비스 레이어에서 계약 조회 후 설정
     * CK_CLAIM_GRADE: BASIC / SILVER / GOLD / VIP
     */
    private String gradeCd;

    /**
     * 할인율 스냅샷 (DISCOUNT_RATE) — NUMBER(5,4), 서비스 레이어에서 계약 조회 후 설정
     * 접수 당시 할인율 이력 보존 목적
     */
    private BigDecimal discountRate;

    /**
     * 등록자 ID (REG_ID) — VARCHAR2(50)
     * 필수: 감사 컬럼, 접수 처리자 ID
     */
    @NotBlank(message = "등록자 ID는 필수입니다.")
    private String regId;
}
