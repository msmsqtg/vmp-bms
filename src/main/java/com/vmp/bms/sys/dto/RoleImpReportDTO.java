package com.vmp.bms.sys.dto;

import lombok.Data;

@Data
public class RoleImpReportDTO {
    private int impType;
    private String reportName;
    private long[] reportId;
}
