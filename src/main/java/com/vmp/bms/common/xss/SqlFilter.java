/**
 * Copyright (c) 2018 鼎翰文化股份有限公司 All rights reserved.
 * <p>
 * 
 * <p>
 * 
 */

package com.vmp.bms.common.xss;

import cn.hutool.core.util.StrUtil;
import com.vmp.bms.common.exception.ServiceException;
import com.vmp.bms.common.exception.ErrorCode;

/**
 * SQL过滤
 *
 * @author Mark wenjunchi@csdh.com
 */
public class SqlFilter {

    /**
     * SQL注入过滤
     *
     * @param str 待验证的字符串
     */
    public static String sqlInject(String str) {
        if (StrUtil.isBlank(str)) {
            return null;
        }
        //去掉'|"|;|\字符
        str = StrUtil.replace(str, "'", "");
        str = StrUtil.replace(str, "\"", "");
        str = StrUtil.replace(str, ";", "");
        str = StrUtil.replace(str, "\\", "");

        //转换成小写
        str = str.toLowerCase();

        //非法字符
        String[] keywords = {"master", "truncate", "insert", "select", "delete", "update", "declare", "alter", "drop"};

        //判断是否包含非法字符
        for (String keyword : keywords) {
            if (str.contains(keyword)) {
                throw new ServiceException(ErrorCode.INVALID_SYMBOL);
            }
        }

        return str;
    }
}
