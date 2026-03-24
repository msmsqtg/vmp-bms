package com.vmp.bms.utils;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfigurationDetail;
import com.imp.micro.service.admin.*;

public class ImpActivityBackendConfigurationDetailConverter {

    public static AddConfigurationDetailReq.Builder convert(ImpActivityBackendConfigurationDetail detail) {
        AddConfigurationDetailReq.Builder builder = AddConfigurationDetailReq.newBuilder();
        if (detail == null) {
            return builder; // 如果 detail 为 null，返回一个空的 builder
        }
        builder.setId(detail.getId());
        builder.setImpId(detail.getImpId());
        builder.setMultipleTimesSwitch((int) detail.getMultipleTimesSwitch());
        if(detail.getMultipleTimesMsg() != null){
            builder.setMultipleTimesMsg(detail.getMultipleTimesMsg());
        }
        builder.setValidityPeriod((int) detail.getValidityPeriod());
        builder.setParticipationNum((int) detail.getParticipationNum());
        builder.setBlacklistSwitch((int) detail.getBlacklistSwitch());
        if(detail.getBlacklistMsg()!=null){
            builder.setBlacklistMsg(detail.getBlacklistMsg());
        }
        builder.setLuckyLimitMax((int) detail.getLuckyLimitMax());
        builder.setTeamUpLimitSwitch((int) detail.getTeamUpLimitSwitch());
        builder.setTeamUpLimitMax((int) detail.getTeamUpLimitMax());
        if(detail.getTeamUpLimitMsg()!=null){
            builder.setTeamUpLimitMsg(detail.getTeamUpLimitMsg());
        }
        builder.setTeamType((int) detail.getTeamType());
        builder.setWhitelistType((int) detail.getWhitelistType());
        if(detail.getNonDesignateCustomerMsg() != null){
            builder.setNonDesignateCustomerMsg(detail.getNonDesignateCustomerMsg());
        }
        builder.setMultipleHelpSwitch((int) detail.getMultipleHelpSwitch());
        if(detail.getMultipleHelpMsg() != null){
            builder.setMultipleHelpMsg(detail.getMultipleHelpMsg());
        }
        if(detail.getRules()!=null&&!detail.getRules().equals("null")){
            JSONObject re = JSONObject.parseObject(detail.getRules());
            JSONObject up = re.getJSONObject("up");//拼团团长
            JSONObject help = re.getJSONObject("help");//拼团团员
            JSONObject draw = re.getJSONObject("draw");//定时抽奖配置

            ConfigurationRuleBo.Builder rules = builder.getRules().toBuilder();
            if(up!=null){
                ConfigurationRuleUpBo.Builder upRpc = getRules(up);
                rules.setUp(upRpc.build());
            }

            if(help!=null){
                ConfigurationRuleUpBo.Builder helpRpc = getRules(help);
                rules.setHelp(helpRpc.build());
            }

            if(draw!=null){
                ConfigurationRuleUpBo.Builder drawRpc = getRules(draw);
                rules.setDraw(drawRpc.build());
            }

            builder.setRules(rules);
        }
        //打卡规则
        if(detail.getSignRules()!=null&&!detail.getSignRules().equals("null")){
            JSONObject re = JSONObject.parseObject(detail.getSignRules());
            JSONObject up = re.getJSONObject("up");//健步走团长
            JSONObject help = re.getJSONObject("help");//健步走团员

            ConfigurationSignRulesBo.Builder signRules = builder.getSignRules().toBuilder();
            if(up!=null){
                ConfigurationSignRulesUpBo.Builder upRpc = getSignRules(up);
                signRules.setUp(upRpc.build());
            }
            if(help!=null){
                ConfigurationSignRulesUpBo.Builder upRpc = getSignRules(help);
                signRules.setHelp(upRpc.build());
            }
            builder.setSignRules(signRules);
        }

        //定时抽奖配置
        builder.setWxOpenidSwitch((int) detail.getWxOpenidSwitch());
        if(!StringTools.isNullOrBlank(detail.getWxOpenidMsg())){
            builder.setWxOpenidMsg(detail.getWxOpenidMsg());
        }
        builder.setUserPhoneSwitch((int) detail.getUserPhoneSwitch());
        if(!StringTools.isNullOrBlank(detail.getUserPhoneMsg())){
            builder.setUserPhoneMsg(detail.getUserPhoneMsg());
        }
        builder.setPrizeDrawMode((int) detail.getPrizeDrawMode());
        builder.setDesignateCustomerType((int) detail.getDesignateCustomerType());
        builder.setOrderType((int) detail.getOrderType());
        if(detail.getOrderOpenTime()!=null){
            String openTime = TimeTool.timestampToString(detail.getOrderOpenTime());
            builder.setOrderOpenTime(openTime);
        }
        builder.setFuCardsSwitch((int) detail.getFuCardsSwitch());
        return builder;
    }

