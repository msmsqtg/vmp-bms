/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.log.dao;

import com.vmp.bms.common.dao.BaseDao;
import com.vmp.bms.log.entity.SysLogErrorEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 异常日志
 *
 * @author Mark xiejn@qq.com
 * @since 1.0.0
 */
@Mapper
public interface SysLogErrorDao extends BaseDao<SysLogErrorEntity> {
	
}
