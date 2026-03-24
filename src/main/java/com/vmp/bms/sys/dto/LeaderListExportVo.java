package com.vmp.bms.sys.dto;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class LeaderListExportVo {
    @ExcelProperty("拼团编码")
    private String orderNo;
    @ExcelProperty("团长手机号")
    private String userPhone;
    @ExcelProperty("团长姓名")
    private String userName;
    @ExcelProperty("助力人手机号")
    private String helpPhone;
    @ExcelProperty("助力人姓名")
    private String helpName;
    @ExcelProperty("代理人手机号")
    private String agentPhone;
    @ExcelProperty("代理人姓名")
    private String agentName;
    @ExcelProperty("代理人工号")
    private String agentCode;
    @ExcelProperty("代理人机构")
    private String agentOrg;
    @ExcelProperty("奖品名称")
    private String productName;
    @ExcelProperty("订单时间")
    private String createTime;
    @ExcelProperty("拼团状态")
    private String status;
    @ExcelProperty("核销人手机号")
    private String writeOffPhone;
    @ExcelProperty("核销状态")
    private String writeOffStatus;
    @ExcelProperty("核销时间")
    private String writeOffTime;
}
