package com.vmp.bms.modules.admin.dto;

import lombok.Data;

@Data
public class XboxReportSearchDTO {
    private String orgNames;
    private Integer activityId;//盲盒活动id
    private Boolean export;
    private Integer pageSize;
    private Integer pageIndex;
    private Integer maskStatus = 2;//是否脱敏 1 不脱 2 脱

    private String startTime;//抽奖时间
    private String endTime;//抽奖时间

    private String orderUserPhone;//抽奖手机号
    private String productName;//奖品名称
    private Integer status;//领取状态 1 待领取 2 已领取
    private Integer productNo;//奖项等级 0 谢谢惠顾
    private String customerProductName;//自定义奖项名称

}
