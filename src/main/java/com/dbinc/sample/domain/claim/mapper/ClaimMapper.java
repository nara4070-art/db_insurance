package com.dbinc.sample.domain.claim.mapper;

import com.dbinc.sample.domain.claim.dto.ClaimRequestDto;
import com.dbinc.sample.domain.claim.dto.ClaimResponseDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 클레임(보험금 청구) MyBatis Mapper 인터페이스
 *
 * - SQL은 resources/mapper/claim/ClaimMapper.xml 에서 관리
 * - PK 채번: SEQ_CLAIM.NEXTVAL (Oracle 시퀀스)
 * - STATUS_CD 초기값: 'RECEIPT' (서비스 레이어에서 설정 후 전달)
 */
@Mapper
public interface ClaimMapper {

    /**
     * 클레임 접수 등록 (TB_CLAIM INSERT)
     *
     * @param request 클레임 접수 요청 DTO
     *                (policySeq, claimDt, claimAmt, reasonDesc, regId 포함)
     * @return 처리된 행 수 (정상 시 1)
     */
    int insertClaim(ClaimRequestDto request);

    /**
     * 클레임 단건 조회 (CLAIM_SEQ 기준)
     *
     * @param claimSeq TB_CLAIM PK (SEQ_CLAIM.NEXTVAL)
     * @return 클레임 응답 DTO, 존재하지 않으면 null
     */
    ClaimResponseDto selectClaimBySeq(@Param("claimSeq") Long claimSeq);

    /**
     * 계약별 클레임 목록 조회 (POLICY_SEQ 기준)
     *
     * @param policySeq TB_POLICY PK
     * @return 해당 계약에 연결된 클레임 목록 (없으면 빈 리스트)
     */
    List<ClaimResponseDto> selectClaimsByPolicySeq(@Param("policySeq") Long policySeq);

    /**
     * 방금 INSERT된 클레임 PK를 조회한다.
     *
     * <p>SEQ_CLAIM.CURRVAL은 현재 세션에서 마지막으로 채번된 시퀀스 값이다.
     * 반드시 insertClaim() 직후 동일 트랜잭션 내에서 호출해야 한다.</p>
     *
     * @return 직전 INSERT에서 사용된 CLAIM_SEQ
     */
    Long selectClaimCurrval();

    /**
     * 감사 로그 등록 (TB_AUDIT_LOG INSERT)
     *
     * <p>클레임 접수(INSERT) 시 변경 이력을 TB_AUDIT_LOG에 기록한다.</p>
     *
     * @param targetSeq 변경 대상 레코드 PK (CLAIM_SEQ)
     * @param afterData 변경 후 데이터 (JSON 문자열)
     * @param chgId     변경자 ID
     * @return 처리된 행 수 (정상 시 1)
     */
    int insertAuditLog(@Param("targetSeq") Long targetSeq,
                       @Param("afterData") String afterData,
                       @Param("chgId") String chgId);
}