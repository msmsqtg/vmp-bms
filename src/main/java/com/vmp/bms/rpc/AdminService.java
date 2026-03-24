package com.vmp.bms.rpc;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imp.micro.service.admin.*;
import com.vmp.bms.modules.admin.mapper.*;
import com.vmp.bms.modules.admin.pojo.*;
import com.vmp.bms.modules.admin.service.BmsService;
import com.vmp.bms.modules.code.dto.LogSearchDTO;
import com.vmp.bms.modules.code.mapper.ImpActivityCodeMapper;
import com.vmp.bms.modules.code.pojo.ImpActivityCode;
import com.vmp.bms.modules.code.pojo.ImpActivityDownloadLog;
import com.vmp.bms.modules.code.service.CodeService;
import com.vmp.bms.modules.invitation.mapper.InvitationMapper;
import com.vmp.bms.modules.invitation.service.InvitationService;
import com.vmp.bms.modules.report.mapper.ImpActivityReportMapper;
import com.vmp.bms.modules.report.mapper.ImpAdminDeptMapper;
import com.vmp.bms.modules.report.pojo.ImpActivityReport;
import com.vmp.bms.modules.report.pojo.ImpAdminDept;
import com.vmp.bms.modules.report.service.AdminReportService;
import com.vmp.bms.modules.whitelist.mapper.ImpActivityWhitelistMapper;
import com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelist;
import com.vmp.bms.utils.*;
import com.vmp.bms.utils.admin.TeamUpListBo;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import java.sql.Timestamp;
import java.util.*;

import static com.vmp.bms.utils.StringTools.isNullOrBlank;

@GrpcService
public class AdminService extends AdminGrpc.AdminImplBase {
    private final ImpActivityBackendConfigurationMapper configurationMapper;
    private final ImpActivityBackendConfigurationDetailMapper detailMapper;
    private final ImpActivityH5ConfigurationMapper h5ConfigurationMapper;
    private final Environment environment;
    private final BmsService bmsService;
    private final AdminReportService reportService;
    private final ImpActivityWhitelistMapper whitelistMapper;
    private final ImpActivityBackendConfigurationPrizeMapper prizeMapper;
    private final ImpActivityH5ConfigurationDetailMapper h5ConfigurationDetailMapper;
    private final ImpActivityH5DrawConfigurationMapper h5DrawConfigurationMapper;
    private final ImpActivityReportMapper impActivityReportMapper;
    private static Logger logger = LoggerFactory.getLogger(AdminService.class);
    private final ImpAdminDeptMapper impAdminDeptMapper;
    private final ImpActivityCodeMapper codeMapper;
    private final CodeService codeService;
    private final ImpActivityH5SignConfigurationMapper h5SignConfigurationMapper;
    private final InvitationMapper invitationMapper;
    private final InvitationService invitationService;
    ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    public AdminService(ImpActivityBackendConfigurationMapper configurationMapper, ImpActivityBackendConfigurationDetailMapper detailMapper, ImpActivityH5ConfigurationMapper h5ConfigurationMapper, Environment environment, BmsService bmsService, AdminReportService reportService, ImpActivityWhitelistMapper whitelistMapper, ImpActivityBackendConfigurationPrizeMapper prizeMapper, ImpActivityH5ConfigurationDetailMapper h5ConfigurationDetailMapper, ImpActivityH5DrawConfigurationMapper h5DrawConfigurationMapper, ImpActivityReportMapper impActivityReportMapper, ImpAdminDeptMapper impAdminDeptMapper, ImpActivityCodeMapper codeMapper, CodeService codeService, ImpActivityH5SignConfigurationMapper h5SignConfigurationMapper, InvitationMapper invitationMapper, InvitationService invitationService) {
        this.configurationMapper = configurationMapper;
        this.detailMapper = detailMapper;
        this.h5ConfigurationMapper = h5ConfigurationMapper;
        this.environment = environment;
        this.bmsService = bmsService;
        this.reportService = reportService;
        this.whitelistMapper = whitelistMapper;
        this.prizeMapper = prizeMapper;
        this.h5ConfigurationDetailMapper = h5ConfigurationDetailMapper;
        this.h5DrawConfigurationMapper = h5DrawConfigurationMapper;
        this.impActivityReportMapper = impActivityReportMapper;
        this.impAdminDeptMapper = impAdminDeptMapper;
        this.codeMapper = codeMapper;
        this.codeService = codeService;
        this.h5SignConfigurationMapper = h5SignConfigurationMapper;
        this.invitationMapper = invitationMapper;
        this.invitationService = invitationService;
    }

