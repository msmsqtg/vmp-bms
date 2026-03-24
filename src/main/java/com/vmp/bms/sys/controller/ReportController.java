package com.vmp.bms.sys.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imp.micro.service.ums.*;
import com.vmp.bms.common.utils.Result;
import com.vmp.bms.common.utils.StringTools;
import com.vmp.bms.security.user.SecurityUser;
import com.vmp.bms.security.user.UserDetail;
import com.vmp.bms.sys.dto.*;
import com.vmp.bms.sys.dto.walk.WalkingAccountInfoListExportVo;
import com.vmp.bms.sys.dto.walk.WalkingOrderListExportVo;
import com.vmp.bms.sys.dto.walk.WalkingSignInListExportVo;
import com.vmp.bms.sys.entity.SysRoleImp;
import com.vmp.bms.sys.service.ReportService;
import com.vmp.bms.sys.service.SysRoleImpService;
import com.vmp.bms.sys.service.SysRoleUserService;
import com.vmp.bms.sys.service.SysUserService;
import com.vmp.bms.modules.xbox.dto.DownloadLogReqDTO;
import com.vmp.bms.modules.xbox.service.XboxService;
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

/**
 * 报表接口
 *
 * @author Mark xiejn@qq.com
 */
@RestController
@RequestMapping("/imp/activity")
@Api(tags = "报表系统,rms")
public class ReportController {
    @GrpcClient("imp-ums")
    UmsGrpc.UmsBlockingStub umsBlockingStub;
    private final ReportService reportService;
    private final SysRoleUserService sysRoleUserService;
    private final SysRoleImpService sysRoleImpService;
    private final XboxService xboxService;
    public ReportController(ReportService reportService, SysRoleUserService sysRoleUserService, SysUserService userService, SysRoleImpService sysRoleImpService, XboxService xboxService) {
        this.reportService = reportService;
        this.sysRoleUserService = sysRoleUserService;
        this.sysRoleImpService = sysRoleImpService;
        this.xboxService = xboxService;
    }

    @GetMapping("user/imp/list")
    @ApiOperation("用户活动查询")
    public Result<JSONArray> userImpList(){
        try{
            JSONArray obj = null;
            //查用户id
            UserDetail user = SecurityUser.getUser();
            if(user!=null&&user.getId()>0){
                //查角色id
                List<Long> roleIdList = sysRoleUserService.getRoleIdList(user.getId());
                if(roleIdList.size()>0){
                    //查活动id
                    List<SysRoleImp> roleImpIdList = sysRoleImpService.getImpIdList(roleIdList);
                    //查活动名称
                    List<RoleImpDTO> impList = new ArrayList<>();
                    for(SysRoleImp item:roleImpIdList){
                        RoleImpDTO data = new RoleImpDTO();
                        data.setImpType((int) item.getImpType());
                        data.setRoleImpId((int) item.getId());
                        data.setImpId(Math.toIntExact(item.getImpId()));
                        if(item.getImpType() == 1 || item.getImpType() == 2 || item.getImpType() == 4){
                            JSONObject o = reportService.impInfo(item.getImpId());
                            if(o.getString("code").equals("00000")){
                                data.setImpName(o.getString("impName"));
                            }
                        } else if (item.getImpType() == 5) {
                            data.setImpName("商城");
                        } else if (item.getImpType() == 3) {
                            //调接口
                            JSONObject res = xboxService.xboxInfo(item.getImpId());
                            if(!res.getString("code").equals("00000")){
                                throw new Exception(res.getString("msg"));
                            }
                            JSONObject jsonArray = res.getJSONObject("data");
                            if(!StringTools.isNullOrBlank(jsonArray.getString("activityName"))){
                                data.setImpName(jsonArray.getString("activityName"));
                            }
                        }
                        impList.add(data);
                    }
                    String jsonString = JSON.toJSONString(impList);
                    obj = JSON.parseArray(jsonString);
                }
            }
            return new Result<JSONArray>().ok(obj);
        }catch (Exception e){
            return new Result<JSONArray>().error(201,e.getMessage());
        }
    }

    @GetMapping("user/imp/report/list")
    @ApiOperation("活动报表查询")
    public Result<JSONArray> userImpReportList(@RequestParam("roleImpId") int roleImpId){
        try{
            JSONObject o = reportService.impReportList(roleImpId);
            JSONArray obj = o.getJSONArray("data");
            return new Result<JSONArray>().ok(obj);
        }catch (Exception e){
            return new Result<JSONArray>().error(201,e.getMessage());
        }
    }

