package com.vmp.bms.utils.admin;

import lombok.Data;

@Data
public class ImpActivityBackendConfigurationDTO {
    private long id;
    private String no;
    private String name;
    private String title;
    private String type;
    private String style;
    private String key;
    private String secret;
    private String remark;
    private String startTime;
    private String endTime;
    private int status;
    private String rq;
    private String privateAgreement;
}
