package com.vmp.bms.utils.report;

import lombok.Data;

@Data
public class ImpAdminDeptSearchDTO {
    private String no;
    private String name;
    private int status;
    private int pageIndex;
    private int pageSize;
    private long pid;
}
