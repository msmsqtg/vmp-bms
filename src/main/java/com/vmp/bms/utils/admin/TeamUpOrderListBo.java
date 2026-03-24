package com.vmp.bms.utils.admin;
import lombok.Data;
@Data
public class TeamUpOrderListBo {
    private String nickname;
    private String phone;
    private String sharePhone;
    private String agentCode;
    private Integer status;
    private String orderNo;
    private String mainNo;
    private String startTime;
    private String endTime;
    private Integer impId;
    private Integer pageIndex;
    private Integer pageSize;
    private String productName;
    private Integer activityUserId;
    private Integer writeOffStatus;
    private Integer exchangeStatus;
    private String exchangeNo;
    private Integer productType;
}
