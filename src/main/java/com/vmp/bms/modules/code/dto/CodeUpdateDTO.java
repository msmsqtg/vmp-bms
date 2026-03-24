package com.vmp.bms.modules.code.dto;

import lombok.Data;

import java.util.List;

@Data
public class CodeUpdateDTO {
    private Integer impId;
    private List<Integer> ids;
    private Integer createBy;
}
