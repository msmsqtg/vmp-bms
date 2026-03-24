package com.vmp.bms.modules.xbox.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AgentIntegralReportVO {
    private Integer id;
    private String orgLevel1;      // 省级机构
    private String orgLevel2;      // 市级机构
    private String orgLevel3;      // 县级机构
    private String salesmanName;   // 业务员姓名
    private String salesmanCode;   // 业务员工号
    private BigDecimal availableBalance; //剩余可用积分
    private String identityName;   // 积分档位
    private String userType;
    private Integer impId;
}
