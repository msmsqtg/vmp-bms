package com.vmp.bms.modules.whitelist.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class LogErrorDownloadDTO {
    @ExcelProperty("时间")
    private String createTime;
    @ExcelProperty("错误原因")
    private String statusReason;
    @ExcelProperty("行号")
    private Integer tableLine;
}
