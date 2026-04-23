package com.dbinc.sample.discount.service;

import com.dbinc.sample.discount.dto.DiscountRequestDto;
import com.dbinc.sample.discount.dto.DiscountResponseDto;
import com.dbinc.sample.discount.exception.DiscountException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 보험료 할인율 계산 서비스
 *
 * [할인 항목별 기준]
 * ┌─────────────────┬──────────────────────────────────────────┐
 * │ 고객등급 할인    │ BASIC=0% / SILVER=3% / GOLD=5% / VIP=10% │
 * │ 납입주기 할인    │ M=0% / Q=1% / S=2% / Y=3%               │
 * │ 장기계약 할인    │ 3년 이상=2% / 5년 이상=5%                 │
 * │ 다계약 할인      │ 2건 이상=1% / 3건 이상=2%                 │
 * └─────────────────┴──────────────────────────────────────────┘
 * 총 할인율 = 각 항목 합산, 최대 20% 한도
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class DiscountService {

    private static final BigDecimal MAX_DISCOUNT_RATE = new BigDecimal("20.00");
    private static final int SCALE = 2;

    public DiscountResponseDto calculateDiscount(DiscountRequestDto request) {
        log.info("보험료 할인율 계산 시작 - customerNo: {}", request.getCustomerNo());

        BigDecimal gradeRate        = resolveGradeDiscountRate(request.getGradeCd());
        BigDecimal paymentCycleRate = resolvePaymentCycleDiscountRate(request.getPaymentCycle());
        BigDecimal longTermRate     = resolveLongTermDiscountRate(request.getContractYears());
        BigDecimal multiPolicyRate  = resolveMultiPolicyDiscountRate(request.getPolicyCount());

        BigDecimal totalRate = gradeRate
                .add(paymentCycleRate)
                .add(longTermRate)
                .add(multiPolicyRate);

        // 최대 할인 한도(20%) 적용
        if (totalRate.compareTo(MAX_DISCOUNT_RATE) > 0) {
            log.debug("총 할인율 {}%가 한도 초과 → {}%로 조정", totalRate, MAX_DISCOUNT_RATE);
            totalRate = MAX_DISCOUNT_RATE;
        }

        BigDecimal discountAmount = calculateDiscountAmount(request.getBasePremium(), totalRate);
        BigDecimal finalPremium   = request.getBasePremium().subtract(discountAmount)
                                           .setScale(SCALE, RoundingMode.HALF_UP);

        log.info("보험료 할인율 계산 완료 - customerNo: {}, 총할인율: {}%, 최종보험료: {}",
                request.getCustomerNo(), totalRate, finalPremium);

        return DiscountResponseDto.builder()
                .customerNo(request.getCustomerNo())
                .basePremium(request.getBasePremium())
                .gradeDiscountRate(gradeRate)
                .paymentCycleDiscountRate(paymentCycleRate)
                .longTermDiscountRate(longTermRate)
                .multiPolicyDiscountRate(multiPolicyRate)
                .totalDiscountRate(totalRate)
                .discountAmount(discountAmount)
                .finalPremium(finalPremium)
                .build();
    }

    /** 고객등급(GRADE_CD)별 할인율 반환 */
    private BigDecimal resolveGradeDiscountRate(String gradeCd) {
        switch (gradeCd.toUpperCase()) {
            case "VIP":    return new BigDecimal("10.00");
            case "GOLD":   return new BigDecimal("5.00");
            case "SILVER": return new BigDecimal("3.00");
            case "BASIC":  return BigDecimal.ZERO.setScale(SCALE);
            default:
                throw new DiscountException("DISC_001",
                        "유효하지 않은 고객등급입니다: " + gradeCd);
        }
    }

    /** 납입주기(PAYMENT_CYCLE)별 할인율 반환 */
    private BigDecimal resolvePaymentCycleDiscountRate(String paymentCycle) {
        switch (paymentCycle.toUpperCase()) {
            case "Y": return new BigDecimal("3.00");  // 연납
            case "S": return new BigDecimal("2.00");  // 반납
            case "Q": return new BigDecimal("1.00");  // 분기납
            case "M": return BigDecimal.ZERO.setScale(SCALE);  // 월납
            default:
                throw new DiscountException("DISC_002",
                        "유효하지 않은 납입주기입니다: " + paymentCycle);
        }
    }

    /** 계약 연수별 장기계약 할인율 반환 */
    private BigDecimal resolveLongTermDiscountRate(int contractYears) {
        if (contractYears >= 5) return new BigDecimal("5.00");
        if (contractYears >= 3) return new BigDecimal("2.00");
        return BigDecimal.ZERO.setScale(SCALE);
    }

    /** 보유 계약 건수별 다계약 할인율 반환 */
    private BigDecimal resolveMultiPolicyDiscountRate(int policyCount) {
        if (policyCount >= 3) return new BigDecimal("2.00");
        if (policyCount >= 2) return new BigDecimal("1.00");
        return BigDecimal.ZERO.setScale(SCALE);
    }

    /** 할인 금액 계산: basePremium × (totalDiscountRate / 100) */
    private BigDecimal calculateDiscountAmount(BigDecimal basePremium, BigDecimal totalDiscountRate) {
        return basePremium
                .multiply(totalDiscountRate)
                .divide(new BigDecimal("100"), SCALE, RoundingMode.HALF_UP);
    }
}
