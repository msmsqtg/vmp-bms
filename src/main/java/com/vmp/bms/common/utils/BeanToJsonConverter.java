package com.vmp.bms.common.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BeanToJsonConverter {
    /**
     * 将 List<T> 按照指定的 groupingFieldName 分组，并将每个分组中指定的 valueFieldName 的值
     * 拼接成 JSON 数组。
     *
     * @param data            存储 MySQL 查询结果的 List<T>，其中 T 是你的 Bean 类型。
     * @param groupingFieldName 用于分组的字段名（对应 Bean 的属性名）。
     * @param valueFieldName    需要提取并拼接成 JSON 数组的字段名（对应 Bean 的属性名）。
     * @param <T>             Bean 的类型。
     * @return 封装好的 JSON 数组字符串。
     */
    public static <T> String listBeanToJsonArray(List<T> data, String groupingFieldName, String valueFieldName) {
        if (data == null || data.isEmpty()) {
            return "[]";
        }

        Map<Object, List<Object>> groupedData = new HashMap<>();

        try {
            Field groupingField = null;
            Field valueField = null;

            if (!data.isEmpty()) {
                groupingField = data.get(0).getClass().getDeclaredField(groupingFieldName);
                groupingField.setAccessible(true);
                valueField = data.get(0).getClass().getDeclaredField(valueFieldName);
                valueField.setAccessible(true);
            }

            for (T bean : data) {
                Object groupKey = null;
                Object valueToCollect = null;

                if (groupingField != null && valueField != null) {
                    groupKey = groupingField.get(bean);
                    valueToCollect = valueField.get(bean);
                }

                if (groupKey != null) {
                    groupedData.computeIfAbsent(groupKey, k -> new ArrayList<>()).add(valueToCollect);
                }
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return "Error: Specified field not found or accessible.";
        }

        JSONArray jsonArray = new JSONArray();
        for (Map.Entry<Object, List<Object>> entry : groupedData.entrySet()) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(entry.getKey().toString(), new JSONArray(entry.getValue()));
            jsonArray.add(jsonObject);
        }

        return jsonArray.toJSONString();
    }
}
