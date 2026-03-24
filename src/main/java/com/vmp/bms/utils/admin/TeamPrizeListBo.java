package com.vmp.bms.utils.admin;

import lombok.Data;

@Data
public class TeamPrizeListBo {
    private Long impId;
    private String name;
    private Integer prizeType;
    private int pageSize;
    private int pageIndex;
    private Integer listType;//列表类型1 商品维护用 2 商品关联用 默认1
}
