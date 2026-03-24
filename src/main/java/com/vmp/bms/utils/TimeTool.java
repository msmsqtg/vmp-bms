package com.vmp.bms.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.stream.IntStream;

public class TimeTool {
    public String getNowTimeStr() {
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long d = date.getTime();
        return dateFormat.format(d);
    }
    public static Long getNowTimestamp() {
        Date date = new Date();
        //SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long d = date.getTime();
        return d;
    }
    /**
     * 将毫秒时间戳转换为指定格式的日期字符串
     *
     * @param timestamp 毫秒时间戳
     * @param format    日期格式，例如 "yyyy-MM-dd HH:mm:ss"
     * @return 格式化后的日期字符串
     */
    public static String timestampToString(long timestamp, String format) {
        if (format == null || format.isEmpty()) {
            format = "yyyy-MM-dd HH:mm:ss"; // 默认格式
        }
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(new Date(timestamp));
    }

    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder();
        String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        int charLength = characters.length();
        SecureRandom random = new SecureRandom();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(charLength);
            sb.append(characters.charAt(index));
        }

        return sb.toString();
    }

    public static String encryptMD5(String input) {
        try {
            // 创建MD5加密对象
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 执行加密操作
            byte[] messageDigest = md.digest(input.getBytes());
            // 将字节数组转换为16进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            // 返回加密后的字符串
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isValidPhoneNumber(String phone){
        String regex = "^1[3-9]\\d{9}$";
        return phone.matches(regex);
    }

    public static String timestampToString(Timestamp t){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dataString = sdf.format(t);
        return dataString;
    }

    public static String timestampToStringDate(Timestamp t){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dataString = sdf.format(t);
        return dataString;
    }

    public static Timestamp timestampFromString(String dateString){
        Timestamp sqlTimestamp = null;
        try {
            // 定义时间格式
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            // 字符串转换为日期
//            String dateString = "2023-01-01 10:20:30";
            Date date = dateFormat.parse(dateString);

            // 日期转换为Timestamp
            sqlTimestamp = new Timestamp(date.getTime());

            // 输出转换后的Timestamp
            System.out.println("SQL Timestamp: " + sqlTimestamp);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sqlTimestamp;
    }


    public static Timestamp timestampForMySQL(long timeInMillis) throws ParseException {
        timeInMillis = timeInMillis/1000;
        Timestamp timestamp = new Timestamp(timeInMillis);
        return timestamp;
    }

    public static boolean isValidNumber(String number){
        String regex = "^\\d+$";
        return number.matches(regex);
    }

    public static boolean isChineseCharacter(String name){
        String regex = "^[\\u4e00-\\u9fff]+$";
        return name.matches(regex);
    }

    public static boolean isNumberInArray(int[]array,int number){
        return IntStream.of(array).anyMatch(x->x == number);
    }

    /**
     * 验证活动时间并返回状态码。
     *
     * @param startTimeStr 活动开始时间字符串 (yyyy-MM-dd HH:mm:ss)
     * @param endTimeStr   活动结束时间字符串 (yyyy-MM-dd HH:mm:ss)
     * @return 1: 未开始, 2: 进行中, 4: 已结束, -1: 格式错误或开始时间晚于结束时间
     */
    public static int validateActivityTime(String startTimeStr, String endTimeStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime startTime;
        LocalDateTime endTime;
        LocalDateTime now = LocalDateTime.now();

        try {
            startTime = LocalDateTime.parse(startTimeStr, formatter);
            endTime = LocalDateTime.parse(endTimeStr, formatter);
        } catch (DateTimeParseException e) {
            // 字符串解析错误，返回-1
            return -1;
        }

        if (startTime.isAfter(endTime)) {
            // 开始时间晚于结束时间，返回-1
            return -1;
        }

        if (now.isBefore(startTime)) {
            // 当前时间小于开始时间，未开始
            return 1;
        } else if (now.isAfter(endTime)) {
            // 当前时间大于结束时间，已结束
            return 4;
        } else {
            // 当前时间大于开始时间小于结束时间，进行中
            return 2;
        }
    }

    /**
     * 生成纯数字的时间戳字符串。
     *
     * @return 纯数字的时间戳字符串
     */
    public static String generateNumericTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }

    /**
     * 校验商品有效期的规则：
     * 1. 有效期结束时间不能小于当前时间。
     * 2. 有效期开始时间不能大于当前时间。
     *
     * @param validityPeriodStartStr 商品的有效期开始时间字符串。
     * @param validityPeriodEndStr 商品的有效期结束时间字符串。
     * @return 如果有效期设置符合规则，则返回 true；否则返回 false。
     */
    public static boolean isValidValidityPeriod(String validityPeriodStartStr, String validityPeriodEndStr) {
        // 如果任一日期字符串为空，则认为校验不通过
        if (validityPeriodStartStr == null || validityPeriodEndStr == null ||
                validityPeriodStartStr.trim().isEmpty() || validityPeriodEndStr.trim().isEmpty()) {
            System.err.println("错误：有效期开始时间或结束时间字符串不能为空。");
            return false;
        }

        LocalDateTime validityPeriodStart;
        LocalDateTime validityPeriodEnd;

        // Define the desired date-time format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try {
            // 尝试将字符串解析为 LocalDateTime 对象，使用自定义格式
            validityPeriodStart = LocalDateTime.parse(validityPeriodStartStr, formatter);
            validityPeriodEnd = LocalDateTime.parse(validityPeriodEndStr, formatter);
        } catch (DateTimeParseException e) {
            System.err.println("错误：日期时间字符串格式不正确。请确保格式如 'YYYY-MM-DD HH:MM:SS'。错误信息: " + e.getMessage());
            return false; // 解析失败，校验不通过
        }

        LocalDateTime now = LocalDateTime.now(); // 获取当前日期和时间

        // 规则 1: 有效期结束时间不能小于当前时间
        if (now.isAfter(validityPeriodEnd)) {
            System.err.println("校验失败：有效期结束时间 (" + validityPeriodEnd + ") 不能小于当前时间 (" + now + ")。");
            return false;
        }

        // 规则 2: 有效期开始时间不能大于当前时间
        if (validityPeriodStart.isAfter(now)) {
            System.err.println("校验失败：有效期开始时间 (" + validityPeriodStart + ") 不能大于当前时间 (" + now + ")。");
            return false;
        }

        // 如果通过所有校验，则认为有效期设置有效
        return true;
    }
}
