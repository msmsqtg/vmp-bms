/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.job.service;

import com.vmp.bms.common.page.PageData;
import com.vmp.bms.common.service.BaseService;
import com.vmp.bms.job.dto.ScheduleJobLogDTO;
import com.vmp.bms.job.entity.ScheduleJobLogEntity;

import java.util.Map;

/**
 * 定时任务日志
 *
 * @author Mark xiejn@qq.com
 */
public interface ScheduleJobLogService extends BaseService<ScheduleJobLogEntity> {

	PageData<ScheduleJobLogDTO> page(Map<String, Object> params);

	ScheduleJobLogDTO get(Long id);
}
