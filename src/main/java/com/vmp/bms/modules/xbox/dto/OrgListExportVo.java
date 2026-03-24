package com.vmp.bms.modules.xbox.dto;

import lombok.Data;

@Data
public class OrgListExportVo {
    private Integer id;//编码
    private String parentOrg;//上级机构
    private String orgName;//支公司
    private Integer agentNum;//参与业务员数
    private Integer xboxUserNum;//报名客户数
    private Integer successOrderNum;//中奖且填写资料客户
    private Integer signNum;//签到核销数
    private Integer visitNum;//拜访核销数
    private Integer orderNum;//盲盒中奖数
    private Integer signSwitch;//签到是否开启 0 否 1 启
    private Integer visitSwitch;//拜访是否开启 0 否 1 启

    private Integer productZero;//谢谢惠顾订单数
    private Integer productOne;//一等奖订单数
    private Integer productTwo;//二等奖订单数
    private Integer productThree;//三等奖订单数
    private Integer productFour;//四等奖订单数
    private Integer productFive;//五等奖订单数
    private Integer productSix;//六等奖订单数
    private Integer productSeven;//七等奖订单数
    private Integer productEight;//八等奖订单数
    private Integer productNine;//九等奖订单数
    private Integer productTen;//10等奖订单数
}
