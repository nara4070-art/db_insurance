package com.dbinc.sample.discount.controller;

import com.dbinc.sample.common.dto.CommonResponse;
import com.dbinc.sample.discount.dto.DiscountRequestDto;
import com.dbinc.sample.discount.dto.DiscountResponseDto;
import com.dbinc.sample.discount.exception.DiscountException;
import com.dbinc.sample.discount.service.DiscountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/discount")
@Validated
public class DiscountController {

    private final DiscountService discountService;

    /**
     * POST /api/v1/discount/calculate
     * 보험료 할인율 및 최종 보험료 계산
     */
    @PostMapping("/calculate")
    public ResponseEntity<CommonResponse<DiscountResponseDto>> calculateDiscount(
            @Valid @RequestBody DiscountRequestDto request) {

        DiscountResponseDto response = discountService.calculateDiscount(request);
        return ResponseEntity.ok(CommonResponse.success(response));
    }

    @ExceptionHandler(DiscountException.class)
    public ResponseEntity<CommonResponse<Void>> handleDiscountException(DiscountException e) {
        log.warn("할인 계산 오류 - errorCode: {}, message: {}", e.getErrorCode(), e.getMessage());
        return ResponseEntity.badRequest()
                .body(CommonResponse.fail(e.getErrorCode(), e.getMessage()));
    }
}
