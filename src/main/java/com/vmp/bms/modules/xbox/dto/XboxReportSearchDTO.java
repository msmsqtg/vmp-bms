package com.vmp.bms.modules.xbox.dto;

import lombok.Data;

@Data
public class XboxReportSearchDTO {
    private String orgNames;
    private Integer activityId;
    private Boolean export;
    private Integer pageSize;
    private Integer pageIndex;
    private String startTime;
    private String endTime;
    private Integer roleImpId;
}
