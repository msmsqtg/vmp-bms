/**
 *
 *
 *
 *
 *
 */

package com.vmp.bms.sys.service;

import com.vmp.bms.sys.dto.SysDictTypeDTO;
import com.vmp.bms.sys.entity.DictType;
import com.vmp.bms.sys.entity.SysDictTypeEntity;
import com.vmp.bms.common.page.PageData;
import com.vmp.bms.common.service.BaseService;

import java.util.List;
import java.util.Map;

/**
 * 数据字典
 *
 * @author Mark xiejn@qq.com
 */
public interface SysDictTypeService extends BaseService<SysDictTypeEntity> {

    PageData<SysDictTypeDTO> page(Map<String, Object> params);

    SysDictTypeDTO get(Long id);

    void save(SysDictTypeDTO dto);

    void update(SysDictTypeDTO dto);

    void delete(Long[] ids);

    /**
     * 获取所有字典
     */
    List<DictType> getAllList();

}