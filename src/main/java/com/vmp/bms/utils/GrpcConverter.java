package com.vmp.bms.utils;

import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfigurationDetail;
import com.imp.micro.service.admin.AddConfigurationDetailReq;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class GrpcConverter {

    public static AddConfigurationDetailReq.Builder convertToGrpcBuilder(ImpActivityBackendConfigurationDetail pojo) {
        AddConfigurationDetailReq.Builder builder = AddConfigurationDetailReq.newBuilder();
        Field[] fields = pojo.getClass().getDeclaredFields();

        for (Field field : fields) {
            try {
                // 获取字段名并构造 setter 方法名
                String fieldName = field.getName();
                String setterMethodName = "set" + capitalizeFirstLetter(fieldName);

                // 获取字段值
                field.setAccessible(true);
                Object value = field.get(pojo);
                if (value == null) continue;

                // 查找 gRPC Builder 的 setter 方法
                Method setter = findSetter(builder.getClass(), setterMethodName, value);
                if (setter == null) continue;

                // 类型转换处理
                Object convertedValue = convertValue(value, setter.getParameterTypes()[0]);

                // 调用 setter 方法
                setter.invoke(builder, convertedValue);
            } catch (IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException("Error processing field: " + field.getName(), e);
            }
        }
        return builder;
    }

    /**
     * 查找匹配的 setter 方法（处理基本类型和包装类型）
     */
    private static Method findSetter(Class<?> builderClass, String setterName, Object value) {
        for (Method method : builderClass.getMethods()) {
            if (method.getName().equals(setterName)) {
                Class<?> paramType = method.getParameterTypes()[0];
                if (isCompatibleType(value.getClass(), paramType)) {
                    return method;
                }
            }
        }
        return null;
    }

    /**
     * 类型兼容性检查
     */
    private static boolean isCompatibleType(Class<?> sourceType, Class<?> targetType) {
        // 处理基本类型与包装类型的兼容性
        if (targetType.isPrimitive()) {
            return (targetType == long.class && (sourceType == Long.class || sourceType == long.class)) ||
                    (targetType == int.class && (sourceType == Integer.class || sourceType == int.class));
        }
        return targetType.isAssignableFrom(sourceType);
    }

    /**
     * 类型转换处理
     */
    private static Object convertValue(Object value, Class<?> targetType) {
        if (value.getClass() == targetType) return value;

        // 处理 long -> int32 (proto int32 对应 Java int)
        if (value instanceof Long && (targetType == int.class || targetType == Integer.class)) {
            return ((Long) value).intValue();
        }

        // 处理 int -> int64 (proto int64 对应 Java long)
//        if (value instanceof Integer && (targetType == long.class || targetType == Long.class)) {
//            return ((Integer) value).longValue();
//        }

        // 添加其他类型转换规则...

        throw new IllegalArgumentException("Unsupported type conversion: "
                + value.getClass().getName() + " -> " + targetType.getName());
    }

    private static String capitalizeFirstLetter(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
