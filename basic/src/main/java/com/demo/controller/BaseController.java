package com.demo.controller;

import com.demo.data.ErrorResponseData;
import com.demo.data.ResponseData;
import com.demo.enums.ApiResponseStatusEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.sleuth.Tracer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

public abstract class BaseController<T> {

    @Autowired
    private Tracer tracer;


    protected ResponseEntity<ResponseData<T>> responseOK(T data) {
        ResponseData<T> response = new ResponseData<>();
        response.setCode(ApiResponseStatusEnum.SUCCESS);
        var currentTraceContext = tracer.currentTraceContext();
        if (currentTraceContext != null && currentTraceContext.context() != null) {
            response.setTraceId(currentTraceContext.context().traceId());
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    protected ResponseEntity<ErrorResponseData> responseError(String errorMsg, HttpStatus httpStatus) {
        ErrorResponseData response = new ErrorResponseData();
        response.setCode(ApiResponseStatusEnum.FAIL);
        var currentTraceContext = tracer.currentTraceContext();
        if (currentTraceContext != null && currentTraceContext.context() != null) {
            response.setTraceId(currentTraceContext.context().traceId());
        }

        if(StringUtils.hasText(errorMsg)){
            response.setResponse(errorMsg);
        }

        return new ResponseEntity<>(response, httpStatus);
    }
}
