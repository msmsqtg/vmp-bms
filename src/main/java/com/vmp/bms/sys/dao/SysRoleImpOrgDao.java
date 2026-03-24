package com.vmp.bms.sys.dao;

import com.vmp.bms.sys.entity.SysRoleImpOrg;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleImpOrgDao {
    void add(List<SysRoleImpOrg> roleImpOrg);
    void deleteByRoleImpId(long roleImpId);//同一角色不重复绑定活动
    List<SysRoleImpOrg> findImpOrgListByRoleImpId(long roleImpId);
}
