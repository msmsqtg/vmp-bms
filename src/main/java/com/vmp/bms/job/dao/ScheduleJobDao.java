/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.job.dao;

import com.vmp.bms.job.entity.ScheduleJobEntity;
import com.vmp.bms.common.dao.BaseDao;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 定时任务
 *
 * @author Mark xiejn@qq.com
 */
@Mapper
public interface ScheduleJobDao extends BaseDao<ScheduleJobEntity> {
	
	/**
	 * 批量更新状态
	 */
	int updateBatch(Map<String, Object> map);
}
