package com.vmp.bms.utils;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;

@Data
public class ResultListDTO {
    private String code;
    private String msg;
    private int pageNum;
    private int pageSize;
    private int total;
    private int pages;
    private int signSwitch;
    private int visitSwitch;
    private JSONArray data;
}
