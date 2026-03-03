package com.demo.data;

import com.demo.enums.ApiResponseStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class ApiStatusData {
    private ApiResponseStatusEnum code;
    private String message;
}
