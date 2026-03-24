package com.vmp.bms.utils.vo;

import lombok.Data;

@Data
public class InvitationUserInfoForOrderVo {
    private String name;//姓名
    private String phoneNo;//手机号
    private String verificationCode;//验证码
    private String idCardNo;//身份证号
    private String numericWord;//数字编码
    private String stringWord;//字符串
    private String organizationName;//机构名称
    private int lotteryCount;//抽奖次数
    private int gender;//性别
    private String imageText;//图片文本
    private long invitationId;//邀请码id
    private long invitationUserId;//邀请码用户id
    private String region;//区域
   }
