package com.vmp.bms.sys.dto;

import lombok.Data;

@Data
public class TeamUpListBo {
    private String title;
    private String startTime;
    private String endTime;
    private int status;
    private int type;
    private int pageIndex;
    private int pageSize;
    private long createUserId;
}
