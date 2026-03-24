/**
 * 
 *
 *
 *
 *
 */

package com.vmp.bms.job.dao;

import com.vmp.bms.job.entity.ScheduleJobLogEntity;
import com.vmp.bms.common.dao.BaseDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务日志
 *
 * @author Mark xiejn@qq.com
 */
@Mapper
public interface ScheduleJobLogDao extends BaseDao<ScheduleJobLogEntity> {
	
}
