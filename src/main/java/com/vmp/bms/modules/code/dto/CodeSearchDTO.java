package com.vmp.bms.modules.code.dto;

import lombok.Data;

@Data
public class CodeSearchDTO {
    private String code;
    private String startTime;
    private String endTime;
    private Integer status;
    private Integer pageIndex;
    private Integer pageSize;
    private Integer impId;
    private Integer createUserId;
    private Boolean export;
}
