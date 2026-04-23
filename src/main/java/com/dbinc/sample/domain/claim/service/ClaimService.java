package com.dbinc.sample.domain.claim.service;

import com.dbinc.sample.domain.claim.dto.ClaimRequestDto;
import com.dbinc.sample.domain.claim.dto.ClaimResponseDto;

/**
 * 클레임(보험금 청구) 비즈니스 서비스 인터페이스
 *
 * <p>구현체: {@link ClaimServiceImpl}</p>
 */
public interface ClaimService {

    /**
     * 클레임을 접수하고 저장된 클레임 정보를 반환한다.
     *
     * <p>처리 순서:</p>
     * <ol>
     *   <li>STATUS_CD를 'RECEIPT'로 설정</li>
     *   <li>PremiumDiscountService로 할인율 계산 (세션6 연동 예정)</li>
     *   <li>TB_CLAIM INSERT (SEQ_CLAIM.NEXTVAL)</li>
     *   <li>TB_AUDIT_LOG INSERT</li>
     *   <li>저장된 클레임 단건 조회 후 반환</li>
     * </ol>
     *
     * @param request 클레임 접수 요청 DTO
     * @return 저장된 클레임 응답 DTO
     */
    ClaimResponseDto registerClaim(ClaimRequestDto request);

    /**
     * CLAIM_SEQ로 클레임 단건을 조회한다.
     *
     * @param claimSeq 클레임 PK
     * @return 클레임 응답 DTO
     * @throws com.dbinc.sample.domain.claim.exception.ClaimNotFoundException 존재하지 않는 claimSeq인 경우
     */
    ClaimResponseDto getClaim(Long claimSeq);
}
