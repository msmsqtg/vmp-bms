package com.vmp.bms.modules.report.service;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.vmp.bms.modules.report.pojo.ImpAdminDept;

import java.util.List;
import java.util.Map;


public interface AdminReportService {
    JSONObject adminUserDeptAdd(long creator,String name,String remark,long pid) throws Exception;//新增
    JSONObject adminUserDeptSearch(String no,String name,long status,long creator,long pid,int pageIndex,int pageSize) throws JsonProcessingException;//列表
    JSONObject adminUserDeptUpdate(long id,long creator,String name,String remark,long pid) throws Exception;//编辑
    JSONObject adminUserDeptUpdateStatus(long creator,List<Long> ids,long status) throws Exception;//禁用和删除
    List<Map<String, Object>> adminUserDeptSearchTree(String no,String name,long status,long creator,long pid);//列表树
    List<Map<String, Object>> adminUserDeptSearchTreeH5(String no,String name,long status,long creator,long pid);//列表树
    List<Map<String, Object>> adminUserDeptSearchTreeByListH5(List<ImpAdminDept> list);
    JSONObject getImpReportListByImpType(int impType);
    JSONObject getTopDeptByCreator(long creator);
    JSONObject getTopDeptByCreator(long creator,int pageIndex,int pageSize) throws JsonProcessingException;
    JSONObject isDescendantOfParentByPath(String orgName,long topDeptId);
    JSONObject isDescendantOfParentByPathExcludeSelf(String orgName,long topDeptId,long id);
    JSONObject isDescendantOfParentByPathUsable(String orgName,long topDeptId);
    JSONObject getTopDeptIdByPid(long creator, long pid);
}