package com.dbinc.sample.domain.claim.exception;

/**
 * 클레임 조회 결과가 없을 때 발생하는 예외
 *
 * <p>ClaimService에서 존재하지 않는 CLAIM_SEQ로 조회 시 던진다.</p>
 * <p>errorCode 규칙: CLAIM_001 ~ CLAIM_099 대역 사용</p>
 */
public class ClaimNotFoundException extends RuntimeException {

    private final String errorCode;

    /**
     * @param errorCode 에러 코드 (예: "CLAIM_001")
     * @param message   사용자에게 노출될 오류 메시지
     */
    public ClaimNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * 에러 코드를 반환한다.
     *
     * @return errorCode
     */
    public String getErrorCode() {
        return errorCode;
    }
}
