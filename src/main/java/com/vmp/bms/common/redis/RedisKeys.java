/**
 * Copyright (c) 2018 鼎翰文化股份有限公司 All rights reserved.
 *
 * 
 *
 * 
 */

package com.vmp.bms.common.redis;

/**
 * @author Mark wenjunchi@csdh.com
 * @since 1.0.0
 */
public class RedisKeys {
    /**
     * 系统参数Key
     */
    public static String getSysParamsKey(){
        return "sys:params";
    }

    /**
     * 验证码Key
     */
    public static String getCaptchaKey(String uuid){
        return "sys:captcha:" + uuid;
    }

    /**
     * 登录用户Key
     */
    public static String getSecurityUserKey(Long id){
        return "sys:security:user:" + id;
    }

    /**
     * 系统日志Key
     */
    public static String getSysLogKey(){
        return "sys:log";
    }

    /**
     * 系统资源Key
     */
    public static String getSysResourceKey(){
        return  "sys:resource";
    }

    /**
     * 用户菜单导航Key
     */
    public static String getUserMenuNavKey(Long userId){
        return "sys:user:nav:" + userId;
    }

    /**
     * 用户权限标识Key
     */
    public static String getUserPermissionsKey(Long userId){
        return "sys:user:permissions:" + userId;
    }


    public static String getSysConfigKey(String key) {
        return "sys:config:" + key;
    }


    public static String getLockDonateDate() {
        return "lock:report:date";
    }

    public static String getActivityInfoId(String id) {
        return "info:activity:id:" + id;
    }

    public static String  getRetryCount(String traceId) {
        return "rabbit:report:count:" + traceId;
    }

}
