package com.vmp.bms.modules.code.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.vmp.bms.modules.admin.mapper.ImpActivityBackendConfigurationMapper;
import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfiguration;
import com.vmp.bms.modules.code.dto.CodeAddDTO;
import com.vmp.bms.modules.code.dto.CodeListDownloadDTO;
import com.vmp.bms.modules.code.dto.CodeSearchDTO;
import com.vmp.bms.modules.code.dto.LogSearchDTO;
import com.vmp.bms.modules.code.mapper.ImpActivityCodeMapper;
import com.vmp.bms.modules.code.mapper.ImpActivityDownloadLogMapper;
import com.vmp.bms.modules.code.pojo.ImpActivityCode;
import com.vmp.bms.modules.code.pojo.ImpActivityDownloadLog;
import com.vmp.bms.modules.code.service.CodeService;
import com.vmp.bms.modules.report.mapper.ImpGennumberMapper;
import com.vmp.bms.utils.*;
import com.vmp.bms.utils.report.ReportProcedureDTO;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class CodeServiceImpl implements CodeService {
    private final ImpActivityCodeMapper impActivityCodeMapper;
    private final ImpGennumberMapper gennumberMapper;
    private final OssServiceUtils ossService;
    private final Environment environment;
    private final ImpActivityDownloadLogMapper downloadLogMapper;
    private final ImpActivityBackendConfigurationMapper configurationMapper;

    public CodeServiceImpl(ImpActivityCodeMapper impActivityCodeMapper, ImpGennumberMapper gennumberMapper, OssServiceUtils ossService, Environment environment, ImpActivityDownloadLogMapper downloadLogMapper, ImpActivityBackendConfigurationMapper configurationMapper) {
        this.impActivityCodeMapper = impActivityCodeMapper;
        this.gennumberMapper = gennumberMapper;
        this.ossService = ossService;
        this.environment = environment;
        this.downloadLogMapper = downloadLogMapper;
        this.configurationMapper = configurationMapper;
    }

    @Override
    public JSONObject batchInsertCode(CodeAddDTO code) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            //按数量组织券码表数据
            List<ImpActivityCode> list = new ArrayList<>();
            CustomSnowflakeIdGenerator codeGenerator = new CustomSnowflakeIdGenerator();
            ReportProcedureDTO o = gennumberMapper.processStringProcedure("code");
            String no = o.getSerialno();
            for(int i=0;i<code.getNum();i++){
                ImpActivityCode c = new ImpActivityCode();
                if(!StringTools.isNullOrBlank(no)){
                    c.setNo(no);
                }
                c.setImpId(code.getImpId());
                //生成券码
                String codeStr = codeGenerator.getRandomStr(8);
                c.setCode(codeStr);
                c.setStatus(1);
                c.setCreateBy(code.getCreateBy());
                list.add(c);
            }
            impActivityCodeMapper.batchInsertCode(list);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject batchDelete(List<Integer> ids, Integer createBy, Integer impId) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try {
            Boolean res = impActivityCodeMapper.isContainUsedCode(ids,createBy,impId);
            if(!res){
                throw new RuntimeException("仅支持删除未使用的券码,请重新选择");
            }
            impActivityCodeMapper.batchDelete(ids,createBy,impId);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject codeList(CodeSearchDTO codeSearchDTO) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try {
            int pageIndex,pageSize;
            if(codeSearchDTO.getPageIndex()<=0){
                pageIndex = 1;
            } else {
                pageIndex = codeSearchDTO.getPageIndex();
            }
            if(codeSearchDTO.getPageSize()<=0){
                pageSize = 10;
            } else {
                pageSize = codeSearchDTO.getPageSize();
            }
            Integer userId = codeSearchDTO.getCreateUserId();
            String json;
            if(codeSearchDTO.getExport()!=null&&codeSearchDTO.getExport()){
                List<ImpActivityCode> lists = impActivityCodeMapper.codeList(codeSearchDTO.getCode(), codeSearchDTO.getStartTime(), codeSearchDTO.getEndTime(),codeSearchDTO.getStatus(), codeSearchDTO.getImpId(),userId);
                ObjectMapper objectMapper = new ObjectMapper();
                json = objectMapper.writeValueAsString(lists);
            } else {
                PageHelper.startPage(pageIndex,pageSize);
                List<ImpActivityCode> lists = impActivityCodeMapper.codeList(codeSearchDTO.getCode(), codeSearchDTO.getStartTime(), codeSearchDTO.getEndTime(),codeSearchDTO.getStatus(), codeSearchDTO.getImpId(),userId);
                ObjectMapper objectMapper = new ObjectMapper();
                json = objectMapper.writeValueAsString(lists);
                PageInfo<ImpActivityCode> list = new PageInfo<>(lists);
                // 将 POJO 对象转换为 JSON 字符串
                obj.put("pages",list.getPages());
                obj.put("total",list.getTotal());
                obj.put("pageSize",list.getPageSize());
                obj.put("pageNum",list.getPageNum());
            }
            long impIdLong = codeSearchDTO.getImpId();
            String rq = "";
            ImpActivityBackendConfiguration main = configurationMapper.findOneById(impIdLong);
            if(main!=null&&!StringTools.isNullOrBlank(main.getRq())){
                rq = main.getRq();
            }
            // 将 JSON 字符串转换为 JSON 数组
            JSONArray jsonArray = JSON.parseArray(json);
            for (int i=0;i<jsonArray.size();i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                if (object.getLong("useTime") != null) {
                    long useTime = object.getLong("useTime");
                    String useTimeStr = TimeTool.timestampToString(useTime, "");
                    object.put("useTime", useTimeStr);
                }
                if (object.getLong("updateTime") != null) {
                    long updateTime = object.getLong("updateTime");
                    String updateTimeStr = TimeTool.timestampToString(updateTime, "");
                    object.put("updateTime", updateTimeStr);
                }
                if (object.getLong("createTime") != null) {
                    long createTime = object.getLong("createTime");
                    String createTimeStr = TimeTool.timestampToString(createTime, "");
                    object.put("createTime", createTimeStr);
                }
                if(!StringTools.isNullOrBlank(object.getString("code"))){
                    String path = environment.getProperty("team-up-h5.code-url");
                    String impId = object.getString("impId");
                    object.put("url",path+object.getString("code")+"&activity_type=11&activity_id="+impId+"&rq="+rq);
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
    public JSONObject uploadFile(InputStream inputStream) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        OssServiceUtils ossService = new OssServiceUtils();
        JSONObject o = ossService.uploadFileStream(inputStream);
        if (o != null) {
            obj.put("data",o);
        } else {
            obj.put("code","B0001");
            obj.put("msg","上传失败");
        }
        return obj;
    }

    @Override
    public List<CodeListDownloadDTO> codeListDownload(JSONArray arr) {
        List<CodeListDownloadDTO> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            CodeListDownloadDTO excelData = new CodeListDownloadDTO();
            JSONObject o = arr.getJSONObject(i);
            excelData.setId(Math.toIntExact(o.getLong("id")));
            if(!StringTools.isNullOrBlank(o.getString("code"))){
                excelData.setCode(o.getString("code"));
            }
            if(o.getIntValue("status")==1){
                excelData.setStatus("未使用");
            }
            if(o.getIntValue("status")==2){
                excelData.setStatus("已使用");
            }
            if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                excelData.setCreateTime(o.getString("createTime"));
            }
            if(!StringTools.isNullOrBlank(o.getString("impUserPhone"))){
                excelData.setImpUserPhone(o.getString("impUserPhone"));
            }
            if(!StringTools.isNullOrBlank(o.getString("useTime"))){
                excelData.setUseTime(o.getString("useTime"));
            }
            excelData.setImpUserId((int) o.getLongValue("impUserId"));
            if(!StringTools.isNullOrBlank(o.getString("url"))){
                excelData.setUrl(o.getString("url"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public JSONObject addDownloadLog(ImpActivityDownloadLog log) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try {
            downloadLogMapper.add(log);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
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
            JSONObject data = PageUtils.getPageResult(pageIndex,pageSize,()->downloadLogMapper.logList(logSearchDTO.getParams(), logSearchDTO.getStartTime(), logSearchDTO.getEndTime(), logSearchDTO.getStatus(), logSearchDTO.getFileType(), logSearchDTO.getReportType(), logSearchDTO.getImpId(), logSearchDTO.getUserId()));
            JSONArray jsonArray = data.getJSONArray("data");
            for (int i=0;i<jsonArray.size();i++) {
                JSONObject object = jsonArray.getJSONObject(i);
                if (object.getLong("createdTime") != null) {
                    long createTime = object.getLong("createdTime");
                    String createTimeStr = TimeTool.timestampToString(createTime, "");
                    object.put("createdTime", createTimeStr);
                }
            }
            // 将 POJO 对象转换为 JSON 字符串
            obj.put("pages",data.getInteger("pages"));
            obj.put("total",data.getInteger("total"));
            obj.put("pageSize",data.getInteger("pageSize"));
            obj.put("pageNum",data.getInteger("pageNum"));
            obj.put("data",jsonArray);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }
}
