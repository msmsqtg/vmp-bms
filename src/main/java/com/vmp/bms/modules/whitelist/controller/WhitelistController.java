package com.vmp.bms.modules.whitelist.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.integral.third.grpc.common.GetStoreIdByRqReq;
import com.integral.third.grpc.common.GetStoreIdByRqResp;
import com.integral.third.grpc.common.commonGrpc;
import com.vmp.bms.modules.code.pojo.ImpActivityDownloadLog;
import com.vmp.bms.modules.code.service.CodeService;
import com.vmp.bms.modules.whitelist.dto.*;
import com.vmp.bms.modules.whitelist.service.WhitelistService;
import com.vmp.bms.security.user.SecurityUser;
import com.vmp.bms.utils.ResultDTO;
import com.vmp.bms.utils.ResultInfoDTO;
import com.vmp.bms.utils.ResultListDTO;
import com.vmp.bms.utils.StringTools;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Api(tags = "白名单管理,code")
@RestController
public class WhitelistController {
    private final WhitelistService whitelistService;
    private final CodeService codeService;

    @GrpcClient("groupbuy-common-rpc")
    commonGrpc.commonBlockingStub commonBlockingStub;

    private static Logger logger = LoggerFactory.getLogger(WhitelistController.class);

    public WhitelistController(WhitelistService whitelistService, CodeService codeService) {
        this.whitelistService = whitelistService;
        this.codeService = codeService;
    }

