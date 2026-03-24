package com.vmp.bms.sys.service.impl;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.imp.micro.service.admin.*;
import com.imp.micro.service.oms.*;
import com.vmp.bms.common.utils.HttpUtils;
import com.vmp.bms.common.utils.JsonUtils;
import com.vmp.bms.common.utils.StringTools;
import com.vmp.bms.common.utils.TimeTool;
import com.vmp.bms.sys.dao.SysRoleImpDao;
import com.vmp.bms.sys.dao.SysRoleImpOrgDao;
import com.vmp.bms.sys.dao.SysRoleImpReportDao;
import com.vmp.bms.sys.dao.SysRoleUserDao;
import com.vmp.bms.sys.dto.*;
import com.vmp.bms.sys.dto.walk.WalkingAccountInfoListExportVo;
import com.vmp.bms.sys.dto.walk.WalkingOrderListExportVo;
import com.vmp.bms.sys.dto.walk.WalkingSignInListExportVo;
import com.vmp.bms.sys.entity.SysRoleImp;
import com.vmp.bms.sys.entity.SysRoleImpOrg;
import com.vmp.bms.sys.entity.SysRoleImpReport;
import com.vmp.bms.sys.service.ReportService;
import com.vmp.bms.modules.report.mapper.StoreMapper;
import com.vmp.bms.modules.xbox.service.XboxService;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URL;
import java.sql.Timestamp;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {
    @GrpcClient("imp-oms")
    OmsGrpc.OmsBlockingStub omsBlockingStub;
    @GrpcClient("imp-bms")
    AdminGrpc.AdminBlockingStub adminBlockingStub;
    private final SysRoleImpDao sysRoleImpDao;
    private final SysRoleImpOrgDao sysRoleImpOrgDao;
    private final SysRoleImpReportDao sysRoleImpReportDao;
    @Autowired
    private Environment environment;
    private static Logger logger = LoggerFactory.getLogger(ReportServiceImpl.class);
    private final SysRoleUserDao sysRoleUserDao;
    private final XboxService xboxService;
    private final StoreMapper storeMapper; // 注入之前定义的 Mapper

    public ReportServiceImpl(SysRoleImpDao sysRoleImpDao, SysRoleImpOrgDao sysRoleImpOrgDao, SysRoleImpReportDao sysRoleImpReportDao, SysRoleUserDao sysRoleUserDao, XboxService xboxService, StoreMapper storeMapper) {
        this.sysRoleImpDao = sysRoleImpDao;
        this.sysRoleImpOrgDao = sysRoleImpOrgDao;
        this.sysRoleImpReportDao = sysRoleImpReportDao;
        this.sysRoleUserDao = sysRoleUserDao;
        this.xboxService = xboxService;
        this.storeMapper = storeMapper;
    }

    @Override
    public JSONObject impList(Integer type, String name) {
        JSONObject object = new JSONObject();
        try{
            List<Integer> listType = Arrays.asList(1,2,4);
            if(listType.contains(type)){
                GetImpListForReportByTypeReq.Builder req = GetImpListForReportByTypeReq.newBuilder();
                req.setType(type);
                if(!StringTools.isNullOrBlank(name)){
                    req.setName(name);
                }
                GetImpListForReportByTypeResp re = adminBlockingStub.getImpListForReportByType(req.build());
                if(re.getCode()!=0){
                    throw new Exception(re.getMsg());
                }
                List<RoleImpDTO> list = new ArrayList<>();
                for(int i=0;i<re.getDataCount();i++){
                    ImpListDTO d = re.getData(i);
                    RoleImpDTO r = new RoleImpDTO();
                    r.setImpId((int) d.getImpId());
                    r.setImpType(d.getImpType());
                    if(!StringTools.isNullOrBlank(d.getImpName())){
                        r.setImpName(d.getImpName());
                    }
                    list.add(r);
                }
                JSONArray jsonArray = new JSONArray(list);
                object.put("data",jsonArray);
            } else if (type == 5) {
                List<Map<String, Object>> storeList = storeMapper.getStoreInfoByWhitelistSwitch(name);

                List<RoleImpDTO> list = new ArrayList<>();
                for (Map<String, Object> map : storeList) {
                    RoleImpDTO r = new RoleImpDTO();
                    // 确保从 Map 获取值时进行正确的类型转换
                    Object impIdObj = map.get("imp_id");
                    r.setImpId(impIdObj != null ? Integer.valueOf(impIdObj.toString()) : 0);
                    r.setImpName(String.valueOf(map.get("name")));
                    r.setImpType(5); // 设置当前类型为 5
                    list.add(r);
                }
                object.put("data", new JSONArray(list));
            } else {
                //调接口
                JSONObject res = xboxService.xboxList();
                if(!res.getString("code").equals("00000")){
                    throw new Exception(res.getString("msg"));
                }
                JSONArray jsonArray = res.getJSONArray("data");
                object.put("data",jsonArray);
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject impInfo(long impId) {
        JSONObject object = new JSONObject();
        try{
            GetConfigurationMainInfoReq.Builder req = GetConfigurationMainInfoReq.newBuilder();
            req.setImpId(impId);
            GetConfigurationMainInfoResp res = adminBlockingStub.getConfigurationMainInfo(req.build());
            if(res.getCode()!=0){
                throw new Exception(res.getMsg());
            }
            AddConfigurationMainReq.Builder d = res.getData().toBuilder();
            object.put("code","00000");
            object.put("impName",d.getTitle());
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

//    @Override
//    public JSONObject impOrgList(long impId,long impType) {
//        JSONObject object = new JSONObject();
//        try{
//
//            GetImpDeptInfoByPidReq.Builder req = GetImpDeptInfoByPidReq.newBuilder();
//            //通过拼团活动id查找对应邀约活动选择的一级机构
//            String host = environment.getProperty("third-service-api.domain");
//            long topOrgId = 0;
//            if(impType==5){
//                Integer storeId = Math.toIntExact(impId);
//                String orgId = storeMapper.getReportOrgIdByStoreId(storeId);
//                if (orgId == null || "".equals(orgId)) {
//                    // 处理找不到配置的情况
//                    throw new RuntimeException("该店铺未配置报表机构ID");
//                }
//                topOrgId = Long.parseLong(orgId);
//            } else {
//                //通过活动id查机构id
//                //调接口
//                String url = host+"/invitation/info/by/impId";
//                Map<String, String> invitationReq = new HashMap<>();
//                invitationReq.put("impId",String.valueOf(impId));
//                String res = HttpUtils.sendGetRequest(url,invitationReq);
//                if(res==null||res.equals("")){
//                    throw new Exception("拼团活动对应邀约配置查询异常");
//                }
//                logger.info("邀约活动信息:{}",res);
//                JSONObject obj = JSON.parseObject(res);
//                if(!obj.getString("code").equals("00000")){
//                    throw new Exception(obj.getString("msg"));
//                }
//                JSONObject orgId = obj.getJSONObject("data");
//                topOrgId = orgId.getLong("data");
//            }
//            req.setPid(topOrgId);//一级机构id,邀约配置表有
//            GetImpDeptInfoByPidResp re = adminBlockingStub.getImpDeptInfoByPid(req.build());
//            if(re.getCode()!=0){
//                throw new Exception(re.getMsg());
//            }
//            String orgStr = re.getData();
//            JSONObject org = JSONObject.parseObject(orgStr);
//            object.put("data",org);
//        }catch (Exception e){
//            object.put("code","B0001");
//            object.put("msg",e.getMessage());
//        }
//        return object;
//    }
@Override
public JSONObject impOrgList(long impId, long impType) {
    JSONObject response = new JSONObject();
    try {
        long topOrgId;

        // 1. 获取顶级机构ID (TopOrgId)
        if (impType == 5) {
            // 店铺逻辑：直接从 DB 获取配置的 value
            String orgIdStr = storeMapper.getReportOrgIdByStoreId(Math.toIntExact(impId));
            if (StringUtils.isBlank(orgIdStr)) {
                throw new Exception("该店铺未配置报表机构ID(store_report_org_id)");
            }
            topOrgId = Long.parseLong(orgIdStr);
        } else {
            // 邀约活动逻辑：通过远程接口获取
            topOrgId = getTopOrgIdFromRemote(impId);
        }

        // 2. 调用 gRPC 获取机构树
        GetImpDeptInfoByPidReq req = GetImpDeptInfoByPidReq.newBuilder()
                .setPid(topOrgId)
                .build();

        GetImpDeptInfoByPidResp re = adminBlockingStub.getImpDeptInfoByPid(req);

        if (re.getCode() != 0) {
            throw new Exception("获取机构树失败: " + re.getMsg());
        }

        // 3. 组装返回结果
        response.put("data", JSONObject.parseObject(re.getData()));
        response.put("code", "00000"); // 建议补充成功码

    } catch (Exception e) {
        logger.error("impOrgList error, impId: {}, type: {}", impId, impType, e);
        response.put("code", "B0001");
        response.put("msg", e.getMessage());
    }
    return response;
}

    /**
     * 抽离远程接口调用逻辑，使主方法更紧凑
     */
    private long getTopOrgIdFromRemote(long impId) throws Exception {
        String host = environment.getProperty("third-service-api.domain");
        String url = host + "/invitation/info/by/impId";

        Map<String, String> params = Collections.singletonMap("impId", String.valueOf(impId));
        String res = HttpUtils.sendGetRequest(url, params);

        if (StringUtils.isBlank(res)) {
            throw new Exception("拼团活动对应邀约配置查询异常");
        }

        JSONObject resObj = JSON.parseObject(res);
        if (!"00000".equals(resObj.getString("code"))) {
            throw new Exception("邀约接口返回异常: " + resObj.getString("msg"));
        }

        // 假设返回结构是 { "data": { "data": 12345 } }
        JSONObject dataContent = resObj.getJSONObject("data");
        if (dataContent == null || !dataContent.containsKey("data")) {
            throw new Exception("邀约接口未返回有效的机构ID数据");
        }
        return dataContent.getLong("data");
    }
    @Override
    public JSONObject roleImpOrgList(long roleImpId) {
        JSONObject object = new JSONObject();
        try{
            List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(roleImpId);
            List<Long> list = new ArrayList<>();
            if(impOrg.size()>0){
                for(SysRoleImpOrg item:impOrg){
                    list.add(item.getOrgId());

                }
                GetImpDeptListByIdsReq.Builder req = GetImpDeptListByIdsReq.newBuilder();
                req.addAllId(list);
                GetImpDeptListByIdsResp.Builder res = adminBlockingStub.getImpDeptListByIds(req.build()).toBuilder();
                if(res.getCode()!=0){
                    throw new RuntimeException(res.getMsg());
                }
                List<ImpDeptInfoDTO> listReq = res.getDataList();
                GetImpDeptTreeByListReq.Builder treeReq = GetImpDeptTreeByListReq.newBuilder();
                treeReq.addAllData(listReq);
                GetImpDeptTreeByListResp treeRes = adminBlockingStub.getImpDeptTreeByList(treeReq.build());
                if(treeRes.getCode()!=0){
                    throw new RuntimeException(treeRes.getMsg());
                }
                String treeStr = treeRes.getData();
                object.put("data",treeStr);
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }

        return object;
    }

    @Override
    public JSONObject roleImpOrgReportData(long userId,long roleId,RoleImpDTO imp, RoleImpOrgDTO org, RoleImpReportDTO report) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            if(imp!=null&&imp.getRoleImpId()>0){
                //修改是否脱敏配置
                SysRoleImp roleImp = sysRoleImpDao.findOneById(roleId,imp.getImpId());
                roleImp.setMaskStatus(imp.getMaskStatus());
                sysRoleImpDao.update(roleImp);

                //编辑,角色绑定的活动不能编辑,先删除，再新增
                sysRoleImpOrgDao.deleteByRoleImpId(imp.getRoleImpId());
                if(org!=null){
                    //维护机构表
                    List<SysRoleImpOrg> items = new ArrayList<>();
                    long[] orgs = org.getOrgId();
                    for(int i=0;i<orgs.length;i++){
                        SysRoleImpOrg roleImpOrg = new SysRoleImpOrg();
                        roleImpOrg.setRoleImpId(imp.getRoleImpId());
                        roleImpOrg.setOrgId(orgs[i]);
                        roleImpOrg.setCreator(userId);
                        items.add(roleImpOrg);
                    }
                    sysRoleImpOrgDao.add(items);
                }
                sysRoleImpReportDao.deleteByRoleImpId(imp.getRoleImpId());
                if(report!=null){
                    //维护角色报表
                    List<SysRoleImpReport> items = new ArrayList<>();
                    long[] reports = report.getReportId();
                    for(int i=0;i<reports.length;i++){
                        SysRoleImpReport roleImpReport = new SysRoleImpReport();
                        roleImpReport.setRoleImpId(imp.getRoleImpId());
                        roleImpReport.setReportId(reports[i]);
                        roleImpReport.setCreator(userId);
                        items.add(roleImpReport);
                    }
                    sysRoleImpReportDao.add(items);
                }
            } else if(imp!=null&&imp.getImpId()>0){
                //新增,保存角色活动,一个角色可用有多个活动,一个活动只能跟角色绑一次,携带活动id,就判断id是否跟角色绑定了,查角色活动表
                SysRoleImp roleImp = sysRoleImpDao.findOneById(roleId,imp.getImpId());
                if(roleImp!=null&&roleImp.getId()>0){
                    throw new Exception("同一角色下活动id不能重复");
                }
                //新增,不允许修改
                SysRoleImp impRole = new SysRoleImp();
                impRole.setRoleId(roleId);
                impRole.setImpId(imp.getImpId());
                impRole.setStatus(1);
                impRole.setCreator(userId);
                impRole.setImpType(imp.getImpType());
                impRole.setMaskStatus(imp.getMaskStatus());
                sysRoleImpDao.add(impRole);
                long roleImpId = impRole.getId();
                if(org!=null){
                    //维护机构表
                    List<SysRoleImpOrg> items = new ArrayList<>();
                    long[] orgs = org.getOrgId();
                    for(int i=0;i<orgs.length;i++){
                        SysRoleImpOrg roleImpOrg = new SysRoleImpOrg();
                        roleImpOrg.setRoleImpId(roleImpId);
                        roleImpOrg.setOrgId(orgs[i]);
                        roleImpOrg.setCreator(userId);
                        items.add(roleImpOrg);
                    }
                    sysRoleImpOrgDao.add(items);
                }
                if(report!=null){
                    //维护角色报表
                    List<SysRoleImpReport> items = new ArrayList<>();
                    long[] reports = report.getReportId();
                    for(int i=0;i<reports.length;i++){
                        SysRoleImpReport roleImpReport = new SysRoleImpReport();
                        roleImpReport.setRoleImpId(roleImpId);
                        roleImpReport.setReportId(reports[i]);
                        roleImpReport.setCreator(userId);
                        items.add(roleImpReport);
                    }
                    sysRoleImpReportDao.add(items);
                }
            }

        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject roleImpOrgReportDelete(RoleImpOrgReportDeleteDTO data) {
        JSONObject object = new JSONObject();
        object.put("code","00000");
        object.put("msg","操作成功");
        try{
            if(data.getRoleImpId()>0){
                //先查角色活动表,比对活动id,角色id
                SysRoleImp roleImp = sysRoleImpDao.findOneById(data.getRoleId(),data.getImpId());
                if(roleImp!=null&&roleImp.getId()>0){
                    //通过角色跟活动id能查到数据
                    if(roleImp.getId() != data.getRoleImpId()){
                        throw new RuntimeException("角色活动id不匹配");
                    }
                    if(roleImp.getImpId() != data.getImpId()){
                        throw new RuntimeException("活动id不匹配");
                    }
                    if(roleImp.getRoleId() != data.getRoleId()){
                        throw new RuntimeException("角色id不匹配");
                    }
                    //再通过角色id查用户信息，比对用户id
//                    List<Long> roleIdArr = sysRoleUserDao.getRoleIdList(data.getUserId());
                    //当前角色是否在角色列表中
//                    Boolean roleIdCheck = roleIdArr.contains(data.getRoleId());
//                    if(!roleIdCheck){
//                        throw new RuntimeException("用户无该角色");
//                    }
                    //删除
                    sysRoleImpDao.delete(data.getRoleImpId());
                    //删机构
                    sysRoleImpOrgDao.deleteByRoleImpId(data.getRoleImpId());
                    //删报表
                    sysRoleImpReportDao.deleteByRoleImpId(data.getRoleImpId());
                }
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject roleImpList(long roleId,int impType,long impId,int pageIndex,int pageSize) {
        JSONObject object = new JSONObject();
        try{
            if(pageIndex<=0){
                pageIndex = 1;
            }
            if(pageSize<=0){
                pageSize = 10;
            }
            PageHelper.clearPage();
            PageHelper.startPage(pageIndex,pageSize);
            List<SysRoleImp> reList = sysRoleImpDao.findListByRoleId(roleId,impType, (int) impId);
            PageInfo<SysRoleImp> pageInfo = new PageInfo<>(reList);
            List<SysRoleImp> rList = pageInfo.getList();
            JSONArray ob = JsonUtils.listToJsonArray(rList);
            for(int j=0;j<ob.size();j++){
                //拼接活动类型,名称,创建时间转成字符串
                JSONObject imp = (JSONObject) ob.get(j);
                String createTime = TimeTool.timestampToString(imp.getTimestamp("createDate"));
                imp.put("createDate",createTime);
                String title = "";
                if(imp.getInteger("impType")!=null&&imp.getIntValue("impType")!=3){
                    if(imp.getIntValue("impType")==5){
                        title = "商城";
                    } else {
                        GetConfigurationMainInfoReq.Builder req = GetConfigurationMainInfoReq.newBuilder();
                        req.setImpId(imp.getLong("impId"));
                        GetConfigurationMainInfoResp res = adminBlockingStub.getConfigurationMainInfo(req.build());
                        if(res.getCode()!=0){
                            throw new Exception(res.getMsg());
                        }
                        AddConfigurationMainReq.Builder d = res.getData().toBuilder();
                        title = d.getTitle();
                    }
                    imp.put("impName",title);
                } else {
                    JSONObject xboxInfo = xboxService.xboxInfo(imp.getLong("impId"));
                    if(!xboxInfo.getString("code").equals("00000")){
                        throw new Exception(xboxInfo.getString("msg"));
                    }
                    JSONObject xboxObj = xboxInfo.getJSONObject("data");
                    if(!StringTools.isNullOrBlank(xboxObj.getString("activityName"))){
                        imp.put("impName",xboxObj.getString("activityName"));
                    }
                }
            }
            int num = pageInfo.getPageNum();
            int total = (int) pageInfo.getTotal();
            int pages = pageInfo.getPages();
            object.put("num",num);
            object.put("total",total);
            object.put("pages",pages);
            object.put("pageSize",pageInfo.getPageSize());
            object.put("data",ob);
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject roleImpInfo(long roleId,long impId,long roleImpId) {
        JSONObject object = new JSONObject();
        try{
            //查角色活动主表，活动信息
            SysRoleImp imp = sysRoleImpDao.findOneById(roleId,impId);
            if(imp!=null&&imp.getId()>0){
                //角色活动数据
                object.put("roleImpId",(int)imp.getId());
                object.put("impType",(int)imp.getImpType());
                object.put("impId",(int)imp.getImpId());
                object.put("maskStatus",(int)imp.getMaskStatus());
                if(imp.getId()!=roleImpId){
                    throw new Exception("角色活动信息异常");
                }
                //报表机构数据
                List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(imp.getId());
                if(impOrg.size()>0){
                    JSONArray impOrgs = new JSONArray();
                    for(SysRoleImpOrg item:impOrg){
                        impOrgs.add((int)item.getOrgId());
                    }
                    object.put("orgId",impOrgs);
                }
                //报表数据
                List<SysRoleImpReport> impReport = sysRoleImpReportDao.findImpReportListByRoleImpId(imp.getId());
                if(impReport.size()>0){
                    JSONArray impReps = new JSONArray();
                    for(SysRoleImpReport item:impReport){
                        impReps.add((int)item.getReportId());
                    }
                    object.put("reportId",impReps);
                }
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject impReport(Integer type) {
        JSONObject object = new JSONObject();
        try{
            GetImpReportInfoByImpTypeReq.Builder req = GetImpReportInfoByImpTypeReq.newBuilder();
            req.setImpType(type);
            GetImpReportInfoByImpTypeResp re = adminBlockingStub.getImpReportInfoByImpType(req.build());
            if(re.getCode()!=0){
                throw new Exception(re.getMsg());
            }
            List<AdminImpReportDTO> list = new ArrayList<>();
            for(int i=0;i<re.getDataCount();i++){
                ImpReportInfoDTO d = re.getData(i);
                AdminImpReportDTO r = new AdminImpReportDTO();
                r.setReportType((int) d.getReportType());
                r.setReportId((int) d.getReportId());
                if(!StringTools.isNullOrBlank(d.getReportName())){
                    r.setReportName(d.getReportName());
                }
                list.add(r);
            }
            JSONArray jsonArray = new JSONArray(list);
            object.put("data",jsonArray);
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
    }

    @Override
    public JSONObject impReportList(long roleImpId) {
        JSONObject object = new JSONObject();
        try{
            List<SysRoleImpReport> list = sysRoleImpReportDao.findImpReportListByRoleImpId(roleImpId);
            if(list.size()>0){
                //有报表
                List<RoleImpReportInfoDTO> data = new ArrayList<>();
                for(SysRoleImpReport item:list){
                    RoleImpReportInfoDTO report = new RoleImpReportInfoDTO();
                    report.setRoleImpId((int) item.getRoleImpId());
                    report.setReportId((int) item.getReportId());
                    GetImpReportInfoByIdReq.Builder req = GetImpReportInfoByIdReq.newBuilder();
                    req.setReportId(item.getReportId());
                    GetImpReportInfoByIdResp res = adminBlockingStub.getImpReportInfoById(req.build());
                    if(res.getCode()!=0){
                        throw new Exception(res.getMsg());
                    }
                    ImpReportInfoDTO.Builder impReport = res.getData().toBuilder();
                    if(!StringTools.isNullOrBlank(impReport.getReportName())){
                        report.setReportName(impReport.getReportName());
                    }
                    data.add(report);
                }
                JSONArray jsonArray = new JSONArray(data);
                object.put("data",jsonArray);
            }
        }catch (Exception e){
            object.put("code","B0001");
            object.put("msg",e.getMessage());
        }
        return object;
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
        if(leader.getAgentOrgNames()!=null && leader.getAgentOrgNames().size()>0){
            req.addAllAgentNames(leader.getAgentOrgNames());
        } else {
            List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(leader.getRoleImpId());
            List<Long> list = new ArrayList<>();
            if(impOrg.size()>0){
                for(SysRoleImpOrg item:impOrg){
                    list.add(item.getOrgId());
                }
                GetImpDeptListByIdsReq.Builder reqq = GetImpDeptListByIdsReq.newBuilder();
                reqq.addAllId(list);
                GetImpDeptListByIdsResp.Builder res = adminBlockingStub.getImpDeptListByIds(reqq.build()).toBuilder();
                if(res.getCode()!=0){
                    throw new RuntimeException(res.getMsg());
                }
                List<ImpDeptInfoDTO> listReq = res.getDataList();
                List<String> agentNames = new ArrayList<>();
                for(ImpDeptInfoDTO item:listReq){
                    agentNames.add(item.getName());
                }
                req.addAllAgentNames(agentNames);
            }
        }
        if(leader.getExport()!=null){
            req.setExport(leader.getExport());
        }
        req.setImpId(leader.getImpId());
        req.setPageIndex(leader.getPageIndex());
        req.setPageSize(leader.getPageSize());


        TeamUpListResp.Builder res = omsBlockingStub.getLeaderList(req.build()).toBuilder();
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
        if(detailObj!=null){
            //遍历修改时间
            JSONArray detailArr = detailObj.getJSONArray("data");
            if(detailArr!=null&&detailArr.size()>0){
                for (int i =0;i<detailArr.size();i++){
                    JSONObject o = detailArr.getJSONObject(i);
                    Timestamp t = o.getTimestamp("createTime");
                    String tt = TimeTool.timestampToString(t);
                    o.put("createTime",tt);
                }
            }
        }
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
        if(member.getAgentOrgNames()!=null && member.getAgentOrgNames().size()>0){
            req.addAllAgentNames(member.getAgentOrgNames());
        } else {
            List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(member.getRoleImpId());
            List<Long> list = new ArrayList<>();
            if(impOrg.size()>0){
                for(SysRoleImpOrg item:impOrg){
                    list.add(item.getOrgId());
                }
                GetImpDeptListByIdsReq.Builder reqq = GetImpDeptListByIdsReq.newBuilder();
                reqq.addAllId(list);
                GetImpDeptListByIdsResp.Builder res = adminBlockingStub.getImpDeptListByIds(reqq.build()).toBuilder();
                if(res.getCode()!=0){
                    throw new RuntimeException(res.getMsg());
                }
                List<ImpDeptInfoDTO> listReq = res.getDataList();
                List<String> agentNames = new ArrayList<>();
                for(ImpDeptInfoDTO item:listReq){
                    agentNames.add(item.getName());
                }
                req.addAllAgentNames(agentNames);
            }
        }
        if(member.getExport()!=null){
            req.setExport(member.getExport());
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
        if(member.getAgentOrgNames()!=null && member.getAgentOrgNames().size()>0){
            req.addAllAgentNames(member.getAgentOrgNames());
        } else {
            List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(member.getRoleImpId());
            List<Long> list = new ArrayList<>();
            if(impOrg.size()>0){
                for(SysRoleImpOrg item:impOrg){
                    list.add(item.getOrgId());
                }
                GetImpDeptListByIdsReq.Builder reqq = GetImpDeptListByIdsReq.newBuilder();
                reqq.addAllId(list);
                GetImpDeptListByIdsResp.Builder res = adminBlockingStub.getImpDeptListByIds(reqq.build()).toBuilder();
                if(res.getCode()!=0){
                    throw new RuntimeException(res.getMsg());
                }
                List<ImpDeptInfoDTO> listReq = res.getDataList();
                List<String> agentNames = new ArrayList<>();
                for(ImpDeptInfoDTO item:listReq){
                    agentNames.add(item.getName());
                }
                req.addAllAgentNames(agentNames);
            }
        }
        if(member.getExport()!=null){
            req.setExport(member.getExport());
        }
        req.setImpId(member.getImpId());
        req.setPageIndex(member.getPageIndex());
        req.setPageSize(member.getPageSize());
        if(member.getImpType()!=null){
            req.setImpType(member.getImpType());
        }
        if(member.getWriteOffStatus()!=null){
            req.setWriteOffStatus(member.getWriteOffStatus());
        }
        if(member.getProductName()!=null){
            req.setProductName(member.getProductName());
        }
        if(member.getProductType()!=null){
            req.setProductType(member.getProductType());
        }
        if(member.getExchangeStatus()!=null){
            req.setExchangeStatus(member.getExchangeStatus());
        }
        if(!StringTools.isNullOrBlank(member.getExchangeNo())){
            req.setExchangeNo(member.getExchangeNo());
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
    public List<LeaderListExportVo> roleImpReportList(JSONArray arr) {
        List<LeaderListExportVo> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            LeaderListExportVo excelData = new LeaderListExportVo();
            JSONObject o = arr.getJSONObject(i);
            if(!StringTools.isNullOrBlank(o.getString("orderNo"))){
                excelData.setOrderNo(o.getString("orderNo"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userPhone"))){
                excelData.setUserPhone(o.getString("userPhone"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userNickname"))){
                excelData.setUserName(o.getString("userNickname"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userHelpName"))){
                excelData.setHelpName(o.getString("userHelpName"));
            }
            //奖品列表少，助力人手机号
            if(!StringTools.isNullOrBlank(o.getString("userHelpPhone"))){
                excelData.setHelpPhone(o.getString("userHelpPhone"));
            }
            JSONObject agent = o.getJSONObject("agent");
            if(!StringTools.isNullOrBlank(agent.getString("agentPhone"))){
                excelData.setAgentPhone(agent.getString("agentPhone"));
            }
            if(!StringTools.isNullOrBlank(agent.getString("agentName"))){
                excelData.setAgentName(agent.getString("agentName"));
            }
            if(!StringTools.isNullOrBlank(agent.getString("agentCode"))){
                excelData.setAgentCode(agent.getString("agentCode"));
            }
            if(!StringTools.isNullOrBlank(agent.getString("agentOrg"))){
                excelData.setAgentOrg(agent.getString("agentOrg"));
            }

            if(!StringTools.isNullOrBlank(o.getString("productName"))){
                excelData.setProductName(o.getString("productName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                excelData.setCreateTime(o.getString("createTime"));
            }
            if(o.getIntValue("status")==1){
                excelData.setStatus("进行中");
            }
            if(o.getIntValue("status")==2){
                excelData.setStatus("失败");
            }
            if(o.getIntValue("status")==3){
                excelData.setStatus("成功");
            }
            if(!StringTools.isNullOrBlank(o.getString("writeOffPhone"))){
                excelData.setWriteOffPhone(o.getString("writeOffPhone"));
            }
            if(o.getIntValue("writeOffStatus")==1){
                excelData.setWriteOffStatus("待核销");
            }
            if(o.getIntValue("writeOffStatus")==2){
                excelData.setWriteOffStatus("已核销");
            }
            if(o.getIntValue("writeOffStatus")==3){
                excelData.setWriteOffStatus("无需核销");
            }
            if(!StringTools.isNullOrBlank(o.getString("writeOffTime"))){
                excelData.setWriteOffTime(o.getString("writeOffTime"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public List<WalkingSignInListExportVo> walkingSignInList(JSONArray arr) {
        List<WalkingSignInListExportVo> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            WalkingSignInListExportVo excelData = new WalkingSignInListExportVo();
            JSONObject o = arr.getJSONObject(i);
            excelData.setAccountId(o.getIntValue("accountId"));
            if(!StringTools.isNullOrBlank(o.getString("phone"))){
                excelData.setPhone(o.getString("phone"));
            }
            if(!StringTools.isNullOrBlank(o.getString("name"))){
                excelData.setName(o.getString("name"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentCode"))){
                excelData.setAgentCode(o.getString("agentCode"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentName"))){
                excelData.setAgentName(o.getString("agentName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentOrg"))){
                excelData.setAgentOrg(o.getString("agentOrg"));
            }
            excelData.setQty((int) o.getLongValue("qty"));
            if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                excelData.setCreateTime(o.getString("createTime"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public List<WalkingAccountInfoListExportVo> walkingAccountInfoList(JSONArray arr) {
        List<WalkingAccountInfoListExportVo> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            WalkingAccountInfoListExportVo excelData = new WalkingAccountInfoListExportVo();
            JSONObject o = arr.getJSONObject(i);
            excelData.setAccountId(o.getIntValue("accountId"));
            if(!StringTools.isNullOrBlank(o.getString("phone"))){
                excelData.setPhone(o.getString("phone"));
            }
            if(!StringTools.isNullOrBlank(o.getString("name"))){
                excelData.setName(o.getString("name"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentCode"))){
                excelData.setAgentCode(o.getString("agentCode"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentName"))){
                excelData.setAgentName(o.getString("agentName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("agentOrg"))){
                excelData.setAgentOrg(o.getString("agentOrg"));
            }
            excelData.setQty((int) o.getLongValue("qty"));
            if(o.getInteger("type")!=null){
                if(o.getInteger("type")==2){
                    excelData.setType("团员");
                } else if (o.getInteger("type")==1){
                    excelData.setType("团长");
                }
            }
            if(!StringTools.isNullOrBlank(o.getString("leaderName"))){
                excelData.setLeaderName(o.getString("leaderName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("leaderPhone"))){
                excelData.setLeaderPhone(o.getString("leaderPhone"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public List<WalkingOrderListExportVo> walkingOrderList(JSONArray arr) throws MalformedURLException {
        List<WalkingOrderListExportVo> excelDataList = new ArrayList<>();
        for (int i=0;i<arr.size();i++) {
            WalkingOrderListExportVo excelData = new WalkingOrderListExportVo();
            JSONObject o = arr.getJSONObject(i);
            if(!StringTools.isNullOrBlank(o.getString("orderNo"))){
                excelData.setOrderNo(o.getString("orderNo"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userPhone"))){
                excelData.setPhone(o.getString("userPhone"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userNickname"))){
                excelData.setName(o.getString("userNickname"));
            }
            if(o.getJSONObject("agent")!=null){
                JSONObject agent = o.getJSONObject("agent");
                if(!StringTools.isNullOrBlank(agent.getString("agentCode"))){
                    excelData.setAgentCode(agent.getString("agentCode"));
                }
                if(!StringTools.isNullOrBlank(agent.getString("agentOrg"))){
                    excelData.setAgentOrg(agent.getString("agentOrg"));
                }
            }
            excelData.setAmount((int) o.getLongValue("amount"));
            if(!StringTools.isNullOrBlank(o.getString("createTime"))){
                excelData.setCreateTime(o.getString("createTime"));
            }
            if(!StringTools.isNullOrBlank(o.getString("productImg"))){

                excelData.setProductImg(new URL(o.getString("productImg")));
            }
            if(!StringTools.isNullOrBlank(o.getString("productName"))){
                excelData.setProductName(o.getString("productName"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userNickname"))){
                excelData.setName(o.getString("userNickname"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userNickname"))){
                excelData.setName(o.getString("userNickname"));
            }
            if(!StringTools.isNullOrBlank(o.getString("userNickname"))){
                excelData.setName(o.getString("userNickname"));
            }
            if(o.getInteger("writeOffStatus")!=null){
                if(o.getInteger("writeOffStatus")==2){
                    excelData.setWriteOffStatus("已核销");
                } else if (o.getInteger("writeOffStatus")==1){
                    excelData.setWriteOffStatus("未核销");
                }
            }
            if(!StringTools.isNullOrBlank(o.getString("writeOffTime"))){
                excelData.setWriteOffTime(o.getString("writeOffTime"));
            }
            if(!StringTools.isNullOrBlank(o.getString("writeOffPhone"))){
                excelData.setWriteOffPhone(o.getString("writeOffPhone"));
            }
            if(o.getInteger("productType")!=null){
                if(o.getInteger("productType")==2){
                    excelData.setProductType("虚拟商品");
                } else if (o.getInteger("productType")==1){
                    excelData.setProductType("实物商品");
                }
            }
            if(o.getInteger("exchangeStatus")!=null){
                if(o.getInteger("exchangeStatus")==2){
                    excelData.setExchangeStatus("已兑换");
                } else if (o.getInteger("exchangeStatus")==1){
                    excelData.setExchangeStatus("未兑换");
                }
            }
            if(!StringTools.isNullOrBlank(o.getString("exchangeTime"))){
                excelData.setExchangeTime(o.getString("exchangeTime"));
            }
            excelDataList.add(excelData);
        }
        return excelDataList;
    }

    @Override
    public List<String> defaultAgentOrgNames(Integer roleImpId) {
        List<String> result = new ArrayList<>();
        List<SysRoleImpOrg> impOrg = sysRoleImpOrgDao.findImpOrgListByRoleImpId(roleImpId);
        List<Long> list = new ArrayList<>();
        if(impOrg.size()>0){
            for(SysRoleImpOrg item:impOrg){
                list.add(item.getOrgId());
            }
            GetImpDeptListByIdsReq.Builder reqq = GetImpDeptListByIdsReq.newBuilder();
            reqq.addAllId(list);
            GetImpDeptListByIdsResp.Builder res = adminBlockingStub.getImpDeptListByIds(reqq.build()).toBuilder();
            if(res.getCode()!=0){
                throw new RuntimeException(res.getMsg());
            }
            List<ImpDeptInfoDTO> listReq = res.getDataList();
            List<String> agentNames = new ArrayList<>();
            for(ImpDeptInfoDTO item:listReq){
                agentNames.add(item.getName());
            }
            result =  agentNames;
        }
        return result;
    }
}
