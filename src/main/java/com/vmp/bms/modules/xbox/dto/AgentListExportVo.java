package com.vmp.bms.modules.xbox.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class AgentListExportVo {
    @ExcelProperty("姓名")
    private String name;
    @ExcelProperty("工号")
    private String numericWord;
    @ExcelProperty("机构名称")
    private String organizationName;
    @ExcelProperty("手机号码")
    private String phoneNo;
    @ExcelProperty("是否登录")
    private String loginStatus;
    @ExcelProperty("分享成功次数")
    private Integer shareNum;
    @ExcelProperty("邀约客户数量(开奖)")
    private Integer invitationNum;
}
