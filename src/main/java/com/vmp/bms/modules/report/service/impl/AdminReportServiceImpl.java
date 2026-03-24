package com.vmp.bms.modules.report.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vmp.bms.modules.report.mapper.ImpActivityReportMapper;
import com.vmp.bms.modules.report.mapper.ImpAdminDeptMapper;
import com.vmp.bms.modules.report.mapper.ImpGennumberMapper;
import com.vmp.bms.modules.report.pojo.ImpActivityReport;
import com.vmp.bms.modules.report.pojo.ImpAdminDept;
import com.vmp.bms.modules.report.service.AdminReportService;
import com.vmp.bms.utils.HierarchyBuilder;
import com.vmp.bms.utils.PageUtils;
import com.vmp.bms.utils.StringTools;
import com.vmp.bms.utils.TimeTool;
import com.vmp.bms.utils.report.ReportProcedureDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AdminReportServiceImpl implements AdminReportService {
    private final ImpAdminDeptMapper deptMapper;
    private final ImpGennumberMapper gennumberMapper;
    private final ImpActivityReportMapper impActivityReportMapper;

    public AdminReportServiceImpl(ImpAdminDeptMapper deptMapper, ImpGennumberMapper gennumberMapper, ImpActivityReportMapper impActivityReportMapper) {
        this.deptMapper = deptMapper;
        this.gennumberMapper = gennumberMapper;
        this.impActivityReportMapper = impActivityReportMapper;
    }

    @Override
    public JSONObject adminUserDeptAdd(long creator, String name, String remark,long pid) throws Exception {
        ImpAdminDept dept = new ImpAdminDept();
        dept.setCreator(creator);
        if(!StringTools.isNullOrBlank(name)){
            dept.setName(name);
        }
        if(!StringTools.isNullOrBlank(remark)){
            dept.setRemark(remark);
        }
        ReportProcedureDTO o = gennumberMapper.processStringProcedure("dept");
        String no = o.getSerialno();
        if(!StringTools.isNullOrBlank(no)){
            dept.setNo(no);
        }
        if(pid>0){
            JSONObject topDept = this.getTopDeptIdByPid(creator,pid);
            if(!topDept.getString("code").equals("00000")){
                throw new RuntimeException(topDept.getString("msg"));
            }
            ImpAdminDept topDeptInfo = deptMapper.findOneById(topDept.getLong("data"));
            if(topDeptInfo==null){
                throw new Exception("一级机构不存在!");
            }
            if(topDeptInfo!=null&&topDeptInfo.getName().equals(name)){
                throw new Exception("机构名与一级重复!");
            }
            //判断一级下面是否有同名机构
            JSONObject checkDeptName = this.isDescendantOfParentByPath(name,topDept.getLong("data"));
            if(checkDeptName.getBoolean("data")){
                throw new Exception("当前公司已存在!");
            }
            //需要维护pids,查询父级的pids
            ImpAdminDept parentDept = deptMapper.findOneById(pid);
            if(parentDept==null){
                throw new Exception("上级机构不存在!");
            }
            if(parentDept.getCreator()!=creator){
                throw new Exception("机构归属异常!");
            }
            dept.setPid(pid);
            String parentIds;
            if(!StringTools.isNullOrBlank(parentDept.getPids())){
                parentIds = parentDept.getPids() + "," + pid;
            } else {
                parentIds = String.valueOf(pid);
            }
            dept.setPids(parentIds);
        } else {
            dept.setPids("0");
        }
        dept.setStatus(1);
        dept.setUpdater(creator);
        deptMapper.add(dept);
        JSONObject obj = new JSONObject();
        obj.put("id",dept.getId());
        return obj;
    }

    @Override
    public JSONObject adminUserDeptSearch(String no, String name, long status,long creator,long pid,int pageIndex,int pageSize) throws JsonProcessingException {
        JSONObject obj = new JSONObject();
        if(pageIndex<=0){
            pageIndex = 1;
        }
        if(pageSize<=0){
            pageSize = 10;
        }
        JSONObject data = PageUtils.getPageResult(pageIndex,pageSize,()->deptMapper.getImpAdminDeptInfo(no,name,status,creator,pid));
        JSONArray jsonArray = data.getJSONArray("data");

        for (int i=0;i<jsonArray.size();i++) {
            JSONObject object = jsonArray.getJSONObject(i);
            if (object.getLong("createDate") != null) {
                long updateTime = object.getLong("createDate");
                String updateTimeStr = TimeTool.timestampToString(updateTime, "");
                object.put("createDate", updateTimeStr);
            }
            if (object.getLong("updateDate") != null) {
                long updateTime = object.getLong("updateDate");
                String updateTimeStr = TimeTool.timestampToString(updateTime, "");
                object.put("updateDate", updateTimeStr);
            }
            if(object.getLong("pid")!=null&&object.getLong("pid")>0){
                //查上级机构编码和名称
                ImpAdminDept parent = deptMapper.findOneById(object.getLong("pid"));
                if(parent!=null){
                    if(!StringTools.isNullOrBlank(parent.getName())){
                        object.put("pName",parent.getName());
                    }
                    if(!StringTools.isNullOrBlank(parent.getNo())){
                        object.put("pNo",parent.getNo());
                    }
                }
            }
        }
        // 将 POJO 对象转换为 JSON 字符串
        obj.put("pages",data.getInteger("pages"));
        obj.put("total",data.getInteger("total"));
        obj.put("pageSize",data.getInteger("pageSize"));
        obj.put("pageNum",data.getInteger("pageNum"));
        obj.put("data",jsonArray);
        return obj;
    }

    @Override
    public JSONObject adminUserDeptUpdate(long id,long creator, String name, String remark,long pid) throws Exception {
        ImpAdminDept dept = deptMapper.findOneById(id);
        if(dept==null){
            throw new Exception("机构不存在");
        }
        if(!StringTools.isNullOrBlank(name)){
            //查顶级机构
            JSONObject topDeptInfo = this.getTopDeptIdByPid(creator,id);
            if(!topDeptInfo.getString("code").equals("00000")){
                throw new RuntimeException(topDeptInfo.getString("msg"));
            }

            ImpAdminDept topDept = deptMapper.findOneById(topDeptInfo.getLong("data"));
            if(topDept==null){
                throw new Exception("一级机构不存在!");
            }
            if(topDept!=null&&topDept.getName().equals(name)&&topDept.getId()!=id){
                throw new Exception("机构名与一级重复!");
            }

            JSONObject deptNameCheck = this.isDescendantOfParentByPathExcludeSelf("name",topDeptInfo.getLong("data"),id);
            if(deptNameCheck.getBoolean("data")){
                //通过名称查id
                throw new RuntimeException("当前公司已存在!");
            }
        }
        if(pid>0){
            //需要维护pids,查询父级的pids
            ImpAdminDept parentDept = deptMapper.findOneById(pid);
            if(parentDept==null){
                throw new Exception("上级机构不存在!");
            }
            if(parentDept.getCreator()!=creator){
                throw new Exception("机构归属异常!");
            }
            dept.setPid(pid);
            String parentIds;
            if(!StringTools.isNullOrBlank(parentDept.getPids())){
                parentIds = parentDept.getPids() + "," + pid;
            } else {
                parentIds = String.valueOf(pid);
            }
            dept.setPids(parentIds);
        }
        dept.setName(name);
        dept.setRemark(remark);
        dept.setUpdater(creator);
        deptMapper.update(dept);
        JSONObject obj = new JSONObject();
        obj.put("id",dept.getId());
        return obj;
    }

    @Override
    public JSONObject adminUserDeptUpdateStatus(long creator, List<Long> ids, long status) throws Exception {
        JSONObject obj = new JSONObject();
        if(ids.size()<=1){
            ImpAdminDept dept = deptMapper.findOneById(ids.get(0));
            if(dept==null&&dept.getId()<=0){
                throw new Exception("机构不存在");
            }
            if(status==2&&dept.getStatus()==3){
                throw new Exception("已删除的机构不能禁用");
            }
            dept.setStatus(status);
            dept.setUpdater(creator);
            deptMapper.update(dept);
            obj.put("id",dept.getId());
        } else {
            deptMapper.updateBatch(ids,status,creator);
            obj.put("id",1);
        }
        return obj;
    }

    @Override
    public List<Map<String, Object>> adminUserDeptSearchTree(String no, String name, long status, long creator, long pid){
        List<ImpAdminDept> lists = deptMapper.getImpAdminDeptInfo(no,name,status,creator,pid);
        ImpAdminDept dept = deptMapper.findOneById(pid);
        lists.add(dept);
        System.out.println("按层级构建树形结构 (List<Map<String, Object>>):");
        List<Map<String, Object>> organizationTree = HierarchyBuilder.buildOrganizationTree(lists, 0L);
        organizationTree.forEach(System.out::println);
        return organizationTree;
    }

    @Override
    public List<Map<String, Object>> adminUserDeptSearchTreeH5(String no, String name, long status, long creator, long pid) {
        List<ImpAdminDept> lists = deptMapper.getImpAdminDeptInfoH5(no,name,status,creator,pid);
        ImpAdminDept dept = deptMapper.findOneById(pid);
        lists.add(dept);
        System.out.println("按层级构建树形结构 (List<Map<String, Object>>):");
        List<Map<String, Object>> organizationTree = HierarchyBuilder.buildOrganizationTree(lists, 0L);
        organizationTree.forEach(System.out::println);
        return organizationTree;
    }

    @Override
    public List<Map<String, Object>> adminUserDeptSearchTreeByListH5(List<ImpAdminDept> list) {
        System.out.println("按层级构建树形结构 (List<Map<String, Object>>):");
        List<Map<String, Object>> organizationTree = HierarchyBuilder.buildOrganizationTree(list, 0L);
        organizationTree.forEach(System.out::println);
        return organizationTree;
    }

    @Override
    public JSONObject getTopDeptByCreator(long creator) {
        List<ImpAdminDept> list = deptMapper.findTopDeptListByCreator(creator);
        JSONObject obj = new JSONObject();
        obj.put("data",list);
        return obj;
    }

    @Override
    public JSONObject getTopDeptByCreator(long creator, int pageIndex, int pageSize) throws JsonProcessingException {
        if(pageIndex<=0){
            pageIndex = 1;
        }
        if(pageSize<=0){
            pageSize = 10;
        }

        JSONObject obj = PageUtils.getPageResult(pageIndex,pageSize,()->deptMapper.findTopDeptListByCreator(creator));
        // 将 POJO 对象转换为 JSON 字符串
        obj.put("pages",obj.getInteger("pages"));
        obj.put("total",obj.getInteger("total"));
        obj.put("pageSize",obj.getInteger("pageSize"));
        obj.put("pageNum",obj.getInteger("pageNum"));
        obj.put("data",obj.getJSONArray("data"));
        return obj;
    }

    @Override
    public JSONObject isDescendantOfParentByPath(String orgName, long topDeptId) {
        JSONObject obj = new JSONObject();
        Boolean res = deptMapper.isDescendantOfParentByPath(orgName,topDeptId);
        obj.put("data",res);
        return obj;
    }

    @Override
    public JSONObject isDescendantOfParentByPathExcludeSelf(String orgName, long topDeptId, long id) {
        JSONObject obj = new JSONObject();
        Boolean res = deptMapper.isDescendantOfParentByPathExcludeSelf(orgName,topDeptId,id);
        obj.put("data",res);
        return obj;
    }

    @Override
    public JSONObject isDescendantOfParentByPathUsable(String orgName, long topDeptId) {
        JSONObject obj = new JSONObject();
        Boolean res = deptMapper.isDescendantOfParentByPathUsable(orgName,topDeptId);
        obj.put("data",res);
        return obj;
    }

    @Override
    public JSONObject getTopDeptIdByPid(long creator, long pid) {
        JSONObject obj = new JSONObject();
        obj.put("code","00000");
        obj.put("msg","操作成功");
        try{
            Integer currentId = Math.toIntExact(pid);
            Integer parentId;
            while (pid > 0 && creator > 0){
                ImpAdminDept dept = deptMapper.findOneByIdAndCreator(creator,currentId);
                if (dept == null) {
                   throw new RuntimeException("机构不存在"); // 或者抛出异常，表示机构不存在
                }
                parentId = Math.toIntExact(dept.getPid());
                if (parentId == null || parentId == 0) {
                    obj.put("data",dept.getId());
                    return obj;
                }
                currentId = parentId;
            }
        }catch (Exception e){
            obj.put("code","B0001");
            obj.put("msg",e.getMessage());
        }
        return obj;
    }

    @Override
    public JSONObject getImpReportListByImpType(int impType) {
        JSONObject obj = new JSONObject();
        obj.put("code",0);
        obj.put("msg","操作成功");
        try{
            List<ImpActivityReport> list = impActivityReportMapper.findReportInfoByImpType(impType);
            if(list.size()>0){
                ObjectMapper objectMapper = new ObjectMapper();
                // 将 POJO 对象转换为 JSON 字符串
                String json = objectMapper.writeValueAsString(list);
                JSONArray data = JSON.parseArray(json);
                obj.put("data",data);
            }
        }catch (Exception e){
            obj.put("code",1);
            obj.put("msg",e.getMessage());
        }
        return obj;
    }
}
