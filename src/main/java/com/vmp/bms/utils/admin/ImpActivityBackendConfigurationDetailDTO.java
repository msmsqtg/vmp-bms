package com.vmp.bms.utils.admin;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class ImpActivityBackendConfigurationDetailDTO {
    private long id;
    private long impId;
    private int teamType;
    private int whitelistType;
    private String nonDesignateCustomerMsg;
    private int multipleTimesSwitch;
    private String multipleTimesMsg;
    private int multipleHelpSwitch;
    private String multipleHelpMsg;
    private JSONObject rules;
    private long validityPeriod;
    private long participationNum;
    private long blacklistSwitch;
    private String blacklistMsg;
    private int luckyLimitMax;
    private int teamUpLimitSwitch;
    private int teamUpLimitMax;
    private String teamUpLimitMsg;
    private Long wxOpenidSwitch;
    private String wxOpenidMsg;
    private Long userPhoneSwitch;
    private String userPhoneMsg;
    private Long orderType;
    private String orderOpenTime;
    private Long prizeDrawMode;
    private Long designateCustomerType;
    private JSONObject signRules;
    private int fuCardsSwitch;
}
