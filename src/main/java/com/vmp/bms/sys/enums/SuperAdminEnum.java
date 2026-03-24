/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.sys.enums;

/**
 * 超级管理员枚举
 *
 * @author Mark xiejn@qq.com
 * @since 1.0.0
 */
public enum SuperAdminEnum {
    YES(1),
    NO(0);

    private int value;

    SuperAdminEnum(int value) {
        this.value = value;
    }

    public int value() {
        return this.value;
    }
}