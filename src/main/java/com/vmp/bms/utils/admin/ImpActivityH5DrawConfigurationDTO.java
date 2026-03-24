package com.vmp.bms.utils.admin;

import lombok.Data;

@Data
public class ImpActivityH5DrawConfigurationDTO {
    private long id;
    private long impId;
    private int drawCodeSwitch;
    private String drawCodeIcon;
    private String drawCodeBtn;
    private String drawCodeDefaultBtn;
    private int drawCodeResultSwitch;
    private String drawCodeResultImg;
    private String drawCodeResultBtnColor;
    private String drawCodeDefaultImg;
    private String drawCodeDefaultName;
    private String drawCodeFailImg;
    private String drawCodeFailName;
    private String drawCodeHeaderImg;
    private String drawCodeDefaultBackImage;
    private String drawCodeFinishBtn;
    private String drawCodeFinishBackImage;
    private int prizeQtySwitch;

}
