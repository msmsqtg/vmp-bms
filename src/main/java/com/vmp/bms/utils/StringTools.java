package com.vmp.bms.utils;
import cn.hutool.core.util.ReUtil;
import com.google.protobuf.Message;
import com.google.protobuf.util.JsonFormat;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Random;

public class StringTools {
    private static final Random random = new Random();
    public String getReplacedString(String obj,String target){
        return obj.replace(String.valueOf(target),"");
    }
    public static boolean isNullOrBlank(String str) {
        return StringUtils.isBlank(str);
    }
    public static String message2json(Message builder){
        try {
            return JsonFormat.printer().print(builder).replaceAll("\n","");
        } catch (Exception e) {
            System.out.println(e.getMessage());
//            logger.error("聚水潭查询异常:{}",e.getMessage());
        }
        return null;
    }
    /**
     * 判断给定的 long 值是否存在于 long 类型的 List 中。
     *
     * @param list 要检查的 long 类型 List。
     * @param value 要查找的 long 值。
     * @return 如果 list 包含该 long 值，则返回 true；否则返回 false。
     */
    public static boolean isLongInList(List<Long> list, long value) {
        if (list == null || list.isEmpty()) {
            return false; // 空列表不包含任何元素
        }
        return list.contains(value);
    }
    /**
     * 生成一个8位随机数字符串.
     *
     * @return 一个8位随机数字符串.
     */
    public static String generate8DigitRandomString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(random.nextInt(10)); // 生成 0-9 的随机数字
        }
        return sb.toString();
    }

    public static boolean isLetterDigitOnly(String str) {
        if (str == null || str.isEmpty()) {
            return false; // Empty or null string doesn't contain only letters and digits
        }
        return ReUtil.isMatch("^[a-zA-Z0-9]+$", str);
    }
}
