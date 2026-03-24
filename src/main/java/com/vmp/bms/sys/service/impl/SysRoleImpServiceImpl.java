package com.vmp.bms.sys.service.impl;

import com.vmp.bms.sys.dao.SysRoleImpDao;
import com.vmp.bms.sys.entity.SysRoleImp;
import com.vmp.bms.sys.service.SysRoleImpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysRoleImpServiceImpl implements SysRoleImpService {
    @Autowired
    private SysRoleImpDao sysRoleImpDao;
    @Override
    public List<SysRoleImp> getImpIdList(List<Long> roleIds) {
        return sysRoleImpDao.getImpIdList(roleIds);
    }
}
