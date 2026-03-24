package com.vmp.bms.modules.code.controller;

import cn.hutool.core.util.NumberUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.integral.third.grpc.common.GetStoreIdByRqReq;
import com.integral.third.grpc.common.GetStoreIdByRqResp;
import com.integral.third.grpc.common.commonGrpc;
import com.vmp.bms.modules.code.dto.*;
import com.vmp.bms.modules.code.pojo.ImpActivityDownloadLog;
import com.vmp.bms.modules.code.service.CodeService;
import com.vmp.bms.utils.ResultDTO;
import com.vmp.bms.utils.ResultInfoDTO;
import com.vmp.bms.utils.ResultListDTO;
import com.vmp.bms.utils.StringTools;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Api(tags = "券码管理,code")
@RestController
public class CodeController {
    private final CodeService codeService;
    @GrpcClient("groupbuy-common-rpc")
    commonGrpc.commonBlockingStub commonBlockingStub;
    public CodeController(CodeService codeService) {
        this.codeService = codeService;
    }

    @ApiOperation("券码生成")
    @RequestMapping(method = RequestMethod.POST,value = {"/code/add"})
    public ResultDTO codeAdd(@RequestBody Optional<CodeAddDTO> codeAddDTO, @RequestHeader("createUserId") String createUserId){
        ResultDTO resultDTO = new ResultDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        if(codeAddDTO.isPresent()){
            try{
                CodeAddDTO code = codeAddDTO.get();
                Integer userId = Integer.valueOf(createUserId);
                code.setCreateBy(userId);
                if(code.getImpId()<=0){
                    throw new RuntimeException("活动id是必填项");
                }
                if(code.getNum()<=0){
                    throw new RuntimeException("制券数量必须是正整数");
                }
                String num = String.valueOf(code.getNum());
                if(!NumberUtil.isInteger(num)){
                    throw new RuntimeException("制券数量必须是正整数");
                }
                if(code.getNum()>9999){
                    throw new RuntimeException("制券数量超上限,9999");
                }
                JSONObject obj = codeService.batchInsertCode(code);
                if(!obj.getString("code").equals("00000")){
                    throw new RuntimeException(obj.getString("msg"));
                }
            }catch (Exception e){
                resultDTO.setCode("B0002");
                resultDTO.setMsg(e.getMessage());
            }
        } else {
            resultDTO.setCode("B0001");
            resultDTO.setMsg("参数为空");
        }
        return resultDTO;
    }

