package com.vmp.bms.sys.dto;

import lombok.Data;

@Data
public class RoleImpDTO {
    private int roleImpId;
    private int impId;
    private int impType;
    private String impName;
    private int maskStatus = 1;
}