    @Override
    public void addConfigurationMain(AddConfigurationMainReq request, StreamObserver<AddConfigurationMainResp> responseObserver) {
        AddConfigurationMainResp.Builder builder = AddConfigurationMainResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfiguration configuration;
            //判断是否存在活动id,存在就修改,不存在就新增
            if(request.getId() <= 0){//新增
                configuration = new ImpActivityBackendConfiguration();
            } else {//编辑
                configuration = configurationMapper.findOneById(request.getId());
                String startTime = TimeTool.timestampToString(configuration.getStartTime());
                String endTime = TimeTool.timestampToString(configuration.getEndTime());
                int timeStatus = TimeTool.validateActivityTime(startTime,endTime);
                if(!(configuration.getStatus() == 5||timeStatus == 1)){
                    throw new Exception("暂停和未开始的活动才允许编辑");
                }
                if(configuration.getStatus() != 5 && configuration.getStatus() != 6){//查出来不是暂停和已删除状态,就根据时间维护状态
                    if(!isNullOrBlank(startTime) || !isNullOrBlank(endTime)){
                        //计算时间
                        int status = TimeTool.validateActivityTime(startTime,endTime);
                        configuration.setStatus(status);
                    }
                }

            }
            if(!request.getNo().isEmpty()){
                configuration.setNo(request.getNo());
            } else {
                configuration.setNo("TU"+TimeTool.generateNumericTimestamp());//活动编码生成
            }
            if(!request.getName().isEmpty()){
                configuration.setName(request.getName());
            }
            if(!request.getTitle().isEmpty()){
                configuration.setTitle(request.getTitle());
            }
            configuration.setType(request.getType());
            configuration.setStyle(request.getStyle());
            if(!request.getKey().isEmpty()){
                configuration.setKey(request.getKey());
            }
            if(!request.getSecret().isEmpty()){
                configuration.setSecret(request.getSecret());
            }
            if(!request.getRemark().isEmpty()){
                configuration.setRemark(request.getRemark());
            }
            if(!request.getStartTime().isEmpty()){
                Timestamp s = TimeTool.timestampFromString(request.getStartTime());
                configuration.setStartTime(s);
            }
            if(!request.getEndTime().isEmpty()){
                Timestamp e = TimeTool.timestampFromString(request.getEndTime());
                configuration.setEndTime(e);
            }
            if(!StringTools.isNullOrBlank(request.getRq())){
                configuration.setRq(request.getRq());
            }
            if(!StringTools.isNullOrBlank(request.getPrivateAgreement())){
                configuration.setPrivateAgreement(request.getPrivateAgreement());
            }
            configuration.setCreateUserId(request.getCreateUserId());
            //判断是否存在活动id,存在就修改,不存在就新增
            if(request.getId() <= 0){//新增
                configuration.setStatus(3);//默认状态
                configurationMapper.add(configuration);
            } else {
                //编辑
                configurationMapper.update(configuration);
            }
            builder.setData(configuration.getId());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e) {
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void addConfigurationDetail(AddConfigurationDetailReq request, StreamObserver<AddConfigurationDetailResp> responseObserver) {
        AddConfigurationDetailResp.Builder builder = AddConfigurationDetailResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfigurationDetail configurationDetail;
            if(request.getId() <= 0){//新增
                configurationDetail = new ImpActivityBackendConfigurationDetail();
                if(request.getImpId()>=0){
                    ImpActivityBackendConfigurationDetail configurationDetails = detailMapper.findOneByImpId(request.getImpId());
                    if(configurationDetails!=null){
                        configurationDetail = configurationDetails;
                    }
                }
            } else {
                //编辑
                configurationDetail = detailMapper.findOneById(request.getId());
            }
            configurationDetail.setImpId(request.getImpId());
            configurationDetail.setMultipleTimesSwitch(request.getMultipleTimesSwitch());
            configurationDetail.setMultipleHelpSwitch(request.getMultipleHelpSwitch());
            configurationDetail.setValidityPeriod(request.getValidityPeriod());
            configurationDetail.setParticipationNum(request.getParticipationNum());
            configurationDetail.setBlacklistSwitch(request.getBlacklistSwitch());
            if(!request.getBlacklistMsg().isEmpty()){
                configurationDetail.setBlacklistMsg(request.getBlacklistMsg());
            }
            configurationDetail.setLuckyLimitMax(request.getLuckyLimitMax());
            configurationDetail.setTeamUpLimitSwitch(request.getTeamUpLimitSwitch());
            configurationDetail.setTeamUpLimitMax(request.getTeamUpLimitMax());
            if(!request.getTeamUpLimitMsg().isEmpty()){
                configurationDetail.setTeamUpLimitMsg(request.getTeamUpLimitMsg());
            }
            configurationDetail.setFuCardsSwitch(request.getFuCardsSwitch());
            if(request.getId() <= 0 && configurationDetail.getId() <= 0){//新增
                detailMapper.add(configurationDetail);
            } else {//编辑
                detailMapper.update(configurationDetail);
            }
            builder.setData(configurationDetail.getId());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void addH5Configuration(AddH5ConfigurationReq request, StreamObserver<AddH5ConfigurationResp> responseObserver) {
        AddH5ConfigurationResp.Builder builder = AddH5ConfigurationResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityH5Configuration h5Configuration;
            if(request.getId()<=0){
                h5Configuration = new ImpActivityH5Configuration();
                ImpActivityH5Configuration configurations = h5ConfigurationMapper.findOneByImpId(request.getImpId());
                if(configurations!=null){
                    h5Configuration = configurations;
                }
            } else {
                h5Configuration = h5ConfigurationMapper.findOneById(request.getId());
            }
            h5Configuration.setImpId(request.getImpId());
            if(!request.getHeaderImage().isEmpty()){
                h5Configuration.setHeaderImage(request.getHeaderImage());
            }
            if(!request.getBackgroundImage().isEmpty()){
                h5Configuration.setBackgroundImage(request.getBackgroundImage());
            }
            h5Configuration.setTickerSwitch(request.getTickerSwitch());
            h5Configuration.setRemarkSwitch(request.getRemarkSwitch());
            if(!request.getRemarkIcon().isEmpty()){
                h5Configuration.setRemarkIcon(request.getRemarkIcon());
            }
            if(!request.getRemarkPopUp().isEmpty()){
                h5Configuration.setRemarkPopUp(request.getRemarkPopUp());
            }
            if(!request.getTeamUpLogIcon().isEmpty()){
                h5Configuration.setTeamUpLogIcon(request.getTeamUpLogIcon());
            }
            if(!request.getTeamUpNowBtn().isEmpty()){
                h5Configuration.setTeamUpNowBtn(request.getTeamUpNowBtn());
            }
            if(!request.getTeamUpInviteBtn().isEmpty()){
                h5Configuration.setTeamUpInviteBtn(request.getTeamUpInviteBtn());
            }
            if(!request.getTeamUpRepeatBtn().isEmpty()){
                h5Configuration.setTeamUpRepeatBtn(request.getTeamUpRepeatBtn());
            }
            if(!request.getTeamUpSuccessBtn().isEmpty()){
                h5Configuration.setTeamUpSuccessBtn(request.getTeamUpSuccessBtn());
            }
            if(!request.getLuckyOrderShowBtn().isEmpty()){
                h5Configuration.setLuckyOrderShowBtn(request.getLuckyOrderShowBtn());
            }
            if(!request.getBackgroundImageOfButton().isEmpty()){
                h5Configuration.setBackgroundImageOfButton(request.getBackgroundImageOfButton());
            }
            if(!request.getBottomImage().isEmpty()){
                h5Configuration.setBottomImage(request.getBottomImage());
            }
            if(!request.getTeamUpSuccessPopUp().isEmpty()){
                h5Configuration.setTeamUpSuccessPopUp(request.getTeamUpSuccessPopUp());
            }
            if(!request.getTeamUpSuccessPopUpBtn().isEmpty()){
                h5Configuration.setTeamUpSuccessPopUpBtn(request.getTeamUpSuccessPopUpBtn());
            }
            if(!request.getTeamUpPopUp().isEmpty()){
                h5Configuration.setTeamUpPopUp(request.getTeamUpPopUp());
            }
            if(!request.getTeamUpBtn().isEmpty()){
                h5Configuration.setTeamUpBtn(request.getTeamUpBtn());
            }
            if(!request.getShareBackgroundImage().isEmpty()){
                h5Configuration.setShareBackgroundImage(request.getShareBackgroundImage());
            }
            if(!request.getShareContent().isEmpty()){
                h5Configuration.setShareContent(request.getShareContent());
            }
            if(!request.getShareDesc().isEmpty()){
                h5Configuration.setShareDesc(request.getShareDesc());
            }
            h5Configuration.setAgentCodeSwitch(request.getAgentCodeSwitch());
            h5Configuration.setAgentContactSwitch(request.getAgentContactSwitch());
            if(!request.getAgentInfoBackground().isEmpty()){
                h5Configuration.setAgentInfoBackground(request.getAgentInfoBackground());
            }
            if(!request.getErrorBackgroundImage().isEmpty()){
                h5Configuration.setErrorBackgroundImage(request.getErrorBackgroundImage());
            }

            if(!request.getTeamUpFuCardsPopUp().isEmpty()){
                h5Configuration.setTeamUpFuCardsPopUp(request.getTeamUpFuCardsPopUp());
            }

            if(!request.getTeamUpFuCardsPopUpBtn().isEmpty()){
                h5Configuration.setTeamUpFuCardsPopUpBtn(request.getTeamUpFuCardsPopUpBtn());
            }

            if(!request.getTeamUpFuCardsNowBtn().isEmpty()){
                h5Configuration.setTeamUpFuCardsNowBtn(request.getTeamUpFuCardsNowBtn());
            }

            if(request.getId()<=0&&h5Configuration.getId()<=0){
                h5ConfigurationMapper.add(h5Configuration);
            } else {
                h5ConfigurationMapper.update(h5Configuration);
            }
            builder.setData(h5Configuration.getId());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void updateConfigurationStatus(UpdateConfigurationStatusReq request, StreamObserver<UpdateConfigurationStatusResp> responseObserver) {
        UpdateConfigurationStatusResp.Builder builder = UpdateConfigurationStatusResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            //查主表记录
            ImpActivityBackendConfiguration configuration = configurationMapper.findOneById(request.getImpId());
            //获取活动状态，未开始 进行中 已结束 基于时间的状态
            String startTime = TimeTool.timestampToString(configuration.getStartTime());
            String endTime = TimeTool.timestampToString(configuration.getEndTime());
            int timeStatus = TimeTool.validateActivityTime(startTime,endTime);

            if(request.getType() == 1){//1 暂停 2 取消暂停 3 删除
                //只有进行中可用暂停
                if(timeStatus != 2){
                    throw new Exception("进行中的活动才能暂停");
                }
                configuration.setStatus(5);
                configurationMapper.update(configuration);
            } else if(request.getType() == 2) {
                //非暂停状态不能取消暂停
                if(configuration.getStatus() != 5){
                    throw new Exception("非暂停状态不能启用");
                }
                configuration.setStatus(3);
                configurationMapper.update(configuration);
            } else if(request.getType() == 3){
                //未开始跟已结束的活动才能被删除
                if(!(timeStatus == 1 || timeStatus == 4)){
                    throw new Exception("未开始跟已结束的活动才能被删除");
                }
                configuration.setStatus(6);
                configurationMapper.update(configuration);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getConfigurationMainInfo(GetConfigurationMainInfoReq request, StreamObserver<GetConfigurationMainInfoResp> responseObserver) {
        GetConfigurationMainInfoResp.Builder builder = GetConfigurationMainInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfiguration main = configurationMapper.findOneById(request.getImpId());
            if(main==null){
                throw new RuntimeException("活动不存在");
            }
            AddConfigurationMainReq.Builder bd = PojoToGrpcManualConverter.convert(main);
            builder.setData(bd.build());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getConfigurationDetailInfo(GetConfigurationDetailInfoReq request, StreamObserver<GetConfigurationDetailInfoResp> responseObserver) {
        GetConfigurationDetailInfoResp.Builder builder = GetConfigurationDetailInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfigurationDetail detail = detailMapper.findOneByImpId(request.getImpId());
            AddConfigurationDetailReq.Builder bd = ImpActivityBackendConfigurationDetailConverter.convert(detail);
            builder.setData(bd.build());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getH5ConfigurationInfo(GetH5ConfigurationInfoReq request, StreamObserver<GetH5ConfigurationInfoResp> responseObserver) {
        GetH5ConfigurationInfoResp.Builder builder = GetH5ConfigurationInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityH5Configuration h5Configuration = h5ConfigurationMapper.findOneByImpId(request.getImpId());
            AddH5ConfigurationReq.Builder bd = AddH5ConfigurationReq.newBuilder();
            AddH5ConfigurationReq.Builder bd2 = (new ConversionUtils()).convert(h5Configuration,bd);
            builder.setData(bd2.build());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getAgentInfoById(GetAgentInfoByIdReq request, StreamObserver<GetAgentInfoByIdResp> responseObserver) {
        GetAgentInfoByIdResp.Builder builder = GetAgentInfoByIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            //调接口
            String url = environment.getProperty("agent-info.host")+"/imp/agent/info";
            Map<String, String> req = new HashMap<>();
            req.put("aType",String.valueOf(request.getType()));
            req.put("agentId", String.valueOf(request.getAgentId()));
            req.put("agentActivityId", String.valueOf(request.getAgentActivityId()));
            String res = HttpUtils.sendGetRequest(url,req);
            if(res==null||res.equals("")){
                throw new Exception("代理人信息查询失败");
            }
            JSONObject obj = JSON.parseObject(res);
            if(!obj.getString("code").equals("00000")){
                throw new Exception(obj.getString("msg"));
            }
            JSONObject r = (JSONObject) obj.get("data");
            AgentInfoDTO.Builder a = AgentInfoDTO.newBuilder();
            if(!isNullOrBlank(r.getString("organizationName"))){
                a.setOrganizationName(r.getString("organizationName"));
            }
            if(!isNullOrBlank(r.getString("phone"))){
                a.setPhone(r.getString("phone"));
            }
            if(!isNullOrBlank(r.getString("stringWord"))){
                a.setStringWord(r.getString("stringWord"));
            }
            if(!isNullOrBlank(r.getString("idCardNo"))){
                a.setIdCardNo(r.getString("idCardNo"));
            }
            if(!isNullOrBlank(r.getString("name"))){
                a.setName(r.getString("name"));
            }
            if(!isNullOrBlank(r.getString("numericWord"))){
                a.setNumericWord(r.getString("numericWord"));
            }
            if(!isNullOrBlank(r.getString("invitationWxQrCode"))){
                a.setInvitationWxQrCode(r.getString("invitationWxQrCode"));
            }
            if(!isNullOrBlank(r.getString("teamUpIcon"))){
                a.setTeamUpIcon(r.getString("teamUpIcon"));
            }
            if(!isNullOrBlank(r.getString("openid"))){
                a.setOpenid(r.getString("openid"));
            }
            a.setTeamUpSwitch(r.getIntValue("teamUpSwitch"));
            builder.setData(a.build());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getAgentInfoByImpIdCodeAndType(GetAgentInfoByImpIdCodeAndTypeReq request, StreamObserver<GetAgentInfoByIdResp> responseObserver) {
        GetAgentInfoByIdResp.Builder builder = GetAgentInfoByIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            //调接口
            String url = environment.getProperty("agent-info.host")+"/imp/agent/info/type";
            Map<String, String> req = new HashMap<>();
            req.put("aType",String.valueOf(request.getType()));
            req.put("agentCode", request.getAgentCode());
            req.put("impId", String.valueOf(request.getImpId()));
            String res = HttpUtils.sendGetRequest(url,req);
            if(res==null||res.equals("")){
                throw new Exception("代理人信息查询失败");
            }
            JSONObject obj = JSON.parseObject(res);
            if(!obj.getString("code").equals("00000")){
                throw new Exception(obj.getString("msg"));
            }
            JSONObject r = (JSONObject) obj.get("data");
            AgentInfoDTO.Builder a = AgentInfoDTO.newBuilder();
            a.setId(r.getLong("id"));
            if(!isNullOrBlank(r.getString("organizationName"))){
                a.setOrganizationName(r.getString("organizationName"));
            }
            if(!isNullOrBlank(r.getString("phone"))){
                a.setPhone(r.getString("phone"));
            }
            if(!isNullOrBlank(r.getString("stringWord"))){
                a.setStringWord(r.getString("stringWord"));
            }
            if(!isNullOrBlank(r.getString("idCardNo"))){
                a.setIdCardNo(r.getString("idCardNo"));
            }
            if(!isNullOrBlank(r.getString("name"))){
                a.setName(r.getString("name"));
            }
            if(!isNullOrBlank(r.getString("numericWord"))){
                a.setNumericWord(r.getString("numericWord"));
            }
            if(!isNullOrBlank(r.getString("invitationWxQrCode"))){
                a.setInvitationWxQrCode(r.getString("invitationWxQrCode"));
            }
            if(!isNullOrBlank(r.getString("teamUpIcon"))){
                a.setTeamUpIcon(r.getString("teamUpIcon"));
            }
            if(!isNullOrBlank(r.getString("openid"))){
                a.setOpenid(r.getString("openid"));
            }
            a.setInvitationId(r.getLong("invitationId"));
            a.setTeamUpSwitch(r.getIntValue("teamUpSwitch"));
            builder.setData(a.build());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpBlackListWithPhone(GetImpBlackListWithPhoneReq request, StreamObserver<GetImpBlackListWithPhoneResp> responseObserver) {
        GetImpBlackListWithPhoneResp.Builder builder = GetImpBlackListWithPhoneResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            JSONArray obj = bmsService.getImpBlacklistWithPhone(request.getImpId(),request.getPhone());
            if(obj.size()>0){
                //有数据返回
                for(int i=0;i<obj.size();i++){
                    JSONObject o = obj.getJSONObject(i);
                    ImpBlacklistVo.Builder b = ImpBlacklistVo.newBuilder();
                    if(o.getLong("id")>0){
                        b.setId(o.getLong("id"));
                    }
                    if(o.getLong("impId")>0){
                        b.setImpId(o.getLong("impId"));
                    }
                    if(!StringTools.isNullOrBlank(o.getString("phone"))){
                        b.setPhone(o.getString("phone"));
                    }
                    if(!StringTools.isNullOrBlank(o.getString("remark"))){
                        b.setRemark(o.getString("remark"));
                    }
                    if(o.getIntValue("status")>0){
                        b.setStatus(o.getIntValue("status"));
                    }
                    if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                        b.setCreateTime(o.getString("createTime"));
                    }
                    if(!StringTools.isNullOrBlank(o.getString("updateTime"))){
                        b.setUpdateTime(o.getString("updateTime"));
                    }
                    builder.addData(b);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpWhitelistWithType(GetImpWhitelistWithTypeReq request, StreamObserver<GetImpWhitelistWithTypeResp> responseObserver) {
        GetImpWhitelistWithTypeResp.Builder builder = GetImpWhitelistWithTypeResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            List<ImpActivityWhitelist> obj = whitelistMapper.findListByImpIdAndTypeOne(request.getImpId(),request.getName(),request.getIdCardNo());
            if(obj.size()>0){
                //有数据返回
                for(int i=0;i<obj.size();i++){
                    ImpActivityWhitelist o = obj.get(i);
                    ImpWhitelistDTO.Builder b = ImpWhitelistDTO.newBuilder();
                    if(o.getId()>0){
                        b.setId(o.getId());
                    }
                    if(o.getImpId()>0){
                        b.setImpId(o.getImpId());
                    }
                    if(!StringTools.isNullOrBlank(o.getName())){
                        b.setName(o.getName());
                    }
                    if(!StringTools.isNullOrBlank(o.getIdCardNo())){
                        b.setIdCardNo(o.getIdCardNo());
                    }
                    if(o.getStatus()>0){
                        b.setStatus(o.getStatus());
                    }
                    if(o.getCreateTime() != null){
                        String createTime = TimeTool.timestampToString(o.getCreateTime());
                        if(!StringTools.isNullOrBlank(createTime)){
                            b.setCreateTime(createTime);
                        }
                    }
                    if(o.getUpdateTime()!=null){
                        String updateTime =  TimeTool.timestampToString(o.getUpdateTime());
                        if(!StringTools.isNullOrBlank(updateTime)){
                            b.setUpdateTime(updateTime);
                        }
                    }
                    builder.addData(b);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpProductListByImpId(GetImpProductListByImpIdReq request, StreamObserver<GetImpProductListByImpIdResp> responseObserver) {
        GetImpProductListByImpIdResp.Builder builder = GetImpProductListByImpIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            List<ImpActivityBackendConfigurationPrize> prizes = prizeMapper.findByImpIdAndType(request.getImpId(),request.getType());
            if(prizes==null){
                throw new Exception("活动奖品配置不存在");
            }
            if(prizes.size()>0){
                for(ImpActivityBackendConfigurationPrize item:prizes){
                    //有数据
                    ImpProductDTO.Builder product = ImpProductDTO.newBuilder();
                    product.setId(item.getId());
                    product.setImpId(item.getImpId());
                    product.setProductType(item.getProductType());
                    product.setHasHelpPrize(item.getHasHelpPrize());
                    if(!StringTools.isNullOrBlank(item.getName())){
                        product.setName(item.getName());
                    }
                    product.setPrice(item.getPrice());
                    product.setTeamPrice(item.getTeamPrice());
                    product.setStock(item.getStock());
                    product.setQty(item.getQty());
                    product.setValidityPeriod(item.getValidityPeriod());
                    product.setTeamNum(item.getTeamNum());
                    product.setIsQuota(item.getIsQuota());
                    product.setQuotaNum(item.getQuotaNum());
                    if(!StringTools.isNullOrBlank(item.getQuoMsg())){
                        product.setQuotaMsg(item.getQuoMsg());
                    }
                    if(!StringTools.isNullOrBlank(item.getThumb())){
                        product.setThumb(item.getThumb());
                    }
                    if(!StringTools.isNullOrBlank(item.getDescrImage())){
                        product.setDescrImage(item.getDescrImage());
                    }
                    if(!StringTools.isNullOrBlank(item.getDescr())){
                        product.setDescr(item.getDescr());
                    }
                    product.setPrizeLevel(item.getPrizeLevel());
                    if(!StringTools.isNullOrBlank(item.getCustomePrizeName())){
                        product.setCustomePrizeName(item.getCustomePrizeName());
                    }
                    builder.addData(product);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpProductById(GetImpProductByIdReq request, StreamObserver<GetImpProductByIdResp> responseObserver) {
        GetImpProductByIdResp.Builder builder = GetImpProductByIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneById(request.getProductId());
            if(prize==null){
                throw new Exception("奖品配置不存在");
            }
            ImpProductDTO.Builder product = ImpProductDTO.newBuilder();
            product.setId(prize.getId());
            product.setImpId(prize.getImpId());
            product.setPrizeType(prize.getPrizeType());
            product.setProductType(prize.getProductType());
            product.setHasHelpPrize(prize.getHasHelpPrize());
            if(!StringTools.isNullOrBlank(prize.getName())){
                product.setName(prize.getName());
            }
            product.setPrice(prize.getPrice());
            product.setTeamPrice(prize.getTeamPrice());
            product.setStock(prize.getStock());
            product.setQty(prize.getQty());
            product.setValidityPeriod(prize.getValidityPeriod());
            product.setTeamNum(prize.getTeamNum());
            product.setIsQuota(prize.getIsQuota());
            product.setQuotaNum(prize.getQuotaNum());
            if(!StringTools.isNullOrBlank(prize.getQuoMsg())){
                product.setQuotaMsg(prize.getQuoMsg());
            }
            if(!StringTools.isNullOrBlank(prize.getThumb())){
                product.setThumb(prize.getThumb());
            }
            if(!StringTools.isNullOrBlank(prize.getDescrImage())){
                product.setDescrImage(prize.getDescrImage());
            }
            if(!StringTools.isNullOrBlank(prize.getDescr())){
                product.setDescr(prize.getDescr());
            }
            product.setPrizeLevel(prize.getPrizeLevel());
            if(!StringTools.isNullOrBlank(prize.getCustomePrizeName())){
                product.setCustomePrizeName(prize.getCustomePrizeName());
            }
            product.setSupplyChainSpuId(prize.getSupplyChainSpuId());
            if(prize.getValidityPeriodStart()!=null){
                String createTime = TimeTool.timestampToString(prize.getValidityPeriodStart());
                product.setValidityPeriodStart(createTime);
            }
            if(prize.getValidityPeriodEnd()!=null){
                String createTime = TimeTool.timestampToString(prize.getValidityPeriodEnd());
                product.setValidityPeriodEnd(createTime);
            }
            builder.setData(product);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getH5ConfigurationDetailInfo(GetH5ConfigurationDetailInfoReq request, StreamObserver<GetH5ConfigurationDetailInfoResp> responseObserver) {
        GetH5ConfigurationDetailInfoResp.Builder builder = GetH5ConfigurationDetailInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityH5ConfigurationDetail detail = h5ConfigurationDetailMapper.findOneByImpId(request.getImpId());
            if(detail == null){
                throw new Exception("拼团详情配置不存在");
            }
            H5ConfigurationDetailDTO.Builder d = H5ConfigurationDetailDTO.newBuilder();
            d.setId(detail.getId());
            d.setImpId(detail.getImpId());
            if(!StringTools.isNullOrBlank(detail.getHeaderImage())){
                d.setHeaderImage(detail.getHeaderImage());
            }
            if(!StringTools.isNullOrBlank(detail.getBackgroundImage())){
                d.setBackgroundImage(detail.getBackgroundImage());
            }
            d.setHomeSwitch(detail.getHomeSwitch());
            if(!StringTools.isNullOrBlank(detail.getHomeIcon())){
                d.setHomeIcon(detail.getHomeIcon());
            }
            if(!StringTools.isNullOrBlank(detail.getGoodsBg())){
                d.setGoodsBg(detail.getGoodsBg());
            }
            if(!StringTools.isNullOrBlank(detail.getTeamUpInviteBtn())){
                d.setTeamUpInviteBtn(detail.getTeamUpInviteBtn());
            }
            if(!StringTools.isNullOrBlank(detail.getBackgroundImageOfButton())){
                d.setBackgroundImageOfButton(detail.getBackgroundImageOfButton());
            }
            if(!StringTools.isNullOrBlank(detail.getBottomImage())){
                d.setBottomImage(detail.getBottomImage());
            }
            if(!StringTools.isNullOrBlank(detail.getTeamBuySuccessBtn())){
                d.setTeamBuySuccessBtn(detail.getTeamBuySuccessBtn());
            }
            if(!StringTools.isNullOrBlank(detail.getTeamBuyFailBtn())){
                d.setTeamBuyFailBtn(detail.getTeamBuyFailBtn());
            }
            if(!StringTools.isNullOrBlank(detail.getFriendEnterBg())){
                d.setFriendEnterBg(detail.getFriendEnterBg());
            }
            if(!StringTools.isNullOrBlank(detail.getFriendEnterBtn())){
                d.setFriendEnterBtn(detail.getFriendEnterBtn());
            }
            if(!StringTools.isNullOrBlank(detail.getFriendHelpBg())){
                d.setFriendHelpBg(detail.getFriendHelpBg());
            }
            if(!StringTools.isNullOrBlank(detail.getFriendHelpBtn())){
                d.setFriendHelpBtn(detail.getFriendHelpBtn());
            }
            if(!StringTools.isNullOrBlank(detail.getShareBackgroundImage())){
                d.setShareBackgroundImage(detail.getShareBackgroundImage());
            }
            if(!StringTools.isNullOrBlank(detail.getShareContent())){
                d.setShareContent(detail.getShareContent());
            }
            if(!StringTools.isNullOrBlank(detail.getShareDesc())){
                d.setShareDesc(detail.getShareDesc());
            }
            if(!StringTools.isNullOrBlank(detail.getFriendHelpTextColor())){
                d.setFriendHelpTextColor(detail.getFriendHelpTextColor());
            }
            builder.setData(d);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpProductHelpByImpId(GetImpProductHelpByImpIdReq request, StreamObserver<GetImpProductHelpByImpIdResp> responseObserver) {
        GetImpProductHelpByImpIdResp.Builder builder = GetImpProductHelpByImpIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfigurationPrize prize = prizeMapper.findOneByImpIdAndType(request.getImpId(), (int) request.getType());
            if(prize == null){
                throw new Exception("助力商品不存在");
            }
            ImpProductDTO.Builder product = ImpProductDTO.newBuilder();
            product.setId(prize.getId());
            product.setImpId(prize.getImpId());
            product.setPrizeType(prize.getPrizeType());
            product.setProductType(prize.getProductType());
            product.setHasHelpPrize(prize.getHasHelpPrize());
            if(!StringTools.isNullOrBlank(prize.getName())){
                product.setName(prize.getName());
            }
            product.setPrice(prize.getPrice());
            product.setTeamPrice(prize.getTeamPrice());
            product.setStock(prize.getStock());
            product.setQty(prize.getQty());
            product.setValidityPeriod(prize.getValidityPeriod());
            product.setTeamNum(prize.getTeamNum());
            product.setIsQuota(prize.getIsQuota());
            product.setQuotaNum(prize.getQuotaNum());
            if(!StringTools.isNullOrBlank(prize.getQuoMsg())){
                product.setQuotaMsg(prize.getQuoMsg());
            }
            if(!StringTools.isNullOrBlank(prize.getThumb())){
                product.setThumb(prize.getThumb());
            }
            if(!StringTools.isNullOrBlank(prize.getDescrImage())){
                product.setDescrImage(prize.getDescrImage());
            }
            if(!StringTools.isNullOrBlank(prize.getDescr())){
                product.setDescr(prize.getDescr());
            }
            builder.setData(product);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void updateImpProductQtyById(UpdateImpProductQtyByIdReq request, StreamObserver<UpdateImpProductQtyByIdResp> responseObserver) {
        UpdateImpProductQtyByIdResp.Builder builder = UpdateImpProductQtyByIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            long productId = request.getProductId();
            int num = (int) request.getQty();
            prizeMapper.updateQty(productId,num);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpListForReportByType(GetImpListForReportByTypeReq request, StreamObserver<GetImpListForReportByTypeResp> responseObserver) {
        GetImpListForReportByTypeResp.Builder builder = GetImpListForReportByTypeResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            int type = request.getType();
            TeamUpListBo req = new TeamUpListBo();
            req.setType(type);
            req.setTitle(request.getName());
            logger.info("imp-bms activity list req:{}",type);
            List<ImpActivityBackendConfiguration> list = bmsService.impList(req);
            for(ImpActivityBackendConfiguration item:list){
                ImpListDTO.Builder data = ImpListDTO.newBuilder();
                data.setImpId(item.getId());
                data.setImpType((int) item.getType());
                if(!StringTools.isNullOrBlank(item.getName())){
                    data.setImpName(item.getName());
                }
                if(!StringTools.isNullOrBlank(item.getNo())){
                    data.setImpNo(item.getNo());
                }
                builder.addData(data);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpDeptInfoByPid(GetImpDeptInfoByPidReq request, StreamObserver<GetImpDeptInfoByPidResp> responseObserver) {
        GetImpDeptInfoByPidResp.Builder builder = GetImpDeptInfoByPidResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            long pid = request.getPid();
            List<Map<String, Object>> list = reportService.adminUserDeptSearchTreeH5("","",0,0,pid);
            JSONObject o = new JSONObject(list.get(0));
            String s = o.toJSONString();
            builder.setData(s);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpReportInfoByImpType(GetImpReportInfoByImpTypeReq request, StreamObserver<GetImpReportInfoByImpTypeResp> responseObserver) {
        GetImpReportInfoByImpTypeResp.Builder builder = GetImpReportInfoByImpTypeResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            long impType = request.getImpType();
            List<ImpActivityReport> list = impActivityReportMapper.findReportInfoByImpType((int) impType);
            if(list.size()>0){
                for(ImpActivityReport item:list){
                    ImpReportInfoDTO.Builder obj = ImpReportInfoDTO.newBuilder();
                    obj.setReportType(item.getReportType());
                    if(!StringTools.isNullOrBlank(item.getReportName())){
                        obj.setReportName(item.getReportName());
                    }
                    obj.setReportId(item.getId());
                    builder.addData(obj);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpReportInfoById(GetImpReportInfoByIdReq request, StreamObserver<GetImpReportInfoByIdResp> responseObserver) {
        GetImpReportInfoByIdResp.Builder builder = GetImpReportInfoByIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            long reportId = request.getReportId();
            ImpActivityReport report = impActivityReportMapper.findOneById((int) reportId);
            if(report!=null){
                ImpReportInfoDTO.Builder obj = ImpReportInfoDTO.newBuilder();
                obj.setReportType(report.getReportType());
                if(!StringTools.isNullOrBlank(report.getReportName())){
                    obj.setReportName(report.getReportName());
                }
                obj.setReportId(report.getId());
                builder.setData(obj);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpDeptInfoByDeptId(GetImpDeptInfoByDeptIdReq request, StreamObserver<GetImpDeptInfoByDeptIdResp> responseObserver) {
        GetImpDeptInfoByDeptIdResp.Builder builder = GetImpDeptInfoByDeptIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpAdminDept dept = impAdminDeptMapper.findOneById(request.getDeptId());
            if(dept!=null&&dept.getId()>0){
                ImpDeptInfoDTO.Builder data = ImpDeptInfoDTO.newBuilder();
                data.setId(dept.getId());
                data.setPid(dept.getPid());
                data.setStatus(dept.getStatus());
                if(!StringTools.isNullOrBlank(dept.getNo())){
                    data.setNo(dept.getNo());
                }
                if(!StringTools.isNullOrBlank(dept.getPids())){
                    data.setPids(dept.getPids());
                }
                if(!StringTools.isNullOrBlank(dept.getName())){
                    data.setName(dept.getName());
                }
                builder.setData(data);
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void isLeafDept(IsLeafDeptReq request, StreamObserver<IsLeafDeptResp> responseObserver) {
        IsLeafDeptResp.Builder builder = IsLeafDeptResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            boolean isLeafDept = impAdminDeptMapper.isLeafDept((int) request.getDeptId());
            builder.setData(isLeafDept);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpDeptTreeByList(GetImpDeptTreeByListReq request, StreamObserver<GetImpDeptTreeByListResp> responseObserver) {
        GetImpDeptTreeByListResp.Builder builder = GetImpDeptTreeByListResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            List<ImpAdminDept> deptList = new ArrayList<>();
            List<ImpDeptInfoDTO> list = request.getDataList();
            for(ImpDeptInfoDTO item:list){
                ImpAdminDept dept = new ImpAdminDept();
                dept.setId(item.getId());
                if(!StringTools.isNullOrBlank(item.getNo())){
                    dept.setNo(item.getNo());
                }
                dept.setPid(item.getPid());
                if(!StringTools.isNullOrBlank(item.getPids())){
                    dept.setPids(item.getPids());
                }
                if(!StringTools.isNullOrBlank(item.getName())){
                    dept.setName(item.getName());
                }
                dept.setStatus(item.getStatus());
                deptList.add(dept);
            }
            List<Map<String, Object>> o = reportService.adminUserDeptSearchTreeByListH5(deptList);
            Map<String, Object> map = o.get(0);
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonString = objectMapper.writeValueAsString(map);
            builder.setData(jsonString);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpDeptListByIds(GetImpDeptListByIdsReq request, StreamObserver<GetImpDeptListByIdsResp> responseObserver) {
        GetImpDeptListByIdsResp.Builder builder = GetImpDeptListByIdsResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            List<ImpAdminDept> list = impAdminDeptMapper.findImpDeptListByIds(request.getIdList());
            if(list!=null&&list.size()>0){
                for(ImpAdminDept item:list){
                    ImpDeptInfoDTO.Builder data = ImpDeptInfoDTO.newBuilder();
                    data.setId(item.getId());
                    if(!StringTools.isNullOrBlank(item.getNo())){
                        data.setNo(item.getNo());
                    }
                    data.setPid(item.getPid());
                    if(!StringTools.isNullOrBlank(item.getPids())){
                        data.setPids(item.getPids());
                    }
                    if(!StringTools.isNullOrBlank(item.getName())){
                        data.setName(item.getName());
                    }
                    data.setStatus(item.getStatus());
                    builder.addData(data);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpCodeInfoByImpIdAndCode(GetImpCodeInfoByImpIdAndCodeReq request, StreamObserver<GetImpCodeInfoByImpIdAndCodeResp> responseObserver) {
        GetImpCodeInfoByImpIdAndCodeResp.Builder builder = GetImpCodeInfoByImpIdAndCodeResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityCode code = codeMapper.fineOneByImpIdAndCode((int) request.getImpId(),request.getCode());
            if(code!=null&&code.getId()>0){
                ImpCodeInfoDTO.Builder codeInfoDTO = ImpCodeInfoDTO.newBuilder();
                codeInfoDTO.setId(code.getId());
                codeInfoDTO.setImpId(code.getImpId());
                if(!StringTools.isNullOrBlank(code.getNo())){
                    codeInfoDTO.setNo(code.getNo());
                }
                if(!StringTools.isNullOrBlank(code.getCode())){
                    codeInfoDTO.setCode(code.getCode());
                }
                codeInfoDTO.setStatus(code.getStatus());
                codeInfoDTO.setImpUserId(code.getImpUserId());
                if(!StringTools.isNullOrBlank(code.getImpUserPhone())){
                    codeInfoDTO.setImpUserPhone(code.getImpUserPhone());
                }
                codeInfoDTO.setCreateBy(code.getCreateBy());
                if(code.getCreateTime()!=null){
                    String createTime = TimeTool.timestampToString(code.getCreateTime());
                    codeInfoDTO.setCreateTime(createTime);
                }
                if(code.getUseTime()!=null){
                    String useTime = TimeTool.timestampToString(code.getUseTime());
                    codeInfoDTO.setUseTime(useTime);
                }
                builder.setData(codeInfoDTO);
            } else {
                throw new RuntimeException("券码不存在");
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void impCodeStatusUpdateByImpIdAndCode(GetImpCodeInfoByImpIdAndCodeReq request, StreamObserver<GeneralResultResp> responseObserver) {
        GeneralResultResp.Builder builder = GeneralResultResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityCode code = codeMapper.fineOneByImpIdAndCode((int) request.getImpId(),request.getCode());
            if(code!=null&&code.getId()<=0){
                throw new Exception("券码不存在");
            }
            if(code.getStatus()==2){
                throw new Exception("code已使用");
            }
            codeMapper.updateCodeStatus((int) code.getId(),2,request.getUserId(),request.getUserPhone());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpWhitelistWithImpIdAndCode(GetImpWhitelistWithImpIdAndCodeReq request, StreamObserver<GetImpWhitelistWithImpIdAndCodeResp> responseObserver) {
        GetImpWhitelistWithImpIdAndCodeResp.Builder builder = GetImpWhitelistWithImpIdAndCodeResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityWhitelist whitelist = whitelistMapper.findOneByImpIdAndCodeStatus(request.getImpId(),request.getCode(),request.getStatus());
            if(whitelist==null){
                throw new RuntimeException("白名单信息不存在");
            }
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(whitelist);
            builder.setData(json);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpProductByImpIdAndPrizeLevel(GetImpProductByImpIdAndPrizeLevelReq request, StreamObserver<GetImpProductByImpIdAndPrizeLevelResp> responseObserver) {
        GetImpProductByImpIdAndPrizeLevelResp.Builder builder = GetImpProductByImpIdAndPrizeLevelResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfigurationPrize product = prizeMapper.findOneByImpIdAndCode(request.getImpId(),request.getPrizeLevel());
            if(product==null){
                throw new RuntimeException("奖品信息不存在");
            }
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(product);
            builder.setData(json);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void updateWhitelistStatus(UpdateWhitelistStatusReq request, StreamObserver<UpdateWhitelistStatusResp> responseObserver) {
        UpdateWhitelistStatusResp.Builder builder = UpdateWhitelistStatusResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityWhitelist whitelist = whitelistMapper.findOneById(request.getId());
            if(whitelist==null||whitelist.getId()<=0){
                throw new RuntimeException("白名单不存在");
            }
            if(whitelist.getImpId()!= request.getImpId()){
                throw new RuntimeException("白名单跟活动不匹配");
            }
            if(!whitelist.getIdCardNo().equals(request.getCode())){
                throw new RuntimeException("券码不匹配");
            }
            whitelist.setStatus(3);
            whitelistMapper.updateWhitelistStatus(whitelist);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getH5ConfigurationDrawInfo(GetH5ConfigurationDrawInfoReq request, StreamObserver<GetH5ConfigurationDrawInfoResp> responseObserver) {
        GetH5ConfigurationDrawInfoResp.Builder builder = GetH5ConfigurationDrawInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityH5DrawConfiguration drawConfiguration = h5DrawConfigurationMapper.findOneByImpId(request.getImpId());
            if(drawConfiguration==null||drawConfiguration.getId()<=0){
                throw new RuntimeException("定时抽奖配置不存在");
            }
            H5ConfigurationDrawDTO.Builder draw = H5ConfigurationDrawDTO.newBuilder();
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeIcon())){
                draw.setDrawCodeIcon(drawConfiguration.getDrawCodeIcon());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeBtn())){
                draw.setDrawCodeBtn(drawConfiguration.getDrawCodeBtn());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeDefaultBtn())){
                draw.setDrawCodeDefaultBtn(drawConfiguration.getDrawCodeDefaultBtn());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeDefaultBackImage())){
                draw.setDrawCodeDefaultBackImage(drawConfiguration.getDrawCodeDefaultBackImage());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeFinishBtn())){
                draw.setDrawCodeFinishBtn(drawConfiguration.getDrawCodeFinishBtn());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeFinishBackImage())){
                draw.setDrawCodeFinishBackImage(drawConfiguration.getDrawCodeFinishBackImage());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeResultImg())){
                draw.setDrawCodeResultImg(drawConfiguration.getDrawCodeResultImg());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeResultBtnColor())){
                draw.setDrawCodeResultBtnColor(drawConfiguration.getDrawCodeResultBtnColor());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeDefaultImg())){
                draw.setDrawCodeDefaultImg(drawConfiguration.getDrawCodeDefaultImg());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeDefaultName())){
                draw.setDrawCodeDefaultName(drawConfiguration.getDrawCodeDefaultName());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeFailImg())){
                draw.setDrawCodeFailImg(drawConfiguration.getDrawCodeFailImg());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeFailName())){
                draw.setDrawCodeFailName(drawConfiguration.getDrawCodeFailName());
            }
            if(!StringTools.isNullOrBlank(drawConfiguration.getDrawCodeHeaderImg())){
                draw.setDrawCodeHeaderImg(drawConfiguration.getDrawCodeHeaderImg());
            }
            draw.setId(drawConfiguration.getId());
            draw.setImpId(drawConfiguration.getImpId());
            draw.setDrawCodeSwitch((int) drawConfiguration.getDrawCodeSwitch());
            draw.setDrawCodeResultSwitch((int) drawConfiguration.getDrawCodeResultSwitch());
            draw.setPrizeQtySwitch(drawConfiguration.getPrizeQtySwitch());
            builder.setData(draw);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void addDownloadLog(AddDownloadLogReq request, StreamObserver<AddDownloadLogResp> responseObserver) {
        AddDownloadLogResp.Builder builder = AddDownloadLogResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityDownloadLog downloadLog = new ImpActivityDownloadLog();
            if(!StringTools.isNullOrBlank(request.getDownloadUrl())){
                downloadLog.setDownloadUrl(request.getDownloadUrl());
            }
            if(!StringTools.isNullOrBlank(request.getFileName())){
                downloadLog.setFileName(request.getFileName());
            }
            downloadLog.setStatus(2);
            downloadLog.setImpId(request.getImpId());
            downloadLog.setFileType(request.getFileType());
            downloadLog.setReportType(request.getReportType());
            downloadLog.setRemark("成功");
            if(!StringTools.isNullOrBlank(request.getParams())){
                downloadLog.setParams(request.getParams());
            }
            downloadLog.setUserId(request.getUserId());
            JSONObject object = codeService.addDownloadLog(downloadLog);
            if(!object.getString("code").equals("00000")){
                throw new RuntimeException(object.getString("msg"));
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getDownloadLog(GetDownloadLogReq request, StreamObserver<GetDownloadLogResp> responseObserver) {
        GetDownloadLogResp.Builder builder = GetDownloadLogResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            LogSearchDTO data = new LogSearchDTO();
            if(!StringTools.isNullOrBlank(request.getParams())){
                data.setParams(request.getParams());
            }
            if(request.getStatus()>0){
                data.setStatus((int) request.getStatus());
            } else {
                data.setStatus(0);
            }
            if(!StringTools.isNullOrBlank(request.getStartTime())){
                data.setStartTime(request.getStartTime());
            }
            if(!StringTools.isNullOrBlank(request.getEndTime())){
                data.setEndTime(request.getEndTime());
            }
            if(request.getImpId()>0){
                data.setImpId((int) request.getImpId());
            }
            if(request.getFileType()>0){
                data.setFileType((int) request.getFileType());
            }
            if(request.getReportType()>0){
                data.setReportType((int) request.getReportType());
            }
            if(request.getPageIndex()>0){
                data.setPageIndex((int) request.getPageIndex());
            }
            if(request.getPageSize()>0){
                data.setPageSize((int) request.getPageSize());
            }
            if(request.getUserId()>0){
                data.setUserId(request.getUserId());
            }
            JSONObject obj;
            List<Long> longList = Arrays.asList(0L,1L, 2L);
            if(!StringTools.isLongInList(longList,data.getStatus())){
                throw new Exception("状态值非法!");
            }
            obj = codeService.logList(data);
            if(!obj.getString("code").equals("00000")){
                throw new RuntimeException(obj.getString("msg"));
            }

            DownloadLogData.Builder resData = DownloadLogData.newBuilder();

            if(obj.getInteger("pages")!=null){
                resData.setPages(obj.getLongValue("pages"));
            }
            if(obj.getInteger("total")!=null){
                resData.setTotal(obj.getLongValue("total"));
            }
            if(obj.getInteger("pageSize")!=null){
                resData.setPageSize(obj.getLongValue("pageSize"));
            }
            if(obj.getInteger("pageNum")!=null){
                resData.setPageNum(obj.getLongValue("pageNum"));
            }
            if(!StringTools.isNullOrBlank(obj.getString("data"))){
                resData.setData(obj.getString("data"));
            }
            builder.setData(resData);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getImpParentDeptNameByIdAndName(GetImpParentDeptNameByIdAndNameReq request, StreamObserver<GetImpParentDeptNameByIdAndNameResp> responseObserver) {
        GetImpParentDeptNameByIdAndNameResp.Builder builder = GetImpParentDeptNameByIdAndNameResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            //判断是否为一级机构id
            ImpAdminDept topDept = impAdminDeptMapper.findOneById(request.getDeptId());
            if(topDept==null){
                throw new RuntimeException("一级机构不存在");
            }
            if(topDept.getPid()!=0){
                throw new RuntimeException("非一级机构");
            }
            //查数据
            ImpAdminDept dept = impAdminDeptMapper.findOneByTopIdAndName(request.getDeptId(),request.getAgentName());
            if(dept==null){
                throw new RuntimeException("机构信息查询失败");
            }
            //父级名称
            ImpAdminDept parentDept = impAdminDeptMapper.findOneById(dept.getPid());
            if(parentDept==null){
                throw new RuntimeException("父级机构不存在");
            }
            ImpDeptInfoDTO.Builder data = ImpDeptInfoDTO.newBuilder();
            data.setId(parentDept.getId());
            if(!StringTools.isNullOrBlank(parentDept.getNo())){
                data.setNo(parentDept.getNo());
            }
            data.setPid(parentDept.getPid());
            if(!StringTools.isNullOrBlank(parentDept.getPids())){
                data.setPids(parentDept.getPids());
            }
            if(!StringTools.isNullOrBlank(parentDept.getName())){
                data.setName(parentDept.getName());
            }
            data.setStatus(parentDept.getStatus());
            builder.setData(data);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void checkActivityStatus(CheckActivityStatusReq request, StreamObserver<CheckActivityStatusResp> responseObserver) {
        CheckActivityStatusResp.Builder builder = CheckActivityStatusResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityBackendConfiguration main = configurationMapper.findOneById(request.getImpId());
            if(main==null){
                throw new IllegalArgumentException("活动不存在");
            }
            //获取活动开始结束时间,获取活动状态 1 未开始 2 进行中 4 已结束 5 已暂停 6 已删除
            String startTime = TimeTool.timestampToString(main.getStartTime());
            String endTime = TimeTool.timestampToString(main.getEndTime());
            int status = TimeTool.validateActivityTime(startTime,endTime);
            int mainStatus = (int) main.getStatus();
            //先判断表中状态 1 未开始 4 已结束 5 已暂停 6 已删除 都不能组团
            int[] forbiddenStatus = {1, 4, 5, 6};
            if(ArrayUtils.contains(status,forbiddenStatus)||ArrayUtils.contains(mainStatus,forbiddenStatus)){
                int[] timeStatus = {1, 4};
                if(ArrayUtils.contains(status,timeStatus)){
                    String msg="";
                    if(status==1){
                        msg = "活动未开始";
                    } else if(status==4){
                        msg = "活动已结束";
                    }
                    throw new IllegalArgumentException(msg);
                }
                int[] adminStatus = {5, 6};
                if(ArrayUtils.contains(mainStatus,adminStatus)){
                    String msg="";
                    if(mainStatus == 5){
                        msg = "活动已暂停";
                    } else if (mainStatus == 6) {
                        msg = "活动已删除";
                    }
                    throw new IllegalArgumentException(msg);
                }
            }
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getInvitationConfigurationInfoByImpId(GetInvitationConfigurationInfoByImpIdReq request, StreamObserver<GetInvitationConfigurationInfoByImpIdResp> responseObserver) {
        GetInvitationConfigurationInfoByImpIdResp.Builder builder = GetInvitationConfigurationInfoByImpIdResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            //调接口
            JSONObject obj = invitationService.getActivityById(request.getImpId());
            Object activityData = obj.get("activity");
            String dataStr = (activityData != null) ? JSON.toJSONString(activityData) : "";
            builder.setCode(0);
            builder.setMsg("操作成功");
            builder.setData(dataStr);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void getH5ConfigurationSignInInfo(GetH5ConfigurationSignInInfoReq request, StreamObserver<GetH5ConfigurationSignInInfoResp> responseObserver) {
        GetH5ConfigurationSignInInfoResp.Builder builder = GetH5ConfigurationSignInInfoResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try{
            ImpActivityH5SignConfiguration h5SignConfiguration = h5SignConfigurationMapper.findOneByImpId(request.getImpId());
            if(h5SignConfiguration==null){
                throw new RuntimeException("活动页面配置不存在");
            }
            String h5SignConfigurationStr = objectMapper.writeValueAsString(h5SignConfiguration);
            builder.setData(h5SignConfigurationStr);
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }catch (Exception e){
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }
    @Override
    public void getImpWhitelistByImpIdAndTypeAndMobile(GetImpWhitelistByIdTypeMobileReq request,
                                                       StreamObserver<GetImpWhitelistByIdTypeMobileResp> responseObserver) {
        GetImpWhitelistByIdTypeMobileResp.Builder respBuilder = GetImpWhitelistByIdTypeMobileResp.newBuilder();

        try {
            // 1. 调用持久层查询
            List<ImpActivityWhitelist> list = whitelistMapper.selectByImpIdTypeAndMobile(
                    request.getImpId(),
                    request.getType(),
                    request.getSalesmanMobile()
            );

            if (list != null && !list.isEmpty()) {
                for (ImpActivityWhitelist item : list) {
                    ImpWhitelistFullDTO.Builder dto = ImpWhitelistFullDTO.newBuilder();

                    // 2. 处理 long (基本类型直接强转，不支持 != null 判定)
                    dto.setId(item.getId());             // proto int64 对应 java long
                    dto.setType((int) item.getType());   // 强转 int
                    dto.setPrizeLevel((int) item.getPrizeLevel());
                    dto.setStatus((int) item.getStatus());
                    dto.setImpId(item.getImpId());

                    // 3. 处理 String 字段 (对象类型需判空)
                    dto.setNo(item.getNo() != null ? item.getNo() : "");
                    dto.setName(item.getName() != null ? item.getName() : "");
                    dto.setIdCardNo(item.getIdCardNo() != null ? item.getIdCardNo() : "");
                    dto.setRemark(item.getRemark() != null ? item.getRemark() : "");
                    dto.setSalesmanMobile(item.getSalesmanMobile() != null ? item.getSalesmanMobile() : "");
                    dto.setSalesmanName(item.getSalesmanName() != null ? item.getSalesmanName() : "");
                    dto.setSalesmanCode(item.getSalesmanCode() != null ? item.getSalesmanCode() : "");
                    dto.setOrgLevel1(item.getOrgLevel1() != null ? item.getOrgLevel1() : "");
                    dto.setOrgLevel2(item.getOrgLevel2() != null ? item.getOrgLevel2() : "");
                    dto.setOrgLevel3(item.getOrgLevel3() != null ? item.getOrgLevel3() : "");
                    dto.setUserType((int) item.getUserType());

                    // 4. 使用 TimeTool 处理时间格式化 (Timestamp 对象判空后调用)
                    if (item.getCreateTime() != null) {
                        dto.setCreateTime(TimeTool.timestampToString(item.getCreateTime()));
                    }
                    if (item.getUpdateTime() != null) {
                        dto.setUpdateTime(TimeTool.timestampToString(item.getUpdateTime()));
                    }
                    if (item.getUseTime() != null) {
                        dto.setUseTime(TimeTool.timestampToString(item.getUseTime()));
                    }

                    respBuilder.addData(dto);
                }
                respBuilder.setCode(0).setMsg("查询成功");
            } else {
                respBuilder.setCode(1).setMsg("未找到相关数据");
            }
        } catch (Exception e) {
             logger.error("查询白名单异常", e);
            respBuilder.setCode(1).setMsg("系统错误: " + e.getMessage());
        } finally {
            responseObserver.onNext(respBuilder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void invitationUserRegisterLogin(InvitationUserRegisterLoginReq request, StreamObserver<InvitationUserRegisterLoginResp> responseObserver) {
        InvitationUserRegisterLoginResp.Builder builder = InvitationUserRegisterLoginResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try {
            // 调用service层方法处理业务逻辑
            JSONObject result = invitationService.invitationUserRegisterLogin(request.getImpId(), request.getInfo());
            
            // 构建返回数据
            if (result != null) {
                InvitationUserRegisterLoginData.Builder dataBuilder = InvitationUserRegisterLoginData.newBuilder();
                if (result.containsKey("activityId")) {
                    dataBuilder.setActivityId(result.getLong("activityId"));
                }
                if (result.containsKey("code")) {
                    dataBuilder.setCode(result.getString("code"));
                }
                if (result.containsKey("whitelistId")) {
                    dataBuilder.setWhitelistId(result.getLong("whitelistId"));
                }
                builder.setData(dataBuilder.build());
            }
            
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }

    @Override
    public void checkInvitationUserInfoForOrder(CheckInvitationUserInfoForOrderReq request, StreamObserver<CheckInvitationUserInfoForOrderResp> responseObserver) {
        CheckInvitationUserInfoForOrderResp.Builder builder = CheckInvitationUserInfoForOrderResp.newBuilder();
        builder.setCode(0);
        builder.setMsg("操作成功");
        try {
            InvitationUserInfoForOrderBo.Builder infoBuilder = request.getData().toBuilder();
            com.vmp.bms.utils.vo.InvitationUserInfoForOrderVo vo = new com.vmp.bms.utils.vo.InvitationUserInfoForOrderVo();

            vo.setInvitationUserId(request.getInvitationUserId());
            vo.setLotteryCount((int) infoBuilder.getLotteryCount());
            vo.setGender(infoBuilder.getGender());
            vo.setInvitationId(request.getInvitationId());
            if(infoBuilder.getName() != null){
                vo.setName(infoBuilder.getName());
            }
            if (infoBuilder.getOrganizationName() != null) {
                vo.setOrganizationName(infoBuilder.getOrganizationName());
            }
            if(infoBuilder.getPhoneNo() != null){
                vo.setPhoneNo(infoBuilder.getPhoneNo());
            }
            if(infoBuilder.getVerificationCode() != null){
                vo.setVerificationCode(infoBuilder.getVerificationCode());
            }
            if(infoBuilder.getIdCardNo() != null){
                vo.setIdCardNo(infoBuilder.getIdCardNo());
            }
            if(infoBuilder.getNumericWord() != null){
                vo.setNumericWord(infoBuilder.getNumericWord());
            }
            if(infoBuilder.getStringWord() != null){
                vo.setStringWord(infoBuilder.getStringWord());
            }
            if(infoBuilder.getImageText() != null){
                vo.setImageText(infoBuilder.getImageText());
            }
            if(infoBuilder.getRegion() != null){
                vo.setRegion(infoBuilder.getRegion());
            }
            if(infoBuilder.getImageText() != null){
                vo.setImageText(infoBuilder.getImageText());
            }
            // 调用service层方法处理业务逻辑
            JSONObject res = invitationService.checkInvitationUserInfoForOrder(request.getInvitationId(), vo);

            // 构建返回数据
            if (res != null) {
                InvitationUserInfoForOrderVo.Builder dataBuilder = InvitationUserInfoForOrderVo.newBuilder();
                JSONObject result = res.getJSONObject("info");
                if (result.containsKey("activityId")&&result.getLong("activityId")!=null) {
                    dataBuilder.setInvitationId(result.getLong("activityId"));
                }
                if (result.containsKey("invitationUserId")&&result.getLong("invitationUserId")!=null) {
                    dataBuilder.setInvitationUserId(result.getLongValue("invitationUserId"));
                }
                if(result.containsKey("name")&&result.getString("name")!=null){
                    dataBuilder.setName(result.getString("name"));
                }
                if(result.containsKey("phoneNo")&&result.getString("phoneNo")!=null){
                    dataBuilder.setPhoneNo(result.getString("phoneNo"));
                }
                if(result.containsKey("verificationCode")&&result.getString("verificationCode")!=null){
                    dataBuilder.setVerificationCode(result.getString("verificationCode"));
                }
                if(result.containsKey("idCardNo")&&result.getString("idCardNo")!=null){
                    dataBuilder.setIdCardNo(result.getString("idCardNo"));
                }
                if(result.containsKey("numericWord")&&result.getString("numericWord")!=null){
                    dataBuilder.setNumericWord(result.getString("numericWord"));
                }
                if(result.containsKey("stringWord")&&result.getString("stringWord")!=null){
                    dataBuilder.setStringWord(result.getString("stringWord"));
                }
                if (result.get("lotteryCount")!=null) {
                    dataBuilder.setLotteryCount(result.getIntValue("lotteryCount"));
                }
                if (result.get("gender")!=null) {
                    dataBuilder.setGender(result.getIntValue("gender"));
                }
                if (result.get("region")!=null) {
                    dataBuilder.setRegion(result.getString("region"));
                }
                if (result.get("imageText")!=null) {
                    dataBuilder.setImageText(result.getString("imageText"));
                }
                if(result.containsKey("organizationName")&&result.getString("organizationName")!=null){
                    dataBuilder.setOrganizationName(result.getString("organizationName"));
                }
                builder.setData(dataBuilder.build());
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            builder.setCode(1);
            builder.setMsg(e.getMessage());
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        }
    }
}
