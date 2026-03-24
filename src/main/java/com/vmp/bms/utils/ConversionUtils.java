package com.vmp.bms.utils;

//import your.grpc.package.AddH5ConfigurationReq; // 替换为你的 gRPC 包名
//import your.polo.package.ImpActivityH5Configuration; // 替换为你的 POJO 包名
import com.vmp.bms.modules.admin.pojo.ImpActivityH5Configuration;
import com.imp.micro.service.admin.AddH5ConfigurationReq;

import java.lang.reflect.Field;
public class ConversionUtils {

    public AddH5ConfigurationReq.Builder convert(ImpActivityH5Configuration source, AddH5ConfigurationReq.Builder builder) {
        if (source == null || builder == null) {
            return builder;
        }

        Class<?> sourceClass = source.getClass();
        Class<?> builderClass = builder.getClass();

        for (Field sourceField : sourceClass.getDeclaredFields()) {
            try {
                sourceField.setAccessible(true);
                Field builderField = builderClass.getDeclaredField(sourceField.getName()+"_");
                builderField.setAccessible(true);

                if (sourceField.getType() == long.class || sourceField.getType() == Long.class) {
                    long sourceValue = sourceField.getLong(source);
                    // 判断 builderField 的类型，选择 int64 或 int32
                    if (builderField.getType() == long.class) {
                        builder.getClass().getMethod("set" + capitalize(sourceField.getName()), long.class).invoke(builder,sourceValue);
                    } else if (builderField.getType() == int.class) {
                        //需要判断long值是否超过int的范围。
                        if(sourceValue >= Integer.MIN_VALUE && sourceValue <= Integer.MAX_VALUE){
                            builder.getClass().getMethod("set" + capitalize(sourceField.getName()), int.class).invoke(builder,(int)sourceValue);
                        }else{
                            System.out.println("long value out of int range");
                        }
                    }

                } else {
                    Object sourceValue = sourceField.get(source);
                    if (sourceValue != null) {
                        // 尝试直接设置
                        builderField.set(builder, sourceValue);
                    }
                }

            } catch (NoSuchFieldException e) {
                // 如果 builder 中没有对应的字段，忽略
                System.err.println("字段未找到：" + e.getMessage() + ", 类名: " + builderClass.getName());
                System.err.println("所有字段：");
                for (Field f : builderClass.getDeclaredFields()) {
                    System.err.println("  " + f.getName() + " : " + f.getType().getName());
                }
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return builder;
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
