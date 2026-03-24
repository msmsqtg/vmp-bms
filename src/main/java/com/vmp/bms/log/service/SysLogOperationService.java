/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.log.service;

import com.vmp.bms.common.page.PageData;
import com.vmp.bms.common.service.BaseService;
import com.vmp.bms.log.entity.SysLogOperationEntity;
import com.vmp.bms.log.dto.SysLogOperationDTO;

import java.util.List;
import java.util.Map;

/**
 * 操作日志
 *
 * @author Mark xiejn@qq.com
 * @since 1.0.0
 */
public interface SysLogOperationService extends BaseService<SysLogOperationEntity> {

    PageData<SysLogOperationDTO> page(Map<String, Object> params);

    List<SysLogOperationDTO> list(Map<String, Object> params);

    void save(SysLogOperationEntity entity);
}