    @GetMapping("user/imp/org/list")
    @ApiOperation("活动机构查询")
    public Result<JSONObject> userImpOrgList(@RequestParam("roleImpId") int roleImpId){
        try{
            JSONObject o = reportService.roleImpOrgList(roleImpId);
            return new Result<JSONObject>().ok(o.getJSONObject("data"));
        }catch (Exception e){
            return new Result<JSONObject>().error(201,e.getMessage());
        }
    }

    @GetMapping("list")
    @ApiOperation("根据活动类型查列表")
    public Result<JSONArray> activityList(@RequestParam("type") int type, @RequestParam(name="name",required = false) String name){
        try{
           JSONObject data = reportService.impList(type,name);
            JSONArray obj = data.getJSONArray("data");
           return new Result<JSONArray>().ok(obj);
       }catch (Exception e){
            return new Result<JSONArray>().error(201,e.getMessage());
       }
    }
    @GetMapping("report")
    @ApiOperation("根据活动类型查报表类型")
    public Result<JSONArray> activityReport(@RequestParam("type") int type){
        try{
            JSONObject data = reportService.impReport(type);
            JSONArray obj = data.getJSONArray("data");
            return new Result<JSONArray>().ok(obj);
        }catch (Exception e){
            return new Result<JSONArray>().error(201,e.getMessage());
        }
    }
    @GetMapping("org/list")
    @ApiOperation("根据活动ID查机构树形数据,1,2,3,4,5 商城 获取机构ID的方式要换")
    public Result<JSONObject> activityOrgList(@RequestParam("impId") int impId,@RequestParam(value="impType",required = false,defaultValue = "5") int impType){
        try{
            JSONObject data = reportService.impOrgList(impId,impType);
            JSONObject obj = data.getJSONObject("data");
            return new Result<JSONObject>().ok(obj);
        }catch (Exception e){
            return new Result<JSONObject>().error(e.getMessage());
        }
    }

    @ApiOperation("角色报表权限新增和编辑")
    @RequestMapping(method = RequestMethod.POST,value = {"/org/report/create"})
    public Result<String> orgReportAdd(@RequestBody Optional<RoleImpOrgReportDTO> createInfo){
        try{
            JSONObject o;
            if(createInfo.isPresent()){
                RoleImpOrgReportDTO data = createInfo.get();
                if(data.getRoleId()<=0){
                    throw new Exception("角色id是必填项!");
                }
                if(data.getOrgId()==null){
                    throw new Exception("角色活动机构为空!");
                }
                if(data.getReportId()==null){
                    throw new Exception("角色活动报表为空!");
                }
                //角色活动数据
                RoleImpDTO impDTO = new RoleImpDTO();
                impDTO.setImpId((int) data.getImpId());
                impDTO.setRoleImpId((int) data.getRoleImpId());
                impDTO.setImpType(data.getImpType());
                impDTO.setMaskStatus(data.getMaskStatus());
                //活动机构数据
                RoleImpOrgDTO impOrgDTO = new RoleImpOrgDTO();
                impOrgDTO.setOrgId(data.getOrgId());
                impOrgDTO.setImpId(data.getImpId());
                //活动报表数据
                RoleImpReportDTO impReportDTO = new RoleImpReportDTO();
                impReportDTO.setReportId(data.getReportId());
                UserDetail user = SecurityUser.getUser();
                o = reportService.roleImpOrgReportData(user.getId(),data.getRoleId(),impDTO,impOrgDTO,impReportDTO);
                if(!o.getString("code").equals("00000")){
                    throw new Exception(o.getString("msg"));
                }
            } else {
                throw new Exception("参数为空!");
            }
            return new Result<String>().ok("");
        }catch (Exception e){
            return new Result<String>().error(e.getMessage());
        }
    }

