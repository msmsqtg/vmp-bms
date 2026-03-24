package com.vmp.bms.sys.dto;

import lombok.Data;

@Data
public class RoleImpOrgReportDTO {
    private long roleId;
    //角色活动
    private long impId;
    private long roleImpId;
    private int impType;
    private String impName;
    //活动机构
    private long[] orgId;
    //活动报表
    private long[] reportId;//报表有多张
    private int maskStatus = 1;//是否脱敏 1 不脱敏 2 脱敏
}
