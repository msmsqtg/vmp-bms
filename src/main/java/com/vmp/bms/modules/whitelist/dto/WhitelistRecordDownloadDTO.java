package com.vmp.bms.modules.whitelist.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class WhitelistRecordDownloadDTO {
    @ExcelProperty("序号")
    private Integer id;
    @ExcelProperty("批次号")
    private String no;
    @ExcelProperty("备注")
    private String remark;
    @ExcelProperty("券码")
    private String idCardNo;
    @ExcelProperty("奖项等级")
    private String prizeLevel;

    @ExcelProperty("业务员手机号")
    private String salesmanMobile;
    @ExcelProperty("业务员姓名")
    private String salesmanName;
    @ExcelProperty("业务员工号")
    private String salesmanCode;
    @ExcelProperty("一级机构名称")
    private String orgLevel1;
    @ExcelProperty("二级机构名称")
    private String orgLevel2;
    @ExcelProperty("三级机构名称")
    private String orgLevel3;

    @ExcelProperty("使用状态")
    private String status;
    @ExcelProperty("时间")
    private String createTime;
    @ExcelProperty("操作人")
    private Integer createBy;
}
