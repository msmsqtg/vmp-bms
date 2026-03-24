package com.vmp.bms.modules.code.dto;

import lombok.Data;

@Data
public class LogSearchDTO {
    private String params;
    private String startTime;
    private String endTime;
    private Integer status;
    private Integer impId;
    private Integer pageIndex;
    private Integer pageSize;
    private Integer fileType;
    private Integer reportType;
    private Long userId;
}
