package com.vmp.bms.modules.whitelist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhitelistDeleteDTO {
    private Integer impId;
    private List<Integer> ids;
    private Long createBy;
    @Builder.Default
    private Integer type = 1;
}
