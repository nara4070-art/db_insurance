package com.dbinc.sample.domain.claim.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 클레임(보험금 청구) 조회 응답 DTO
 *
 * Oracle 컬럼명 → Java 필드명 매핑:
 * CLAIM_SEQ     → claimSeq
 * POLICY_SEQ    → policySeq
 * CLAIM_DT      → claimDt
 * RECEIPT_DTM   → receiptDtm
 * STATUS_CD     → statusCd       (RECEIPT / APPROVED / REJECTED)
 * CLAIM_AMT     → claimAmt
 * APPROVE_AMT   → approveAmt
 * GRADE_CD      → gradeCd        접수 당시 고객 등급 스냅샷
 * DISCOUNT_RATE → discountRate   접수 당시 할인율 스냅샷 — NUMBER(5,4)
 * REASON_DESC   → reasonDesc
 * REVIEW_DTM    → reviewDtm
 * REVIEWER_ID   → reviewerId
 * REG_DTM       → regDtm
 * REG_ID        → regId
 * UPD_DTM       → updDtm
 * UPD_ID        → updId
 */
@Getter
@Builder
public class ClaimResponseDto {

    /** PK (SEQ_CLAIM.NEXTVAL) */
    private Long claimSeq;

    /** FK — 연결 계약 PK (TB_POLICY.POLICY_SEQ) */
    private Long policySeq;

    /** 사고 발생일 (CLAIM_DT) */
    private Date claimDt;

    /** 클레임 접수일시 (RECEIPT_DTM, DEFAULT SYSDATE) */
    private Date receiptDtm;

    /**
     * 클레임 상태 (STATUS_CD)
     * RECEIPT → APPROVED / REJECTED
     */
    private String statusCd;

    /**
     * 청구 금액 (CLAIM_AMT) — NUMBER(15,2)
     * 초기 접수 시 NULL 가능
     */
    private BigDecimal claimAmt;

    /**
     * 승인 금액 (APPROVE_AMT) — NUMBER(15,2)
     * 심사 완료(APPROVED) 후 설정
     */
    private BigDecimal approveAmt;

    /**
     * 고객 등급 스냅샷 (GRADE_CD)
     * 접수 당시의 등급 이력 보존 (BASIC / SILVER / GOLD / VIP)
     */
    private String gradeCd;

    /**
     * 할인율 스냅샷 (DISCOUNT_RATE) — NUMBER(5,4)
     * 접수 당시의 할인율 이력 보존
     */
    private BigDecimal discountRate;

    /** 클레임 청구 사유 (REASON_DESC) */
    private String reasonDesc;

    /** 심사 완료일시 (REVIEW_DTM) */
    private Date reviewDtm;

    /** 심사자 ID (REVIEWER_ID) */
    private String reviewerId;

    /** 등록일시 (REG_DTM) */
    private Date regDtm;

    /** 등록자 ID (REG_ID) */
    private String regId;

    /** 수정일시 (UPD_DTM) */
    private Date updDtm;

    /** 수정자 ID (UPD_ID) */
    private String updId;
}
