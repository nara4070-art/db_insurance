package com.dbinsurance.discount;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("보험료 할인 계산기 테스트")
class InsuranceDiscountCalculatorTest {

    private static final double BASE = 1_000_000; // 100만 원

    // ------------------------------------------------------------------ //
    //  합산(ADDITIVE) 방식
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("합산(ADDITIVE) 방식")
    class AdditiveTests {

        @Test
        @DisplayName("단일 할인: 무사고 10% → 최종 90만 원")
        void singleDiscount() {
            DiscountResult result = InsuranceDiscountCalculator.builder()
                .basePremium(BASE)
                .policy(DiscountPolicy.ADDITIVE)
                .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))
                .calculate();

            assertEquals(0.10, result.getTotalDiscountRate(), 1e-9);
            assertEquals(100_000, result.getDiscountAmount(), 1e-2);
            assertEquals(900_000, result.getFinalPremium(), 1e-2);
        }

        @Test
        @DisplayName("복수 할인 합산: 10% + 3% + 2% = 15% 할인")
        void multipleDiscounts() {
            DiscountResult result = InsuranceDiscountCalculator.builder()
                .basePremium(BASE)
                .policy(DiscountPolicy.ADDITIVE)
                .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))   // 10%
                .addDiscount(DiscountItem.of(DiscountType.ONLINE_SIGNUP)) //  3%
                .addDiscount(DiscountItem.of(DiscountType.AUTO_PAYMENT))  //  2%
                .calculate();

            assertEquals(0.15, result.getTotalDiscountRate(), 1e-9);
            assertEquals(850_000, result.getFinalPremium(), 1e-2);
        }

        @Test
        @DisplayName("합산 할인율이 50% 상한을 초과하면 50%로 제한")
        void cappedAt50Percent() {
            DiscountResult result = InsuranceDiscountCalculator.builder()
                .basePremium(BASE)
                .policy(DiscountPolicy.ADDITIVE)
                .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT,  0.20))
                .addDiscount(DiscountItem.of(DiscountType.GROUP,        0.20))
                .addDiscount(DiscountItem.of(DiscountType.LONG_TERM,    0.20))
                .calculate();

            assertEquals(0.50, result.getTotalDiscountRate(), 1e-9);
            assertEquals(500_000, result.getFinalPremium(), 1e-2);
        }
    }

    // ------------------------------------------------------------------ //
    //  복리(COMPOUND) 방식
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("복리(COMPOUND) 방식")
    class CompoundTests {

        @Test
        @DisplayName("복리 계산: 10% → 5% → 최종 보험료 = 100만 × 0.9 × 0.95")
        void compoundCalculation() {
            DiscountResult result = InsuranceDiscountCalculator.builder()
                .basePremium(BASE)
                .policy(DiscountPolicy.COMPOUND)
                .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))  // 10%
                .addDiscount(DiscountItem.of(DiscountType.BLACKBOX))     //  5%
                .calculate();

            double expected = BASE * 0.9 * 0.95;
            assertEquals(expected, result.getFinalPremium(), 1e-2);
        }

        @Test
        @DisplayName("복리 할인율은 단순 합산보다 항상 작거나 같다")
        void compoundRateLessThanAdditive() {
            DiscountResult additive = InsuranceDiscountCalculator.builder()
                .basePremium(BASE).policy(DiscountPolicy.ADDITIVE)
                .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))
                .addDiscount(DiscountItem.of(DiscountType.LONG_TERM))
                .calculate();

            DiscountResult compound = InsuranceDiscountCalculator.builder()
                .basePremium(BASE).policy(DiscountPolicy.COMPOUND)
                .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))
                .addDiscount(DiscountItem.of(DiscountType.LONG_TERM))
                .calculate();

            assertTrue(compound.getTotalDiscountRate() <= additive.getTotalDiscountRate());
        }
    }

    // ------------------------------------------------------------------ //
    //  예외 처리
    // ------------------------------------------------------------------ //

    @Nested
    @DisplayName("예외 처리")
    class ValidationTests {

        @ParameterizedTest
        @ValueSource(doubles = {0, -1, -100_000})
        @DisplayName("기본 보험료가 0 이하이면 예외 발생")
        void invalidBasePremium(double premium) {
            assertThrows(IllegalArgumentException.class, () ->
                InsuranceDiscountCalculator.builder().basePremium(premium)
            );
        }

        @Test
        @DisplayName("동일 할인 유형 중복 추가 시 예외 발생")
        void duplicateDiscountType() {
            assertThrows(IllegalArgumentException.class, () ->
                InsuranceDiscountCalculator.builder()
                    .basePremium(BASE)
                    .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))
                    .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))
            );
        }

        @Test
        @DisplayName("할인율이 범위(0~1) 밖이면 예외 발생")
        void invalidDiscountRate() {
            assertThrows(IllegalArgumentException.class, () ->
                DiscountItem.of(DiscountType.NO_ACCIDENT, 1.5)
            );
        }

        @Test
        @DisplayName("할인 항목 없을 때 기본 보험료 반환")
        void noDiscounts() {
            DiscountResult result = InsuranceDiscountCalculator.builder()
                .basePremium(BASE)
                .calculate();

            assertEquals(BASE, result.getFinalPremium(), 1e-2);
            assertEquals(0.0, result.getTotalDiscountRate(), 1e-9);
        }
    }
}
