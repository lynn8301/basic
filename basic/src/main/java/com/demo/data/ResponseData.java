package com.demo.data;

import com.demo.enums.ApiResponseStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class ResponseData<T> {

    private String traceId;
    private ApiResponseStatusEnum code;
    private T response;
}
