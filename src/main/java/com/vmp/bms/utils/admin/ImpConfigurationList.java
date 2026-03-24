package com.vmp.bms.utils.admin;

import lombok.Data;

@Data
public class ImpConfigurationList {
    private String title;
    private String startTime;
    private String endTime;
    private int status;
    private int pageSize;
    private int pageIndex;
}
