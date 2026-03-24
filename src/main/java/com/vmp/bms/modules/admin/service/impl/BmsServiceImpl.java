package com.vmp.bms.modules.admin.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.vmp.bms.common.utils.OssService;
import com.vmp.bms.modules.admin.dto.OrderListExportVo;
import com.vmp.bms.modules.admin.dto.XboxReportSearchDTO;
import com.vmp.bms.modules.admin.mapper.*;
import com.vmp.bms.modules.admin.pojo.*;
import com.vmp.bms.modules.admin.service.BmsService;
import com.vmp.bms.utils.HttpUtils;
import com.vmp.bms.utils.JsonUtils;
import com.vmp.bms.utils.StringTools;
import com.vmp.bms.utils.TimeTool;
import com.vmp.bms.utils.admin.*;
import com.imp.micro.service.admin.*;
import com.imp.micro.service.oms.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.vmp.bms.utils.StringTools.isNullOrBlank;

@Service
public class BmsServiceImpl implements BmsService {
    @GrpcClient("vmp-bms")
    AdminGrpc.AdminBlockingStub adminBlockingStub;
    @GrpcClient("vmp-oms")
    OmsGrpc.OmsBlockingStub omsBlockingStub;
    private final Environment environment;
    private final ImpActivityBackendConfigurationMapper configurationMapper;
    private final ImpActivityBackendConfigurationDetailMapper detailMapper;
    private final ImpActivityH5ConfigurationMapper h5ConfigurationMapper;
    private final ImpActivityH5ConfigurationDetailMapper h5ConfigurationDetailMapper;
    private final  ImpActivityH5DrawConfigurationMapper h5DrawConfigurationMapper ;
    private final ImpActivityBlacklistMapper blacklistMapper;
    private final ImpActivityBackendConfigurationPrizeMapper prizeMapper;
    private static Logger logger = LoggerFactory.getLogger(BmsServiceImpl.class);
    private final  ImpActivityH5SignConfigurationMapper h5SginConfigurationMapper ;
    @Resource
    private OssService ossService; // 注入工具类

    public BmsServiceImpl(Environment environment, ImpActivityBackendConfigurationMapper configurationMapper, ImpActivityBackendConfigurationDetailMapper detailMapper, ImpActivityH5ConfigurationMapper h5ConfigurationMapper, ImpActivityH5ConfigurationDetailMapper h5ConfigurationDetailMapper, ImpActivityBlacklistMapper blacklistMapper, ImpActivityBackendConfigurationPrizeMapper prizeMapper, ImpActivityH5DrawConfigurationMapper h5DrawConfigurationMapper, ImpActivityH5SignConfigurationMapper h5SginConfigurationMapper) {
        this.environment = environment;
        this.configurationMapper = configurationMapper;
        this.detailMapper = detailMapper;
        this.h5ConfigurationMapper = h5ConfigurationMapper;
        this.h5ConfigurationDetailMapper = h5ConfigurationDetailMapper;
        this.h5DrawConfigurationMapper = h5DrawConfigurationMapper;
        this.blacklistMapper = blacklistMapper;
        this.prizeMapper = prizeMapper;
        this.h5SginConfigurationMapper = h5SginConfigurationMapper;
    }

    @Override
    public List<ImpActivityBackendConfiguration> impList(TeamUpListBo req) {
        //判断status的值
        String title = req.getTitle();
        String start = req.getStartTime();
        String end = req.getEndTime();
        int type = req.getType();
        int state = req.getStatus();
        List<ImpActivityBackendConfiguration> listConfig =  configurationMapper.getImpListInfo(title,start,end,state,type);
        //修改状态
        for(int i=0;i<listConfig.size();i++){
            long status = listConfig.get(i).getStatus();
            long preStatus = listConfig.get(i).getStatus();
            if(!(status == 6)){
                String startTime = "";
                String endTime = "";
                //已暂停 已删除用表里数据
                if(listConfig.get(i).getStartTime()!=null){
                    startTime = TimeTool.timestampToString(listConfig.get(i).getStartTime());
                }
                if(listConfig.get(i).getEndTime()!=null){
                    endTime = TimeTool.timestampToString(listConfig.get(i).getEndTime());
                }
                status = TimeTool.validateActivityTime(startTime,endTime);
            }
            listConfig.get(i).setStatus(status);
            if(preStatus == 5 && (status == 4 || status == 1)){
                listConfig.get(i).setStatus(4);
            } else if(preStatus == 5) {
                listConfig.get(i).setStatus(preStatus);
            }
        }
        return listConfig;
    }

