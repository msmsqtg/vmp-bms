package com.vmp.bms.sys.dto;
import lombok.Data;

import java.util.List;

@Data
public class TeamUpOrderListBo {
    private String nickname;
    private String phone;
    private String sharePhone;
    private String agentCode;
    private List<String> agentOrgNames;
    private Integer status;
    private String orderNo;
    private String mainNo;
    private String startTime;
    private String endTime;
    private Integer impId;
    private Integer pageIndex;
    private Integer pageSize;
    private String productName;
    private Boolean export;
    private Integer roleImpId;
    private Integer impType;
    private Integer writeOffStatus;
    private Integer productType;
    private Integer exchangeStatus;
    private String exchangeNo;
}