    @ApiOperation("券码删除")
    @RequestMapping(method = RequestMethod.POST,value = {"/code/update"})
    public ResultInfoDTO codeUpdate(@RequestBody Optional<CodeUpdateDTO> codeUpdateDTO, @RequestHeader("createUserId") String createUserId){
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            if(codeUpdateDTO.isPresent()){
                CodeUpdateDTO code = codeUpdateDTO.get();
                Integer userId = Integer.valueOf(createUserId);
                code.setCreateBy(userId);
                if(code.getImpId()<=0){
                    throw new RuntimeException("活动id是必填项");
                }
                if(code.getIds().size() <= 0 ){
                    throw new RuntimeException("待删除券码为空");
                }
                JSONObject obj = codeService.batchDelete(code.getIds(),userId,code.getImpId());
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

    @ApiOperation("券码列表")
    @RequestMapping(method = RequestMethod.GET,value = {"/code/list"})
    public ResultListDTO codeList(@RequestParam(name = "code", required = false) String code,
                                  @RequestParam(name = "status", required = false) Integer status,
                                  @RequestParam(name = "startTime", required = false) String startTime,
                                  @RequestParam(name = "endTime", required = false) String endTime,
                                  @RequestParam("pageSize") int pageSize,
                                  @RequestParam("pageIndex") int pageIndex,
                                  @RequestParam(name = "impId") Integer impId,
                                  @RequestParam(name = "export", required = false) Boolean export,
                                  @RequestHeader("createUserId") String createUserId, HttpServletResponse response){
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            //编辑还是新增
            CodeSearchDTO data = new CodeSearchDTO();
            if(!StringTools.isNullOrBlank(code)){
                data.setCode(code);
            }
            if(status!=null){
                data.setStatus(status);
            } else {
                status = 0;
            }
            if(!StringTools.isNullOrBlank(startTime)){
                data.setStartTime(startTime);
            }
            if(!StringTools.isNullOrBlank(endTime)){
                data.setEndTime(endTime);
            }
            if(impId!=null){
                data.setImpId(impId);
            }
            data.setPageIndex(pageIndex);
            data.setPageSize(pageSize);
            Integer creator = Integer.valueOf(createUserId);
            data.setCreateUserId(creator);
            data.setExport(export);
            JSONObject obj;
            List<Long> longList = Arrays.asList(0L,1L, 2L);
            if(StringTools.isLongInList(longList,status)){
                obj = codeService.codeList(data);
                if(export !=null && export){
                    //数据获取
                    JSONArray jsonArray = obj.getJSONArray("data");
                    //准备导出
                    String fileName = URLEncoder.encode("ptrz", "UTF-8");
                    String no = StringTools.generate8DigitRandomString();
                    response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                    response.setContentType("application/vnd.ms-excel");
                    List<CodeListDownloadDTO> excelDataList;
                    if(jsonArray!=null&&jsonArray.size()>0){
                        //已处理导出数据
                        excelDataList = codeService.codeListDownload(jsonArray);
                    } else {
                        excelDataList = new ArrayList<>();
                    }

                    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                    //导出
                    EasyExcel.write(outputStream, CodeListDownloadDTO.class).sheet("Sheet1").doWrite(excelDataList);
                    InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                    JSONObject res = codeService.uploadFile(inputStream);
                    JSONObject url = res.getJSONObject("data");
                    JSONArray o = new JSONArray();
                    o.add(url);
                    //返回数据组织
                    resultDTO.setData(o);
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
                    downloadLog.setFileType(2);
                    downloadLog.setRemark("成功");
                    downloadLog.setParams(params);
                    JSONObject object = codeService.addDownloadLog(downloadLog);
                    if(!object.getString("code").equals("00000")){
                        throw new RuntimeException(object.getString("msg"));
                    }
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
            } else if(!StringTools.isLongInList(longList,data.getStatus())) {
                throw new Exception("状态值非法!");
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("券码导出列表")
    @RequestMapping(method = RequestMethod.GET,value = {"/code/download/list"})
    public ResultListDTO codeList(@RequestParam(name = "params", required = false) String params,
                                  @RequestParam(name = "status", required = false) Integer status,
                                  @RequestParam(name = "startTime", required = false) String startTime,
                                  @RequestParam(name = "endTime", required = false) String endTime,
                                  @RequestParam(name = "fileType", required = false) Integer fileType,
                                  @RequestParam(name = "type", required = false,defaultValue = "1") Integer type,
                                  @RequestHeader(value = "rq", required = false) String rq,
                                  @RequestParam(value = "pageSize",required = false) Integer pageSize,
                                  @RequestParam(value = "pageIndex",required = false) Integer pageIndex,
                                  @RequestParam(name = "impId") Integer impId){
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            LogSearchDTO data = new LogSearchDTO();
            if(!StringTools.isNullOrBlank(params)){
                data.setParams(params);
            }
            if(status!=null){
                data.setStatus(status);
            } else {
                status = 0;
            }
            if(!StringTools.isNullOrBlank(startTime)){
                data.setStartTime(startTime);
            }
            if(!StringTools.isNullOrBlank(endTime)){
                data.setEndTime(endTime);
            }

            if (type == 2){
                if (StringTools.isNullOrBlank(rq)) {
                    throw new RuntimeException("参数错误：当 type 为 2 时，Header 中的 rq 不能为空");
                }

                GetStoreIdByRqReq req = GetStoreIdByRqReq.newBuilder().setRq(rq).build();
                GetStoreIdByRqResp res = commonBlockingStub.getStoreIdByRq(req);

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
            if(fileType!=null){
                data.setFileType(fileType);
            }

            if(pageIndex==null||pageIndex<=0){
                pageIndex = 1;
            }

            if(pageSize==null||pageSize<=0){
                pageSize = 10;
            }

            data.setPageIndex(pageIndex);
            data.setPageSize(pageSize);
            JSONObject obj;
            List<Long> longList = Arrays.asList(0L,1L, 2L);
            if(!StringTools.isLongInList(longList,status)){
                throw new Exception("状态值非法!");
            }
            obj = codeService.logList(data);
            if(!obj.getString("code").equals("00000")){
                throw new RuntimeException(obj.getString("msg"));
            }
            resultDTO.setPages(obj.getIntValue("pages"));
            resultDTO.setTotal(obj.getIntValue("total"));
            resultDTO.setPageSize(obj.getIntValue("pageSize"));
            resultDTO.setPageNum(obj.getIntValue("pageNum"));
            resultDTO.setData(obj.getJSONArray("data"));
        } catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }
}
