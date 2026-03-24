package com.vmp.bms.modules.code.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.code.dto.CodeAddDTO;
import com.vmp.bms.modules.code.dto.CodeListDownloadDTO;
import com.vmp.bms.modules.code.dto.CodeSearchDTO;
import com.vmp.bms.modules.code.dto.LogSearchDTO;
import com.vmp.bms.modules.code.pojo.ImpActivityDownloadLog;

import java.io.InputStream;
import java.util.List;

public interface CodeService {
    JSONObject batchInsertCode(CodeAddDTO code);
    JSONObject batchDelete(List<Integer> ids, Integer createBy, Integer impId);
    JSONObject codeList(CodeSearchDTO codeSearchDTO);
    JSONObject uploadFile(InputStream inputStream);
    List<CodeListDownloadDTO> codeListDownload(JSONArray arr);
    JSONObject addDownloadLog(ImpActivityDownloadLog log);
    JSONObject logList(LogSearchDTO logSearchDTO);
}
