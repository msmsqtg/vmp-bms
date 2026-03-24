/**
 * Copyright (c) 2019 人人开源 All rights reserved.
 * <p>
 * 
 * <p>
 * 
 */

package com.vmp.bms.sys.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 字典类型
 *
 * @author Mark xiejn@qq.com
 */
@Data
public class DictType {
    @JsonIgnore
    private Long id;
    private String dictType;
    private List<DictData> dataList = new ArrayList<>();
}
