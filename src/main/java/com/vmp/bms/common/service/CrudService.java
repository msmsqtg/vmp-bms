/**
 * Copyright (c) 2018 鼎翰文化股份有限公司 All rights reserved.
 * <p>
 * 
 * <p>
 * 
 */

package com.vmp.bms.common.service;

import com.vmp.bms.common.page.PageData;

import java.util.List;
import java.util.Map;

/**
 *  CRUD基础服务接口
 *
 * @author Mark wenjunchi@csdh.com
 */
public interface CrudService<T, D> extends BaseService<T> {

    PageData<D> page(Map<String, Object> params);

    List<D> list(Map<String, Object> params);

    D get(Long id);

    void save(D dto);

    void update(D dto);

    void delete(Long[] ids);

}