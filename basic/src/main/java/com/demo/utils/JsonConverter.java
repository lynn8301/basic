package com.demo.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class JsonConverter {
    private final static ObjectMapper MAPPER;

    static {
        MAPPER = new ObjectMapper();
        MAPPER.findAndRegisterModules();
    }


    public static <T> String toJson(T obj) {
        MAPPER.enable(SerializationFeature.INDENT_OUTPUT);
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (Exception e) {
            log.error("json to JsonString fail: {}", e.getMessage(), e);
            return null;
        }
    }

    // 轉物件
    public static <T> T toObject(String json, Class<T> obj) {
        try {
            return MAPPER.readValue(json, obj);
        } catch (Exception e) {
            log.error("json to Object fail: {}", e.getMessage(), e);
            return null;
        }
    }

    // 轉Array (Map) 物件
    public static <T> T toArrayObject(String json, TypeReference<T> valueTypeRef) {
        try {
            return MAPPER.readValue(json, valueTypeRef);
        } catch (Exception e) {
            log.error("json to ArrayObject fail: {}", e.getMessage(), e);
            return null;
        }
    }

    public static <T> T jsonToObjectWithGenerics(String json, TypeReference<T> typeRef) throws JsonProcessingException {
        return MAPPER.readValue(json, typeRef);
    }

    public static <T> T convertValue(Object obj, Class<T> clazz){
        return MAPPER.convertValue(obj, clazz);
    }

    public static <T> T convertValueWithGenerics(Object fromValue, TypeReference<T> toValueTypeRef){
        return MAPPER.convertValue(fromValue, toValueTypeRef);
    }

}
