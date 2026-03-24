package com.vmp.bms.common.utils;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * JSON 工具类
 *
 * @author Mark wenjunchi@csdh.com
 */
public class JsonUtils {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String toJsonString(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T parseObject(String text, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            return objectMapper.readValue(text, clazz);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T parseObject(byte[] bytes, Class<T> clazz) {
        if (ArrayUtil.isEmpty(bytes)) {
            return null;
        }
        try {
            return objectMapper.readValue(bytes, clazz);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> T parseObject(String text, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(text, typeReference);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> List<T> parseArray(String text, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(text, objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 POJO 类实例转换为 Fastjson JSONObject
     *
     * @param object POJO 类实例
     * @return Fastjson JSONObject
     */
    public static JSONObject toJsonObject(Object object) {
        if (object == null) {
            return null;
        }
        return (JSONObject) JSON.toJSON(object);
    }
    public static JSONArray listToJsonArray(List<?> list) {
        if (list == null || list.isEmpty()) {
            return new JSONArray(); // 返回空 JSONArray
        }

        JSONArray jsonArray = new JSONArray();
        for (Object obj : list) {
            //Fastjson可以自动将java对象转换为jsonobject，如果list里面的对象是基本类型，那么也可以正确的处理。
            JSONObject jsonObject = (JSONObject) JSONObject.toJSON(obj);
            jsonArray.add(jsonObject);
        }

        return jsonArray;
    }
}
