package com.vmp.bms.utils.admin;

import lombok.Data;

@Data
public class ImpActivityH5ConfigurationDTO {
    private long id;
    private long impId;
    private String headerImage;
    private String backgroundImage;
    private int tickerSwitch;
    private int remarkSwitch;
    private String remarkIcon;
    private String remarkPopUp;
    private String teamUpLogIcon;
    private String teamUpNowBtn;
    private String teamUpInviteBtn;
    private String teamUpRepeatBtn;
    private String teamUpSuccessBtn;
    private String luckyOrderShowBtn;
    private String backgroundImageOfButton;
    private String bottomImage;
    private String teamUpSuccessPopUp;
    private String teamUpSuccessPopUpBtn;
    private String teamUpPopUp;
    private String teamUpBtn;
    private String shareBackgroundImage;
    private String shareContent;
    private String shareDesc;
    private int agentCodeSwitch;
    private int agentContactSwitch;
    private String agentInfoBackground;
    private String errorBackgroundImage;
    private String myPrizeIcon;
    private String myTeamIcon;
    private String teamUpContinueInviteBtn;
    private String noTeamGoodsBg;
    private String inTeamGoodsBg;
    public long teamUpInviteSwitch;
    private int productType;
    private String teamUpFuCardsPopUp;
    private String teamUpFuCardsPopUpBtn;
    private String teamUpFuCardsNowBtn;
}