    @ApiOperation("角色报表权限删除,物理删除")
    @RequestMapping(method = RequestMethod.POST,value = {"/org/report/delete"})
    public Result<String> orgReportDelete(@RequestBody Optional<RoleImpOrgReportDeleteDTO> deleteInfo){
        try{
            JSONObject o;
            if(deleteInfo.isPresent()){
                RoleImpOrgReportDeleteDTO data = deleteInfo.get();
                if(data.getRoleImpId()<=0){
                    throw new Exception("报表权限id是必填项!");
                }
                //角色活动数据
                RoleImpOrgReportDeleteDTO impDTO = new RoleImpOrgReportDeleteDTO();
                impDTO.setImpId((int) data.getImpId());//列表有活动id
                impDTO.setRoleImpId((int) data.getRoleImpId());//列表有Id
                UserDetail user = SecurityUser.getUser();
                impDTO.setUserId(user.getId());//token获取用户id
                impDTO.setRoleId(data.getRoleId());//列表里有角色id
                o = reportService.roleImpOrgReportDelete(impDTO);
                if(!o.getString("code").equals("00000")){
                    throw new Exception(o.getString("msg"));
                }
            } else {
                throw new Exception("参数为空!");
            }
            return new Result<String>().ok("");
        }catch (Exception e){
            return new Result<String>().error(e.getMessage());
        }
    }

