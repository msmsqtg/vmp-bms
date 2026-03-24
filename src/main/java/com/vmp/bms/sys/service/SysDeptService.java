/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.sys.service;

import com.vmp.bms.sys.dto.SysDeptDTO;
import com.vmp.bms.sys.entity.SysDeptEntity;
import com.vmp.bms.common.service.BaseService;

import java.util.List;
import java.util.Map;

/**
 * 部门管理
 * 
 * @author Mark xiejn@qq.com
 */
public interface SysDeptService extends BaseService<SysDeptEntity> {

	List<SysDeptDTO> list(Map<String, Object> params);

	SysDeptDTO get(Long id);

	void save(SysDeptDTO dto);

	void update(SysDeptDTO dto);

	void delete(Long id);

	/**
	 * 根据部门ID，获取本部门及子部门ID列表
	 * @param id   部门ID
	 */
	List<Long> getSubDeptIdList(Long id);
	
	/**
	 * 获取顶级机构列表
	 */
	List<SysDeptDTO> getTopDeptList();
	
	/**
	 * 根据ID获取顶级机构
	 * @param id 顶级机构ID
	 */
	List<SysDeptDTO> getTopDeptList(Long id);

	SysDeptEntity checkDeptExistByNameAndTopId(Long deptId, String deptName);
}