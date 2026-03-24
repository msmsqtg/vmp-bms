package com.vmp.bms.sys.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class ResultInfoDTO {
    private String code;
    private String msg;
    private JSONObject data;
}