    @Override
    public JSONObject teamUpList(TeamUpListBo req) throws JsonProcessingException {
        JSONObject obj = new JSONObject();
        //判断status的值
        long cUserId = req.getCreateUserId();
        String title = req.getTitle();
        String start = req.getStartTime();
        String end = req.getEndTime();
        int type = req.getType();
        int state = req.getStatus();
        int pageIndex = req.getPageIndex();
        int pageSize = req.getPageSize();
        PageHelper.startPage(pageIndex,pageSize);
        List<ImpActivityBackendConfiguration> listConfig =  configurationMapper.getImpTeamUpListInfo(title,start,end,state,type,pageIndex,pageSize, cUserId);
        PageInfo<ImpActivityBackendConfiguration> list = new PageInfo<>(listConfig);
        //修改状态
        for(int i=0;i<listConfig.size();i++){
            long status = listConfig.get(i).getStatus();
            long preStatus = listConfig.get(i).getStatus();
            if(!(status == 6)){
                String startTime = "";
                String endTime = "";
                //已暂停 已删除用表里数据
                if(listConfig.get(i).getStartTime()!=null){
                    startTime = TimeTool.timestampToString(listConfig.get(i).getStartTime());
                }
                if(listConfig.get(i).getEndTime()!=null){
                    endTime = TimeTool.timestampToString(listConfig.get(i).getEndTime());
                }
                status = TimeTool.validateActivityTime(startTime,endTime);
            }
            listConfig.get(i).setStatus(status);
            if(preStatus == 5 && status == 4){
                listConfig.get(i).setStatus(4);
            }else if(preStatus == 5 && status == 1){
                listConfig.get(i).setStatus(1);
            } else if(preStatus == 5) {
                listConfig.get(i).setStatus(preStatus);
            }
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(listConfig);
        obj.put("pages",list.getPages());
        obj.put("total",list.getTotal());
        obj.put("pageSize",list.getPageSize());
        obj.put("pageNum",list.getPageNum());
        // 将 JSON 字符串转换为 JSON 数组
        JSONArray jsonArray = JSON.parseArray(json);
        for (int i=0;i<jsonArray.size();i++){
            JSONObject object = jsonArray.getJSONObject(i);
            if(object.getLong("updateTime")!=null){
                long updateTime = object.getLong("updateTime");
                String updateTimeStr = TimeTool.timestampToString(updateTime,"");
                object.put("updateTime",updateTimeStr);
            }
            if(object.getLong("createTime")!=null){
                long createTime = object.getLong("createTime");
                String createTimeStr = TimeTool.timestampToString(createTime,"");
                object.put("createTime",createTimeStr);
            }
            if(object.getLong("deleteTime")!=null){
                long deleteTime = object.getLong("deleteTime");
                String deleteTimeStr = TimeTool.timestampToString(deleteTime,"");
                object.put("deleteTime",deleteTimeStr);
            }
            if(object.getLong("startTime")!=null){
                long startTime = object.getLong("startTime");
                String startTimeStr = TimeTool.timestampToString(startTime,"");
                object.put("startTime",startTimeStr);
            }
            if(object.getLong("endTime")!=null){
                long endTime = object.getLong("endTime");
                String endTimeStr = TimeTool.timestampToString(endTime,"");
                object.put("endTime",endTimeStr);
            }
            String path = environment.getProperty("team-up-h5.host");
            object.put("impUrl",path+"&id="+object.getIntValue("id"));
            //如果是定时抽奖查详情表
            if(object.getIntValue("type")==3){
                object.put("whitelistSwitch",false);//隐藏
                ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(object.getLong("id"));
                if(detail!=null&&detail.getPrizeDrawMode()==2){
                    object.put("whitelistSwitch",true);//显示
                }
            }
        }
        obj.put("data",jsonArray);
        return obj;
    }

    @Override
    public JSONObject teamUpMainAdd(long createUserId,ImpActivityBackendConfigurationDTO conf) throws Exception {
        //获取到的json数据
        AddConfigurationMainReq.Builder req = AddConfigurationMainReq.newBuilder();
        req.setId(conf.getId());
        if(!isNullOrBlank(conf.getNo())){
            req.setNo(conf.getNo());
        }
        if(!isNullOrBlank(conf.getName())){
            req.setName(conf.getName());
        }
        if(!isNullOrBlank(conf.getTitle())){
            req.setTitle(conf.getTitle());
        }
        req.setType(Integer.parseInt(conf.getType()));
        req.setStyle(Integer.parseInt(conf.getStyle()));
        if(!isNullOrBlank(conf.getKey())){
            req.setKey(conf.getKey());
        }
        if(!isNullOrBlank(conf.getSecret())){
            req.setSecret(conf.getSecret());
        }
        if(!isNullOrBlank(conf.getRemark())){
            req.setRemark(conf.getRemark());
        }
        String startTime = "";
        String endTime = "";
        if(conf.getStartTime()!=null){
            startTime = conf.getStartTime();
            req.setStartTime(startTime);
        }
        if(conf.getEndTime()!=null){
            endTime = conf.getEndTime();
            req.setEndTime(endTime);
        }
        if(conf.getRq()!=null){
            req.setRq(conf.getRq());
        }
        if(!StringTools.isNullOrBlank(conf.getPrivateAgreement())){
            req.setPrivateAgreement(conf.getPrivateAgreement());
        }
        req.setCreateUserId(createUserId);
        AddConfigurationMainResp re = adminBlockingStub.addConfigurationMain(req.build());
        if(re.getCode() != 0){
            throw new Exception(re.getMsg());
        }
        JSONObject object = new JSONObject();
        object.put("id",re.getData());
        return object;
    }

    @Override
    public JSONObject teamUpDetailAdd(ImpActivityBackendConfigurationDetailDTO det) throws Exception {
        //获取到的json数据
        AddConfigurationDetailReq.Builder req = AddConfigurationDetailReq.newBuilder();
        req.setId(det.getId());
        req.setImpId(det.getImpId());
        req.setMultipleTimesSwitch(det.getMultipleTimesSwitch());
        req.setMultipleHelpSwitch(det.getMultipleHelpSwitch());
        req.setValidityPeriod((int) det.getValidityPeriod());
        req.setParticipationNum((int) det.getParticipationNum());
        req.setBlacklistSwitch((int) det.getBlacklistSwitch());
        if(det.getBlacklistMsg()!=null){
            req.setBlacklistMsg(det.getBlacklistMsg());
        }
        req.setLuckyLimitMax(det.getLuckyLimitMax());
        req.setTeamUpLimitSwitch(det.getTeamUpLimitSwitch());
        req.setTeamUpLimitMax(det.getTeamUpLimitMax());
        if(det.getTeamUpLimitMsg()!=null){
            req.setTeamUpLimitMsg(det.getTeamUpLimitMsg());
        }
        req.setFuCardsSwitch(det.getFuCardsSwitch());
        AddConfigurationDetailResp re = adminBlockingStub.addConfigurationDetail(req.build());
        if(re.getCode() != 0){
            throw new Exception(re.getMsg());
        }
        JSONObject object = new JSONObject();
        object.put("id",re.getData());
        return object;
    }

    @Override
    public JSONObject teamUpH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception {
        //获取到的json数据
        AddH5ConfigurationReq.Builder req = AddH5ConfigurationReq.newBuilder();
        req.setId(h5.getId());
        req.setImpId(h5.getImpId());
        if(!isNullOrBlank(h5.getHeaderImage())){
            req.setHeaderImage(h5.getHeaderImage());
        }
        if(!isNullOrBlank(h5.getBackgroundImage())){
            req.setBackgroundImage(h5.getBackgroundImage());
        }
        req.setTickerSwitch(h5.getTickerSwitch());
        req.setRemarkSwitch(h5.getRemarkSwitch());
        if(!isNullOrBlank(h5.getRemarkIcon())){
            req.setRemarkIcon(h5.getRemarkIcon());
        }
        if(!isNullOrBlank(h5.getRemarkPopUp())){
            req.setRemarkPopUp(h5.getRemarkPopUp());
        }
        if(!isNullOrBlank(h5.getTeamUpLogIcon())){
            req.setTeamUpLogIcon(h5.getTeamUpLogIcon());
        }
        if(!isNullOrBlank(h5.getTeamUpNowBtn())){
            req.setTeamUpNowBtn(h5.getTeamUpNowBtn());
        }
        if(!isNullOrBlank(h5.getTeamUpInviteBtn())){
            req.setTeamUpInviteBtn(h5.getTeamUpInviteBtn());
        }
        if(!isNullOrBlank(h5.getTeamUpRepeatBtn())){
            req.setTeamUpRepeatBtn(h5.getTeamUpRepeatBtn());
        }
        if(!isNullOrBlank(h5.getTeamUpSuccessBtn())){
            req.setTeamUpSuccessBtn(h5.getTeamUpSuccessBtn());
        }
        if(!isNullOrBlank(h5.getLuckyOrderShowBtn())){
            req.setLuckyOrderShowBtn(h5.getLuckyOrderShowBtn());
        }
        if(!isNullOrBlank(h5.getBackgroundImageOfButton())){
            req.setBackgroundImageOfButton(h5.getBackgroundImageOfButton());
        }
        if(!isNullOrBlank(h5.getBottomImage())){
            req.setBottomImage(h5.getBottomImage());
        }
        if(!isNullOrBlank(h5.getTeamUpSuccessPopUp())){
            req.setTeamUpSuccessPopUp(h5.getTeamUpSuccessPopUp());
        }
        if(!isNullOrBlank(h5.getTeamUpSuccessPopUpBtn())){
            req.setTeamUpSuccessPopUpBtn(h5.getTeamUpSuccessPopUpBtn());
        }
        if(!isNullOrBlank(h5.getTeamUpPopUp())){
            req.setTeamUpPopUp(h5.getTeamUpPopUp());
        }
        if(!isNullOrBlank(h5.getTeamUpBtn())){
            req.setTeamUpBtn(h5.getTeamUpBtn());
        }
        if(!isNullOrBlank(h5.getShareBackgroundImage())){
            req.setShareBackgroundImage(h5.getShareBackgroundImage());
        }
        if(!isNullOrBlank(h5.getShareContent())){
            req.setShareContent(h5.getShareContent());
        }
        if(!isNullOrBlank(h5.getShareDesc())){
            req.setShareDesc(h5.getShareDesc());
        }
        req.setAgentCodeSwitch((int) h5.getAgentCodeSwitch());
        req.setAgentContactSwitch((int) h5.getAgentContactSwitch());
        if(!isNullOrBlank(h5.getAgentInfoBackground())){
            req.setAgentInfoBackground(h5.getAgentInfoBackground());
        }
        if(!isNullOrBlank(h5.getErrorBackgroundImage())){
            req.setErrorBackgroundImage(h5.getErrorBackgroundImage());
        }
        if(!isNullOrBlank(h5.getTeamUpFuCardsPopUp())){
            req.setTeamUpFuCardsPopUp(h5.getTeamUpFuCardsPopUp());
        }
        if(!isNullOrBlank(h5.getTeamUpFuCardsPopUpBtn())){
            req.setTeamUpFuCardsPopUpBtn(h5.getTeamUpFuCardsPopUpBtn());
        }
        if(!isNullOrBlank(h5.getTeamUpFuCardsNowBtn())){
            req.setTeamUpFuCardsNowBtn(h5.getTeamUpFuCardsNowBtn());
        }
        AddH5ConfigurationResp re = adminBlockingStub.addH5Configuration(req.build());
        if(re.getCode() != 0){
            throw new Exception(re.getMsg());
        }
        JSONObject object = new JSONObject();
        object.put("id",re.getData());
        return object;
    }

    @Override
    public JSONObject teamUpMainInfo(long impId, long cUserId) throws Exception {
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(impId);
        if(configuration==null){
            throw new Exception("活动不存在");
        }
        if(configuration.getCreateUserId() != cUserId){
            throw new Exception("非法操作");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(configuration);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        if(jsonObject.getLong("startTime")!=null){
            long startTime = jsonObject.getLong("startTime");
            String startTimeStr = TimeTool.timestampToString(startTime,"");
            jsonObject.put("startTime",startTimeStr);
        }
        if(jsonObject.getLong("endTime")!=null){
            long endTime = jsonObject.getLong("endTime");
            String endTimeStr = TimeTool.timestampToString(endTime,"");
            jsonObject.put("endTime",endTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamUpDetailInfo(long impId) throws Exception {
        ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamUpH5Info(long impId) throws Exception {
        ImpActivityH5Configuration h5Configuration = h5ConfigurationMapper.findOneByImpId(impId);
        if(h5Configuration == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(h5Configuration);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamUpLeaderList(TeamUpOrderListBo leader) throws Exception {
        TeamUpListReq.Builder req = TeamUpListReq.newBuilder();
        if(!StringTools.isNullOrBlank(leader.getNickname())){
            req.setNickname(leader.getNickname());
        }

        if(!StringTools.isNullOrBlank(leader.getPhone())){
            req.setPhone(leader.getPhone());
        }

        if(!StringTools.isNullOrBlank(leader.getAgentCode())){
            req.setAgentCode(leader.getAgentCode());
        }
        if(leader.getStatus()!=null){
            req.setStatus(leader.getStatus());
        }

        if(!StringTools.isNullOrBlank(leader.getOrderNo())){
            req.setOrderNo(leader.getOrderNo());
        }

        if(!StringTools.isNullOrBlank(leader.getStartTime())){
            req.setStartTime(leader.getStartTime());
        }
        if(!StringTools.isNullOrBlank(leader.getEndTime())){
            req.setEndTime(leader.getEndTime());
        }
        req.setImpId(leader.getImpId());
        req.setPageIndex(leader.getPageIndex());
        req.setPageSize(leader.getPageSize());
        if(leader.getActivityUserId()!=null){
            req.setActivityUserId(leader.getActivityUserId());
        }
        TeamUpListResp.Builder res = omsBlockingStub.getLeaderList(req.build()).toBuilder();
        if(res.getCode() != 0){
            throw new Exception(res.getMsg());
        }
        String detailStr = StringTools.message2json(res.build());
        JSONObject detailObj = JSON.parseObject(detailStr);
        return detailObj;
    }

    @Override
    public JSONObject teamUpMemberList(TeamUpOrderListBo member) throws Exception {
        TeamUpListReq.Builder req = TeamUpListReq.newBuilder();
        if(!StringTools.isNullOrBlank(member.getNickname())){
            req.setNickname(member.getNickname());
        }

        if(!StringTools.isNullOrBlank(member.getPhone())){
            req.setPhone(member.getPhone());
        }
        if(!StringTools.isNullOrBlank(member.getSharePhone())){
            req.setSharePhone(member.getSharePhone());
        }
        if(!StringTools.isNullOrBlank(member.getAgentCode())){
            req.setAgentCode(member.getAgentCode());
        }
        if(member.getStatus()!=null){
            req.setStatus(member.getStatus());
        }

        if(!StringTools.isNullOrBlank(member.getOrderNo())){
            req.setOrderNo(member.getOrderNo());
        }

        if(!StringTools.isNullOrBlank(member.getStartTime())){
            req.setStartTime(member.getStartTime());
        }
        if(!StringTools.isNullOrBlank(member.getEndTime())){
            req.setEndTime(member.getEndTime());
        }
        req.setImpId(member.getImpId());
        req.setPageIndex(member.getPageIndex());
        req.setPageSize(member.getPageSize());

        TeamUpListResp.Builder res = omsBlockingStub.getMemberList(req.build()).toBuilder();
        if(res.getCode() != 0){
            throw new Exception(res.getMsg());
        }
        String detailStr = StringTools.message2json(res.build());
        JSONObject detailObj = JSON.parseObject(detailStr);
        return detailObj;
    }

    @Override
    public JSONObject teamUpProductList(TeamUpOrderListBo member) throws Exception {
        GetProductListReq.Builder req = GetProductListReq.newBuilder();
        if(!StringTools.isNullOrBlank(member.getProductName())){
            req.setProductName(member.getProductName());
        }
        if(!StringTools.isNullOrBlank(member.getPhone())){
            req.setPhone(member.getPhone());
        }
        if(!StringTools.isNullOrBlank(member.getAgentCode())){
            req.setAgentCode(member.getAgentCode());
        }
        if(member.getStatus()!=null){
            req.setStatus(member.getStatus());
        }

        if(!StringTools.isNullOrBlank(member.getOrderNo())){
            req.setOrderNo(member.getOrderNo());
        }

        if(!StringTools.isNullOrBlank(member.getStartTime())){
            req.setStartTime(member.getStartTime());
        }
        if(!StringTools.isNullOrBlank(member.getEndTime())){
            req.setEndTime(member.getEndTime());
        }
        req.setImpId(member.getImpId());
        req.setPageIndex(member.getPageIndex());
        req.setPageSize(member.getPageSize());

        TeamUpListResp.Builder res = omsBlockingStub.getProductList(req.build()).toBuilder();
        if(res.getCode() != 0){
            throw new Exception(res.getMsg());
        }
        String detailStr = StringTools.message2json(res.build());
        JSONObject detailObj = JSON.parseObject(detailStr);
        return detailObj;
    }

    @Override
    public JSONObject teamUpProductType2List(TeamUpOrderListBo member) throws Exception {
        GetProductListTypeTwoReq.Builder req = GetProductListTypeTwoReq.newBuilder();
        if(!StringTools.isNullOrBlank(member.getProductName())){
            req.setProductName(member.getProductName());
        }
        if(!StringTools.isNullOrBlank(member.getPhone())){
            req.setPhone(member.getPhone());
        }
        if(!StringTools.isNullOrBlank(member.getAgentCode())){
            req.setAgentCode(member.getAgentCode());
        }
        if(member.getStatus()!=null){
            req.setStatus(member.getStatus());
        }

        if(!StringTools.isNullOrBlank(member.getOrderNo())){
            req.setOrderNo(member.getOrderNo());
        }

        if(!StringTools.isNullOrBlank(member.getStartTime())){
            req.setStartTime(member.getStartTime());
        }
        if(!StringTools.isNullOrBlank(member.getEndTime())){
            req.setEndTime(member.getEndTime());
        }
        if(member.getWriteOffStatus()!=null){
            req.setWriteOffStatus(member.getWriteOffStatus());
        }
        if(member.getExchangeStatus()!=null){
            req.setExchangeStatus(member.getExchangeStatus());
        }
        if(!StringTools.isNullOrBlank(member.getExchangeNo())){
            req.setExchangeNo(member.getExchangeNo());
        }
        if(member.getProductType()!=null){
            req.setProductType(member.getProductType());
        }
        req.setImpId(member.getImpId());
        req.setPageIndex(member.getPageIndex());
        req.setPageSize(member.getPageSize());

        //查一下活动类型
        ImpActivityBackendConfiguration main = configurationMapper.findOneById(member.getImpId());
        if(main == null){
            throw new RuntimeException("活动配置异常");
        }
        if(main.getType()==4){//健步走传类型
            req.setImpType(4);
        }
        TeamUpListResp.Builder res = omsBlockingStub.getProductListTypeTwo(req.build()).toBuilder();
        if(res.getCode() != 0){
            throw new Exception(res.getMsg());
        }
        String detailStr = StringTools.message2json(res.build());
        JSONObject detailObj = JSON.parseObject(detailStr);
        return detailObj;
    }

    @Override
    public JSONObject teamUpLeaderDetail(TeamUpOrderDetailBo detailBo) throws Exception {
        LeaderDetailReq.Builder req = LeaderDetailReq.newBuilder();
        req.setOrderId(detailBo.getOrderId());
        req.setPageIndex(detailBo.getPageIndex());
        req.setPageSize(detailBo.getPageSize());
        TeamUpListResp.Builder res = omsBlockingStub.getLeaderDetail(req.build()).toBuilder();
        if(res.getCode() != 0){
            throw new Exception(res.getMsg());
        }
        String detailStr = StringTools.message2json(res.build());
        JSONObject detailObj = JSON.parseObject(detailStr);
        return detailObj;
    }

    @Override
    public JSONArray getImpBlacklistWithPhone(long impId, String phone) {
        List<ImpActivityBlacklist> impBlacklist = blacklistMapper.findListByImpIdAndPhone(impId,phone);
        JSONArray ob = JsonUtils.listToJsonArray(impBlacklist);
        return ob;
    }
    @Override
    public List<JSONObject> teamPromoterPrizeAdd(List<ImpActivityBackendConfigurationPrizeDTO> detail) throws Exception {
        List<Long> newIdList = new ArrayList<>();
        List<Long> oldIdList = new ArrayList<>();
        //取出传值所有id
        for (ImpActivityBackendConfigurationPrizeDTO req : detail) {
            newIdList.add(req.getId());
        }
        //取出数据库所有id
        for (ImpActivityBackendConfigurationPrizeDTO req : detail) {
            List<ImpActivityBackendConfigurationPrize> prize = prizeMapper.findByImpId(req.getImpId());
            for(ImpActivityBackendConfigurationPrize p : prize){
                oldIdList.add(p.getId());
            }
            break;
        }
        //计算差集
        oldIdList . removeAll ( newIdList ) ;
        for(long o:oldIdList){
            prizeMapper.del(o);
        }
        //遍历传值
        for (ImpActivityBackendConfigurationPrizeDTO det : detail) {
            ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneById(det.getId());
            ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
            if (configuration == null) {
                throw new Exception("活动不存在");
            }
            if (prize != null) {
                String startTime = TimeTool.timestampToString(configuration.getStartTime());
                String endTime = TimeTool.timestampToString(configuration.getEndTime());
                int timeStatus = TimeTool.validateActivityTime(startTime,endTime);
                if (!(configuration.getStatus() == 5 || timeStatus == 1)) {
                    throw new Exception("活动暂停和未开始才能修改");
                }
                // 数据存在，更新数据
                // 手动将 DTO 中的属性复制到 Prize 对象中
                prize.setPrizeType(det.getPrizeType());
                prize.setProductType(det.getProductType());
                prize.setHasHelpPrize(det.getHasHelpPrize());
                prize.setName(det.getName());
                BigDecimal price = BigDecimal.valueOf(det.getPrice()).multiply(BigDecimal.valueOf(100));
                BigDecimal teamPrice = BigDecimal.valueOf(det.getTeamPrice()).multiply(BigDecimal.valueOf(100));
                prize.setPrice(price.longValue());
                prize.setTeamPrice(teamPrice.longValue());
                //判断库存逻辑
                long useStock = prize.getStock() - prize.getQty();
                if (det.getStock() < useStock) {
                    throw new Exception(det.getName() + " 总库存不能小于已用库存：" + useStock);
                }
                prize.setQty(det.getStock() - useStock);
                prize.setStock(det.getStock());
                prize.setValidityPeriod(det.getValidityPeriod());
                prize.setTeamNum(det.getTeamNum());
                prize.setIsQuota(det.getIsQuota());
                prize.setQuotaNum(det.getQuotaNum());
                prize.setQuoMsg(det.getQuoMsg());
                prize.setThumb(det.getThumb());
                prize.setDescrImage(det.getDescrImage());
                prize.setDescr(det.getDescr());
                prizeMapper.update(prize);
            } else {
                // 数据不存在，新增数据
                prize = new ImpActivityBackendConfigurationPrize();
                prize.setImpId(det.getImpId());
                prize.setPrizeType(det.getPrizeType());
                prize.setProductType(det.getProductType());
                prize.setHasHelpPrize(det.getHasHelpPrize());
                prize.setName(det.getName());
                // 使用 BigDecimal 进行精确计算
                BigDecimal price = BigDecimal.valueOf(det.getPrice()).multiply(BigDecimal.valueOf(100));
                BigDecimal teamPrice = BigDecimal.valueOf(det.getTeamPrice()).multiply(BigDecimal.valueOf(100));
                prize.setPrice(price.longValue());
                prize.setTeamPrice(teamPrice.longValue());
                prize.setStock(det.getStock());
                prize.setValidityPeriod(det.getValidityPeriod());
                prize.setTeamNum(det.getTeamNum());
                prize.setIsQuota(det.getIsQuota());
                prize.setQuotaNum(det.getQuotaNum());
                prize.setQuoMsg(det.getQuoMsg());
                prize.setThumb(det.getThumb());
                prize.setDescrImage(det.getDescrImage());
                prize.setDescr(det.getDescr());
                prize.setQty(det.getStock());
                prizeMapper.add(prize);
            }
     }
        return null;
    }

    @Override
    public JSONObject teamBuyPrizeInfo(long impId) throws Exception {
        List<ImpActivityBackendConfigurationPrize> details = prizeMapper.findByImpId(impId);
        if (details.isEmpty()) {
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 列表对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(details);
        JSONArray jsonArray = JSON.parseArray(json);
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject item = jsonArray.getJSONObject(i);
            if (item.containsKey("price")) {
                double price = item.getDoubleValue("price");
                item.put("price", price / 100);
            }
            if (item.containsKey("teamPrice")) {
                double teamPrice = item.getDoubleValue("teamPrice");
                item.put("teamPrice", teamPrice / 100);
            }
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", jsonArray);
        return jsonObject;
    }

    @Override
    public JSONObject teamBuyDetailAdd(ImpActivityBackendConfigurationDetailDTO det) throws Exception {

        ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(det.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        if (detail != null) {
            String startTime = TimeTool.timestampToString(configuration.getStartTime());
            String endTime = TimeTool.timestampToString(configuration.getEndTime());
            int timeStatus = TimeTool.validateActivityTime(startTime,endTime);
            if (!(configuration.getStatus() == 5 || timeStatus == 1)) {
                throw new Exception("活动暂停和未开始才能修改");
            }
            detail.setTeamType(det.getTeamType());
            detail.setWhitelistType(det.getWhitelistType());
            if(det.getWhitelistType() == 1 ){
                JSONObject rules = det.getRules();
                if (rules != null) {
                    // 检查 up 部分的 formData
                    JSONObject up = rules.getJSONObject("up");
                    if (up != null) {
                        JSONArray upFormData = up.getJSONArray("formData");
                        if (upFormData != null) {
                            for (int i = 0; i < upFormData.size(); i++) {
                                JSONObject formItem = upFormData.getJSONObject(i);
                                int check = formItem.getIntValue("check");
                                if (check != 1) {
                                    // 处理 check 不为 1 的情况
                                    throw new Exception("白名单必填项未设置");
                                }
                            }
                        }
                    }
                }
            }
            detail.setNonDesignateCustomerMsg(det.getNonDesignateCustomerMsg());
            detail.setMultipleTimesMsg(det.getMultipleTimesMsg());
            detail.setMultipleHelpSwitch(det.getMultipleHelpSwitch());
            detail.setMultipleHelpMsg(det.getMultipleHelpMsg());
            detail.setMultipleTimesSwitch(det.getMultipleTimesSwitch());
            detail.setRules(det.getRules().toJSONString());
            detail.setValidityPeriod(det.getValidityPeriod());
            detail.setParticipationNum(det.getParticipationNum());
            detail.setBlacklistSwitch(det.getBlacklistSwitch());
            detail.setBlacklistMsg(det.getBlacklistMsg());
            detail.setLuckyLimitMax(det.getLuckyLimitMax());
            detail.setTeamUpLimitSwitch(det.getTeamUpLimitSwitch());
            detail.setTeamUpLimitMax(det.getTeamUpLimitMax());
            detail.setTeamUpLimitMsg(det.getTeamUpLimitMsg());
            detailMapper.update(detail);
        } else {
            detail = new ImpActivityBackendConfigurationDetail();
            detail.setImpId(det.getImpId());
            detail.setTeamType(det.getTeamType());
            detail.setWhitelistType(det.getWhitelistType());
            if(det.getWhitelistType() == 1 ){
                JSONObject rules = det.getRules();
                if (rules != null) {
                    // 检查 up 部分的 formData
                    JSONObject up = rules.getJSONObject("up");
                    if (up != null) {
                        JSONArray upFormData = up.getJSONArray("formData");
                        if (upFormData != null) {
                            for (int i = 0; i < upFormData.size(); i++) {
                                JSONObject formItem = upFormData.getJSONObject(i);
                                int check = formItem.getIntValue("check");
                                if (check != 1) {
                                    // 处理 check 不为 1 的情况
                                    throw new Exception("白名单必填项未设置");
                                }
                            }
                        }
                    }
                }
            }
            detail.setNonDesignateCustomerMsg(det.getNonDesignateCustomerMsg());
            detail.setMultipleTimesMsg(det.getMultipleTimesMsg());
            detail.setMultipleHelpSwitch(det.getMultipleHelpSwitch());
            detail.setMultipleHelpMsg(det.getMultipleHelpMsg());
            detail.setMultipleTimesSwitch(det.getMultipleTimesSwitch());
            detail.setRules(det.getRules().toJSONString());
            detail.setValidityPeriod(det.getValidityPeriod());
            detail.setParticipationNum(det.getParticipationNum());
            detail.setBlacklistSwitch(det.getBlacklistSwitch());
            detail.setBlacklistMsg(det.getBlacklistMsg());
            detail.setLuckyLimitMax(det.getLuckyLimitMax());
            detail.setTeamUpLimitSwitch(det.getTeamUpLimitSwitch());
            detail.setTeamUpLimitMax(det.getTeamUpLimitMax());
            detail.setTeamUpLimitMsg(det.getTeamUpLimitMsg());

            detailMapper.add(detail);
        }
        JSONObject object = new JSONObject();
        object.put("id", detail.getId());
        return object;
    }

    @Override
    public JSONObject teamBuyH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception {
        ImpActivityH5Configuration req = h5ConfigurationMapper.findOneByImpId(h5.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(h5.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        if (req != null) {
            req.setHeaderImage(h5.getHeaderImage());
            req.setBackgroundImage(h5.getBackgroundImage());
            req.setTickerSwitch(h5.getTickerSwitch());
            req.setRemarkSwitch(h5.getRemarkSwitch());
            req.setRemarkIcon(h5.getRemarkIcon());
            req.setRemarkPopUp(h5.getRemarkPopUp());
            req.setMyPrizeIcon(h5.getMyPrizeIcon());
            req.setMyTeamIcon(h5.getMyTeamIcon());
            req.setTeamUpNowBtn(h5.getTeamUpNowBtn());
            req.setTeamUpContinueInviteBtn(h5.getTeamUpContinueInviteBtn());
            req.setNoTeamGoodsBg(h5.getNoTeamGoodsBg());
            req.setInTeamGoodsBg(h5.getInTeamGoodsBg());
            req.setBottomImage(h5.getBottomImage());
            h5ConfigurationMapper.update(req);
        } else {
            // 新增逻辑：正确初始化 req 对象
            req = new ImpActivityH5Configuration();
            req.setImpId(h5.getImpId());
            req.setHeaderImage(h5.getHeaderImage());
            req.setBackgroundImage(h5.getBackgroundImage());
            req.setTickerSwitch(h5.getTickerSwitch());
            req.setRemarkSwitch(h5.getRemarkSwitch());
            req.setRemarkIcon(h5.getRemarkIcon());
            req.setRemarkPopUp(h5.getRemarkPopUp());
            req.setMyPrizeIcon(h5.getMyPrizeIcon());
            req.setMyTeamIcon(h5.getMyTeamIcon());
            req.setTeamUpNowBtn(h5.getTeamUpNowBtn());
            req.setTeamUpContinueInviteBtn(h5.getTeamUpContinueInviteBtn());
            req.setNoTeamGoodsBg(h5.getNoTeamGoodsBg());
            req.setInTeamGoodsBg(h5.getInTeamGoodsBg());
            req.setBottomImage(h5.getBottomImage());
            h5ConfigurationMapper.add(req);
        }
        JSONObject object = new JSONObject();
        object.put("id", req.getId());
        return object;
    }

    @Override
    public JSONObject teamBuyH5DetailAdd(ImpActivityH5ConfigurationDetailDTO det) throws Exception {
        ImpActivityH5ConfigurationDetail detail = h5ConfigurationDetailMapper.findOneByImpId(det.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        //好友进入
        if((det.getFriendEnterBg()!=null || det.getFriendEnterBtn()!=null) && det.getImpId()==0){
            throw new Exception("impId必填");
        }
        //好友获奖
        if((det.getFriendHelpBg()!=null || det.getFriendHelpBtn()!=null) && det.getImpId()==0){
            throw new Exception("impId必填");
        }
        //分享设置
        if((det.getShareBackgroundImage()!=null || det.getShareContent()!=null || det.getShareDesc()!=null) && det.getImpId()==0){
            throw new Exception("impId必填");
        }
        if (detail != null) {

            // 数据存在，更新数据

            detail.setHeaderImage(det.getHeaderImage());
            detail.setBackgroundImage(det.getBackgroundImage());
            detail.setHomeSwitch(det.getHomeSwitch());
            detail.setHomeIcon(det.getHomeIcon());
            detail.setGoodsBg(det.getGoodsBg());
            detail.setTeamUpInviteBtn(det.getTeamUpInviteBtn());
            detail.setTeamBuySuccessBtn(det.getTeamBuySuccessBtn());
            detail.setTeamBuyFailBtn(det.getTeamBuyFailBtn());
            detail.setBackgroundImageOfButton(det.getBackgroundImageOfButton());
            detail.setBottomImage(det.getBottomImage());
            detail.setFriendEnterBg(det.getFriendEnterBg());
            detail.setFriendEnterBtn(det.getFriendEnterBtn());
            detail.setFriendHelpBg(det.getFriendHelpBg());
            detail.setFriendHelpBtn(det.getFriendHelpBtn());
            detail.setFriendHelpTextColor(det.getFriendHelpTextColor());
            detail.setShareBackgroundImage(det.getShareBackgroundImage());
            detail.setShareContent(det.getShareContent());
            detail.setShareDesc(det.getShareDesc());
            h5ConfigurationDetailMapper.update(detail);
        } else {
            // 数据不存在，新增数据
            detail = new ImpActivityH5ConfigurationDetail();
            detail.setImpId(det.getImpId());
            detail.setHeaderImage(det.getHeaderImage());
            detail.setBackgroundImage(det.getBackgroundImage());
            detail.setHomeSwitch(det.getHomeSwitch());
            detail.setHomeIcon(det.getHomeIcon());
            detail.setGoodsBg(det.getGoodsBg());
            detail.setTeamUpInviteBtn(det.getTeamUpInviteBtn());
            detail.setTeamBuySuccessBtn(det.getTeamBuySuccessBtn());
            detail.setTeamBuyFailBtn(det.getTeamBuyFailBtn());
            detail.setBackgroundImageOfButton(det.getBackgroundImageOfButton());
            detail.setBottomImage(det.getBottomImage());
            detail.setFriendEnterBg(det.getFriendEnterBg());
            detail.setFriendEnterBtn(det.getFriendEnterBtn());
            detail.setFriendHelpBg(det.getFriendHelpBg());
            detail.setFriendHelpBtn(det.getFriendHelpBtn());
            detail.setFriendHelpTextColor(det.getFriendHelpTextColor());
            detail.setShareBackgroundImage(det.getShareBackgroundImage());
            detail.setShareContent(det.getShareContent());
            detail.setShareDesc(det.getShareDesc());
            h5ConfigurationDetailMapper.add(detail);
        }
        JSONObject object = new JSONObject();
        object.put("id", detail.getId());
        return object;
    }

    @Override
    public JSONObject teamBuyH5DetailInfo(long impId) throws Exception {
        ImpActivityH5ConfigurationDetail detail = h5ConfigurationDetailMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamTimedDetailAdd(ImpActivityBackendConfigurationDetailDTO det) throws Exception {
        ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(det.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        String startTime = TimeTool.timestampToString(configuration.getStartTime());
        String endTime = TimeTool.timestampToString(configuration.getEndTime());
        String orderOpenTime = String.valueOf(det.getOrderOpenTime());
        if (detail != null) {
            // 新增时间比较逻辑
            if (orderOpenTime != null && !orderOpenTime.isEmpty()) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime orderOpenDateTime = LocalDateTime.parse(orderOpenTime, formatter);
                LocalDateTime endDateTime = LocalDateTime.parse(endTime, formatter);
                if (!orderOpenDateTime.isAfter(endDateTime)) {
                    throw new Exception("开奖时间必须大于活动结束时间：" + endDateTime);
                }
            }else{
                throw new Exception("开奖时间必须填写" );
            }
            int timeStatus = TimeTool.validateActivityTime(startTime,endTime);
            if (!(configuration.getStatus() == 5 || timeStatus == 1)) {
                throw new Exception("活动暂停和未开始才能修改");
            }
            if (det.getOrderOpenTime() != null) {
                detail.setOrderOpenTime(Timestamp.valueOf(orderOpenTime));
            }
            if (det.getOrderType() != null) {
                detail.setOrderType(det.getOrderType());
            }
            if (det.getWxOpenidSwitch() != null) {
                detail.setWxOpenidSwitch(det.getWxOpenidSwitch());
            }
            if (det.getWxOpenidMsg() != null) {
                detail.setWxOpenidMsg(det.getWxOpenidMsg());
            }
            if (det.getUserPhoneSwitch() != null) {
                detail.setUserPhoneSwitch(det.getUserPhoneSwitch());
            }
            if (det.getUserPhoneMsg() != null) {
                detail.setUserPhoneMsg(det.getUserPhoneMsg());
            }
            if (det.getPrizeDrawMode() != null) {
                detail.setPrizeDrawMode(det.getPrizeDrawMode());
            }
            if (det.getDesignateCustomerType() != null) {
                detail.setDesignateCustomerType(det.getDesignateCustomerType());
            }
            if (det.getRules() != null) {
                JSONObject rules = det.getRules();
                // 检查 draw 部分的 formData
                JSONObject up = rules.getJSONObject("draw");
                if (up != null) {
                    JSONArray drawFormData = up.getJSONArray("formData");
                    if (drawFormData != null) {
                        for (int i = 0; i < drawFormData.size(); i++) {
                            JSONObject formItem = drawFormData.getJSONObject(i);
                            int check = formItem.getIntValue("check");
                            String name = formItem.getString("name");
                            if (check != 1) {
                                throw new Exception(name + "必填项未设置");
                            }
                        }
                    }
                }
                detail.setRules(String.valueOf(det.getRules()));
            }
            detailMapper.update(detail);
        } else {
            detail = new ImpActivityBackendConfigurationDetail();
            detail.setImpId(det.getImpId());
            // 新增时间比较逻辑
            if (orderOpenTime != null && !orderOpenTime.isEmpty()) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                LocalDateTime orderOpenDateTime = LocalDateTime.parse(orderOpenTime, formatter);
                LocalDateTime endDateTime = LocalDateTime.parse(endTime, formatter);
                if (!orderOpenDateTime.isAfter(endDateTime)) {
                    throw new Exception("开奖时间必须大于活动结束时间：" + endDateTime);
                }
            }else{
                throw new Exception("开奖时间必须填写" );
            }
            detail.setOrderType(det.getOrderType());
            detail.setOrderOpenTime(Timestamp.valueOf(orderOpenTime));
            detail.setWxOpenidSwitch(det.getWxOpenidSwitch());
            detail.setWxOpenidMsg(det.getWxOpenidMsg());
            detail.setUserPhoneSwitch(det.getUserPhoneSwitch());
            detail.setUserPhoneMsg(det.getUserPhoneMsg());
            detail.setPrizeDrawMode(det.getPrizeDrawMode());
            detail.setDesignateCustomerType(det.getDesignateCustomerType());
            //抽奖规则
            JSONObject rules = det.getRules();
            if (rules != null) {
                // 检查 draw 部分的 formData
                JSONObject up = rules.getJSONObject("draw");
                if (up != null) {
                    JSONArray drawFormData = up.getJSONArray("formData");
                    if (drawFormData != null) {
                        for (int i = 0; i < drawFormData.size(); i++) {
                            JSONObject formItem = drawFormData.getJSONObject(i);
                            int check = formItem.getIntValue("check");
                            String name = formItem.getString("name");
                            if (check != 1) {
                                // 处理 check 不为 1 的情况
                                throw new Exception(name + "必填项未设置");
                            }
                        }
                    }
                }
            }
            detail.setRules(String.valueOf(det.getRules()));
            detailMapper.add(detail);
        }
        //维护定时抽数据,是定时抽奖,新增跟修改都维护
        if(configuration.getType()==3){
            OrderDeliveryTriggerFromBmsReq.Builder deliveryOrderReq = OrderDeliveryTriggerFromBmsReq.newBuilder();
            String jobKey = "deliveryOrder"+configuration.getType()+""+det.getImpId();
            deliveryOrderReq.setJobKey(jobKey);
            JSONObject deliveryOrderParams = new JSONObject();
            deliveryOrderParams.put("impId",det.getImpId());
            String deliveryOrderParamsStr = deliveryOrderParams.toJSONString();
            deliveryOrderReq.setParams(deliveryOrderParamsStr);
            deliveryOrderReq.setStartTimeStr(orderOpenTime);
            omsBlockingStub.orderDeliveryTriggerFromBms(deliveryOrderReq.build());
        }
        JSONObject object = new JSONObject();
        object.put("id", detail.getId());
        return object;
    }

    @Override
    public JSONObject teamTimedDetailInfo(long impId) throws Exception {
        ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将新对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        if(jsonObject.getLong("orderOpenTime")!=null){
            long orderOpenTime = jsonObject.getLong("orderOpenTime");
            String orderOpenTimeStr = TimeTool.timestampToString(orderOpenTime,"");
            jsonObject.put("orderOpenTime",orderOpenTimeStr);
        }
        if (jsonObject.containsKey("rules") && jsonObject.get("rules") instanceof String) {
            String rulesJsonStr = jsonObject.getString("rules");
            // 将 rules 字符串转换为 JSON 对象
            JSONObject rulesJsonObject = JSON.parseObject(rulesJsonStr);
            // 用 JSON 对象替换原有的字符串
            jsonObject.put("rules", rulesJsonObject);
        }
        return jsonObject;
    }
    @Override
    public List<JSONObject> teamTimedPrizeAdd(List<ImpActivityBackendConfigurationPrizeDTO> detail) throws Exception {
        List<Long> newIdList = new ArrayList<>();
        List<Long> oldIdList = new ArrayList<>();
        //取出传值所有id
        for (ImpActivityBackendConfigurationPrizeDTO req : detail) {
            newIdList.add(req.getId());
        }
        //取出数据库所有id
        for (ImpActivityBackendConfigurationPrizeDTO req : detail) {
            List<ImpActivityBackendConfigurationPrize> prize = prizeMapper.findByImpId(req.getImpId());
            for(ImpActivityBackendConfigurationPrize p : prize){
                oldIdList.add(p.getId());
            }
            break;
        }
        //计算差集
        oldIdList . removeAll ( newIdList ) ;
        for(long o:oldIdList){
            prizeMapper.del(o);
        }
        //遍历传值
        for (ImpActivityBackendConfigurationPrizeDTO det : detail) {
            ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneById(det.getId());
            ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
            if (configuration == null) {
                throw new Exception("活动不存在");
            }
            if (prize != null) {
                String startTime = TimeTool.timestampToString(configuration.getStartTime());
                String endTime = TimeTool.timestampToString(configuration.getEndTime());
                int timeStatus = TimeTool.validateActivityTime(startTime,endTime);
                if (!(configuration.getStatus() == 5 || timeStatus == 1)) {
                    throw new Exception("活动暂停和未开始才能修改");
                }
                // 数据存在，更新数据
                // 手动将 DTO 中的属性复制到 Prize 对象中
                prize.setPrizeLevel(det.getPrizeLevel());
                prize.setPrizeType(det.getPrizeType());
                prize.setProductType(det.getProductType());
                prize.setCustomePrizeName(det.getCustomePrizeName());
                prize.setHasHelpPrize(det.getHasHelpPrize());
                prize.setName(det.getName());
                prize.setThumb(det.getThumb());
                BigDecimal price = BigDecimal.valueOf(det.getPrice()).multiply(BigDecimal.valueOf(100));
                prize.setPrice(price.longValue());
                //判断库存逻辑
                long useStock = prize.getStock() - prize.getQty();
                if (det.getStock() < useStock) {
                    throw new Exception(det.getName() + " 总库存不能小于已用库存：" + useStock);
                }
                prize.setQty(det.getStock() - useStock);
                prize.setStock(det.getStock());
                prizeMapper.update(prize);
            } else {
                // 数据不存在，新增数据
                prize = new ImpActivityBackendConfigurationPrize();
                prize.setImpId(det.getImpId());
                prize.setPrizeType(det.getPrizeType());
                prize.setProductType(det.getProductType());
                prize.setPrizeLevel(det.getPrizeLevel());
                prize.setCustomePrizeName(det.getCustomePrizeName());
                prize.setName(det.getName());
                // 使用 BigDecimal 进行精确计算
                BigDecimal price = BigDecimal.valueOf(det.getPrice()).multiply(BigDecimal.valueOf(100));
                prize.setPrice(price.longValue());
                prize.setThumb(det.getThumb());
                prize.setStock(det.getStock());
                prize.setQty(det.getStock());
                prizeMapper.add(prize);
            }
        }
        return null;
    }

    @Override
    public JSONObject teamTimedPrizeInfo(long impId) throws Exception {
        List<ImpActivityBackendConfigurationPrize> details = prizeMapper.findByImpId(impId);
        if (details.isEmpty()) {
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 列表对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(details);
        JSONArray jsonArray = JSON.parseArray(json);
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject item = jsonArray.getJSONObject(i);
            if (item.containsKey("price")) {
                double price = item.getDoubleValue("price");
                item.put("price", price / 100);
            }
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", jsonArray);
        return jsonObject;
    }

    @Override
    public JSONObject teamTimedH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception {
        ImpActivityH5Configuration req = h5ConfigurationMapper.findOneByImpId(h5.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(h5.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        if (req != null) {
            req.setHeaderImage(h5.getHeaderImage());
            req.setBackgroundImage(h5.getBackgroundImage());
            req.setTickerSwitch(h5.getTickerSwitch());
            req.setRemarkSwitch(h5.getRemarkSwitch());
            req.setRemarkIcon(h5.getRemarkIcon());
            req.setRemarkPopUp(h5.getRemarkPopUp());
            req.setBottomImage(h5.getBottomImage());
            h5ConfigurationMapper.update(req);
        } else {
            // 新增逻辑：正确初始化 req 对象
            req = new ImpActivityH5Configuration();
            req.setImpId(h5.getImpId());
            req.setHeaderImage(h5.getHeaderImage());
            req.setBackgroundImage(h5.getBackgroundImage());
            req.setTickerSwitch(h5.getTickerSwitch());
            req.setRemarkSwitch(h5.getRemarkSwitch());
            req.setRemarkIcon(h5.getRemarkIcon());
            req.setRemarkPopUp(h5.getRemarkPopUp());
            req.setBottomImage(h5.getBottomImage());
            h5ConfigurationMapper.add(req);
        }
        JSONObject object = new JSONObject();
        object.put("id", req.getId());
        return object;
    }

    @Override
    public JSONObject teamTimedH5Info(long impId) throws Exception {
        ImpActivityH5Configuration detail = h5ConfigurationMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamTimedH5DrawAdd(ImpActivityH5DrawConfigurationDTO det) throws Exception {
        ImpActivityH5DrawConfiguration detail = h5DrawConfigurationMapper.findOneByImpId(det.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        if (detail != null) {

            // 数据存在，更新数据
            detail.setDrawCodeSwitch(det.getDrawCodeSwitch());
            detail.setDrawCodeIcon(det.getDrawCodeIcon());
            detail.setDrawCodeBtn(det.getDrawCodeBtn());
            detail.setDrawCodeDefaultBtn(det.getDrawCodeDefaultBtn());
            detail.setDrawCodeDefaultBackImage(det.getDrawCodeDefaultBackImage());
            detail.setDrawCodeFinishBtn(det.getDrawCodeFinishBtn());
            detail.setDrawCodeFinishBackImage(det.getDrawCodeFinishBackImage());
            detail.setDrawCodeResultSwitch(det.getDrawCodeResultSwitch());
            detail.setDrawCodeResultImg(det.getDrawCodeResultImg());
            detail.setDrawCodeResultBtnColor(det.getDrawCodeResultBtnColor());
            detail.setDrawCodeDefaultImg(det.getDrawCodeDefaultImg());
            detail.setDrawCodeDefaultName(det.getDrawCodeDefaultName());
            detail.setDrawCodeFailImg(det.getDrawCodeFailImg());
            detail.setDrawCodeFailName(det.getDrawCodeFailName());
            detail.setDrawCodeHeaderImg(det.getDrawCodeHeaderImg());
            detail.setPrizeQtySwitch(det.getPrizeQtySwitch());
            h5DrawConfigurationMapper.update(detail);
        } else {
            // 数据不存在，新增数据
            detail = new ImpActivityH5DrawConfiguration();
            detail.setImpId(det.getImpId());
            detail.setDrawCodeSwitch(det.getDrawCodeSwitch());
            detail.setDrawCodeIcon(det.getDrawCodeIcon());
            detail.setDrawCodeBtn(det.getDrawCodeBtn());
            detail.setDrawCodeDefaultBtn(det.getDrawCodeDefaultBtn());
            detail.setDrawCodeDefaultBackImage(det.getDrawCodeDefaultBackImage());
            detail.setDrawCodeFinishBtn(det.getDrawCodeFinishBtn());
            detail.setDrawCodeFinishBackImage(det.getDrawCodeFinishBackImage());
            detail.setDrawCodeResultSwitch(det.getDrawCodeResultSwitch());
            detail.setDrawCodeResultImg(det.getDrawCodeResultImg());
            detail.setDrawCodeResultBtnColor(det.getDrawCodeResultBtnColor());
            detail.setDrawCodeDefaultImg(det.getDrawCodeDefaultImg());
            detail.setDrawCodeDefaultName(det.getDrawCodeDefaultName());
            detail.setDrawCodeFailImg(det.getDrawCodeFailImg());
            detail.setDrawCodeFailName(det.getDrawCodeFailName());
            detail.setDrawCodeHeaderImg(det.getDrawCodeHeaderImg());
            detail.setPrizeQtySwitch(det.getPrizeQtySwitch());
            h5DrawConfigurationMapper.add(detail);
        }
        JSONObject object = new JSONObject();
        object.put("id", detail.getId());
        return object;
    }

    @Override
    public JSONObject teamTimedH5DrawInfo(long impId) throws Exception {
        ImpActivityH5DrawConfiguration detail = h5DrawConfigurationMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject findOneByImpIdAndPrizeLevel(long impId, long prizeLevel) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneByImpIdAndCode(impId,prizeLevel);
            if(prize==null||prize.getId()<=0){
                throw new RuntimeException("奖项不存在");
            }
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(prize);
            obj.put("data",json);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public List<OrderListExportVo> orderXboxList(JSONArray arr) {
        List<OrderListExportVo> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            OrderListExportVo excelData = new OrderListExportVo();
            JSONObject o = arr.getJSONObject(i);
            if(o.getInteger("id")!=null){
                excelData.setId(o.getInteger("id"));
            }
            if(!StringTools.isNullOrBlank(o.getString("parentOrg"))){
                excelData.setParentOrg(o.getString("parentOrg"));
            }
            if(!StringTools.isNullOrBlank(o.getString("orgName"))){
                excelData.setOrgName(o.getString("orgName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentName"))){
                excelData.setAgentName(o.getString("agentName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentCode"))){
                excelData.setAgentCode(o.getString("agentCode"));
            }
            if(!StringTools.isNullOrBlank(o.getString("orderUserName"))){
                excelData.setOrderUserName(o.getString("orderUserName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userPhone"))){
                excelData.setUserPhone(o.getString("userPhone"));
            }
            if(!StringTools.isNullOrBlank(o.getString("orderUserPhone"))){
                excelData.setOrderUserPhone(o.getString("orderUserPhone"));
            }
            excelData.setOrderStatus(o.getIntValue("orderStatus"));

            if(!StringTools.isNullOrBlank(o.getString("customerProductName"))){
                excelData.setCustomerProductName(o.getString("customerProductName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("birthday"))){
                excelData.setBirthday(o.getString("birthday"));
            }
            if(!StringTools.isNullOrBlank(o.getString("city"))){
                excelData.setCity(o.getString("city"));
            }
            if(!StringTools.isNullOrBlank(o.getString("productName"))){
                excelData.setProductName(o.getString("productName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                excelData.setCreateTime(o.getString("createTime"));
            }
            if(!StringTools.isNullOrBlank(o.getString("productName"))){
                excelData.setProductName(o.getString("productName"));
            }
            if(o.getInteger("signStatus")!=null){
                excelData.setSignStatus(o.getInteger("signStatus"));
            }
            if(!StringTools.isNullOrBlank(o.getString("signTime"))){
                excelData.setSignTime(o.getString("signTime"));
            }
            if(!StringTools.isNullOrBlank(o.getString("signAdminName"))){
                excelData.setSignAdminName(o.getString("signAdminName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("getTime"))){
                excelData.setGetTime(o.getString("getTime"));
            }
            if(o.getInteger("visitStatus")!=null){
                excelData.setVisitStatus(o.getIntValue("visitStatus"));
            }
            if(!StringTools.isNullOrBlank(o.getString("visitTime"))){
                excelData.setVisitTime(o.getString("visitTime"));
            }
            if(!StringTools.isNullOrBlank(o.getString("parentName"))){
                excelData.setParentName(o.getString("parentName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("parentPhone"))){
                excelData.setParentPhone(o.getString("parentPhone"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public JSONObject orderList(XboxReportSearchDTO orderReq) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            String host = environment.getProperty("agent-info.host");
            String url = host+"/imp/xbox/order/list";
            Map<String, String> agentListReq = new HashMap<>();
            agentListReq.put("maskStatus","1");//默认不脱敏
            if(!StringTools.isNullOrBlank(orderReq.getOrderUserPhone())){
                agentListReq.put("orderUserPhone",orderReq.getOrderUserPhone());
            }
            if(!StringTools.isNullOrBlank(orderReq.getProductName())){
                agentListReq.put("productName",orderReq.getProductName());
            }
            if(orderReq.getStatus()!=null){
                String statusStr = String.valueOf(orderReq.getStatus());
                agentListReq.put("status",statusStr);
            }
            if(orderReq.getProductNo()!=null){
                String productNoStr = String.valueOf(orderReq.getProductNo());
                agentListReq.put("productNo",productNoStr);
            }
            if(!StringTools.isNullOrBlank(orderReq.getCustomerProductName())){
                agentListReq.put("customerProductName",orderReq.getCustomerProductName());
            }
            if(!StringTools.isNullOrBlank(orderReq.getStartTime())){
                agentListReq.put("startTime",orderReq.getStartTime());
            }
            if(!StringTools.isNullOrBlank(orderReq.getEndTime())){
                agentListReq.put("endTime",orderReq.getEndTime());
            }
            if(orderReq.getActivityId()!=null){//邀约活动id
                String activityId = String.valueOf(orderReq.getActivityId());
                agentListReq.put("activityId",activityId);
            }
            if(orderReq.getExport()!=null){
                String export = String.valueOf(orderReq.getExport());
                agentListReq.put("export",export);
            }
            if(orderReq.getPageIndex()!=null){
                String pageIndex = String.valueOf(orderReq.getPageIndex());
                agentListReq.put("pageIndex",pageIndex);
            }
            if(orderReq.getPageSize()!=null){
                String pageSize = String.valueOf(orderReq.getPageSize());
                agentListReq.put("pageSize",pageSize);
            }
            String res = HttpUtils.sendGetRequest(url,agentListReq);
            if(res==null||res.equals("")){
                throw new Exception("盲盒订单信息查询失败");
            }
            logger.info("盲盒订单信息:{}",res);
            String result = HttpUtils.sendGetRequest(url,agentListReq);
            JSONObject resObj = JSON.parseObject(result);
            if(resObj.getIntValue("code")>0){
                throw new RuntimeException(resObj.getString("msg"));
            }
            JSONArray data = resObj.getJSONArray("data");
            for(int i = 0;i<data.size();i++){
                JSONObject o = data.getJSONObject(i);
                if(!StringTools.isNullOrBlank(o.getString("orgName"))&&o.getInteger("topDeptId")!=null){
                    GetImpParentDeptNameByIdAndNameReq.Builder deptReq = GetImpParentDeptNameByIdAndNameReq.newBuilder();
                    deptReq.setAgentName(o.getString("orgName"));
                    deptReq.setDeptId(o.getIntValue("topDeptId"));
                    GetImpParentDeptNameByIdAndNameResp.Builder deptRes = adminBlockingStub.getImpParentDeptNameByIdAndName(deptReq.build()).toBuilder();
                    if(deptRes.getCode()!=0){
                        throw new RuntimeException(deptRes.getMsg());
                    }
                    String name = deptRes.getData().getName();
                    if(!StringTools.isNullOrBlank(name)){
                        o.put("parentOrg",name);
                    }
                }
            }
            object.put("signSwitch",resObj.getIntValue("signSwitch"));
            object.put("visitSwitch",resObj.getIntValue("visitSwitch"));
            if(orderReq.getExport()!=null&&orderReq.getExport()){
                //导出
                object.put("data",data);
            } else {
                //分页
                object.put("data",data);
                object.put("pages",resObj.getIntValue("pages"));
                object.put("total",resObj.getIntValue("total"));
                object.put("pageSize",resObj.getIntValue("pageSize"));
                object.put("pageNum",resObj.getIntValue("pageNum"));
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject teamSignDetailAdd(ImpActivityBackendConfigurationDetailDTO det) throws Exception {
        ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(det.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        String startTime = TimeTool.timestampToString(configuration.getStartTime());
        String endTime = TimeTool.timestampToString(configuration.getEndTime());
        String orderOpenTime = String.valueOf(det.getOrderOpenTime());
        if (detail != null) {
            int timeStatus = TimeTool.validateActivityTime(startTime,endTime);
            if (!(configuration.getStatus() == 5 || timeStatus == 1)) {
                throw new Exception("活动暂停和未开始才能修改");
            }
            //打卡领奖规则
            JSONObject signRules = det.getSignRules();
            if (signRules != null) {
                // 检查 up 部分的 awards
                checkAwards(signRules, "up");
                // 检查 help 部分的 awards
                checkAwards(signRules, "help");
                detail.setSignRules(String.valueOf(det.getSignRules()));
            }
            //参与规则
            if (det.getRules() != null) {
                JSONObject rules = det.getRules();
                // 检查 draw 部分的 formData
                JSONObject up = rules.getJSONObject("draw");
                if (up != null) {
                    JSONArray drawFormData = up.getJSONArray("formData");
                    if (drawFormData != null) {
                        for (int i = 0; i < drawFormData.size(); i++) {
                            JSONObject formItem = drawFormData.getJSONObject(i);
                            int check = formItem.getIntValue("check");
                            String name = formItem.getString("name");
                            if (check != 1) {
                                throw new Exception(name + "必填项未设置");
                            }
                        }
                    }
                }
                detail.setRules(String.valueOf(det.getRules()));
            }
            detailMapper.update(detail);
        } else {
            detail = new ImpActivityBackendConfigurationDetail();
            detail.setImpId(det.getImpId());
            //打卡领奖规则
            JSONObject signRules = det.getSignRules();
            if (signRules != null) {
                // 检查 up 部分的 awards
                checkAwards(signRules, "up");
                // 检查 help 部分的 awards
                checkAwards(signRules, "help");
            }
            detail.setSignRules(String.valueOf(det.getSignRules()));
            //参与规则
            JSONObject rules = det.getRules();
            if (rules != null) {
                // 检查 draw 部分的 formData
                JSONObject up = rules.getJSONObject("draw");
                if (up != null) {
                    JSONArray drawFormData = up.getJSONArray("formData");
                    if (drawFormData != null) {
                        for (int i = 0; i < drawFormData.size(); i++) {
                            JSONObject formItem = drawFormData.getJSONObject(i);
                            int check = formItem.getIntValue("check");
                            String name = formItem.getString("name");
                            if (check != 1) {
                                // 处理 check 不为 1 的情况
                                throw new Exception(name + "必填项未设置");
                            }
                        }
                    }
                }
            }
            detail.setRules(String.valueOf(det.getRules()));
            detailMapper.add(detail);
        }
        JSONObject object = new JSONObject();
        object.put("id", detail.getId());
        return object;
    }

    @Override
    public JSONObject teamPrizeList(TeamPrizeListBo req) throws JsonProcessingException {
        JSONObject obj = new JSONObject();
        String name = req.getName();
        Long impId = req.getImpId();
        Integer prizeType = req.getPrizeType();
        if(req.getListType()==null){
            req.setListType(1);
        }
        int pageIndex = req.getPageIndex();
        int pageSize = req.getPageSize();
        PageHelper.startPage(pageIndex,pageSize);
        List<ImpActivityBackendConfigurationPrize> listConfig =  prizeMapper.getImpTeamPrizeList(impId,name,prizeType,pageIndex,pageSize,req.getListType());
        PageInfo<ImpActivityBackendConfigurationPrize> list = new PageInfo<>(listConfig);
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(listConfig);
        obj.put("pages",list.getPages());
        obj.put("total",list.getTotal());
        obj.put("pageSize",list.getPageSize());
        obj.put("pageNum",list.getPageNum());
        // 将 JSON 字符串转换为 JSON 数组
        JSONArray jsonArray = JSON.parseArray(json);
        for (int i=0;i<jsonArray.size();i++){
            JSONObject object = jsonArray.getJSONObject(i);
            if(object.getLong("updateTime")!=null){
                long updateTime = object.getLong("updateTime");
                String updateTimeStr = TimeTool.timestampToString(updateTime,"");
                object.put("updateTime",updateTimeStr);
            }
            if(object.getLong("createTime")!=null){
                long createTime = object.getLong("createTime");
                String createTimeStr = TimeTool.timestampToString(createTime,"");
                object.put("createTime",createTimeStr);
            }
            if(object.getLong("deleteTime")!=null){
                long deleteTime = object.getLong("deleteTime");
                String deleteTimeStr = TimeTool.timestampToString(deleteTime,"");
                object.put("deleteTime",deleteTimeStr);
            }
            if(object.getLong("validityPeriodStart")!=null){
                long deleteTime = object.getLong("validityPeriodStart");
                String deleteTimeStr = TimeTool.timestampToString(deleteTime,"");
                object.put("validityPeriodStart",deleteTimeStr);
            }
            if(object.getLong("validityPeriodEnd")!=null){
                long deleteTime = object.getLong("validityPeriodEnd");
                String deleteTimeStr = TimeTool.timestampToString(deleteTime,"");
                object.put("validityPeriodEnd",deleteTimeStr);
            }
            if (object.containsKey("price")) {
                double price = object.getDoubleValue("price");
                object.put("price", price / 100);
            }
        }
        obj.put("data",jsonArray);
        return obj;
    }

    @Override
    public JSONObject teamSignPrizeAdd(ImpActivityBackendConfigurationPrizeDTO det) throws Exception {
        ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneById(det.getId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }

        //如果是虚拟商品判断,判断是否设置了supplierChainSpuId和有效时间
        if(det.getPrizeType()==4&&det.getProductType()==2){//是健步走商品且商品类型是虚拟的
            if(det.getSupplyChainSpuId()<=0){
                throw new Exception("供应链spuid是必填项");
            }
            if(StringTools.isNullOrBlank(det.getValidityPeriodStart())||StringTools.isNullOrBlank(det.getValidityPeriodEnd())){
                throw new Exception("商品有效期是必填项");
            }
            boolean validityCheckRes = TimeTool.isValidValidityPeriod(det.getValidityPeriodStart(),det.getValidityPeriodEnd());
            if(!validityCheckRes){
                throw new Exception("商品有效期异常");
            }
        }

        if (prize != null) {
            String startTime = TimeTool.timestampToString(configuration.getStartTime());
            String endTime = TimeTool.timestampToString(configuration.getEndTime());
            int timeStatus = TimeTool.validateActivityTime(startTime, endTime);
            if (!(configuration.getStatus() == 5 || timeStatus == 1)) {
                throw new Exception("活动暂停和未开始才能修改");
            }

            // 数据存在，更新数据
            // 手动将 DTO 中的属性复制到 Prize 对象中
            prize.setPrizeType(det.getPrizeType());
            prize.setProductType(det.getProductType());
            prize.setName(det.getName());
            prize.setThumb(det.getThumb());
            prize.setDescrImage(det.getDescrImage());
            prize.setDescr(det.getDescr());
            prize.setQuotaNum(det.getQuotaNum());
            BigDecimal price = BigDecimal.valueOf(det.getPrice()).multiply(BigDecimal.valueOf(100));
            prize.setPrice(price.longValue());
            // 判断库存逻辑
            long useStock = prize.getStock() - prize.getQty();
            if (det.getStock() < useStock) {
                throw new Exception(det.getName() + " 总库存不能小于已用库存：" + useStock);
            }
            prize.setQty(det.getStock() - useStock);
            prize.setStock(det.getStock());
            if(det.getPrizeType()==4&&det.getProductType()==2){//是健步走商品且商品类型是虚拟的
                prize.setSupplyChainSpuId(det.getSupplyChainSpuId());
                Timestamp start = TimeTool.timestampFromString(det.getValidityPeriodStart());
                prize.setValidityPeriodStart(start);
                Timestamp end = TimeTool.timestampFromString(det.getValidityPeriodEnd());
                prize.setValidityPeriodEnd(end);
            }
            prizeMapper.update(prize);
        } else {
            // 数据不存在，新增数据
            prize = new ImpActivityBackendConfigurationPrize();
            prize.setImpId(det.getImpId());
            prize.setPrizeType(det.getPrizeType());
            prize.setProductType(det.getProductType());
            prize.setName(det.getName());
            // 使用 BigDecimal 进行精确计算
            BigDecimal price = BigDecimal.valueOf(det.getPrice()).multiply(BigDecimal.valueOf(100));
            prize.setPrice(price.longValue());
            prize.setQuotaNum(det.getQuotaNum());
            prize.setThumb(det.getThumb());
            prize.setDescrImage(det.getDescrImage());
            prize.setDescr(det.getDescr());
            prize.setStock(det.getStock());
            prize.setQty(det.getStock());
            if(det.getPrizeType()==4&&det.getProductType()==2){//是健步走商品且商品类型是虚拟的
                prize.setSupplyChainSpuId(det.getSupplyChainSpuId());
                Timestamp start = TimeTool.timestampFromString(det.getValidityPeriodStart());
                prize.setValidityPeriodStart(start);
                Timestamp end = TimeTool.timestampFromString(det.getValidityPeriodEnd());
                prize.setValidityPeriodEnd(end);
            }
            prizeMapper.add(prize);
        }
        JSONObject result = new JSONObject();
        result.put("id", prize.getId());
        return result;
    }

    @Override
    public JSONObject teamAjaxPrizeList(Long impId) throws Exception {
        List<Map<String, Object>> prizeList = prizeMapper.findIdAndNameByImpId(impId);
        if (prizeList.isEmpty()) {
            throw new RuntimeException("数据为空");
        }
        JSONArray jsonArray = new JSONArray();
        for (Map<String, Object> prize : prizeList) {
            JSONObject item = new JSONObject();
            item.put("prizeId", prize.get("id"));
            item.put("prizeName", prize.get("name"));
            item.put("prizeImage", prize.get("thumb"));
            jsonArray.add(item);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", jsonArray);
        return jsonObject;
    }

    @Override
    public JSONObject teamSignDetailInfo(long impId) throws Exception {
        ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将新对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        if(jsonObject.getLong("orderOpenTime")!=null){
            long orderOpenTime = jsonObject.getLong("orderOpenTime");
            String orderOpenTimeStr = TimeTool.timestampToString(orderOpenTime,"");
            jsonObject.put("orderOpenTime",orderOpenTimeStr);
        }
        if (jsonObject.containsKey("rules") && jsonObject.get("rules") instanceof String) {
            String rulesJsonStr = jsonObject.getString("rules");
            // 将 rules 字符串转换为 JSON 对象
            JSONObject rulesJsonObject = JSON.parseObject(rulesJsonStr);
            // 用 JSON 对象替换原有的字符串
            jsonObject.put("rules", rulesJsonObject);
        }
        if (jsonObject.containsKey("signRules") && jsonObject.get("signRules") instanceof String) {
            String rulesJsonStr = jsonObject.getString("signRules");
            // 将 rules 字符串转换为 JSON 对象
            JSONObject rulesJsonObject = JSON.parseObject(rulesJsonStr);
            // 用 JSON 对象替换原有的字符串
            jsonObject.put("signRules", rulesJsonObject);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamSignH5Add(ImpActivityH5ConfigurationDTO h5) throws Exception {
        ImpActivityH5Configuration req = h5ConfigurationMapper.findOneByImpId(h5.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(h5.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        if (req != null) {
            req.setHeaderImage(h5.getHeaderImage());
            req.setBackgroundImage(h5.getBackgroundImage());
            req.setTickerSwitch(h5.getTickerSwitch());
            req.setRemarkSwitch(h5.getRemarkSwitch());
            req.setRemarkIcon(h5.getRemarkIcon());
            req.setRemarkPopUp(h5.getRemarkPopUp());
            req.setMyPrizeIcon(h5.getMyPrizeIcon());
            req.setTeamUpInviteSwitch(h5.getTeamUpInviteSwitch());
            req.setTeamUpInviteBtn(h5.getTeamUpInviteBtn());
            req.setBottomImage(h5.getBottomImage());
            req.setShareBackgroundImage(h5.getShareBackgroundImage());
            req.setShareContent(h5.getShareContent());
            req.setShareDesc(h5.getShareDesc());
            h5ConfigurationMapper.update(req);
        } else {
            // 新增逻辑：正确初始化 req 对象
            req = new ImpActivityH5Configuration();
            req.setImpId(h5.getImpId());
            req.setHeaderImage(h5.getHeaderImage());
            req.setBackgroundImage(h5.getBackgroundImage());
            req.setTickerSwitch(h5.getTickerSwitch());
            req.setRemarkSwitch(h5.getRemarkSwitch());
            req.setRemarkIcon(h5.getRemarkIcon());
            req.setRemarkPopUp(h5.getRemarkPopUp());
            req.setMyPrizeIcon(h5.getMyPrizeIcon());
            req.setTeamUpInviteSwitch(h5.getTeamUpInviteSwitch());
            req.setTeamUpInviteBtn(h5.getTeamUpInviteBtn());
            req.setBottomImage(h5.getBottomImage());
            req.setShareBackgroundImage(h5.getShareBackgroundImage());
            req.setShareContent(h5.getShareContent());
            req.setShareDesc(h5.getShareDesc());

            h5ConfigurationMapper.add(req);
        }
        JSONObject object = new JSONObject();
        object.put("id", req.getId());
        return object;
    }

    @Override
    public JSONObject teamSignH5Info(long impId) throws Exception {
        ImpActivityH5Configuration detail = h5ConfigurationMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamSignH5DetailAdd(ImpActivityH5SignConfigurationDTO det) throws Exception {
        ImpActivityH5SignConfiguration detail = h5SginConfigurationMapper.findOneByImpId(det.getImpId());
        ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(det.getImpId());
        if (configuration == null) {
            throw new Exception("活动不存在");
        }
        if (detail != null) {
            // 数据存在，更新数据
            detail.setStepCircleBackcolor(det.getStepCircleBackcolor());
            detail.setStepSelectBackcolor(det.getStepSelectBackcolor());
            detail.setStepCircleBottomImage(det.getStepCircleBottomImage());
            detail.setCheckinBtn(det.getCheckinBtn());
            detail.setCheckinIcon(det.getCheckinIcon());
            detail.setPrizeBackImage(det.getPrizeBackImage());
            detail.setUpProgressColor(det.getUpProgressColor());
            detail.setHelpProgressColor(det.getHelpProgressColor());
            detail.setClaimPrizeBtn(det.getClaimPrizeBtn());
            detail.setPrizeNoStandardBtn(det.getPrizeNoStandardBtn());
            detail.setPrizeLeftBtn(det.getPrizeLeftBtn());
            detail.setPrizeNoReceiveBtn(det.getPrizeNoReceiveBtn());
            detail.setActivityMainColor(det.getActivityMainColor());
            detail.setSubmitInfoBtn(det.getSubmitInfoBtn());
            detail.setSignBackgroundImage(det.getSignBackgroundImage());
            detail.setSignBtn(det.getSignBtn());
            detail.setPrivateAgreementBackground(det.getPrivateAgreementBackground());
            detail.setPrivateAgreementAgreeBtn(det.getPrivateAgreementAgreeBtn());
            detail.setPrivateAgreementTextColor(det.getPrivateAgreementTextColor());
            detail.setFinishHeaderImage(det.getFinishHeaderImage());
            detail.setFinishBackgroundImage(det.getFinishBackgroundImage());
            detail.setCalendarBackgroundImage(det.getCalendarBackgroundImage());
            detail.setCalendarTextColor(det.getCalendarTextColor());
            detail.setCalendarSignBackgroundImage(det.getCalendarSignBackgroundImage());
            detail.setCalendarNoSignBackgroundImage(det.getCalendarNoSignBackgroundImage());
            detail.setPopupBackgroundImage(det.getPopupBackgroundImage());
            detail.setPopupBtn(det.getPopupBtn());
            detail.setPopupTextColor(det.getPopupTextColor());
            detail.setPrizeReceivedBtn(det.getPrizeReceivedBtn());
            h5SginConfigurationMapper.update(detail);
        } else {
            // 数据不存在，新增数据
            detail = new ImpActivityH5SignConfiguration();
            detail.setImpId(det.getImpId());
            detail.setStepCircleBackcolor(det.getStepCircleBackcolor());
            detail.setStepSelectBackcolor(det.getStepSelectBackcolor());
            detail.setStepCircleBottomImage(det.getStepCircleBottomImage());
            detail.setCheckinBtn(det.getCheckinBtn());
            detail.setCheckinIcon(det.getCheckinIcon());
            detail.setPrizeBackImage(det.getPrizeBackImage());
            detail.setUpProgressColor(det.getUpProgressColor());
            detail.setHelpProgressColor(det.getHelpProgressColor());
            detail.setClaimPrizeBtn(det.getClaimPrizeBtn());
            detail.setPrizeNoStandardBtn(det.getPrizeNoStandardBtn());
            detail.setPrizeLeftBtn(det.getPrizeLeftBtn());
            detail.setPrizeNoReceiveBtn(det.getPrizeNoReceiveBtn());
            detail.setActivityMainColor(det.getActivityMainColor());
            detail.setSubmitInfoBtn(det.getSubmitInfoBtn());
            detail.setSignBackgroundImage(det.getSignBackgroundImage());
            detail.setSignBtn(det.getSignBtn());
            detail.setPrivateAgreementBackground(det.getPrivateAgreementBackground());
            detail.setPrivateAgreementAgreeBtn(det.getPrivateAgreementAgreeBtn());
            detail.setPrivateAgreementTextColor(det.getPrivateAgreementTextColor());
            detail.setFinishHeaderImage(det.getFinishHeaderImage());
            detail.setFinishBackgroundImage(det.getFinishBackgroundImage());
            detail.setCalendarBackgroundImage(det.getCalendarBackgroundImage());
            detail.setCalendarTextColor(det.getCalendarTextColor());
            detail.setCalendarSignBackgroundImage(det.getCalendarSignBackgroundImage());
            detail.setCalendarNoSignBackgroundImage(det.getCalendarNoSignBackgroundImage());
            detail.setPopupBackgroundImage(det.getPopupBackgroundImage());
            detail.setPopupBtn(det.getPopupBtn());
            detail.setPopupTextColor(det.getPopupTextColor());
            detail.setPrizeReceivedBtn(det.getPrizeReceivedBtn());
            h5SginConfigurationMapper.add(detail);
        }
        JSONObject object = new JSONObject();
        object.put("id", detail.getId());
        return object;
    }

    @Override
    public JSONObject teamSignH5DetailInfo(long impId) throws Exception {
        ImpActivityH5SignConfiguration detail = h5SginConfigurationMapper.findOneByImpId(impId);
        if(detail == null){
            throw new RuntimeException("数据为空");
        }
        ObjectMapper objectMapper = new ObjectMapper();
        // 将 POJO 对象转换为 JSON 字符串
        String json = objectMapper.writeValueAsString(detail);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if(jsonObject.getLong("updateTime")!=null){
            long updateTime = jsonObject.getLong("updateTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("updateTime",updateTimeStr);
        }
        if(jsonObject.getLong("createTime")!=null){
            long updateTime = jsonObject.getLong("createTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("createTime",updateTimeStr);
        }
        if(jsonObject.getLong("deleteTime")!=null){
            long updateTime = jsonObject.getLong("deleteTime");
            String updateTimeStr = TimeTool.timestampToString(updateTime,"");
            jsonObject.put("deleteTime",updateTimeStr);
        }
        return jsonObject;
    }

    @Override
    public JSONObject teamSignPrizeDelete(long id) throws Exception {
        ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneById(id);
        if (prize == null) {
            throw new Exception("商品不存在，无法删除");
        }
        prizeMapper.del(id);
        return null;
    }


    /**
     * 检查指定部分的 awards 数组中 stepValue 是否递增以及 prizeId 是否存在
     * @param signRules 打卡领奖规则 JSON 对象
     * @param part 要检查的部分，如 "up" 或 "help"
     * @throws Exception 如果 stepValue 不是递增的或者 prizeId 不存在，抛出异常
     */
    private void checkAwards(JSONObject signRules, String part) throws Exception {
        String partName = part;
        if ("up".equals(part)) {
             partName = "团长";
        } else if ("help".equals(part)) {
             partName = "团员";
        }
        JSONObject partObj = signRules.getJSONObject(part);
        if (partObj != null) {
            JSONArray awards = partObj.getJSONArray("awards");
            if (awards != null) {
                long prevStepValue = -1;
                // 用于存储已经出现过的 prizeId
                Set<Long> prizeIds = new HashSet<>();
                for (int i = 0; i < awards.size(); i++) {
                    JSONObject award = awards.getJSONObject(i);
                    long stepValue = award.getLongValue("stepValue");
                    if (stepValue <= prevStepValue) {
                        throw new Exception(partName + "  规则 中 stepValue 必须递增，当前值不满足要求");
                    }
                    prevStepValue = stepValue;

                    long prizeId = award.getLongValue("prizeId");
                    String prizeName = award.getString("prizeName");
                    // 调用 mapper 方法检查 prize_id 是否存在
                    ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneById(prizeId);
                    if (prize == null) {
                        throw new Exception(partName + " 规则 中 prizeName: " + prizeName + " 奖品不存在");
                    }
                    // 检查 prizeId 是否已经存在于 Set 中
                    if (prizeIds.contains(prizeId)) {
                        throw new Exception(partName + "奖品 " + prizeName + " 不同等级只能设置一次");
                    }
                    prizeIds.add(prizeId);
                }
            }
        }
    }
    @Override
    public JSONObject uploadImage(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 调用工具类上传
        String fileUrl = ossService.uploadFile(file);

        if (fileUrl == null) {
            throw new RuntimeException("文件上传至OSS失败");
        }

        // 封装响应报文
        JSONObject result = new JSONObject();
        result.put("url", fileUrl);
        return result;
    }
}
