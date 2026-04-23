package com.dbinc.sample.domain.claim.service;

import java.math.BigDecimal;

/**
 * 보험료 할인율 계산 서비스 인터페이스
 *
 * <p>고객 등급(GRADE_CD)을 기반으로 TB_DISCOUNT_POLICY를 조회해 할인율을 산출한다.</p>
 * <p><b>세션6에서 구현 예정</b> — 현재는 ClaimServiceImpl에서 placeholder(주석)로 처리</p>
 *
 * <pre>
 * 등급별 기본 할인율 (TB_DISCOUNT_POLICY):
 *   VIP    → 10%
 *   GOLD   →  5%
 *   SILVER →  3%
 *   BASIC  →  0%
 * </pre>
 */
public interface PremiumDiscountService {

    /**
     * 고객 등급에 해당하는 할인율을 계산해 반환한다.
     *
     * @param gradeCd 고객 등급 코드 (BASIC / SILVER / GOLD / VIP)
     * @return 할인율 (예: 0.10 = 10%), 등급 미존재 시 0.00 반환
     */
    BigDecimal calculateDiscountRate(String gradeCd);
}