    public static ConfigurationRuleUpBo.Builder getRules(JSONObject obj){
        ConfigurationRuleUpBo.Builder resRpc = ConfigurationRuleUpBo.newBuilder();
        resRpc.setNeedInfo(obj.getIntValue("nendInfo"));//助力人是否需要提交资料
        if(obj.getInteger("checkName")!=null){
            resRpc.setCheckName(obj.getIntValue("checkName"));
        }
        if(!StringTools.isNullOrBlank(obj.getString("title"))){
            resRpc.setTitle(obj.getString("title"));
        }
        if(!StringTools.isNullOrBlank(obj.getString("content"))){
            resRpc.setContent(obj.getString("content"));
        }
        JSONArray arr = obj.getJSONArray("formData");
        for(int i=0;i<arr.size();i++){
            ConfigurationRuleUpFormDataBo.Builder data = ConfigurationRuleUpFormDataBo.newBuilder();
            JSONObject object = arr.getJSONObject(i);
            if(!StringTools.isNullOrBlank(object.getString("name"))){
                data.setName(object.getString("name"));
            }
            if(!StringTools.isNullOrBlank(object.getString("title"))){
                data.setTitle(object.getString("title"));
            }
            if(!StringTools.isNullOrBlank(object.getString("input_name"))){
                data.setInputName(object.getString("input_name"));
            }
            if(!StringTools.isNullOrBlank(object.getString("type"))){
                data.setType(object.getString("type"));
            }
            data.setCheck(object.getIntValue("check"));
            resRpc.addData(data.build());
        }
        return resRpc;
    }

    public static ConfigurationSignRulesUpBo.Builder getSignRules(JSONObject obj){
        ConfigurationSignRulesUpBo.Builder resRpc = ConfigurationSignRulesUpBo.newBuilder();
        resRpc.setMinStep(obj.getIntValue("minStep"));//最低达标步数
        if(obj.getInteger("limitMax")!=null){
            resRpc.setLimitMax(obj.getIntValue("limitMax"));
        }
        JSONArray arr = obj.getJSONArray("awards");
        for(int i=0;i<arr.size();i++){
            ConfigurationSignRulesUpAwardsBo.Builder data = ConfigurationSignRulesUpAwardsBo.newBuilder();
            JSONObject object = arr.getJSONObject(i);
            if(object.getInteger("stepValue")!=null){
                data.setStepValue(object.getIntValue("stepValue"));
            }
            if(object.getInteger("prizeId")!=null){
                data.setPrizeId(object.getIntValue("prizeId"));
            }
            if(!StringTools.isNullOrBlank(object.getString("prizeName"))){
                data.setPrizeName(object.getString("prizeName"));
            }
            if(!StringTools.isNullOrBlank(object.getString("prizeImage"))){
                data.setPrizeImage(object.getString("prizeImage"));
            }
            resRpc.addAwards(data.build());
        }
        if(obj.getJSONObject("shareLimit")!=null){
            ShareLimitBo.Builder shareLimitData = ShareLimitBo.newBuilder();
            JSONObject shareLimit = obj.getJSONObject("shareLimit");
            shareLimitData.setSwitch(shareLimit.getIntValue("switch"));
            shareLimitData.setLimitNum(shareLimit.getIntValue("limitNum"));
            if(!StringTools.isNullOrBlank(shareLimit.getString("limitMsg"))){
                shareLimitData.setLimitMsg(shareLimit.getString("limitMsg"));
            }
            resRpc.setShareLimit(shareLimitData);
        }
        if(obj.getJSONObject("agentShareLimit")!=null){
            ShareLimitBo.Builder shareLimitData = ShareLimitBo.newBuilder();
            JSONObject shareLimit = obj.getJSONObject("agentShareLimit");
            shareLimitData.setSwitch(shareLimit.getIntValue("switch"));
            shareLimitData.setLimitNum(shareLimit.getIntValue("limitNum"));
            if(!StringTools.isNullOrBlank(shareLimit.getString("limitMsg"))){
                shareLimitData.setLimitMsg(shareLimit.getString("limitMsg"));
            }
            resRpc.setAgentShareLimit(shareLimitData);
        }
        return resRpc;
    }
}
