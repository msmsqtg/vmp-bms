package com.vmp.bms.sys.dao;

import com.vmp.bms.sys.entity.SysRoleImpReport;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleImpReportDao {
    void add(List<SysRoleImpReport> roleImpReport);
    void deleteByRoleImpId(long roleImpId);//同一角色不重复绑定活动
    List<SysRoleImpReport> findImpReportListByRoleImpId(long roleImpId);
}
