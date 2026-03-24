package com.vmp.bms.sys.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.vmp.bms.sys.dto.*;
import com.vmp.bms.sys.dto.walk.WalkingAccountInfoListExportVo;
import com.vmp.bms.sys.dto.walk.WalkingOrderListExportVo;
import com.vmp.bms.sys.dto.walk.WalkingSignInListExportVo;
import org.apache.ibatis.annotations.Param;

import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.util.List;

public interface ReportService {
    JSONObject impList(@Param("type") Integer type,
                       @Param("name") String name) throws JsonProcessingException;
    JSONObject impInfo(long impId);
    JSONObject impOrgList(long impId,long impType);//活动查机构
    JSONObject roleImpOrgList(long roleImpId);
    JSONObject roleImpOrgReportData(long userId, long roleId, RoleImpDTO imp, RoleImpOrgDTO org, RoleImpReportDTO report);
    JSONObject roleImpOrgReportDelete(RoleImpOrgReportDeleteDTO data);
    JSONObject roleImpList(long roleId,int impType,long impId,int pageIndex,int pageSize);
    JSONObject roleImpInfo(long roleId,long impId,long roleImpId);
    JSONObject impReport(@Param("type") Integer type);
    JSONObject impReportList(long roleImpId);
    JSONObject teamUpLeaderList(TeamUpOrderListBo leader) throws Exception;//拼团列表
    JSONObject teamUpLeaderDetail(TeamUpOrderDetailBo detailBo) throws Exception;//拼团详情
    JSONObject teamUpProductList(TeamUpOrderListBo member) throws Exception;//拼团奖品
    JSONObject teamUpProductType2List(TeamUpOrderListBo member) throws Exception;//拼团日志
    List<LeaderListExportVo> roleImpReportList(JSONArray arr) throws UnsupportedEncodingException;
    List<WalkingSignInListExportVo> walkingSignInList(JSONArray arr);
    List<WalkingAccountInfoListExportVo> walkingAccountInfoList(JSONArray arr);
    List<WalkingOrderListExportVo> walkingOrderList(JSONArray arr) throws MalformedURLException;
    List<String> defaultAgentOrgNames(Integer roleImpId);
}
