package com.vmp.bms.modules.xbox.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.common.utils.Result;
import com.vmp.bms.common.utils.StringTools;
import com.vmp.bms.modules.xbox.dto.AgentIntegralReportSearchDTO;
import com.vmp.bms.modules.xbox.dto.LogSearchDTO;
import com.vmp.bms.modules.xbox.dto.XboxReportSearchDTO;
import com.vmp.bms.modules.xbox.service.XboxService;
import com.vmp.bms.modules.xbox.vo.VisitReportSearchDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/imp/xbox")
@Api(tags = "盲盒报表,rms")
public class XboxReportController {
    private final XboxService xboxService;
    public XboxReportController(XboxService xboxService) {
        this.xboxService = xboxService;
    }

    @ApiOperation("代理人:数据明细")
    @RequestMapping(method = RequestMethod.GET, value = {"/agent/list"})
    public Result<JSONObject> leaderList(@RequestParam(name = "agentNames", required = false) String orgNames,
                                         @RequestParam(name = "activityId") Integer activityId,
                                         @RequestParam(name = "export", required = false) Boolean export,
                                         @RequestParam("roleImpId") int roleImpId,
                                         @RequestParam("pageSize") int pageSize,
                                         @RequestParam("pageIndex") int pageIndex, HttpServletResponse response) {
        try {
            // 1. 参数封装
            XboxReportSearchDTO req = new XboxReportSearchDTO();
            req.setRoleImpId(roleImpId);
            req.setOrgNames(orgNames);
            req.setActivityId(activityId);
            req.setExport(export != null && export);
            req.setPageSize(pageSize <= 0 ? 10 : pageSize);
            req.setPageIndex(pageIndex <= 0 ? 1 : pageIndex);

            // 2. 调用业务逻辑
            JSONObject result = xboxService.getAgentListLogic(req);

            if (!"00000".equals(result.getString("code"))) {
                return new Result<JSONObject>().error(result.getString("msg"));
            }

            return new Result<JSONObject>().ok(result);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
    @ApiOperation("盲盒:数据明细")
    @RequestMapping(method = RequestMethod.GET, value = {"/order/list"})
    public Result<JSONObject> xboxList(@RequestParam(name = "agentNames", required = false) String orgNames,
                                         @RequestParam(name = "activityId") Integer activityId,
                                         @RequestParam(name = "startTime", required = false) String startTime,
                                         @RequestParam(name = "endTime", required = false) String endTime,
                                         @RequestParam(name = "export", required = false) Boolean export,
                                         @RequestParam("roleImpId") int roleImpId,
                                         @RequestParam("pageSize") int pageSize,
                                         @RequestParam("pageIndex") int pageIndex, HttpServletResponse response) {
        try {
            // 1. 参数封装
            XboxReportSearchDTO req = new XboxReportSearchDTO();
            req.setRoleImpId(roleImpId);
            req.setOrgNames(orgNames);
            req.setActivityId(activityId);
            req.setExport(export != null && export);
            req.setStartTime(startTime);
            req.setEndTime(endTime);
            req.setPageSize(pageSize <= 0 ? 10 : pageSize);
            req.setPageIndex(pageIndex <= 0 ? 1 : pageIndex);

            // 2. 调用业务逻辑
            JSONObject result = xboxService.getOrderListLogic(req);

            if (!"00000".equals(result.getString("code"))) {
                return new Result<JSONObject>().error(result.getString("msg"));
            }

            return new Result<JSONObject>().ok(result);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }

    @ApiOperation("机构:数据明细")
    @RequestMapping(method = RequestMethod.GET, value = {"/org/list"})
    public Result<JSONObject> orgList(@RequestParam(name = "agentNames", required = false) String orgNames,
                                       @RequestParam(name = "activityId") Integer activityId,
                                       @RequestParam(name = "export", required = false) Boolean export,
                                       @RequestParam("roleImpId") int roleImpId,
                                       @RequestParam("pageSize") int pageSize,
                                       @RequestParam("pageIndex") int pageIndex, HttpServletResponse response) {
        try {
            // 1. 参数封装
            XboxReportSearchDTO req = new XboxReportSearchDTO();
            req.setRoleImpId(roleImpId);
            req.setOrgNames(orgNames);
            req.setActivityId(activityId);
            req.setExport(export != null && export);
            req.setPageSize(pageSize <= 0 ? 10 : pageSize);
            req.setPageIndex(pageIndex <= 0 ? 1 : pageIndex);

            // 2. 调用业务逻辑
            JSONObject result = xboxService.getOrgListLogic(req);

            if (!"00000".equals(result.getString("code"))) {
                return new Result<JSONObject>().error(result.getString("msg"));
            }

            return new Result<JSONObject>().ok(result);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }

    @ApiOperation("下载列表")
    @RequestMapping(method = RequestMethod.GET,value = {"/download/list"})
    public Result<JSONObject> codeList(@RequestParam(name = "params", required = false) String params,
                                  @RequestParam(name = "status", required = false) Integer status,
                                  @RequestParam(name = "startTime", required = false) String startTime,
                                  @RequestParam(name = "endTime", required = false) String endTime,
                                  @RequestParam(name = "fileType", required = false) Integer fileType,
                                  @RequestParam(name = "reportType", required = false) Integer reportType,
                                  @RequestParam("pageSize") int pageSize,
                                  @RequestParam("pageIndex") int pageIndex,
                                  @RequestParam(name = "impId") Integer impId){
        JSONObject obj = new JSONObject();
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
            if(impId!=null){
                data.setImpId(impId);
            }
            if(fileType!=null){
                data.setFileType(fileType);
            }
            if(reportType!=null){
                data.setReportType(reportType);
            }
            data.setPageIndex(pageIndex);
            data.setPageSize(pageSize);
            List<Long> longList = Arrays.asList(0L,1L, 2L);
            if(!StringTools.isLongInList(longList,status)){
                throw new Exception("状态值非法!");
            }
            JSONObject o = xboxService.downloadLogList(data);
            if(!o.getString("code").equals("00000")){
                throw new RuntimeException(o.getString("msg"));
            } else {
                JSONObject res = o.getJSONObject("data");
                obj.put("pages",res.getIntValue("pages"));
                obj.put("total",res.getIntValue("total"));
                obj.put("pageSize",res.getIntValue("pageSize"));
                obj.put("pageNum",res.getIntValue("pageNum"));
                obj.put("data",res.getJSONArray("data"));
            }
            return new Result<JSONObject>().ok(obj);
        } catch (Exception e){
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
    @GetMapping("list")
    @ApiOperation("根据活动id查奖项名称")
    public Result<JSONArray> productList(@RequestParam("activityId") int xboxId){
        try{
            JSONObject data = xboxService.xboxProductList(xboxId);
            JSONArray obj = data.getJSONArray("data");
            return new Result<JSONArray>().ok(obj);
        }catch (Exception e){
            return new Result<JSONArray>().error(201,e.getMessage());
        }
    }

    @ApiOperation("代理人积分报表:数据明细")
    @RequestMapping(method = RequestMethod.GET, value = {"/agent/integral/report"})
    public Result<JSONObject> getAgentIntegralReport(
            @RequestParam(name = "agentNames", required = false) String orgNames,
            @RequestParam(name = "salesmanName", required = false) String salesmanName,
            @RequestParam(name = "activityId") Long activityId,
            @RequestParam("roleImpId") int roleImpId,
            @RequestParam("pageSize") int pageSize,
            @RequestParam("pageIndex") int pageIndex,
            @RequestParam(name = "export", required = false) Boolean export) {
        try {
            // 封装参数
            AgentIntegralReportSearchDTO req = new AgentIntegralReportSearchDTO();
            req.setActivityId(activityId.intValue());
            req.setSalesmanName(salesmanName);
            req.setRoleImpId(roleImpId);
            req.setOrgNames(orgNames);
            req.setExport(export != null && export);
            req.setPageSize(pageSize <= 0 ? 10 : pageSize);
            req.setPageIndex(pageIndex <= 0 ? 1 : pageIndex);

            // 核心逻辑交给 Service 处理
            JSONObject result = xboxService.getAgentIntegralReportLogic(req);

            if (!"00000".equals(result.getString("code"))) {
                return new Result<JSONObject>().error(result.getString("msg"));
            }

            return new Result<JSONObject>().ok(result);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }

    @ApiOperation("拜访记录报表:数据明细")
    @RequestMapping(method = RequestMethod.GET, value = {"/visit/record/report"})
    public Result<JSONObject> getVisitRecordReport(
            @RequestParam(name = "agentNames", required = false) String orgNames,
            @RequestParam(name = "salesmanName", required = false) String salesmanName,
            @RequestParam(name = "customerMobile", required = false) String customerMobile,
            @RequestParam(name = "startTime", required = false) String startTime,
            @RequestParam(name = "endTime", required = false) String endTime,
            @RequestParam(name = "activityId") Long activityId,
            @RequestParam("roleImpId") int roleImpId,
            @RequestParam("pageSize") int pageSize,
            @RequestParam("pageIndex") int pageIndex,
            @RequestParam(name = "export", required = false) Boolean export) {
        try {
            VisitReportSearchDTO req = new VisitReportSearchDTO();
            req.setOrgNames(orgNames);
            req.setSalesmanName(salesmanName);
            req.setCustomerMobile(customerMobile);
            req.setStartTime(startTime);
            req.setEndTime(endTime);
            req.setActivityId(activityId.intValue());
            req.setRoleImpId(roleImpId);
            req.setPageSize(pageSize <= 0 ? 10 : pageSize);
            req.setPageIndex(pageIndex <= 0 ? 1 : pageIndex);
            req.setExport(export != null && export);

            JSONObject result = xboxService.getVisitRecordReportLogic(req);

            if (!"00000".equals(result.getString("code"))) {
                return new Result<JSONObject>().error(result.getString("msg"));
            }
            return new Result<JSONObject>().ok(result);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
}
