/**
 *
 *
 *
 *
 * 
 */

package com.vmp.bms.sys.enums;

/**
 * 用户状态
 *
 * @author Mark xiejn@qq.com
 * @since 1.0.0
 */
public enum UserStatusEnum {
    DISABLE(0),
    ENABLED(1);

    private int value;

    UserStatusEnum(int value) {
        this.value = value;
    }

    public int value() {
        return this.value;
    }
}
