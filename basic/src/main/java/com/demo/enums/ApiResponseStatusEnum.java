package com.demo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ApiResponseStatusEnum {
    SUCCESS("success", 1),
    FAIL("fail", 0),
    ERROR("error", 0);

    private final String value;
    private final Integer code;

}
