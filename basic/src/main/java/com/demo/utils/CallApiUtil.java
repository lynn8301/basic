package com.demo.utils;

import com.demo.data.ApiResponseData;
import com.demo.data.ApiStatusData;
import com.demo.enums.ApiResponseStatusEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StopWatch;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;


@Slf4j
@Component
@RequiredArgsConstructor
public class CallApiUtil  {
    private final static HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .build();

    public ApiResponseData callApi(URI uri,
                                   HttpMethod requestMethod,
                                   HttpRequest.Builder httpRequestBuilder,
                                   Object requestData)
    {
        StopWatch stopWatch = new StopWatch();
        ApiResponseData apiResponse = new ApiResponseData();
        ApiStatusData statusData = new ApiStatusData();
        try {
            if (httpRequestBuilder == null) {
                httpRequestBuilder = HttpRequest.newBuilder().timeout(Duration.ofMinutes(3));
            }

            String requestBody = ObjectUtils.isEmpty(requestData) ? "{}" :
                    JsonConverter.toJson(requestData).replace(StringUtils.LF, StringUtils.EMPTY).replace(StringUtils.CR, StringUtils.EMPTY);
            httpRequestBuilder.uri(uri);
            if (requestMethod.equals(GET)) {
                if (!ObjectUtils.isEmpty(requestData)) {
                    httpRequestBuilder.method(GET.toString(), HttpRequest.BodyPublishers.ofString(requestBody));
                } else {
                    httpRequestBuilder
                            .uri(uri).GET();
                }
            } else if (requestMethod.equals(POST)) {
                httpRequestBuilder.POST(HttpRequest.BodyPublishers.ofString(requestBody));
            } else if (requestMethod.equals(PUT)) {
                httpRequestBuilder.PUT(HttpRequest.BodyPublishers.ofString(requestBody));
            } else if (requestMethod.equals(DELETE)) {
                httpRequestBuilder.method(DELETE.toString(), HttpRequest.BodyPublishers.ofString(requestBody));
            } else {
                statusData.setCode(ApiResponseStatusEnum.FAIL);
                statusData.setMessage("Invalid request method: " + requestMethod);
                apiResponse.setStatus(statusData);
                return apiResponse;
            }
            httpRequestBuilder.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            httpRequestBuilder.header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
            httpRequestBuilder.header(HttpHeaders.ACCEPT_CHARSET, StandardCharsets.UTF_8.name());

            HttpRequest httpRequest = httpRequestBuilder.build();
            log.info("Call api request uri = {}, method = {}, request body = {}",
                    uri,
                    httpRequest.method(),
                    requestBody);

            stopWatch.start();
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            String responseBody = response.body();
            log.info("Call api request uri = {}, response body = {}", uri, responseBody);
            if(StringUtils.startsWithAny(responseBody, "{", "[")) {
                apiResponse.setResponse(JsonConverter.toObject(responseBody, Object.class));
            } else {
                apiResponse.setResponse(responseBody); // plain string or null — keep as-is
            }

            if (HttpStatus.OK.value() == statusCode) {
                statusData.setCode(ApiResponseStatusEnum.SUCCESS);
                statusData.setMessage(ApiResponseStatusEnum.SUCCESS.getValue());
            } else {
                statusData.setCode(ApiResponseStatusEnum.FAIL);
                statusData.setMessage("Internal server error");
            }

            stopWatch.stop();
            String cleanResponseBody = responseBody == null ? null : responseBody.replace(StringUtils.LF, StringUtils.EMPTY);
            log.info("Call api response uri = {}, status = {}, execute time taken = {} (millisecond), response body = {}",
                    uri,
                    statusCode,
                    stopWatch.getTotalTimeMillis(),
                    cleanResponseBody);

            apiResponse.setStatus(statusData);
        } catch (IOException e) {
            log.error("callApi IO exception, uri = {}", uri, e);
            statusData.setCode(ApiResponseStatusEnum.FAIL);
            statusData.setMessage("Order service is temporarily unavailable. Please try again later. (Ref: Hybris/ODM)");
        } catch (Exception e) {
            log.error("callApi exception, uri = {}", uri, e);
            statusData.setCode(ApiResponseStatusEnum.FAIL);
            statusData.setMessage("Internal server error");
        }

        return apiResponse;
    }

}
