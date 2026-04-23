package com.dbinc.sample.domain.claim.service;

import com.dbinc.sample.domain.claim.dto.ClaimRequestDto;
import com.dbinc.sample.domain.claim.dto.ClaimResponseDto;
import com.dbinc.sample.domain.claim.exception.ClaimNotFoundException;
import com.dbinc.sample.domain.claim.mapper.ClaimMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 클레임(보험금 청구) 비즈니스 서비스 구현체
 *
 * <p>registerClaim()은 할인율 계산 → TB_CLAIM INSERT → TB_AUDIT_LOG INSERT를 단일 트랜잭션으로 처리한다.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private final ClaimMapper claimMapper;

    // TODO [세션6] PremiumDiscountService 구현 완료 후 주석 해제
    // private final PremiumDiscountService premiumDiscountService;

    /**
     * {@inheritDoc}
     *
     * <p>PremiumDiscountService 연동 전까지 discountRate는 BigDecimal.ZERO(0%)로 임시 설정된다.</p>
     */
    @Override
    @Transactional
    public ClaimResponseDto registerClaim(ClaimRequestDto request) {
        log.info("클레임 접수 시작 - policySeq: {}, regId: {}", request.getPolicySeq(), request.getRegId());

        // [Step 1] 초기 상태값 설정
        request = ClaimRequestDto.builder()
                .policySeq(request.getPolicySeq())
                .claimDt(request.getClaimDt())
                .claimAmt(request.getClaimAmt())
                .reasonDesc(request.getReasonDesc())
                .regId(request.getRegId())
                .statusCd("RECEIPT")
                .gradeCd(request.getGradeCd())
                // TODO [세션6] 아래 줄을 premiumDiscountService.calculateDiscountRate(request.getGradeCd()) 로 교체
                .discountRate(BigDecimal.ZERO)
                .build();

        // TODO [세션6] PremiumDiscountService 연동 시 활성화
        // BigDecimal discountRate = premiumDiscountService.calculateDiscountRate(request.getGradeCd());
        // log.debug("할인율 계산 결과 - gradeCd: {}, discountRate: {}", request.getGradeCd(), discountRate);

        // [Step 2] TB_CLAIM INSERT (SEQ_CLAIM.NEXTVAL을 VALUES에 직접 사용)
        claimMapper.insertClaim(request);
        // INSERT 직후 동일 트랜잭션 내에서 CURRVAL로 채번된 PK를 조회
        Long claimSeq = claimMapper.selectClaimCurrval();
        log.info("클레임 INSERT 완료 - claimSeq: {}", claimSeq);

        // [Step 3] TB_AUDIT_LOG INSERT
        String afterData = buildAuditAfterData(claimSeq, request);
        claimMapper.insertAuditLog(claimSeq, afterData, request.getRegId());
        log.debug("감사 로그 INSERT 완료 - targetSeq: {}", claimSeq);

        // [Step 4] 저장된 클레임 단건 조회 후 반환
        ClaimResponseDto response = claimMapper.selectClaimBySeq(claimSeq);
        if (response == null) {
            throw new ClaimNotFoundException("CLAIM_001", "접수된 클레임을 조회할 수 없습니다. claimSeq=" + claimSeq);
        }

        log.info("클레임 접수 완료 - claimSeq: {}, statusCd: {}", claimSeq, response.getStatusCd());
        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public ClaimResponseDto getClaim(Long claimSeq) {
        log.debug("클레임 단건 조회 - claimSeq: {}", claimSeq);

        ClaimResponseDto response = claimMapper.selectClaimBySeq(claimSeq);
        if (response == null) {
            throw new ClaimNotFoundException("CLAIM_001", "클레임을 찾을 수 없습니다. claimSeq=" + claimSeq);
        }
        return response;
    }

    /**
     * 감사 로그에 기록할 AFTER_DATA JSON 문자열을 생성한다.
     *
     * @param claimSeq CURRVAL로 조회한 클레임 PK
     * @param request  삽입된 클레임 요청 DTO
     * @return JSON 형태의 문자열
     */
    private String buildAuditAfterData(Long claimSeq, ClaimRequestDto request) {
        return String.format(
                "{\"claimSeq\":%d,\"policySeq\":%d,\"statusCd\":\"%s\",\"gradeCd\":\"%s\",\"discountRate\":%s,\"regId\":\"%s\"}",
                claimSeq,
                request.getPolicySeq(),
                request.getStatusCd(),
                request.getGradeCd(),
                request.getDiscountRate(),
                request.getRegId()
        );
    }
}
