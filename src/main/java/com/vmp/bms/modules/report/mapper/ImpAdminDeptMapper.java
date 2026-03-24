package com.vmp.bms.modules.report.mapper;

import com.vmp.bms.modules.report.pojo.ImpAdminDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ImpAdminDeptMapper {
    void add(ImpAdminDept dept);
    void update(ImpAdminDept dept);
    ImpAdminDept findOneByName(long creator, String name);
    ImpAdminDept findOneByIdAndCreator(long creator, long id);
    ImpAdminDept findOneByNameAndId(long creator, String name, long id);
    ImpAdminDept findOneById(long id);
    List<ImpAdminDept> getImpAdminDeptInfo(
            @Param("no") String no,
            @Param("name") String name,
            @Param("status") long status,
            @Param("creator") long creator,
            @Param("pid") long pid);
    List<ImpAdminDept> getImpAdminDeptInfoH5(
            @Param("no") String no,
            @Param("name") String name,
            @Param("status") long status,
            @Param("creator") long creator,
            @Param("pid") long pid);

    boolean isLeafDept(int id);
    List<ImpAdminDept> findTopDeptListByCreator(long creator);
    Boolean isDescendantOfParentByPath(String orgName,long topDeptId);
    Boolean isDescendantOfParentByPathUsable(String orgName,long topDeptId);
    Boolean isDescendantOfParentByPathExcludeSelf(String orgName,long topDeptId,long id);
    void updateBatch(List<Long> ids,long status,long updater);
    List<ImpAdminDept> findImpDeptListByIds(List<Long> ids);
    ImpAdminDept findOneByTopIdAndName(long topDeptId, String name);
}
