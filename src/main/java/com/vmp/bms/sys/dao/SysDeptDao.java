/**
 *
 *
 *
 *
 *
 */

package com.vmp.bms.sys.dao;

import com.vmp.bms.sys.entity.SysDeptEntity;
import com.vmp.bms.common.dao.BaseDao;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 部门管理
 * 
 * @author Mark xiejn@qq.com
 */
@Mapper
public interface SysDeptDao extends BaseDao<SysDeptEntity> {

    List<SysDeptEntity> getList(Map<String, Object> params);

    SysDeptEntity getById(Long id);

    /**
     * 获取所有部门的id、pid列表
     */
    List<SysDeptEntity> getIdAndPidList();

    /**
     * 根据部门ID，获取所有子部门ID列表
     * @param id   部门ID
     */
    List<Long> getSubDeptIdList(String id);

    SysDeptEntity getByNameAndTopId(Long deptId, String name);
}