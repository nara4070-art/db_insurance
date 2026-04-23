package com.dbinc.sample.common.dto;

import lombok.Getter;

@Getter
public class CommonResponse<T> {

    private final String resultCode;
    private final String resultMessage;
    private final T data;

    private CommonResponse(String resultCode, String resultMessage, T data) {
        this.resultCode = resultCode;
        this.resultMessage = resultMessage;
        this.data = data;
    }

    public static <T> CommonResponse<T> success(T data) {
        return new CommonResponse<>("0000", "성공", data);
    }

    public static <T> CommonResponse<T> fail(String resultCode, String resultMessage) {
        return new CommonResponse<>(resultCode, resultMessage, null);
    }
}
