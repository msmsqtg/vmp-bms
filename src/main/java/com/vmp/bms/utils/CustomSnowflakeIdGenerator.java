package com.vmp.bms.utils;

import cn.hutool.core.util.RandomUtil;

public class CustomSnowflakeIdGenerator {
    public String getRandomStr(int length) {
        String base = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ"; // 数字 + 大写字母
        String randomString = RandomUtil.randomString(base, length);
        return randomString;
    }
}
