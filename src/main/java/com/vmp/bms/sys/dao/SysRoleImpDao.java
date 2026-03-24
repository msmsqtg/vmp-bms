package com.vmp.bms.sys.dao;

import com.vmp.bms.sys.entity.SysRoleImp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleImpDao {
    void delete(long id);
    void add(SysRoleImp roleImp);
    void update(SysRoleImp roleImp);
    SysRoleImp findOneById(long roleId,long impId);
    SysRoleImp findOneByKeyId(long id);
    List<SysRoleImp> getImpIdList(@Param("ids") List<Long> ids);
    List<SysRoleImp> findListByRoleId(@Param("roleId") long roleId,@Param("impType") Integer impType,@Param("impId") Integer impId);
}
