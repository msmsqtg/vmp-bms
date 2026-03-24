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
import com.vmp.bms.log.dto.SysLogLoginDTO;
import com.vmp.bms.log.entity.SysLogLoginEntity;

import java.util.List;
import java.util.Map;

/**
 * 登录日志
 *
 * @author Mark xiejn@qq.com
 * @since 1.0.0
 */
public interface SysLogLoginService extends BaseService<SysLogLoginEntity> {

    PageData<SysLogLoginDTO> page(Map<String, Object> params);

    List<SysLogLoginDTO> list(Map<String, Object> params);

    void save(SysLogLoginEntity entity);
}