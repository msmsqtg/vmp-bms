package com.vmp.bms.modules.admin.dto;

import lombok.Data;

@Data
public class OrderListExportVo {
    private Integer id;//编码
    private String parentOrg;//上级机构
    private String orgName;//支公司
    private String agentName;//业务员姓名
    private String agentCode;//业务员工号
    private String orderUserName;//领取人名称
    private String userPhone;//微信认证电话
    private String orderUserPhone;//领取人电话
    private Integer orderStatus;//是否开奖
    private String customerProductName;//自定义奖项名称
    private String birthday;//生日
    private String city;//城市
    private String productName;//奖品名称
    private String createTime;//抽奖时间
    private Integer signStatus;//签到核销状态
    private String signTime;//签到核销时间
    private String signAdminName;//签到核销人
    private Integer visitStatus;//拜访核销状态
    private String visitTime;//拜访核销时间
    private String parentName;//推荐人姓名
    private String parentPhone;//推荐人手机号

    private String getTime;//领取时间
}
