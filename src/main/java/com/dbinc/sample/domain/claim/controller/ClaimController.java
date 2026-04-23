package com.dbinc.sample.domain.claim.controller;

import com.dbinc.sample.common.dto.CommonResponse;
import com.dbinc.sample.domain.claim.dto.ClaimRequestDto;
import com.dbinc.sample.domain.claim.dto.ClaimResponseDto;
import com.dbinc.sample.domain.claim.exception.ClaimNotFoundException;
import com.dbinc.sample.domain.claim.service.ClaimService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 클레임(보험금 청구) REST 컨트롤러
 *
 * <p>Base URL: /api/v1/claims</p>
 * <ul>
 *   <li>POST   /api/v1/claims           — 클레임 접수 (CLIM-001)</li>
 *   <li>GET    /api/v1/claims/{claimSeq} — 클레임 단건 조회 (CLIM-002)</li>
 * </ul>
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/claims")
@Validated
public class ClaimController {

    private final ClaimService claimService;

    /**
     * 클레임을 접수한다.
     *
     * <p>고객 등급(GRADE_CD) 기반 할인율 계산 후 TB_CLAIM, TB_AUDIT_LOG에 저장한다.</p>
     *
     * @param request 클레임 접수 요청 DTO (@Valid 검증 적용)
     * @return 저장된 클레임 정보 (CommonResponse wrapping)
     */
    @PostMapping
    public ResponseEntity<CommonResponse<ClaimResponseDto>> registerClaim(
            @Valid @RequestBody ClaimRequestDto request) {

        log.info("클레임 접수 API 호출 - policySeq: {}", request.getPolicySeq());
        ClaimResponseDto response = claimService.registerClaim(request);
        return ResponseEntity.ok(CommonResponse.success(response));
    }

    /**
     * 클레임 단건을 조회한다.
     *
     * @param claimSeq 클레임 PK
     * @return 클레임 상세 정보 (CommonResponse wrapping)
     */
    @GetMapping("/{claimSeq}")
    public ResponseEntity<CommonResponse<ClaimResponseDto>> getClaim(
            @PathVariable Long claimSeq) {

        log.debug("클레임 조회 API 호출 - claimSeq: {}", claimSeq);
        ClaimResponseDto response = claimService.getClaim(claimSeq);
        return ResponseEntity.ok(CommonResponse.success(response));
    }

    /**
     * ClaimNotFoundException 처리 핸들러
     *
     * @param e ClaimNotFoundException 인스턴스
     * @return 400 Bad Request + CommonResponse.fail()
     */
    @ExceptionHandler(ClaimNotFoundException.class)
    public ResponseEntity<CommonResponse<Void>> handleClaimNotFoundException(ClaimNotFoundException e) {
        log.warn("클레임 조회 오류 - errorCode: {}, message: {}", e.getErrorCode(), e.getMessage());
        return ResponseEntity.badRequest()
                .body(CommonResponse.fail(e.getErrorCode(), e.getMessage()));
    }
}
