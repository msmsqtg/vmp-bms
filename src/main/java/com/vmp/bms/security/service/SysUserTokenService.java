/**
 *
 *
 *
 *
 *
 */

package com.vmp.bms.security.service;

import com.vmp.bms.common.service.BaseService;
import com.vmp.bms.common.utils.Result;
import com.vmp.bms.security.entity.SysUserTokenEntity;

/**
 * 用户Token
 * 
 * @author Mark xiejn@qq.com
 */
public interface SysUserTokenService extends BaseService<SysUserTokenEntity> {

	/**
	 * 生成token
	 * @param userId  用户ID
	 */
	Result createToken(Long userId);

	/**
	 * 退出，修改token值
	 * @param userId  用户ID
	 */
	void logout(Long userId);

}