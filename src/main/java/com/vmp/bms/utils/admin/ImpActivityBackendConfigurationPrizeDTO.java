package com.vmp.bms.utils.admin;

import lombok.Data;

@Data
public class ImpActivityBackendConfigurationPrizeDTO {
    private long id;
    private long impId;
    private int prizeType;
    private int productType;
    private int hasHelpPrize;
    private String name;
    private double price;
    private double teamPrice;
    private int stock;
    private int validityPeriod;
    private int teamNum;
    private int isQuota;
    private int quotaNum;
    private String quoMsg;
    private String thumb;
    private String descrImage;
    private String descr;
    private int qty;
    private int prizeLevel;
    private String customePrizeName;
    private long supplyChainSpuId;
    private String validityPeriodStart;
    private String validityPeriodEnd;
}
