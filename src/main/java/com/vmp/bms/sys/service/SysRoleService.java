/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.sys.service;


import com.vmp.bms.sys.dto.SysRoleDTO;
import com.vmp.bms.sys.entity.SysRoleEntity;
import com.vmp.bms.common.page.PageData;
import com.vmp.bms.common.service.BaseService;

import java.util.List;
import java.util.Map;


/**
 * 角色
 * 
 * @author Mark xiejn@qq.com
 */
public interface SysRoleService extends BaseService<SysRoleEntity> {

	PageData<SysRoleDTO> page(Map<String, Object> params);

	List<SysRoleDTO> list(Map<String, Object> params);

	SysRoleDTO get(Long id);

	void save(SysRoleDTO dto);

	void update(SysRoleDTO dto);

	void delete(Long[] ids);

}
