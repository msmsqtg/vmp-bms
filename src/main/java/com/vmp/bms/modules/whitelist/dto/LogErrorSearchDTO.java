package com.vmp.bms.modules.whitelist.dto;

import lombok.Data;

@Data
public class LogErrorSearchDTO {
    private Integer logId;
    private Boolean export;
    private Integer pageIndex;
    private Integer pageSize;
}
