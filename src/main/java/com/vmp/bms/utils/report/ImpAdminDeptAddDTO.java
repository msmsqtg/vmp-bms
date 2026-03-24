package com.vmp.bms.utils.report;

import lombok.Data;

import java.util.List;

@Data
public class ImpAdminDeptAddDTO {
    private List<Long> id;
    private String name;
    private String remark;
    private long status;
    private long pid;
    private String pids;
}
