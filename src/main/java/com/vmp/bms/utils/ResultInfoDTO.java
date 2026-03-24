package com.vmp.bms.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class ResultInfoDTO {
    private String code;
    private String msg;
    private JSONObject data;
}
