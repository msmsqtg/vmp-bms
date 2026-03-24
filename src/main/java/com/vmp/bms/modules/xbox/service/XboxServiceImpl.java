package com.vmp.bms.modules.xbox.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.imp.micro.service.admin.*;
import com.vmp.bms.common.utils.ActivityProcessor;
import com.vmp.bms.common.utils.HttpUtils;
import com.vmp.bms.common.utils.OssService;
import com.vmp.bms.common.utils.StringTools;
import com.vmp.bms.security.user.SecurityUser;
import com.vmp.bms.security.user.UserDetail;
import com.vmp.bms.sys.dao.SysRoleImpDao;
import com.vmp.bms.sys.dao.SysRoleImpOrgDao;
import com.vmp.bms.sys.entity.SysRoleImp;
import com.vmp.bms.sys.entity.SysRoleImpOrg;
import com.vmp.bms.sys.service.impl.ReportServiceImpl;
import com.vmp.bms.modules.report.mapper.StoreMapper;
import com.vmp.bms.modules.xbox.vo.AgentIntegralReportVO;
import com.vmp.bms.modules.xbox.vo.VisitRecordVO;
import com.vmp.bms.modules.xbox.vo.VisitReportSearchDTO;
import com.vmp.bms.modules.xbox.dto.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class XboxServiceImpl implements XboxService{
    @Autowired
    private Environment environment;
    private final SysRoleImpOrgDao sysRoleImpOrgDao;
    private final SysRoleImpDao sysRoleImpDao;
    private static Logger logger = LoggerFactory.getLogger(ReportServiceImpl.class);
    @GrpcClient("imp-bms")
    AdminGrpc.AdminBlockingStub adminBlockingStub;
    private final StoreMapper storeMapper;

    public XboxServiceImpl(SysRoleImpOrgDao sysRoleImpOrgDao, SysRoleImpDao sysRoleImpDao, StoreMapper storeMapper) {
        this.sysRoleImpOrgDao = sysRoleImpOrgDao;
        this.sysRoleImpDao = sysRoleImpDao;
        this.storeMapper = storeMapper;
    }

    @Override
    public JSONObject agentList(XboxReportSearchDTO agentReq) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            String host = environment.getProperty("third-service-api.domain");
            String url = host+"/imp/xbox/agent/list";
            Map<String, String> agentListReq = new HashMap<>();

            String orgNames = this.getOrgNamesByRole(agentReq);
            if (orgNames != null) {
                agentListReq.put("orgNames", orgNames);
            }

            if(agentReq.getActivityId()!=null){//邀约活动id
                String activityId = String.valueOf(agentReq.getActivityId());
                agentListReq.put("activityId",activityId);
            }
            if(agentReq.getExport()!=null){
                String export = String.valueOf(agentReq.getExport());
                agentListReq.put("export",export);
            }
            if(agentReq.getPageIndex()!=null){
                String pageIndex = String.valueOf(agentReq.getPageIndex());
                agentListReq.put("pageIndex",pageIndex);
            }
            if(agentReq.getPageSize()!=null){
                String pageSize = String.valueOf(agentReq.getPageSize());
                agentListReq.put("pageSize",pageSize);
            }
            String res = HttpUtils.sendGetRequest(url,agentListReq);
            if(res==null||res.equals("")){
                throw new Exception("代理人明细数据获取失败");
            }
            logger.info("代理人信息:{}",res);
            String result = HttpUtils.sendGetRequest(url,agentListReq);
            JSONObject resObj = JSON.parseObject(result);
            if(resObj.getIntValue("code")>0){
                throw new RuntimeException(resObj.getString("msg"));
            }
            if(agentReq.getExport()!=null&&agentReq.getExport()){
                //导出
                object.put("data",resObj.getJSONArray("data"));
            } else {
                //分页
                object.put("data",resObj.getJSONArray("data"));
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
    public JSONObject orderList(XboxReportSearchDTO orderReq) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            String host = environment.getProperty("third-service-api.domain");
            String url = host+"/imp/xbox/order/list";
            Map<String, String> agentListReq = new HashMap<>();

            if(!StringTools.isNullOrBlank(orderReq.getStartTime())){
                agentListReq.put("startTime",orderReq.getStartTime());
            }
            if(!StringTools.isNullOrBlank(orderReq.getEndTime())){
                agentListReq.put("endTime",orderReq.getEndTime());
            }
            //查是否需要脱敏
            SysRoleImp roleImp;
            roleImp = sysRoleImpDao.findOneByKeyId(orderReq.getRoleImpId());
            if(roleImp==null){
                throw new RuntimeException("角色活动配置不存在");
            }
            String maskStatus = String.valueOf(roleImp.getMaskStatus());
            agentListReq.put("maskStatus",maskStatus);

            // 调用封装的方法获取机构字符串
            String orgNames = this.getOrgNamesByRole(orderReq);
            if (orgNames != null) {
                agentListReq.put("orgNames", orgNames);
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
            logger.info("盲盒订单信息,入参:{}",agentListReq.toString());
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
    public JSONObject orgList(XboxReportSearchDTO orgReq) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            String host = environment.getProperty("third-service-api.domain");
            String url = host+"/imp/xbox/org/list";
            Map<String, String> agentListReq = new HashMap<>();

            String orgNames = this.getOrgNamesByRole(orgReq);
            if (orgNames != null) {
                agentListReq.put("orgNames", orgNames);
            }

            if(orgReq.getActivityId()!=null){//邀约活动id
                String activityId = String.valueOf(orgReq.getActivityId());
                agentListReq.put("activityId",activityId);
            }
            if(orgReq.getExport()!=null){
                String export = String.valueOf(orgReq.getExport());
                agentListReq.put("export",export);
            }
            if(orgReq.getPageIndex()!=null){
                String pageIndex = String.valueOf(orgReq.getPageIndex());
                agentListReq.put("pageIndex",pageIndex);
            }
            if(orgReq.getPageSize()!=null){
                String pageSize = String.valueOf(orgReq.getPageSize());
                agentListReq.put("pageSize",pageSize);
            }
            String res = HttpUtils.sendGetRequest(url,agentListReq);
            if(res==null||res.equals("")){
                throw new Exception("机构汇总信息查询失败");
            }
            logger.info("机构汇总信息:{}",res);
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
            if(orgReq.getExport()!=null&&orgReq.getExport()){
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
    public JSONObject xboxList() {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            String host = environment.getProperty("third-service-api.domain");
            String url = host+"/imp/xbox/list";
            Map<String, String> params = new HashMap<>();
            String result = HttpUtils.sendGetRequest(url,params);
            JSONObject resObj = JSON.parseObject(result);
            if(!resObj.getString("code").equals("00000")){
                throw new RuntimeException(resObj.getString("msg"));
            }
            object.put("data",resObj.getJSONArray("data"));
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject xboxInfo(long id) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            String host = environment.getProperty("third-service-api.domain");
            String url = host+"/imp/xbox/info";
            Map<String, String> params = new HashMap<>();
            params.put("xboxId", String.valueOf(id));
            String result = HttpUtils.sendGetRequest(url,params);
            JSONObject resObj = JSON.parseObject(result);
            if(!resObj.getString("code").equals("00000")){
                throw new RuntimeException(resObj.getString("msg"));
            }
            object.put("data",resObj.getJSONObject("data"));
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public List<AgentListExportVo> agentXboxList(JSONArray arr) {
        List<AgentListExportVo> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            AgentListExportVo excelData = new AgentListExportVo();
            JSONObject o = arr.getJSONObject(i);
            if(!StringTools.isNullOrBlank(o.getString("name"))){
                excelData.setName(o.getString("name"));
            }
            if(!StringTools.isNullOrBlank(o.getString("numericWord"))){
                excelData.setNumericWord(o.getString("numericWord"));
            }
            if(!StringTools.isNullOrBlank(o.getString("organizationName"))){
                excelData.setOrganizationName(o.getString("organizationName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("phoneNo"))){
                excelData.setPhoneNo(o.getString("phoneNo"));
            }
            if(o.getBoolean("loginStatus")!=null){
                if(o.getBoolean("loginStatus")){
                    excelData.setLoginStatus("已登录");
                } else if (!o.getBoolean("loginStatus")){
                    excelData.setLoginStatus("未登录");
                }
            }
            if(o.getInteger("shareNum")!=null){
                excelData.setShareNum(o.getInteger("shareNum"));
            }
            if(o.getInteger("invitationNum")!=null){
                excelData.setInvitationNum(o.getInteger("invitationNum"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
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
    public List<OrgListExportVo> orgXboxList(JSONArray arr) {
        List<OrgListExportVo> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            OrgListExportVo excelData = new OrgListExportVo();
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
            if(o.getInteger("agentNum")!=null){
                excelData.setAgentNum(o.getInteger("agentNum"));
            }
            if(o.getInteger("xboxUserNum")!=null){
                excelData.setXboxUserNum(o.getInteger("xboxUserNum"));
            }
            if(o.getInteger("successOrderNum")!=null){
                excelData.setSuccessOrderNum(o.getInteger("successOrderNum"));
            }
            if(o.getInteger("signNum")!=null){
                excelData.setSignNum(o.getInteger("signNum"));
            }
            if(o.getInteger("visitNum")!=null){
                excelData.setVisitNum(o.getInteger("visitNum"));
            }
            if(o.getInteger("orderNum")!=null){
                excelData.setOrderNum(o.getInteger("orderNum"));
            }
            if(o.getInteger("productZero")!=null){
                excelData.setProductZero(o.getInteger("productZero"));
            }
            if(o.getInteger("productOne")!=null){
                excelData.setProductOne(o.getInteger("productOne"));
            }
            if(o.getInteger("productTwo")!=null){
                excelData.setProductTwo(o.getInteger("productTwo"));
            }
            if(o.getInteger("productThree")!=null){
                excelData.setProductThree(o.getInteger("productThree"));
            }
            if(o.getInteger("productFour")!=null){
                excelData.setProductFour(o.getInteger("productFour"));
            }
            if(o.getInteger("productFive")!=null){
                excelData.setProductFive(o.getInteger("productFive"));
            }
            if(o.getInteger("productSix")!=null){
                excelData.setProductSix(o.getInteger("productSix"));
            }
            if(o.getInteger("productSeven")!=null){
                excelData.setProductSeven(o.getInteger("productSeven"));
            }
            if(o.getInteger("productEight")!=null){
                excelData.setProductEight(o.getInteger("productEight"));
            }
            if(o.getInteger("productNine")!=null){
                excelData.setProductNine(o.getInteger("productNine"));
            }
            if(o.getInteger("productTen")!=null){
                excelData.setProductTen(o.getInteger("productTen"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public JSONObject uploadFile(InputStream inputStream) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        OssService ossService = new OssService();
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
    public JSONObject addDownloadLogRecord(DownloadLogReqDTO req) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            AddDownloadLogReq.Builder logReq = AddDownloadLogReq.newBuilder();

            UserDetail user = SecurityUser.getUser();
            logReq.setUserId(user.getId());

            if(!StringTools.isNullOrBlank(req.getDownloadUrl())){
                logReq.setDownloadUrl(req.getDownloadUrl());
            }
            if(!StringTools.isNullOrBlank(req.getFileName())){
                logReq.setFileName(req.getFileName());
            }
            if(req.getImpId()!=null){
                logReq.setImpId(req.getImpId());
            }
            if(req.getStatus()!=null){
                logReq.setStatus(req.getStatus());
            }
            if(req.getFileType()!=null){
                logReq.setFileType(req.getFileType());
            }
            if(req.getReportType()!=null){
                logReq.setReportType(req.getReportType());
            }
            if(!StringTools.isNullOrBlank(req.getRemark())){
                logReq.setRemark(req.getRemark());
            }
            if(!StringTools.isNullOrBlank(req.getParams())){
                logReq.setParams(req.getParams());
            }
            AddDownloadLogResp.Builder logRes = adminBlockingStub.addDownloadLog(logReq.build()).toBuilder();
            if(logRes.getCode()!=0){
                throw new RuntimeException(logRes.getMsg());
            }
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject downloadLogList(LogSearchDTO req) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            GetDownloadLogReq.Builder builder = GetDownloadLogReq.newBuilder();
            UserDetail user = SecurityUser.getUser();
            builder.setUserId(user.getId());
            if(!StringTools.isNullOrBlank(req.getParams())){
                builder.setParams(req.getParams());
            }
            if(!StringTools.isNullOrBlank(req.getStartTime())){
                builder.setStartTime(req.getStartTime());
            }
            if(!StringTools.isNullOrBlank(req.getEndTime())){
                builder.setEndTime(req.getEndTime());
            }
            if(req.getImpId()!=null){
                builder.setImpId(req.getImpId());
            }
            if(req.getFileType()!=null){
                builder.setFileType(req.getFileType());
            }
            if(req.getReportType()!=null){
                builder.setReportType(req.getReportType());
            }
            if(req.getPageIndex()!=null){
                builder.setPageIndex(req.getPageIndex());
            }
            if(req.getPageSize()!=null){
                builder.setPageSize(req.getPageSize());
            }
            if(req.getStatus()!=null){
                builder.setStatus(req.getStatus());
            }
            GetDownloadLogResp.Builder logRes = adminBlockingStub.getDownloadLog(builder.build()).toBuilder();
            if(logRes.getCode()!=0){
                throw new RuntimeException(logRes.getMsg());
            }
            DownloadLogData.Builder data = logRes.getData().toBuilder();
            String detailStr = StringTools.message2json(data.build());
            JSONObject detailObj = JSON.parseObject(detailStr);
            obj.put("data",detailObj);
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject xboxProductList(long xboxId) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            String host = environment.getProperty("third-service-api.domain");
            String url = host+"/imp/xbox/product/list";
            Map<String, String> params = new HashMap<>();
            String xboxIdStr = String.valueOf(xboxId);
            params.put("xboxId",xboxIdStr);
            String result = HttpUtils.sendGetRequest(url,params);
            JSONObject resObj = JSON.parseObject(result);
            if(!resObj.getString("code").equals("00000")){
                throw new RuntimeException(resObj.getString("msg"));
            }
            obj.put("data",resObj.getJSONArray("data"));
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject getAgentIntegralReportLogic(AgentIntegralReportSearchDTO req) {
        JSONObject result = new JSONObject();
        try {
            // 1. 获取基础数据（通过之前定义的 Mapper）
            List<String> orgNameList = this.getOrgNameList(req);

            // 如果不是导出，开启分页
            if (req.getExport() == null || !req.getExport()) {
                PageHelper.startPage(req.getPageIndex(), req.getPageSize());
            }

            List<AgentIntegralReportVO> list = storeMapper.selectAgentIntegralReport(
                    req.getActivityId().longValue(),
                    req.getSalesmanName(),
                    orgNameList
            );

            PageInfo<AgentIntegralReportVO> pageInfo = new PageInfo<>(list);
            JSONArray dataArray = JSONArray.parseArray(JSON.toJSONString(list));

            // 2. 导出逻辑转移
            if (req.getExport() != null && req.getExport()) {
                // 构建表头 (参考您的动态表头逻辑)
                List<List<String>> head = new ArrayList<>();
                head.add(Collections.singletonList("ID"));
                head.add(Collections.singletonList("省级机构"));
                head.add(Collections.singletonList("市级机构"));
                head.add(Collections.singletonList("县级机构"));
                head.add(Collections.singletonList("业务员姓名"));
                head.add(Collections.singletonList("业务员工号"));
                head.add(Collections.singletonList("身份"));
                head.add(Collections.singletonList("剩余可用积分"));
                head.add(Collections.singletonList("积分档位"));

                // 构建行数据
                List<List<Object>> dataList = new ArrayList<>();
                for (AgentIntegralReportVO vo : list) {
                    List<Object> row = new ArrayList<>();
                    row.add(vo.getId());
                    row.add(vo.getOrgLevel1());
                    row.add(vo.getOrgLevel2());
                    row.add(vo.getOrgLevel3());
                    row.add(vo.getSalesmanName());
                    row.add(vo.getSalesmanCode());
                    row.add(vo.getUserType());
                    row.add(vo.getAvailableBalance());
                    row.add(vo.getIdentityName());
                    dataList.add(row);
                }

                // 生成 Excel 文件流
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                EasyExcel.write(outputStream).head(head).sheet("积分明细").doWrite(dataList);

                // 上传 OSS
                InputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
                JSONObject uploadRes = this.uploadFile(inputStream); // 调用类内已有的上传方法
                if (!"00000".equals(uploadRes.getString("code"))) {
                    throw new RuntimeException("文件上传失败");
                }
                JSONObject urlData = uploadRes.getJSONObject("data");
                result.put("url", urlData);

                // 维护下载日志记录
                DownloadLogReqDTO logReq = new DownloadLogReqDTO();
                logReq.setDownloadUrl(urlData.getString("fileUrl"));
                logReq.setFileName(urlData.getString("fileName"));
                logReq.setImpId(req.getActivityId());
                logReq.setStatus(2); // 成功
                logReq.setFileType(6); // 报表
                logReq.setReportType(14); // 假设7为代理人积分报表
                logReq.setParams(JSON.toJSONString(req));
                logReq.setRemark("商城代理人积分");
                this.addDownloadLogRecord(logReq);

            } else {
                // 3. 普通分页返回
                result.put("pages", pageInfo.getPages());
                result.put("total", pageInfo.getTotal());
                result.put("pageSize", pageInfo.getPageSize());
                result.put("pageNum", pageInfo.getPageNum());
                result.put("data", dataArray);
            }

            result.put("code", "00000");
        } catch (Exception e) {
            logger.error("代理人积分报表处理异常", e);
            result.put("code", "B0001");
            result.put("msg", e.getMessage());
        }
        return result;
    }

    @Override
    public JSONObject getOrgListLogic(XboxReportSearchDTO req) {
        JSONObject result = new JSONObject();
        try {
            // 1. 调用原有的 orgList 获取基础数据
            JSONObject o = this.orgList(req);
            if (o == null || !o.getString("code").equals("00000")) {
                return o;
            }

            // 2. 判断是否是导出逻辑
            if (req.getExport() != null && req.getExport()) {
                ActivityProcessor processor = new ActivityProcessor();
                String writeOffType = processor.getActivityType(o.getIntValue("signSwitch"), o.getIntValue("visitSwitch"));
                JSONArray jsonArray = o.getJSONArray("data");

                // 转换 VO 列表
                List<OrgListExportVo> excelDataList = (jsonArray != null && jsonArray.size() > 0)
                        ? this.orgXboxList(jsonArray) : new ArrayList<>();

                // 3. 构建动态表头
                List<List<String>> head = new ArrayList<>();
                head.add(ListUtils.newArrayList("上级机构"));
                head.add(ListUtils.newArrayList("支公司"));
                head.add(ListUtils.newArrayList("参与业务员数"));
                head.add(ListUtils.newArrayList("报名客户数"));

                // 获取动态奖项
                JSONObject xboxProduct = this.xboxProductList(req.getActivityId());
                JSONArray productList = (xboxProduct != null) ? xboxProduct.getJSONArray("data") : null;

                if (productList != null) {
                    for (int j = 0; j < productList.size(); j++) {
                        JSONObject p = productList.getJSONObject(j);
                        if (!StringTools.isNullOrBlank(p.getString("value"))&&!StringTools.isNullOrBlank(p.getString("label"))) {
                            head.add(ListUtils.newArrayList(p.getString("label")));
                        }
                    }
                }
                head.add(ListUtils.newArrayList("中奖且填写资料客户"));
                head.add(ListUtils.newArrayList(writeOffType.equals("sign") ? "签到核销数" : "拜访核销数"));
                head.add(ListUtils.newArrayList("盲盒中奖数"));

                // 4. 填充行数据
                List<List<Object>> data = new ArrayList<>();
                for (OrgListExportVo activityData : excelDataList) {
                    List<Object> row = new ArrayList<>();
                    row.add(activityData.getParentOrg());
                    row.add(activityData.getOrgName());
                    row.add(activityData.getAgentNum());
                    row.add(activityData.getXboxUserNum());

                    // 动态处理产品列数据
                    if (productList != null) {
                        for (int j = 0; j < productList.size(); j++) {
                            String pValue = productList.getJSONObject(j).getString("value");
                            row.add(getFieldValueByCode(activityData, pValue));
                        }
                    }

                    row.add(activityData.getSuccessOrderNum());
                    row.add(writeOffType.equals("sign") ? activityData.getSignNum() : activityData.getVisitNum());
                    row.add(activityData.getOrderNum());
                    data.add(row);
                }

                // 5. 生成文件并上传 OSS (复用逻辑)
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                EasyExcel.write(outputStream).head(head).sheet("机构汇总").doWrite(data);

                JSONObject uploadRes = this.uploadFile(new ByteArrayInputStream(outputStream.toByteArray()));
                JSONObject urlObj = uploadRes.getJSONObject("data");
                result.put("url", urlObj);

                // 6. 维护下载记录
                saveDownloadLog(req, urlObj, 6,3, "机构明细");

            } else {
                // 普通分页返回，透传 Service 返回的字段
                result.putAll(o);
            }
            result.put("code", "00000");
        } catch (Exception e) {
            logger.error("机构报表逻辑处理异常", e);
            result.put("code", "B0001");
            result.put("msg", e.getMessage());
        }
        return result;
    }

    /**
     * 私有辅助方法：根据产品 Code 反射或 Switch 获取 VO 字段值
     */
    private Object getFieldValueByCode(OrgListExportVo data, String code) {
        switch (code) {
            case "productOne": return data.getProductOne();
            case "productTwo": return data.getProductTwo();
            case "productThree": return data.getProductThree();
            case "productFour": return data.getProductFour();
            case "productFive": return data.getProductFive();
            case "productSix": return data.getProductSix();
            case "productSeven": return data.getProductSeven();
            case "productEight": return data.getProductEight();
            case "productNine": return data.getProductNine();
            case "productTen": return data.getProductTen();
            default: return data.getProductZero();
        }
    }

    /**
     * 私有辅助方法：保存下载日志 1 报表 2 券码 3 定时抽奖 4 盲盒 5 健步走 6 商城
     */
    private void saveDownloadLog(XboxReportSearchDTO req, JSONObject url, int reportType, int fileType, String remark) throws Exception {
        DownloadLogReqDTO logReq = new DownloadLogReqDTO();
        logReq.setDownloadUrl(url.getString("fileUrl"));
        logReq.setFileName(url.getString("fileName"));
        logReq.setImpId(req.getActivityId());
        logReq.setStatus(2);
        logReq.setFileType(fileType);
        logReq.setReportType(reportType);
        logReq.setRemark("成功");
        logReq.setParams(JSON.toJSONString(req));
        this.addDownloadLogRecord(logReq);
    }

    @Override
    public JSONObject getOrderListLogic(XboxReportSearchDTO req) {
        JSONObject result = new JSONObject();
        try {
            // 1. 调用底层的 orderList 获取数据
            JSONObject o = this.orderList(req);
            if (o == null || !o.getString("code").equals("00000")) {
                return o;
            }

            // 2. 判断是否是导出逻辑
            if (req.getExport() != null && req.getExport()) {
                ActivityProcessor processor = new ActivityProcessor();
                // 获取核销类型：sign (签到) 或 visit (拜访)
                String writeOffType = processor.getActivityType(o.getIntValue("signSwitch"), o.getIntValue("visitSwitch"));

                JSONArray jsonArray = o.getJSONArray("data");
                List<OrderListExportVo> excelDataList = (jsonArray != null && jsonArray.size() > 0)
                        ? this.orderXboxList(jsonArray) : new ArrayList<>();

                // 3. 构建动态表头
                List<List<String>> head = new ArrayList<>();
                head.add(ListUtils.newArrayList("上级机构"));
                head.add(ListUtils.newArrayList("支公司"));
                head.add(ListUtils.newArrayList("业务员姓名"));
                head.add(ListUtils.newArrayList("业务员工号"));
                head.add(ListUtils.newArrayList("领取人名称"));
                head.add(ListUtils.newArrayList("微信认证电话"));
                head.add(ListUtils.newArrayList("领取人电话"));
                head.add(ListUtils.newArrayList("自定义奖项名称"));
                head.add(ListUtils.newArrayList("生日"));
                head.add(ListUtils.newArrayList("城市"));
                head.add(ListUtils.newArrayList("奖品名称"));
                head.add(ListUtils.newArrayList("抽奖时间"));

                if ("sign".equals(writeOffType)) {
                    head.add(ListUtils.newArrayList("签到核销状态"));
                    head.add(ListUtils.newArrayList("签到核销时间"));
                    head.add(ListUtils.newArrayList("签到核销人"));
                } else if ("visit".equals(writeOffType)) {
                    head.add(ListUtils.newArrayList("拜访核销状态"));
                    head.add(ListUtils.newArrayList("拜访核销时间"));
                }
                head.add(ListUtils.newArrayList("推荐人姓名"));
                head.add(ListUtils.newArrayList("推荐人手机号"));
                head.add(ListUtils.newArrayList("领取时间"));

                // 4. 填充行数据
                List<List<Object>> data = new ArrayList<>();
                for (OrderListExportVo activityData : excelDataList) {
                    List<Object> row = new ArrayList<>();
                    row.add(activityData.getParentOrg());
                    row.add(activityData.getOrgName());
                    row.add(activityData.getAgentName());
                    row.add(activityData.getAgentCode());
                    row.add(activityData.getOrderUserName());
                    row.add(activityData.getUserPhone());
                    row.add(activityData.getOrderUserPhone());
                    row.add(activityData.getCustomerProductName());
                    row.add(activityData.getBirthday());
                    row.add(activityData.getCity());
                    row.add(activityData.getProductName());
                    row.add(activityData.getCreateTime());

                    if ("sign".equals(writeOffType)) {
                        row.add(activityData.getSignStatus() != null && activityData.getSignStatus() == 1 ? "已核销" : "待核销");
                        row.add(activityData.getSignTime());
                        row.add(activityData.getSignAdminName());
                    } else if ("visit".equals(writeOffType)) {
                        row.add(activityData.getVisitStatus() != null && activityData.getVisitStatus() == 1 ? "已拜访" : "待拜访");
                        row.add(activityData.getVisitTime());
                    }
                    row.add(activityData.getParentName());
                    row.add(activityData.getParentPhone());
                    row.add(activityData.getGetTime());
                    data.add(row);
                }

                // 5. 生成 Excel 并上传 OSS
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                EasyExcel.write(outputStream).head(head).sheet("盲盒明细").doWrite(data);

                JSONObject uploadRes = this.uploadFile(new ByteArrayInputStream(outputStream.toByteArray()));
                JSONObject urlObj = uploadRes.getJSONObject("data");
                result.put("url", urlObj);

                // 6. 维护下载记录 (reportType: 5 代表盲盒明细)
                saveDownloadLog(req, urlObj, 5,3, "盲盒明细");

            } else {
                // 普通分页返回
                result.putAll(o);
            }
            result.put("code", "00000");
        } catch (Exception e) {
            logger.error("盲盒订单报表处理异常", e);
            result.put("code", "B0001");
            result.put("msg", e.getMessage());
        }
        return result;
    }
    @Override
    public JSONObject getAgentListLogic(XboxReportSearchDTO req) {
        JSONObject result = new JSONObject();
        try {
            // 1. 调用原有的数据获取逻辑
            JSONObject o = this.agentList(req);
            if (o == null || !o.getString("code").equals("00000")) {
                return o;
            }

            // 2. 判断是否是导出逻辑
            if (req.getExport() != null && req.getExport()) {
                JSONArray jsonArray = o.getJSONArray("data");

                // 转换 VO 列表（使用了 AgentListExportVo.class 注解定义表头）
                List<AgentListExportVo> excelDataList = (jsonArray != null && jsonArray.size() > 0)
                        ? this.agentXboxList(jsonArray) : new ArrayList<>();

                // 3. 生成 Excel
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                EasyExcel.write(outputStream, AgentListExportVo.class).sheet("代理人明细").doWrite(excelDataList);

                // 4. 上传 OSS
                JSONObject uploadRes = this.uploadFile(new ByteArrayInputStream(outputStream.toByteArray()));
                if (!"00000".equals(uploadRes.getString("code"))) {
                    throw new RuntimeException("文件上传失败");
                }
                JSONObject urlObj = uploadRes.getJSONObject("data");
                result.put("url", urlObj);

                // 5. 维护下载记录 (reportType: 4 代表代理人明细)
                saveDownloadLog(req, urlObj, 4,3, "成功");

            } else {
                // 6. 普通分页返回
                result.put("pages", o.getIntValue("pages"));
                result.put("total", o.getIntValue("total"));
                result.put("pageSize", o.getIntValue("pageSize"));
                result.put("pageNum", o.getIntValue("pageNum"));
                result.put("data", o.getJSONArray("data"));
            }
            result.put("code", "00000");
        } catch (Exception e) {
            logger.error("代理人明细报表处理异常", e);
            result.put("code", "B0001");
            result.put("msg", e.getMessage());
        }
        return result;
    }
    /**
     * 通用的获取机构名称集合方法
     * 支持 AgentIntegralReportSearchDTO, VisitReportSearchDTO 等所有继承自 XboxReportSearchDTO 的类
     */
    private <T extends XboxReportSearchDTO> List<String> getOrgNameList(T req) {
        // 1. 优先使用前端传来的机构过滤字符串
        if (!StringTools.isNullOrBlank(req.getOrgNames())) {
            return new ArrayList<>(Arrays.asList(req.getOrgNames().split(",")));
        }

        List<String> orgNameList = new ArrayList<>();
        // 2. 根据角色对应的权限机构查询 (使用父类中通用的 getRoleImpId 或 getActivityId)
        // 注意：这里建议统一使用父类的 roleImpId，因为它是权限控制的核心
        List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(req.getRoleImpId().longValue());

        if (impOrg != null && !impOrg.isEmpty()) {
            List<Long> orgIds = new ArrayList<>();
            for (SysRoleImpOrg item : impOrg) {
                orgIds.add(item.getOrgId());
            }

            GetImpDeptListByIdsReq request = GetImpDeptListByIdsReq.newBuilder()
                    .addAllId(orgIds)
                    .build();

            GetImpDeptListByIdsResp res = adminBlockingStub.getImpDeptListByIds(request);

            if (res != null && res.getCode() == 0) {
                for (ImpDeptInfoDTO item : res.getDataList()) {
                    if (item != null && !StringTools.isNullOrBlank(item.getName())) {
                        orgNameList.add(item.getName());
                    }
                }
            }
        }

        return orgNameList.isEmpty() ? null : orgNameList;
    }

    /**
     * 根据查询参数获取机构名称字符串
     * 逻辑：优先使用用户手动选择的机构，若无则根据角色权限查询对应机构名称并以逗号分隔
     */
    private String getOrgNamesByRole(XboxReportSearchDTO req) {
        // 1. 如果前端已经传了机构名称，直接返回
        if (!StringTools.isNullOrBlank(req.getOrgNames())) {
            return req.getOrgNames();
        }

        // 2. 如果没传，根据 roleImpId 查询拥有的机构权限
        List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(req.getRoleImpId().longValue());
        if (impOrg == null || impOrg.isEmpty()) {
            return null;
        }

        // 3. 提取机构ID集合
        List<Long> orgIds = new ArrayList<>();
        for (SysRoleImpOrg item : impOrg) {
            orgIds.add(item.getOrgId());
        }

        // 4. 调用 gRPC 获取机构详细信息（主要是名称）
        GetImpDeptListByIdsReq grpcReq = GetImpDeptListByIdsReq.newBuilder()
                .addAllId(orgIds)
                .build();

        GetImpDeptListByIdsResp grpcRes = adminBlockingStub.getImpDeptListByIds(grpcReq);

        if (grpcRes.getCode() != 0) {
            throw new RuntimeException("远程获取机构详情失败: " + grpcRes.getMsg());
        }

        // 5. 组装机构名称字符串
        List<String> nameList = new ArrayList<>();
        for (ImpDeptInfoDTO item : grpcRes.getDataList()) {
            nameList.add(item.getName());
        }

        return nameList.isEmpty() ? null : String.join(",", nameList);
    }

    @Override
    public JSONObject getVisitRecordReportLogic(VisitReportSearchDTO req) {
        JSONObject result = new JSONObject();
        try {
            // 1. 获取机构权限列表 (复用之前的私有方法)
            List<String> orgNameList = this.getOrgNameList(req);

            // 2. 分页处理
            if (req.getExport() == null || !req.getExport()) {
                PageHelper.startPage(req.getPageIndex(), req.getPageSize());
            }

            // 3. 查询数据库
            List<VisitRecordVO> list = storeMapper.selectVisitRecordReport(req, orgNameList);
            PageInfo<VisitRecordVO> pageInfo = new PageInfo<>(list);

            // 4. 处理导出逻辑
            if (req.getExport() != null && req.getExport()) {
                handleVisitExport(req, list, result);
            } else {
                result.put("pages", pageInfo.getPages());
                result.put("total", pageInfo.getTotal());
                result.put("pageSize", pageInfo.getPageSize());
                result.put("pageNum", pageInfo.getPageNum());
                result.put("data", JSONArray.parseArray(JSON.toJSONString(list)));
            }
            result.put("code", "00000");
        } catch (Exception e) {
            logger.error("拜访记录报表异常", e);
            result.put("code", "B0001");
            result.put("msg", e.getMessage());
        }
        return result;
    }

    private void handleVisitExport(VisitReportSearchDTO req, List<VisitRecordVO> list, JSONObject result) throws Exception {
        List<List<String>> head = new ArrayList<>();
        String[] titles = {"省级机构","市级机构", "县级机构", "业务员姓名", "业务员工号", "身份", "客户姓名", "客户电话", "拜访时间", "打卡位置信息", "拜访说明"};
        for (String title : titles) { head.add(Collections.singletonList(title)); }
        // 1. 定义格式化模版
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<List<Object>> dataList = new ArrayList<>();
        if (list != null) {
            for (VisitRecordVO vo : list) {
                List<Object> row = new ArrayList<>();
                row.add(vo.getOrgLevel1() != null ? vo.getOrgLevel1() : "");
                row.add(vo.getOrgLevel2() != null ? vo.getOrgLevel2() : "");
                row.add(vo.getOrgLevel3() != null ? vo.getOrgLevel3() : "");
                row.add(vo.getSalesmanName() != null ? vo.getSalesmanName() : "");
                row.add(vo.getSalesmanCode() != null ? vo.getSalesmanCode() : "");

                // 【关键修复点：增加 userType 判空】
                String identity = "未知";
                if (vo.getUserType() != null) {
                    identity = vo.getUserType();
                }
                row.add(identity);

                row.add(vo.getCustomerName() != null ? vo.getCustomerName() : "");
                row.add(vo.getCustomerMobile() != null ? vo.getCustomerMobile() : "");
                row.add(vo.getCreateTime() != null ? vo.getCreateTime() : "");
                row.add(vo.getAddress() != null ? vo.getAddress() : "");
                row.add(vo.getRemark() != null ? vo.getRemark() : "");
                dataList.add(row);
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        EasyExcel.write(out).head(head).sheet("拜访明细").doWrite(dataList);

        JSONObject uploadRes = this.uploadFile(new ByteArrayInputStream(out.toByteArray()));

        // 【关键修复点：增加上传响应判空】
        if (uploadRes == null || !"00000".equals(uploadRes.getString("code"))) {
            throw new RuntimeException("文件上传失败:" + (uploadRes == null ? "无响应" : uploadRes.getString("msg")));
        }

        JSONObject urlData = uploadRes.getJSONObject("data");
        if (urlData == null) {
            throw new RuntimeException("上传成功但未获取到文件路径");
        }

        result.put("url", urlData);

        // 保存日志
        saveDownloadLog(req, urlData, 13,6, "拜访明细导出成功");
    }
}