    @GetMapping("role/imp/list")
    @ApiOperation("角色活动列表")
    public Result<JSONObject> activityRoleImpList(@RequestParam("roleId") long roleId, @RequestParam(value = "impType",required = false) Integer impType, @RequestParam(value = "impId",required = false) Integer impId, @RequestParam("pageIndex") int pageIndex, @RequestParam("pageSize") int pageSize){
        try{
            if(impType==null){
                impType = 0;
            }
            if(impId==null){
                impId = 0;
            }
            JSONObject obj = reportService.roleImpList(roleId, (int) impType,impId,pageIndex,pageSize);
            return new Result<JSONObject>().ok(obj);
        }catch (Exception e){
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
    @GetMapping("role/imp/info")
    @ApiOperation("角色报表权限详情")
    public Result<JSONObject> activityRoleImpInfo(@RequestParam("roleId") long roleId,@RequestParam("impId") long impId,@RequestParam("roleImpId") long roleImpId){
        try{
            JSONObject obj = reportService.roleImpInfo(roleId,impId,roleImpId);
            return new Result<JSONObject>().ok(obj);
        }catch (Exception e){
            return new Result<JSONObject>().error(e.getMessage());
        }
    }

    @ApiOperation("报表数据:团长订单列表")
    @RequestMapping(method = RequestMethod.GET, value = {"/leader/list"})
    public Result<JSONObject> leaderList(@RequestParam(name = "nickname", required = false) String nickname,
                                         @RequestParam(name = "phone", required = false) String phone,
                                         @RequestParam(name = "agentCode", required = false) String agentCode,
                                         @RequestParam(name = "agentNames", required = false) String agentNames,
                                         @RequestParam(name = "status", required = false) Integer status,
                                         @RequestParam(name = "orderNo", required = false) String orderNo,
                                         @RequestParam(name = "startTime", required = false) String startTime,
                                         @RequestParam(name = "endTime", required = false) String endTime,
                                         @RequestParam(name = "impId") Integer impId,
                                         @RequestParam(name = "roleImpId") Integer roleImpId,
                                         @RequestParam(name = "export", required = false) Boolean export,
                                         @RequestParam("pageSize") int pageSize,
                                         @RequestParam("pageIndex") int pageIndex, HttpServletResponse response) {
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if (!StringTools.isNullOrBlank(nickname)) {
                req.setNickname(nickname);
            }

            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }

            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }

            if(!StringTools.isNullOrBlank(agentNames)){
                List<String> agentNameList = Arrays.asList(agentNames.split(","));
                req.setAgentOrgNames(agentNameList);
            }

            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            if(export!=null){
                req.setExport(export);
            }
            if(roleImpId!=null){
                req.setRoleImpId(roleImpId);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = reportService.teamUpLeaderList(req);
            if(export !=null && export){
                //准备导出
                String fileName = URLEncoder.encode("ptlb", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                //数据获取
                JSONArray jsonArray = obj.getJSONArray("data");
                List<LeaderListExportVo> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = reportService.roleImpReportList(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                //导出
                EasyExcel.write(response.getOutputStream(), LeaderListExportVo.class).sheet("Sheet1").doWrite(excelDataList);
            }
            return new Result<JSONObject>().ok(obj);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }

    @ApiOperation("报表数据:团长订单详情")
    @RequestMapping(method = RequestMethod.GET, value = {"/leader/detail"})
    public Result<JSONObject> leaderDetail(@RequestParam(name = "orderId") Integer orderId,
                                    @RequestParam("pageSize") int pageSize,
                                    @RequestParam("pageIndex") int pageIndex) {
        try {
            TeamUpOrderDetailBo req = new TeamUpOrderDetailBo();
            req.setOrderId(orderId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = reportService.teamUpLeaderDetail(req);
            return new Result<JSONObject>().ok(obj);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
    @ApiOperation("报表数据:拼团日志")
    @RequestMapping(method = RequestMethod.GET, value = {"/member/list"})
    public Result<JSONObject> memberList(@RequestParam(name = "nickname", required = false) String nickname,
                                                 @RequestParam(name = "phone", required = false) String phone,
                                                 @RequestParam(name = "agentCode", required = false) String agentCode,
                                                 @RequestParam(name = "status", required = false) Integer status,
                                                 @RequestParam(name = "orderNo", required = false) String orderNo,
                                                 @RequestParam(name = "startTime", required = false) String startTime,
                                                 @RequestParam(name = "endTime", required = false) String endTime,
                                                 @RequestParam(name = "agentNames", required = false) String agentNames,
                                                 @RequestParam(name = "impId") Integer impId,
                                                 @RequestParam(name = "impType", required = false) Integer impType,
                                                 @RequestParam(name = "export", required = false) Boolean export,
                                                 @RequestParam(name = "roleImpId") Integer roleImpId,
                                                 @RequestParam("pageSize") int pageSize,
                                                 @RequestParam("pageIndex") int pageIndex,HttpServletResponse response) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if (!StringTools.isNullOrBlank(nickname)) {
                req.setNickname(nickname);
            }

            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }

            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }
            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            if(!StringTools.isNullOrBlank(agentNames)){
                List<String> agentNameList = Arrays.asList(agentNames.split(","));
                req.setAgentOrgNames(agentNameList);
            }
            if(export!=null){
                req.setExport(export);
            }
            if(roleImpId!=null){
                req.setRoleImpId(roleImpId);
            }
            if(impType!=null){
                req.setImpType(impType);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = reportService.teamUpProductType2List(req);
            if(export !=null && export){
                //数据获取
                JSONArray jsonArray = obj.getJSONArray("data");
                //准备导出
                String fileName = URLEncoder.encode("ptrz", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                List<LeaderListExportVo> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = reportService.roleImpReportList(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                //导出
                EasyExcel.write(response.getOutputStream(), LeaderListExportVo.class).sheet("Sheet1").doWrite(excelDataList);
            }
            return new Result<JSONObject>().ok(obj);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
    @ApiOperation("报表数据:奖品列表")
    @RequestMapping(method = RequestMethod.GET, value = {"/product/list"})
    public Result<JSONObject> productList(@RequestParam(name = "productName", required = false) String productName,
                                            @RequestParam(name = "phone", required = false) String phone,
                                            @RequestParam(name = "agentCode", required = false) String agentCode,
                                            @RequestParam(name = "agentNames", required = false) String agentNames,
                                            @RequestParam(name = "status", required = false) Integer status,
                                            @RequestParam(name = "orderNo", required = false) String orderNo,
                                            @RequestParam(name = "startTime", required = false) String startTime,
                                            @RequestParam(name = "endTime", required = false) String endTime,
                                            @RequestParam(name = "impId") Integer impId,
                                            @RequestParam(name = "export", required = false) Boolean export,
                                            @RequestParam(name = "roleImpId") Integer roleImpId,
                                            @RequestParam("pageSize") int pageSize,
                                            @RequestParam("pageIndex") int pageIndex,HttpServletResponse response) {
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if (!StringTools.isNullOrBlank(productName)) {
                req.setProductName(productName);
            }

            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }

            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }
            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            if(!StringTools.isNullOrBlank(agentNames)){
                List<String> agentNameList = Arrays.asList(agentNames.split(","));
                req.setAgentOrgNames(agentNameList);
            }
            if(export!=null){
                req.setExport(export);
            }
            if(roleImpId!=null){
                req.setRoleImpId(roleImpId);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = reportService.teamUpProductList(req);
            if(export !=null && export){
                //数据获取
                JSONArray jsonArray = obj.getJSONArray("data");
                //准备导出
                String fileName = URLEncoder.encode("jplb", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");

                List<LeaderListExportVo> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = reportService.roleImpReportList(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                //导出
                EasyExcel.write(response.getOutputStream(), LeaderListExportVo.class).sheet("Sheet1").doWrite(excelDataList);
            }
            return new Result<JSONObject>().ok(obj);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
    @ApiOperation("健步走-打卡明细")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/user/sign/in/list"})
    public Result<JSONObject> userSignInList(
            @RequestParam("impId") long impId,
            @RequestParam(name = "phone",required = false) String phone,
            @RequestParam(name = "agentCode",required = false) String agentCode,
            @RequestParam(name = "startTime",required = false) String startTime,
            @RequestParam(name = "endTime",required = false) String endTime,
            @RequestParam(name = "accountId",required = false) Integer accountId,
            @RequestParam(name = "roleImpId") Integer roleImpId,
            @RequestParam(name = "agentNames", required = false) String agentNames,
            @RequestParam(name = "export", required = false) Boolean export,
            @RequestParam("pageIndex") Integer pageIndex,
            @RequestParam("pageSize") Integer pageSize, HttpServletResponse response) {
        try {
            JSONObject obj;
            GetUserSignInListReq.Builder req = GetUserSignInListReq.newBuilder();
            req.setImpId(impId);
            if(!StringTools.isNullOrBlank(agentNames)){
                List<String> agentNameList = Arrays.asList(agentNames.split(","));
                req.addAllAgentNames(agentNameList);
            } else {
                List<String> agentNameList = reportService.defaultAgentOrgNames(roleImpId);
                req.addAllAgentNames(agentNameList);
            }
            if(!StringTools.isNullOrBlank(phone)){
                req.setPhone(phone);
            }
            if(!StringTools.isNullOrBlank(agentCode)){
                req.setAgentCode(agentCode);
            }
            if(!StringTools.isNullOrBlank(startTime)){
                req.setStartTime(startTime);
            }
            if(!StringTools.isNullOrBlank(endTime)){
                req.setEndTime(endTime);
            }
            if(pageIndex!=null){
                req.setPageIndex(pageIndex);
            }
            if(pageSize!=null){
                req.setPageSize(pageSize);
            }
            if(accountId!=null){
                req.setAccountId(accountId);
            }
            if(export!=null){
                req.setExport(export);
            }
            GetUserSignInListResp.Builder res = umsBlockingStub.getUserSignInList(req.build()).toBuilder();
            if(res.getCode()!=0){
                throw new RuntimeException(res.getMsg());
            }
            if(export!=null&&export){
                //准备导出
                String fileName = URLEncoder.encode("walkingsignin", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                //数据获取
                String resStr = res.getData();
                obj = JSON.parseObject(resStr);
                JSONArray jsonArray = obj.getJSONArray("data");
                List<WalkingSignInListExportVo> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = reportService.walkingSignInList(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                //导出
                EasyExcel.write(outputStream, WalkingSignInListExportVo.class).sheet("Sheet1").doWrite(excelDataList);
                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                JSONObject result = xboxService.uploadFile(inputStream);
                JSONObject url = result.getJSONObject("data");
                obj.put("url",url);
                //导出记录表维护
                GetUserSignInListReq p = req.build();
                String params = JSON.toJSONString(p);
                //下载列表维护
                DownloadLogReqDTO logReq = new DownloadLogReqDTO();
                if(!StringTools.isNullOrBlank(url.getString("fileUrl"))){
                    logReq.setDownloadUrl(url.getString("fileUrl"));
                }
                if(!StringTools.isNullOrBlank(url.getString("fileName"))){
                    logReq.setFileName(url.getString("fileName"));
                }
                logReq.setImpId((int) impId);
                logReq.setStatus(2);
                logReq.setFileType(5);//健步走
                logReq.setReportType(7);//健步走打卡明细导出
                logReq.setRemark("成功");
                logReq.setParams(params);
                JSONObject logRes = xboxService.addDownloadLogRecord(logReq);
                if(!logRes.getString("code").equals("00000")){
                    throw new RuntimeException(logRes.getString("msg"));
                }
                return new Result<JSONObject>().ok(obj);
            } else {
                String resStr = res.getData();
                obj = JSON.parseObject(resStr);
                return new Result<JSONObject>().ok(obj);
            }
        } catch (RuntimeException e) {
            return new Result<JSONObject>().error(e.getMessage());
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }

    @ApiOperation("健步走-用户账户明细")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/user/account/info/list"})
    public Result<JSONObject> userAccountInfoList(
            @RequestParam("impId") long impId,
            @RequestParam(name = "phone",required = false) String phone,
            @RequestParam(name = "agentCode",required = false) String agentCode,
            @RequestParam(name = "roleImpId") Integer roleImpId,
            @RequestParam(name = "type",required = false) Integer type,
            @RequestParam(name = "agentNames", required = false) String agentNames,
            @RequestParam(name = "export", required = false) Boolean export,
            @RequestParam("pageIndex") Integer pageIndex,
            @RequestParam("pageSize") Integer pageSize, HttpServletResponse response) {
        try {
            JSONObject obj;
            GetUserAccountListReq.Builder req = GetUserAccountListReq.newBuilder();
            req.setImpId(impId);
            if(!StringTools.isNullOrBlank(agentNames)){
                List<String> agentNameList = Arrays.asList(agentNames.split(","));
                req.addAllAgentNames(agentNameList);
            } else {
                List<String> agentNameList = reportService.defaultAgentOrgNames(roleImpId);
                req.addAllAgentNames(agentNameList);
            }
            if(!StringTools.isNullOrBlank(phone)){
                req.setPhone(phone);
            }
            if(!StringTools.isNullOrBlank(agentCode)){
                req.setAgentCode(agentCode);
            }
            if(type!=null){
                req.setType(type);//有type就按累计活力值倒序,默认按id倒序
            }
            if(export!=null){
                req.setExport(export);
            }
            if(pageIndex!=null){
                req.setPageIndex(pageIndex);
            }
            if(pageSize!=null){
                req.setPageSize(pageSize);
            }
            GetUserAccountListResp.Builder res = umsBlockingStub.getUserAccountList(req.build()).toBuilder();
            if(res.getCode()!=0){
                throw new RuntimeException(res.getMsg());
            }

            if(export!=null&&export){
                //准备导出
                String fileName = URLEncoder.encode("walkingaccountinfo", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                //数据获取
                String resStr = res.getData();
                obj = JSON.parseObject(resStr);
                JSONArray jsonArray = obj.getJSONArray("data");
                List<WalkingAccountInfoListExportVo> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = reportService.walkingAccountInfoList(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                //导出
                EasyExcel.write(outputStream, WalkingAccountInfoListExportVo.class).sheet("Sheet1").doWrite(excelDataList);
                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                JSONObject result = xboxService.uploadFile(inputStream);
                JSONObject url = result.getJSONObject("data");
                obj.put("url",url);
                //导出记录表维护
                GetUserAccountListReq p = req.build();
                String params = JSON.toJSONString(p);
                //下载列表维护
                DownloadLogReqDTO logReq = new DownloadLogReqDTO();
                if(!StringTools.isNullOrBlank(url.getString("fileUrl"))){
                    logReq.setDownloadUrl(url.getString("fileUrl"));
                }
                if(!StringTools.isNullOrBlank(url.getString("fileName"))){
                    logReq.setFileName(url.getString("fileName"));
                }
                logReq.setImpId((int) impId);
                logReq.setStatus(2);
                logReq.setFileType(5);//健步走
                logReq.setReportType(8);//健步走用户活力值明细
                logReq.setRemark("成功");
                logReq.setParams(params);
                JSONObject logRes = xboxService.addDownloadLogRecord(logReq);
                if(!logRes.getString("code").equals("00000")){
                    throw new RuntimeException(logRes.getString("msg"));
                }
                return new Result<JSONObject>().ok(obj);
            } else {
                String resStr = res.getData();
                obj = JSON.parseObject(resStr);
                return new Result<JSONObject>().ok(obj);
            }
        } catch (RuntimeException e) {
            return new Result<JSONObject>().error(e.getMessage());
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }

    }

    @ApiOperation("健步走:领取奖品明细")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/order/list/jbz"})
    public Result<JSONObject> teamUpProductType2List(@RequestParam(name = "productName", required = false) String productName,
                                                @RequestParam(name = "nickname", required = false) String nickname,
                                                @RequestParam(name = "phone", required = false) String phone,
                                                @RequestParam(name = "agentCode", required = false) String agentCode,
                                                @RequestParam(name = "status", required = false) Integer status,
                                                @RequestParam(name = "orderNo", required = false) String orderNo,
                                                @RequestParam(name = "startTime", required = false) String startTime,
                                                @RequestParam(name = "writeOffStatus", required = false) Integer writeOffStatus,
                                                @RequestParam(name = "endTime", required = false) String endTime,


                                                @RequestParam(name = "agentNames", required = false) String agentNames,
                                                @RequestParam(name = "impId") Integer impId,
                                                @RequestParam(name = "roleImpId") Integer roleImpId,
                                                @RequestParam(name = "impType", required = false) Integer impType,
                                                @RequestParam(name = "export", required = false) Boolean export,

                                                @RequestParam(name = "productType", required = false) Integer productType,
                                                @RequestParam(name = "exchangeStatus", required = false) Integer exchangeStatus,
                                                @RequestParam(name = "exchangeNo", required = false) String exchangeNo,

                                                @RequestParam("pageSize") int pageSize,
                                                @RequestParam("pageIndex") int pageIndex,HttpServletResponse response) {
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if(!StringTools.isNullOrBlank(agentNames)){
                List<String> agentNameList = Arrays.asList(agentNames.split(","));
                req.setAgentOrgNames(agentNameList);
            } else {
                List<String> agentNameList = reportService.defaultAgentOrgNames(roleImpId);
                req.setAgentOrgNames(agentNameList);
            }
            if(export!=null){
                req.setExport(export);
            }
            if(roleImpId!=null){
                req.setRoleImpId(roleImpId);
            }
            if(impType!=null){
                req.setImpType(impType);
            }

            if (!StringTools.isNullOrBlank(productName)) {
                req.setProductName(productName);
            }

            if (!StringTools.isNullOrBlank(nickname)) {
                req.setNickname(nickname);
            }

            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }

            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }
            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            if(writeOffStatus!=null){
                req.setWriteOffStatus(writeOffStatus);
            }
            if(productType!=null){
                req.setProductType(productType);
            }
            if(exchangeStatus!=null){
                req.setExchangeStatus(exchangeStatus);
            }
            if(!StringTools.isNullOrBlank(exchangeNo)){
                req.setExchangeNo(exchangeNo);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);

            JSONObject obj = reportService.teamUpProductType2List(req);
            if(export !=null && export){
                //准备导出
                String fileName = URLEncoder.encode("walkingaccountinfo", "UTF-8");
                String no = StringTools.generate8DigitRandomString();
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + no + ".xlsx");
                response.setContentType("application/vnd.ms-excel");
                //数据获取
                JSONArray jsonArray = obj.getJSONArray("data");
                List<WalkingOrderListExportVo> excelDataList;
                if(jsonArray!=null&&jsonArray.size()>0){
                    //已处理导出数据
                    excelDataList = reportService.walkingOrderList(jsonArray);
                } else {
                    excelDataList = new ArrayList<>();
                }
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                //导出
                EasyExcel.write(outputStream, WalkingOrderListExportVo.class).sheet("Sheet1").doWrite(excelDataList);
                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                JSONObject result = xboxService.uploadFile(inputStream);
                JSONObject url = result.getJSONObject("data");
                obj.put("url",url);
                //导出记录表维护
                ObjectMapper objectMapper = new ObjectMapper();
                String params = objectMapper.writeValueAsString(req);
                //下载列表维护
                DownloadLogReqDTO logReq = new DownloadLogReqDTO();
                if(!StringTools.isNullOrBlank(url.getString("fileUrl"))){
                    logReq.setDownloadUrl(url.getString("fileUrl"));
                }
                if(!StringTools.isNullOrBlank(url.getString("fileName"))){
                    logReq.setFileName(url.getString("fileName"));
                }
                logReq.setImpId((int) impId);
                logReq.setStatus(2);
                logReq.setFileType(5);//健步走
                logReq.setReportType(9);//健步走领取奖品明细
                logReq.setRemark("成功");
                logReq.setParams(params);
                JSONObject logRes = xboxService.addDownloadLogRecord(logReq);
                if(!logRes.getString("code").equals("00000")){
                    throw new RuntimeException(logRes.getString("msg"));
                }
                return new Result<JSONObject>().ok(obj);
            }
            return new Result<JSONObject>().ok(obj);
        } catch (Exception e) {
            return new Result<JSONObject>().error(e.getMessage());
        }
    }
}
