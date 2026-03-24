/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.sys.dao;

import com.vmp.bms.sys.entity.DictType;
import com.vmp.bms.sys.entity.SysDictTypeEntity;
import com.vmp.bms.common.dao.BaseDao;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典类型
 *
 * @author Mark xiejn@qq.com
 */
@Mapper
public interface SysDictTypeDao extends BaseDao<SysDictTypeEntity> {

    /**
     * 字典类型列表
     */
    List<DictType> getDictTypeList();

}
