package com.dbinsurance.discount;

/**
 * 보험료 할인율 계산기 실행 예시
 */
public class DiscountCalculatorMain {

    public static void main(String[] args) {
        double basePremium = 600_000; // 기본 보험료 60만 원

        System.out.println("▶ 예시 1 - 합산(ADDITIVE) 방식");
        DiscountResult result1 = InsuranceDiscountCalculator.builder()
            .basePremium(basePremium)
            .policy(DiscountPolicy.ADDITIVE)
            .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))      // 10%
            .addDiscount(DiscountItem.of(DiscountType.ONLINE_SIGNUP))    //  3%
            .addDiscount(DiscountItem.of(DiscountType.AUTO_PAYMENT))     //  2%
            .calculate();
        System.out.println(result1);

        System.out.println();

        System.out.println("▶ 예시 2 - 복리(COMPOUND) 방식");
        DiscountResult result2 = InsuranceDiscountCalculator.builder()
            .basePremium(basePremium)
            .policy(DiscountPolicy.COMPOUND)
            .addDiscount(DiscountItem.of(DiscountType.NO_ACCIDENT))      // 10%
            .addDiscount(DiscountItem.of(DiscountType.LONG_TERM))        //  7%
            .addDiscount(DiscountItem.of(DiscountType.BLACKBOX))         //  5%
            .calculate();
        System.out.println(result2);

        System.out.println();

        System.out.println("▶ 예시 3 - 커스텀 할인율 지정");
        DiscountResult result3 = InsuranceDiscountCalculator.builder()
            .basePremium(1_200_000)
            .policy(DiscountPolicy.ADDITIVE)
            .addDiscount(DiscountItem.of(DiscountType.GROUP, 0.12))      // 12% 커스텀
            .addDiscount(DiscountItem.of(DiscountType.RENEWAL,  0.06))   //  6% 커스텀
            .calculate();
        System.out.println(result3);
    }
}
