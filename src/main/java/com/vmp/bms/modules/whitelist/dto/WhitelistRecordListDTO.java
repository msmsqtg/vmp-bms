package com.vmp.bms.modules.whitelist.dto;

import lombok.Data;

@Data
public class WhitelistRecordListDTO {
    private String code;
    private Integer impId;
    private String startTime;
    private String endTime;
    private Boolean export;
    private Integer pageIndex;
    private Integer pageSize;
    private Long createUserId;
    private Integer status;
    private String salesmanMobile;
    private String salesmanName;
    private String idCardNo;
    private String stringWord;
    private String numericWord;
}
