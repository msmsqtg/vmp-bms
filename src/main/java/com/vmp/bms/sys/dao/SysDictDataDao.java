/**
 *
 *
 *
 *
 *
 */

package com.vmp.bms.sys.dao;

import com.vmp.bms.sys.entity.DictData;
import com.vmp.bms.sys.entity.SysDictDataEntity;
import com.vmp.bms.common.dao.BaseDao;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典数据
 *
 * @author Mark xiejn@qq.com
 */
@Mapper
public interface SysDictDataDao extends BaseDao<SysDictDataEntity> {

    /**
     * 字典数据列表
     */
    List<DictData> getDictDataList();
}
