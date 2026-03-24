package com.vmp.bms.sys.dto.walk;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class WalkingSignInListExportVo {
    @ExcelProperty("用户编号")
    private Integer accountId;

    @ExcelProperty("用户手机号")
    private String phone;

    @ExcelProperty("用户姓名")
    private String name;

    @ExcelProperty("代理人工号")
    private String agentCode;

    @ExcelProperty("代理人姓名")
    private String agentName;

    @ExcelProperty("代理人机构")
    private String agentOrg;

    @ExcelProperty("打卡步数")
    private Integer qty;

    @ExcelProperty("打卡时间")
    private String createTime;
}
