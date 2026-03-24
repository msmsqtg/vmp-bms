package com.vmp.bms.modules.code.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class CodeListDownloadDTO {
    @ExcelProperty("序号")
    private Integer id;
    @ExcelProperty("抽奖券码")
    private String code;
    @ExcelProperty("使用状态")
    private String status;
    @ExcelProperty("生成时间")
    private String createTime;
    @ExcelProperty("使用人手机号")
    private String impUserPhone;
    @ExcelProperty("使用时间")
    private String useTime;
    @ExcelProperty("用户编号")
    private Integer impUserId;
    @ExcelProperty("链接")
    private String url;
}
