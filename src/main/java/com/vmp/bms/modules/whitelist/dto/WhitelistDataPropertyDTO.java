package com.vmp.bms.modules.whitelist.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class WhitelistDataPropertyDTO {
    private Integer id;
    //imp白名单
    @ExcelProperty("抽奖券码")
    private String code;
    @ExcelProperty("奖项等级")
    private String prizeLevel;
    @ExcelProperty("客群名称")
    private String remark = "";
    //店铺登录白名单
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
    @ExcelProperty("用户类型")
    private Integer userType;

    @ExcelProperty("身份证号码")
    private String idCardNo;

    @ExcelProperty("字符串")
    private String stringWord;
    @ExcelProperty("数字编码")
    private String numericWord;

    @ExcelProperty("总抽奖次数")
    private Integer qty;

    @ExcelProperty("剩余抽奖次数")
    private Integer usableQty;

    //通用
    private Integer status = 1; //1 正常 2 异常
    private String msg = "正常";//异常原因
    private Long organizationId;

}
