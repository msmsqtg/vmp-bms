package com.vmp.bms.modules.whitelist.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.vmp.bms.modules.admin.mapper.ImpActivityBackendConfigurationPrizeMapper;
import com.vmp.bms.modules.code.mapper.ImpActivityCodeMapper;
import com.vmp.bms.modules.invitation.mapper.InvitationMapper;
import com.vmp.bms.modules.invitation.pojo.VmpInvActivity;
import com.vmp.bms.modules.report.mapper.ImpGennumberMapper;
import com.vmp.bms.modules.whitelist.dto.*;
import com.vmp.bms.modules.whitelist.mapper.ImpActivityWhitelistLogDetailMapper;
import com.vmp.bms.modules.whitelist.mapper.ImpActivityWhitelistLogMapper;
import com.vmp.bms.modules.whitelist.mapper.ImpActivityWhitelistMapper;
import com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelist;
import com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelistLog;
import com.vmp.bms.modules.whitelist.pojo.ImpActivityWhitelistLogDetail;
import com.vmp.bms.modules.whitelist.service.WhitelistService;
import com.vmp.bms.sys.entity.SysDeptEntity;
import com.vmp.bms.sys.service.SysDeptService;
import com.vmp.bms.utils.ArrayUtils;
import com.vmp.bms.utils.StringTools;
import com.vmp.bms.utils.TimeTool;
import com.vmp.bms.utils.WhitelistDataImporter;
import com.vmp.bms.utils.report.ReportProcedureDTO;
import com.vmp.bms.utils.vo.InvitationUserInfoForOrderVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.sql.SQLException;
import java.util.*;

@Service
public class WhitelistServiceImpl implements WhitelistService {
    private final ImpActivityWhitelistMapper impActivityWhitelistMapper;
    private final ImpActivityWhitelistLogMapper logMapper;
    private final ImpActivityWhitelistLogDetailMapper logDetailMapper;
    private final ImpGennumberMapper gennumberMapper;
    private final ImpActivityCodeMapper impActivityCodeMapper;
    private final ImpActivityBackendConfigurationPrizeMapper impActivityBackendConfigurationPrizeMapper;
    private final InvitationMapper invitationMapper;
    private final SysDeptService sysDeptService;
    private static Logger logger = LoggerFactory.getLogger(WhitelistServiceImpl.class);

    public WhitelistServiceImpl(ImpActivityWhitelistMapper impActivityWhitelistMapper, ImpActivityWhitelistLogMapper logMapper, ImpActivityWhitelistLogDetailMapper logDetailMapper, ImpGennumberMapper gennumberMapper, ImpActivityCodeMapper impActivityCodeMapper, ImpActivityBackendConfigurationPrizeMapper impActivityBackendConfigurationPrizeMapper, InvitationMapper invitationMapper, SysDeptService sysDeptService) {
        this.impActivityWhitelistMapper = impActivityWhitelistMapper;
        this.logMapper = logMapper;
        this.logDetailMapper = logDetailMapper;
        this.gennumberMapper = gennumberMapper;
        this.impActivityCodeMapper = impActivityCodeMapper;
        this.impActivityBackendConfigurationPrizeMapper = impActivityBackendConfigurationPrizeMapper;
        this.invitationMapper = invitationMapper;
        this.sysDeptService = sysDeptService;
    }

    @Override
    @Transactional(rollbackFor = {SQLException.class, Exception.class})
    public JSONObject importWhitelist(long impId,long creator,InputStream inputStream,Integer type) throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            ReportProcedureDTO res = gennumberMapper.processStringProcedure("whitelist");
            String importNo = res.getSerialno();

            WhitelistDataImporter importer = new WhitelistDataImporter();
            //读取文件里的数据
            List<WhitelistDataPropertyDTO> data =  importer.importExcel(inputStream,type);

            // 1. 根据 type 走不同的校验逻辑
            if (type == 1) {
                // 执行原有的“券码+奖项等级”校验逻辑
                validateTypeOne(data,impId);
            } else if (type == 2) {
                // 执行新增的校验逻辑（例如：校验手机号格式、是否在用户表等）
                validateTypeTwo(data,impId);
            } else if (type == 3) {
                // 执行新增的校验逻辑（例如：校验手机号格式、是否在用户表等）
                validateTypeThree(data,impId);
            }

