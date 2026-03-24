package com.vmp.bms.modules.xbox.vo;

import lombok.Data;
import java.io.Serializable;

@Data
public class VisitRecordVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 省级机构 */
    private String orgLevel1;

    /** 市级机构 */
    private String orgLevel2;

    /** 县级机构 */
    private String orgLevel3;

    /** 业务员姓名 */
    private String salesmanName;

    /** 业务员工号 */
    private String salesmanCode;

    /** 用户身份 1 新代理人 2 老代理人 */
    private String userType;

    /** 客户姓名 */
    private String customerName;

    /** 客户电话 */
    private String customerMobile;

    /** 拜访时间/打卡时间 */
    private String createTime;

    /** 打卡位置信息 */
    private String address;

    /** 拜访说明/备注 */
    private String remark;
}