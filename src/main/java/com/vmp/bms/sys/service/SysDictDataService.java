/**
 *
 *
 *
 *
 *
 */

package com.vmp.bms.sys.service;

import com.vmp.bms.common.page.PageData;
import com.vmp.bms.common.service.BaseService;
import com.vmp.bms.sys.dto.SysDictDataDTO;
import com.vmp.bms.sys.entity.SysDictDataEntity;

import java.util.Map;

/**
 * 数据字典
 *
 * @author Mark xiejn@qq.com
 */
public interface SysDictDataService extends BaseService<SysDictDataEntity> {

    PageData<SysDictDataDTO> page(Map<String, Object> params);

    SysDictDataDTO get(Long id);

    void save(SysDictDataDTO dto);

    void update(SysDictDataDTO dto);

    void delete(Long[] ids);

}