            //正常数据
            List<WhitelistDataPropertyDTO> listOk = ArrayUtils.filterByStatus(data,1);
            if(listOk!=null&&listOk.size()>0){
                for (WhitelistDataPropertyDTO item : listOk) {
                    if(!com.vmp.bms.common.utils.StringTools.isNullOrBlank(item.getOrgLevel1())) {//一级机构名称不为空就找机构id
                        VmpInvActivity activity = invitationMapper.getActivityById(impId);
                        SysDeptEntity entity = sysDeptService.checkDeptExistByNameAndTopId(activity.getTopDeptId(),item.getOrgLevel1());
                        item.setOrganizationId(entity.getId());
                    }
                }
                impActivityWhitelistMapper.batchInsertWhitelist(impId,creator,importNo,listOk,type);
            }

            //错误数据
            List<WhitelistDataPropertyDTO> listError = ArrayUtils.filterByStatus(data,2);
            if(listError.size()>0||listOk.size()>0){
                ImpActivityWhitelistLog log = new ImpActivityWhitelistLog();
                log.setImpId(impId);
                log.setImportNo(importNo);
                log.setContent("导入记录，成功" + listOk.size() + "条，失败" +listError.size()+"条");
                logMapper.addSingle(log);
                ObjectMapper objectMapper = new ObjectMapper();
                List<ImpActivityWhitelistLogDetail> list = new ArrayList<>();
                if(listError!=null&&listError.size()>0){
                    for(WhitelistDataPropertyDTO item:listError){
                        String json = objectMapper.writeValueAsString(item);
                        ImpActivityWhitelistLogDetail req = new ImpActivityWhitelistLogDetail();
                        req.setLogId(log.getId());
                        req.setImportNo(importNo);
                        req.setTableLine(item.getId());
                        req.setContent(json);
                        req.setStatus(2);
                        req.setStatusReason(item.getMsg());
                        req.setIsDel(0);
                        list.add(req);
                    }
                    logDetailMapper.batchInsert(list);
                }
                logger.info("导入数据:{}",log.getContent());
            }
        }catch (Exception e){
            throw new Exception(e);
        }
        return obj;
    }

    /**
     * 提取原有的逻辑到独立方法，保持代码整洁
     */
    private void validateTypeOne(List<WhitelistDataPropertyDTO> data, long impId) {
        //遍历list,找到已存在的券码
        List<String> codeList = new ArrayList<>();
        Set<Integer> levelList = new HashSet<>();
        for(WhitelistDataPropertyDTO item:data){
            if(item.getStatus()==1){
                codeList.add(item.getCode());
                Integer level = Integer.valueOf(item.getPrizeLevel());
                levelList.add(level);
            }
        }

        if(codeList.size()>0){
            Set<String> duplicateCode = impActivityWhitelistMapper.findListByImpIdAndCode(impId,codeList);
            //标记数据,正常数据已存在判断
            for(WhitelistDataPropertyDTO item:data){
                if (item.getStatus()==1&&!duplicateCode.add(item.getCode())) {
                    item.setStatus(2);
                    item.setMsg("券码已存在");
                }
            }
            //有效券码查询
            Set<String> codeAvailable = impActivityCodeMapper.findListByImpIdAndCode(impId,codeList);
            for(WhitelistDataPropertyDTO item:data){
                if (item.getStatus()==1&&codeAvailable.add(item.getCode())) {//有效的已存在，券码能加进来就是无效的
                    item.setStatus(2);
                    item.setMsg("无效券码");
                }
            }
        }

        if(levelList.size()>0){
            //判断奖项等级是否存在
            Set<Integer> prizeLevelAvailable = impActivityBackendConfigurationPrizeMapper.findListByImpIdPrizeTypeAndLevel(impId,3,levelList);
            for(WhitelistDataPropertyDTO item:data){
                if(!StringTools.isNullOrBlank(item.getPrizeLevel())){
                    if(item.getStatus()==1){
                        Integer level = Integer.valueOf(item.getPrizeLevel());
                        if (prizeLevelAvailable.add(level)) {//有效的等级已存在，能加进来就是无效的
                            item.setStatus(2);
                            item.setMsg("奖项等级不存在");
                        }
                    }
                } else {
                    item.setStatus(2);
                    item.setMsg("奖项等级不存在");
                }
            }
        }
    }

    /**
     * 新类型校验逻辑
     */
    private void validateTypeTwo(List<WhitelistDataPropertyDTO> data,long impId) {
        List<String> mobileList = new ArrayList<>();

        for (WhitelistDataPropertyDTO item : data) {
            if (item.getStatus() != 1) continue; // 如果已经是错误状态则跳过

            if (StringTools.isNullOrBlank(item.getSalesmanMobile()) ||
                    StringTools.isNullOrBlank(item.getSalesmanName()) ||
                    StringTools.isNullOrBlank(item.getSalesmanCode()) ||
                    StringTools.isNullOrBlank(item.getOrgLevel1()) ||
                    StringTools.isNullOrBlank(item.getOrgLevel2()) ||
                    StringTools.isNullOrBlank(item.getOrgLevel3())) {

                item.setStatus(2);
                item.setMsg("业务员信息（手机号、姓名、工号、机构）均不能为空");
            }

            if(item.getUserType() != null && item.getUserType()!=215&&item.getUserType()!=420){
                item.setStatus(2);
                item.setMsg("用户类型非法");
            }

            //前端上传的手机号是否在表里存在
            if(item.getStatus()==1){
                mobileList.add(item.getSalesmanMobile());
            }
        }

        if(mobileList.size()>0){
            Set<String> duplicateMobile = impActivityWhitelistMapper.findListByImpIdAndSalesmanMobile(impId,mobileList);
            //标记数据,正常数据已存在判断
            for(WhitelistDataPropertyDTO item:data){
                if (item.getStatus()==1&&!duplicateMobile.add(item.getSalesmanMobile())) {
                    item.setStatus(2);
                    item.setMsg("业务员手机号已存在");
                }
            }
        }
    }

    /**
     * 代理人白名单导入校验
     */
    private void validateTypeThree(List<WhitelistDataPropertyDTO> data, long impId) {
        for (WhitelistDataPropertyDTO item : data) {
            InvitationUserInfoForOrderVo vo = new InvitationUserInfoForOrderVo();
            vo.setName(item.getSalesmanName());
            vo.setPhoneNo(item.getSalesmanMobile());
            vo.setIdCardNo(item.getIdCardNo());
            vo.setNumericWord(item.getNumericWord());
            vo.setOrganizationName(item.getOrgLevel1());
            vo.setStringWord(item.getStringWord());
            try{
                checkInvitationUserWhitelist(impId,vo);
            }catch (Exception e){
                item.setStatus(2);
                item.setMsg(e.getMessage());
            }
            //找到唯一校验Id

        }
    }

    @Override
    public JSONObject logList(LogSearchDTO logSearchDTO) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            int pageIndex,pageSize;
            if(logSearchDTO.getPageIndex()<=0){
                pageIndex = 1;
            } else {
                pageIndex = logSearchDTO.getPageIndex();
            }
            if(logSearchDTO.getPageSize()<=0){
                pageSize = 10;
            } else {
                pageSize = logSearchDTO.getPageSize();
            }
            PageHelper.startPage(pageIndex,pageSize);
            List<ImpActivityWhitelistLog> lists = logMapper.findListByImpIdAndImportNo(logSearchDTO.getImpId(),logSearchDTO.getImportNo());
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(lists);
            // 将 JSON 字符串转换为 JSON 数组
            JSONArray jsonArray = JSON.parseArray(json);
            for (int i=0;i<jsonArray.size();i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                if (object.getLong("createTime") != null) {
                    long createTime = object.getLong("createTime");
                    String createTimeStr = TimeTool.timestampToString(createTime, "");
                    object.put("createTime", createTimeStr);
                }
            }
            PageInfo<ImpActivityWhitelistLog> list = new PageInfo<>(lists);
            // 将 POJO 对象转换为 JSON 字符串
            obj.put("pages",list.getPages());
            obj.put("total",list.getTotal());
            obj.put("pageSize",list.getPageSize());
            obj.put("pageNum",list.getPageNum());
            obj.put("data",jsonArray);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject logErrorList(LogErrorSearchDTO logErrorSearchDTO) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            int pageIndex,pageSize;
            if(logErrorSearchDTO.getPageIndex()<=0){
                pageIndex = 1;
            } else {
                pageIndex = logErrorSearchDTO.getPageIndex();
            }
            if(logErrorSearchDTO.getPageSize()<=0){
                pageSize = 10;
            } else {
                pageSize = logErrorSearchDTO.getPageSize();
            }
            String json;
            ObjectMapper objectMapper = new ObjectMapper();
            if(logErrorSearchDTO.getExport()!=null&&logErrorSearchDTO.getExport()){
                List<ImpActivityWhitelistLogDetail> lists = logDetailMapper.findListByLogId(logErrorSearchDTO.getLogId());
                json = objectMapper.writeValueAsString(lists);
            } else {
                PageHelper.startPage(pageIndex,pageSize);
                List<ImpActivityWhitelistLogDetail> lists = logDetailMapper.findListByLogId(logErrorSearchDTO.getLogId());
                json = objectMapper.writeValueAsString(lists);
                PageInfo<ImpActivityWhitelistLogDetail> list = new PageInfo<>(lists);
                // 将 POJO 对象转换为 JSON 字符串
                obj.put("pages",list.getPages());
                obj.put("total",list.getTotal());
                obj.put("pageSize",list.getPageSize());
                obj.put("pageNum",list.getPageNum());
            }
            // 将 JSON 字符串转换为 JSON 数组
            JSONArray jsonArray = JSON.parseArray(json);
            for (int i=0;i<jsonArray.size();i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                if (object.getLong("createTime") != null) {
                    long createTime = object.getLong("createTime");
                    String createTimeStr = TimeTool.timestampToString(createTime, "");
                    object.put("createTime", createTimeStr);
                }
            }
            obj.put("data",jsonArray);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public List<LogErrorDownloadDTO> logListDownload(JSONArray arr) {
        List<LogErrorDownloadDTO> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            LogErrorDownloadDTO excelData = new LogErrorDownloadDTO();
            JSONObject o = arr.getJSONObject(i);
            if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                excelData.setCreateTime(o.getString("createTime"));
            }
            if(!StringTools.isNullOrBlank(o.getString("statusReason"))){
                excelData.setStatusReason(o.getString("statusReason"));
            }
            excelData.setTableLine(o.getIntValue("tableLine"));
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public JSONObject whiteListRecord(WhitelistRecordListDTO recordListDTO) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            int pageIndex,pageSize;
            if(recordListDTO.getPageIndex()<=0){
                pageIndex = 1;
            } else {
                pageIndex = recordListDTO.getPageIndex();
            }
            if(recordListDTO.getPageSize()<=0){
                pageSize = 10;
            } else {
                pageSize = recordListDTO.getPageSize();
            }
            String json;
            if(recordListDTO.getExport()!=null&& recordListDTO.getExport()){
                List<ImpActivityWhitelist> lists = impActivityWhitelistMapper.findListByImpId(recordListDTO.getCode(), recordListDTO.getImpId(), recordListDTO.getStartTime(),recordListDTO.getEndTime(),recordListDTO.getExport(), recordListDTO.getStatus(),recordListDTO.getSalesmanMobile(),recordListDTO.getSalesmanName(), recordListDTO.getCreateUserId());
                ObjectMapper objectMapper = new ObjectMapper();
                json = objectMapper.writeValueAsString(lists);
            } else {
                PageHelper.startPage(pageIndex,pageSize);
                List<ImpActivityWhitelist> lists = impActivityWhitelistMapper.findListByImpId(recordListDTO.getCode(), recordListDTO.getImpId(), recordListDTO.getStartTime(),recordListDTO.getEndTime(),recordListDTO.getExport(),recordListDTO.getStatus(),recordListDTO.getSalesmanMobile(),recordListDTO.getSalesmanName(), recordListDTO.getCreateUserId());
                ObjectMapper objectMapper = new ObjectMapper();
                json = objectMapper.writeValueAsString(lists);
                // 将 JSON 字符串转换为 JSON 数组
                PageInfo<ImpActivityWhitelist> list = new PageInfo<>(lists);
                // 将 POJO 对象转换为 JSON 字符串
                obj.put("pages",list.getPages());
                obj.put("total",list.getTotal());
                obj.put("pageSize",list.getPageSize());
                obj.put("pageNum",list.getPageNum());
            }
            JSONArray jsonArray = JSON.parseArray(json);
            for (int i=0;i<jsonArray.size();i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                if (object.getLong("createTime") != null) {
                    long createTime = object.getLong("createTime");
                    String createTimeStr = TimeTool.timestampToString(createTime, "");
                    object.put("createTime", createTimeStr);
                }
                if (object.getLong("useTime") != null) {
                    long useTime = object.getLong("useTime");
                    String useTimeStr = TimeTool.timestampToString(useTime, "");
                    object.put("useTime", useTimeStr);
                }
            }
            obj.put("data",jsonArray);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public List<WhitelistRecordDownloadDTO> whitelistRecordDownload(JSONArray arr) {
        List<WhitelistRecordDownloadDTO> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            WhitelistRecordDownloadDTO excelData = new WhitelistRecordDownloadDTO();
            JSONObject o = arr.getJSONObject(i);
            excelData.setId(o.getIntValue("id"));
            if(!StringTools.isNullOrBlank(o.getString("no"))){
                excelData.setNo(o.getString("no"));
            }
            if(!StringTools.isNullOrBlank(o.getString("remark"))){
                excelData.setRemark(o.getString("remark"));
            }
            if(!StringTools.isNullOrBlank(o.getString("idCardNo"))){
                excelData.setIdCardNo(o.getString("idCardNo"));
            }
            if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                excelData.setCreateTime(o.getString("createTime"));
            }

            if(!StringTools.isNullOrBlank(o.getString("salesmanMobile"))){
                excelData.setSalesmanMobile(o.getString("salesmanMobile"));
            }
            if(!StringTools.isNullOrBlank(o.getString("salesmanName"))){
                excelData.setSalesmanName(o.getString("salesmanName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("salesmanCode"))){
                excelData.setSalesmanCode(o.getString("salesmanCode"));
            }
            if(!StringTools.isNullOrBlank(o.getString("orgLevel1"))){
                excelData.setOrgLevel1(o.getString("orgLevel1"));
            }
            if(!StringTools.isNullOrBlank(o.getString("orgLevel2"))){
                excelData.setOrgLevel2(o.getString("orgLevel2"));
            }
            if(!StringTools.isNullOrBlank(o.getString("orgLevel3"))){
                excelData.setOrgLevel3(o.getString("orgLevel3"));
            }

            if(o.getIntValue("prizeLevel")==1){
                excelData.setPrizeLevel("一等奖");
            }
            if(o.getIntValue("prizeLevel")==2){
                excelData.setPrizeLevel("二等奖");
            }
            if(o.getIntValue("prizeLevel")==3){
                excelData.setPrizeLevel("三等奖");
            }
            if(o.getIntValue("prizeLevel")==4){
                excelData.setPrizeLevel("四等奖");
            }
            if(o.getIntValue("prizeLevel")==5){
                excelData.setPrizeLevel("五等奖");
            }
            if(o.getIntValue("prizeLevel")==6){
                excelData.setPrizeLevel("六等奖");
            }
            if(o.getIntValue("prizeLevel")==7){
                excelData.setPrizeLevel("七等奖");
            }
            if(o.getIntValue("prizeLevel")==8){
                excelData.setPrizeLevel("八等奖");
            }
            if(o.getIntValue("prizeLevel")==9){
                excelData.setPrizeLevel("九等奖");
            }
            if(o.getIntValue("prizeLevel")==0){
                excelData.setPrizeLevel("谢谢惠顾");
            }
            if(o.getIntValue("status")==1){
                excelData.setStatus("未使用");
            }
            if(o.getIntValue("status")==2){
                excelData.setStatus("已删除");
            }
            if(o.getIntValue("status")==3){
                excelData.setStatus("已使用");
            }
            excelData.setCreateBy(o.getIntValue("createBy"));
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public JSONObject batchDelete(List<Integer> ids, Long createBy, Integer impId) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try {
            Boolean res = impActivityWhitelistMapper.isContainUsedWhitelist(ids,createBy,impId);
            if(!res){
                throw new RuntimeException("仅支持删除未使用的白名单,请重新选择");
            }
            impActivityWhitelistMapper.batchDelete(ids,createBy,impId);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject findOneByImpIdAndCodeStatus(long impId, String code,long status) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            ImpActivityWhitelist whitelist = impActivityWhitelistMapper.findOneByImpIdAndCodeStatus(impId,code,status);
            if(whitelist==null){
                throw new RuntimeException("白名单信息不存在");
            }
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(whitelist);
            obj.put("data",json);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public VmpInvActivity checkInvitationActivityById(long activityId) throws Exception {
        // 1. 查询活动信息
        VmpInvActivity activity = invitationMapper.getActivityById(activityId);
        if (activity == null) {
            throw new Exception("活动不存在");
        }

        // 2. 活动状态校验
        if (activity.getIsDel() != null && activity.getIsDel() == 1) {
            throw new Exception("活动已删除");
        }

        // 3. 活动时间校验
        java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
        if (activity.getEndTime() != null && now.after(activity.getEndTime())) {
            throw new Exception("活动已结束");
        }

        // 4. 是否开启白名单登录
        if (activity.getLoginWhitelistSwitch() == null && activity.getLoginWhitelistSwitch() != 1) {
            throw new Exception("当前活动未开启白名单登陆");
        }
        return activity;
    }

    @Override
    public void checkInvitationUserWhitelist(Long activityId, InvitationUserInfoForOrderVo info) throws Exception {
        VmpInvActivity activity = invitationMapper.getActivityById(activityId);
        String loginForm = activity.getLoginForm();
        if (!StringTools.isNullOrBlank(loginForm)) {
            // 解析login_form配置
            JSONArray formArray = JSON.parseArray(loginForm);

            // 收集表单数据，按params_name存储
            Map<String, String> formData = new HashMap<>();
            if (info != null) {
                formData.put("name", info.getName());
                formData.put("phone_no", info.getPhoneNo());
                formData.put("verification_code", info.getVerificationCode());
                formData.put("id_card_no", info.getIdCardNo());
                formData.put("numeric_word", info.getNumericWord());
                formData.put("string_word", info.getStringWord());
                formData.put("organization_name", info.getOrganizationName());
            }

            // 必填字段校验
            for (int i = 0; i < formArray.size(); i++) {
                JSONObject formItem = formArray.getJSONObject(i);
                String paramsName = formItem.getString("params_name");
                Integer requiredSwitch = formItem.getInteger("required_switch");
                Integer chooseSwitch = formItem.getInteger("choose_switch");

                if (chooseSwitch !=null && chooseSwitch == 1 && requiredSwitch != null && requiredSwitch == 1) {
                    // 必填字段
                    String value = formData.get(paramsName);
                    if (StringTools.isNullOrBlank(value)) {
                        String formName = formItem.getString("form_name");
                        throw new Exception(formName + "为必填项");
                    }
                }
            }

            //机构信息查询,活动关联的顶级机构
            Long topDeptId = activity.getTopDeptId();
            if(formData.get("organization_name")!=null){
                String orgName = formData.get("organization_name");
                SysDeptEntity entity = sysDeptService.checkDeptExistByNameAndTopId(topDeptId,orgName);
                if(entity==null){
                    throw new Exception("机构不存在");
                }
            }

            // 7. 唯一校验ID不能为空,不能已存在
            for (int i = 0; i < formArray.size(); i++) {
                JSONObject formItem = formArray.getJSONObject(i);
                String paramsName = formItem.getString("params_name");
                Integer onlySwitch = formItem.getInteger("only_switch");
                Integer requiredSwitch = formItem.getInteger("required_switch");
                if (requiredSwitch != null && requiredSwitch == 1 && onlySwitch != null && onlySwitch == 1) {
                    // only_switch为1的字段作为用户唯一标识
                    String value = formData.get(paramsName);
                    if (StringTools.isNullOrBlank(value)) {
                        throw new Exception(paramsName + "不能为空");
                    }
                    ImpActivityWhitelist whitelist = null;
                    switch (paramsName){
                        case "salesman_mobile":
                            //查看是否已存在该用户唯一标识
                            whitelist = impActivityWhitelistMapper.findListByMultipleConditions(activityId,null,null,null,null,value,null);
                            if(whitelist!=null){
                                throw new Exception(paramsName + "已存在");
                            }
                            break;
                        case "id_card_no":
                            //查看是否已存在该用户唯一标识
                            whitelist = impActivityWhitelistMapper.findListByMultipleConditions(activityId,null,value,null,null,null,null);
                            if(whitelist!=null){
                                throw new Exception(paramsName + "已存在");
                            }
                            break;
                        case "numeric_word":
                            //查看是否已存在该用户唯一标识
                            whitelist = impActivityWhitelistMapper.findListByMultipleConditions(activityId,null,null,null,value,null,null);
                            if(whitelist!=null){
                                String formName = formItem.getString("form_name");
                                throw new Exception(formName + ":" + value + "已存在");
                            }
                            break;
                    }
                }
            }
        }
    }
}
