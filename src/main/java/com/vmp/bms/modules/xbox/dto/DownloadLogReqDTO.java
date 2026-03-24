package com.vmp.bms.modules.xbox.dto;

import lombok.Data;

@Data
public class DownloadLogReqDTO {
    private String downloadUrl;
    private String fileName;
    private Integer status;
    private Integer fileType;
    private String remark;
    private String params;
    private Integer reportType;
    private Integer impId;
}
