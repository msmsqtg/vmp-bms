package com.vmp.bms.sys.service;

import com.vmp.bms.sys.entity.SysRoleImp;

import java.util.List;

public interface SysRoleImpService {
    List<SysRoleImp> getImpIdList(List<Long> roleIds);
}
