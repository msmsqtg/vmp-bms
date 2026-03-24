package com.vmp.bms.modules.whitelist.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.invitation.pojo.VmpInvActivity;
import com.vmp.bms.modules.whitelist.dto.*;
import com.vmp.bms.utils.vo.InvitationUserInfoForOrderVo;

import java.io.InputStream;
import java.util.List;

public interface WhitelistService {
    JSONObject importWhitelist(long impId,long creator,InputStream inputStream,Integer type) throws Exception;
    JSONObject logList(LogSearchDTO logSearchDTO);
    JSONObject logErrorList(LogErrorSearchDTO logErrorSearchDTO);
    List<LogErrorDownloadDTO> logListDownload(JSONArray arr);
    JSONObject whiteListRecord(WhitelistRecordListDTO recordListDTO);
    List<WhitelistRecordDownloadDTO> whitelistRecordDownload(JSONArray arr);
    JSONObject batchDelete(List<Integer> ids, Long createBy, Integer impId);
    JSONObject findOneByImpIdAndCodeStatus(long impId,String code,long status);
    VmpInvActivity checkInvitationActivityById(long activityId)throws Exception;
    void checkInvitationUserWhitelist(Long activityId, InvitationUserInfoForOrderVo info) throws Exception;
}