    @ApiOperation("白名单导入")
    @RequestMapping(method = RequestMethod.POST, value = {"/whitelist/import"})
    public ResultDTO whitelistImport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "impId", required = false) Integer impId,
            @RequestHeader(value = "createUserId",required = false) String createUserId,
            @RequestHeader(value = "rq", required = false) String rq,
            @RequestParam(value = "type", required = false, defaultValue = "1") Integer type
    ) {
        ResultDTO resultDTO = new ResultDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");

        if (file.isEmpty()) {
            throw new RuntimeException("文件为空");
        }

        if (type != null && type != 1 && type != 2 && type != 3) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg("参数错误：type 合法值仅为 1 或 2");
            return resultDTO;
        }
        logger.info("type:{},rq:{}",type,rq);

        if (type == 1) {
            if (impId == null) {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数错误：当 type 为 1 时，impId 必填");
                return resultDTO;
            }
        } else if (type == 2) {
            if (StringTools.isNullOrBlank(rq)) {
                throw new RuntimeException("参数错误：当 type 为 2 时，Header 中的 rq 不能为空");
            }
            GetStoreIdByRqReq req = GetStoreIdByRqReq.newBuilder().setRq(rq).build();
            GetStoreIdByRqResp res = commonBlockingStub.getStoreIdByRq(req);
            logger.info("rpc{}",res.getCode());

            if (!res.getCode().equals("00000")) {
                throw new RuntimeException("获取店铺信息失败: " + res.getMsg());
            }

            if (res.hasData()) {
                impId = Math.toIntExact(res.getData().getStoreId());
            } else {
                throw new RuntimeException("未查询到对应的店铺数据");
            }
        } else if(type == 3) {
            createUserId = String.valueOf(SecurityUser.getUser().getId());
            if (impId == null) {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数错误：当 type 为 3 时，impId 必填");
                return resultDTO;
            }
        }
        logger.info("impId:{}",impId);

        try (InputStream inputStream = file.getInputStream()) {
            JSONObject obj = whitelistService.importWhitelist(impId, Long.parseLong(createUserId), inputStream, type);

            if (!"00000".equals(obj.getString("code"))) {
                throw new RuntimeException(obj.getString("msg"));
            }

            JSONArray jsonArray = obj.getJSONArray("data");
            resultDTO.setData(jsonArray);

        } catch (IOException | RuntimeException e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg("系统内部错误");
        }
        return resultDTO;
    }
    @ApiOperation("白名单列表")
    @RequestMapping(method = RequestMethod.GET,value = {"/whitelist/record/list"})
    public ResultListDTO whitelistRecordList(@RequestParam(name = "code", required = false) String code,
                                             @RequestParam(name = "impId") Integer impId,
                                             @RequestParam(name = "status", required = false) Integer status,
                                             @RequestParam(name = "startTime", required = false) String startTime,
                                             @RequestParam(name = "endTime", required = false) String endTime,
                                             @RequestParam(name = "export", required = false) Boolean export,
                                             @RequestParam(value = "pageSize",required = false) Integer pageSize,
                                             @RequestParam(value = "pageIndex",required = false) Integer pageIndex,
                                             @RequestParam(value = "salesmanMobile", required = false) String salesmanMobile,
                                             @RequestParam(value = "salesmanName", required = false) String salesmanName,
                                             @RequestParam(name = "type", required = false,defaultValue = "1") Integer type,
                                             @RequestHeader(value = "rq", required = false) String rq,
                                             HttpServletResponse response){
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            WhitelistRecordListDTO data = new WhitelistRecordListDTO();

            if(!StringTools.isNullOrBlank(code)){
                data.setCode(code);
            }

            if (type == 2){
                if (StringTools.isNullOrBlank(rq)) {
                    throw new RuntimeException("参数错误：当 type 为 2 时，Header 中的 rq 不能为空");
                }

                GetStoreIdByRqReq req = GetStoreIdByRqReq.newBuilder().setRq(rq).build();
                GetStoreIdByRqResp res = commonBlockingStub.getStoreIdByRq(req);
                logger.info("rpc{}",res.getCode());

                if (!res.getCode().equals("00000")) {
                    throw new RuntimeException("获取店铺信息失败: " + res.getMsg());
                }

                if (res.hasData()) {
                    impId = Math.toIntExact(res.getData().getStoreId());
                } else {
                    throw new RuntimeException("未查询到对应的店铺数据");
                }
            }

            data.setImpId(impId);

            if(!StringTools.isNullOrBlank(startTime)){
                data.setStartTime(startTime);
            }

            if(!StringTools.isNullOrBlank(endTime)){
                data.setEndTime(endTime);
            }

            if(!StringTools.isNullOrBlank(salesmanMobile)){
                data.setSalesmanMobile(salesmanMobile);
            }

            if(!StringTools.isNullOrBlank(salesmanName)){
                data.setSalesmanName(salesmanName);
            }

            if(status!=null){
                data.setStatus(status);
            } else {
                status = 0;
            }
            if (pageIndex==null||pageIndex==0){
                pageIndex = 1;
            }
            if (pageSize==null||pageSize<=0){
                pageSize = 10;
            }
            data.setExport(export);
            data.setPageIndex(pageIndex);
            data.setPageSize(pageSize);
            Long userId =  SecurityUser.getUser().getId();
            data.setCreateUserId(userId);

            List<Long> longList = Arrays.asList(0L,1L, 2L, 3L);
            if(!StringTools.isLongInList(longList,status)){
                throw new RuntimeException("状态值非法");
            }
            JSONObject obj = whitelistService.whiteListRecord(data);
            if(!obj.getString("code").equals("00000")){
                throw new RuntimeException(obj.getString("msg"));
            }
            if(export!=null&&export){
                //数据获取
                JSONArray jsonArray = obj.getJSONArray("data");
                //准备导出
                String fileName = URLEncoder.encode("whitelist", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                List<WhitelistRecordDownloadDTO> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = whitelistService.whitelistRecordDownload(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                //导出
                EasyExcel.write(outputStream, WhitelistRecordDownloadDTO.class).sheet("Sheet1").doWrite(excelDataList);
                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                JSONObject res = codeService.uploadFile(inputStream);
                JSONObject url = res.getJSONObject("data");
                JSONArray o = new JSONArray();
                o.add(url);
                resultDTO.setData(o);
                //导出记录表维护
                ObjectMapper objectMapper = new ObjectMapper();
                String params = objectMapper.writeValueAsString(data);
                //下载列表维护
                ImpActivityDownloadLog downloadLog = new ImpActivityDownloadLog();
                downloadLog.setImpId(impId);
                if(!StringTools.isNullOrBlank(url.getString("fileUrl"))){
                    downloadLog.setDownloadUrl(url.getString("fileUrl"));
                }
                if(!StringTools.isNullOrBlank(url.getString("fileName"))){
                    downloadLog.setFileName(url.getString("fileName"));
                }
                downloadLog.setStatus(2);
                downloadLog.setFileType(3);
                downloadLog.setRemark("成功");
                downloadLog.setParams(params);
                JSONObject object = codeService.addDownloadLog(downloadLog);
                if(!object.getString("code").equals("00000")){
                    throw new RuntimeException(object.getString("msg"));
                }
            } else {
                resultDTO.setPages(obj.getIntValue("pages"));
                resultDTO.setTotal(obj.getIntValue("total"));
                resultDTO.setPageSize(obj.getIntValue("pageSize"));
                resultDTO.setPageNum(obj.getIntValue("pageNum"));
                resultDTO.setData(obj.getJSONArray("data"));
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("白名单删除")
    @RequestMapping(method = RequestMethod.POST,value = {"/whitelist/record/delete"})
    public ResultInfoDTO whitelistRecordDelete(
            @RequestHeader(value = "rq", required = false) String rq,
            @RequestBody Optional<WhitelistDeleteDTO> whitelistDeleteDTO){
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            if(whitelistDeleteDTO.isPresent()){
                WhitelistDeleteDTO code = whitelistDeleteDTO.get();
                Long userId =  SecurityUser.getUser().getId();
                code.setCreateBy(userId);
                if(code.getImpId()<=0){
                    throw new RuntimeException("活动id是必填项");
                }
                if(code.getIds().size() <= 0 ){
                    throw new RuntimeException("待删除白名单为空");
                }

                if (code.getType() == 2) {
                    if (StringTools.isNullOrBlank(rq)) {
                        throw new RuntimeException("参数错误：当 type 为 2 时，Header 中的 rq 不能为空");
                    }

                    GetStoreIdByRqReq req = GetStoreIdByRqReq.newBuilder().setRq(rq).build();
                    GetStoreIdByRqResp res = commonBlockingStub.getStoreIdByRq(req);
                    logger.info("rpc{}",res.getCode());

                    if (!res.getCode().equals("00000")) {
                        throw new RuntimeException("获取店铺信息失败: " + res.getMsg());
                    }

                    if (res.hasData()) {
                        Integer impId = Math.toIntExact(res.getData().getStoreId());
                        code.setImpId(impId);
                    } else {
                        throw new RuntimeException("未查询到对应的店铺数据");
                    }
                }

                JSONObject obj = whitelistService.batchDelete(code.getIds(),userId,code.getImpId());
                if(!obj.getString("code").equals("00000")){
                    throw new RuntimeException(obj.getString("msg"));
                }
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("日志列表")
    @RequestMapping(method = RequestMethod.GET,value = {"/log/list"})
    public ResultListDTO logList(@RequestParam(name = "importNo", required = false) String importNo,
                                  @RequestParam(name = "impId") Integer impId,
                                  @RequestParam(name = "type", required = false,defaultValue = "1") Integer type,
                                  @RequestHeader(value = "rq", required = false) String rq,
                                  @RequestParam("pageSize") int pageSize,
                                  @RequestParam("pageIndex") int pageIndex){
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            //搜索
            LogSearchDTO data = new LogSearchDTO();
            if(!StringTools.isNullOrBlank(importNo)){
                data.setImportNo(importNo);
            }

            if (type == 2){
                if (StringTools.isNullOrBlank(rq)) {
                    throw new RuntimeException("参数错误：当 type 为 2 时，Header 中的 rq 不能为空");
                }

                GetStoreIdByRqReq req = GetStoreIdByRqReq.newBuilder().setRq(rq).build();
                GetStoreIdByRqResp res = commonBlockingStub.getStoreIdByRq(req);
                logger.info("rpc{}",res.getCode());

                if (!res.getCode().equals("00000")) {
                    throw new RuntimeException("获取店铺信息失败: " + res.getMsg());
                }

                if (res.hasData()) {
                    impId = Math.toIntExact(res.getData().getStoreId());
                } else {
                    throw new RuntimeException("未查询到对应的店铺数据");
                }
            }

            if(impId!=null){
                data.setImpId(impId);
            }

            data.setPageIndex(pageIndex);
            data.setPageSize(pageSize);
            JSONObject obj = whitelistService.logList(data);
            if(!obj.getString("code").equals("00000")){
                throw new RuntimeException(obj.getString("msg"));
            }
            resultDTO.setPages(obj.getIntValue("pages"));
            resultDTO.setTotal(obj.getIntValue("total"));
            resultDTO.setPageSize(obj.getIntValue("pageSize"));
            resultDTO.setPageNum(obj.getIntValue("pageNum"));
            resultDTO.setData(obj.getJSONArray("data"));
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }
    @ApiOperation("错误日志列表和导出")
    @RequestMapping(method = RequestMethod.GET,value = {"/log/error/list"})
    public ResultListDTO codeList(@RequestParam(name = "logId") Integer logId,
                                  @RequestParam(name = "export", required = false) Boolean export,
                                  @RequestParam(value = "pageSize",required = false) Integer pageSize,
                                  @RequestParam(value = "pageIndex",required = false) Integer pageIndex,
                                  HttpServletResponse response){
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            //编辑还是新增
            LogErrorSearchDTO data = new LogErrorSearchDTO();
            if(logId!=null){
                data.setLogId(logId);
            }
            if(pageIndex==null||pageIndex<=0){
                pageIndex = 1;
            }
            if(pageSize==null||pageSize<=0){
                pageSize = 10;
            }
            data.setPageIndex(pageIndex);
            data.setPageSize(pageSize);
            data.setExport(export);
            JSONObject obj = whitelistService.logErrorList(data);
            if(export !=null && export){
                //数据获取
                JSONArray jsonArray = obj.getJSONArray("data");
                //准备导出
                String fileName = URLEncoder.encode("logerror", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                List<LogErrorDownloadDTO> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = whitelistService.logListDownload(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                //导出
                EasyExcel.write(outputStream, LogErrorDownloadDTO.class).sheet("Sheet1").doWrite(excelDataList);
                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                JSONObject res = codeService.uploadFile(inputStream);
                JSONObject url = res.getJSONObject("data");
                JSONArray o = new JSONArray();
                o.add(url);
                //返回数据组织
                resultDTO.setData(o);
            } else {
                if(!obj.getString("code").equals("00000")){
                    throw new RuntimeException(obj.getString("msg"));
                }
                resultDTO.setPages(obj.getIntValue("pages"));
                resultDTO.setTotal(obj.getIntValue("total"));
                resultDTO.setPageSize(obj.getIntValue("pageSize"));
                resultDTO.setPageNum(obj.getIntValue("pageNum"));
                resultDTO.setData(obj.getJSONArray("data"));
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }
}
