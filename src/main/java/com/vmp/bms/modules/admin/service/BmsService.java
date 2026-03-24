package com.vmp.bms.modules.admin.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.vmp.bms.modules.admin.dto.OrderListExportVo;
import com.vmp.bms.modules.admin.dto.XboxReportSearchDTO;
import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfiguration;
import com.vmp.bms.utils.admin.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;


public interface BmsService {
    List<ImpActivityBackendConfiguration> impList(TeamUpListBo req) throws JsonProcessingException;
    JSONObject teamUpList(TeamUpListBo req) throws JsonProcessingException;
    JSONObject teamUpMainAdd(long createUserId,ImpActivityBackendConfigurationDTO main) throws Exception;
    JSONObject teamUpDetailAdd(ImpActivityBackendConfigurationDetailDTO main) throws Exception;
    JSONObject teamUpH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception;
    JSONObject teamUpMainInfo(long impId,long createUserId) throws Exception;
    JSONObject teamUpDetailInfo(long impId) throws Exception;
    JSONObject teamUpH5Info(long impId) throws Exception;
    JSONObject teamUpLeaderList(TeamUpOrderListBo leader) throws Exception;
    JSONObject teamUpMemberList(TeamUpOrderListBo member) throws Exception;
    JSONObject teamUpProductList(TeamUpOrderListBo member) throws Exception;
    JSONObject teamUpProductType2List(TeamUpOrderListBo member) throws Exception;
    JSONObject teamUpLeaderDetail(TeamUpOrderDetailBo detailBo) throws Exception;
    JSONArray getImpBlacklistWithPhone(long impId,String phone) throws Exception;
    List<JSONObject> teamPromoterPrizeAdd(List<ImpActivityBackendConfigurationPrizeDTO> detList) throws Exception;
    JSONObject teamBuyPrizeInfo(long impId) throws Exception;
    JSONObject teamBuyDetailAdd(ImpActivityBackendConfigurationDetailDTO main) throws Exception;
    JSONObject teamBuyH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception;
    JSONObject teamBuyH5DetailAdd(ImpActivityH5ConfigurationDetailDTO det) throws Exception;
    JSONObject teamBuyH5DetailInfo(long impId) throws Exception;
    JSONObject teamTimedDetailAdd(ImpActivityBackendConfigurationDetailDTO detail) throws Exception;
    JSONObject teamTimedDetailInfo(long impId) throws Exception;
    List<JSONObject> teamTimedPrizeAdd(List<ImpActivityBackendConfigurationPrizeDTO> detList) throws Exception;
    JSONObject teamTimedPrizeInfo(long impId) throws Exception;
    JSONObject teamTimedH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception;
    JSONObject teamTimedH5Info(long impId) throws Exception;
    JSONObject teamTimedH5DrawAdd(ImpActivityH5DrawConfigurationDTO det) throws Exception;
    JSONObject teamTimedH5DrawInfo(long impId) throws Exception;
    JSONObject findOneByImpIdAndPrizeLevel(long impId,long prizeLevel);
    List<OrderListExportVo> orderXboxList(JSONArray arr);
    JSONObject orderList(XboxReportSearchDTO orderReq);
    JSONObject teamSignDetailAdd(ImpActivityBackendConfigurationDetailDTO detail) throws Exception;
    JSONObject teamPrizeList(TeamPrizeListBo req) throws JsonProcessingException;
    JSONObject teamSignPrizeAdd(ImpActivityBackendConfigurationPrizeDTO detail) throws Exception;
    JSONObject teamAjaxPrizeList(Long impId) throws Exception;
    JSONObject teamSignDetailInfo(long impId) throws Exception;
    JSONObject teamSignH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception;
    JSONObject teamSignH5Info(long impId) throws Exception;
    JSONObject teamSignH5DetailAdd(ImpActivityH5SignConfigurationDTO det) throws Exception;
    JSONObject teamSignH5DetailInfo(long impId) throws Exception;
    JSONObject teamSignPrizeDelete(long id) throws Exception;
    /**
     * 上传图片并返回 OSS 地址
     * @param file 上传的文件
     * @return 包含 url 的 JSONObject
     * @throws Exception 上传异常
     */
    JSONObject uploadImage(MultipartFile file) throws Exception;
}