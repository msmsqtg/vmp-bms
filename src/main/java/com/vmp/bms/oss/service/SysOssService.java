/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.oss.service;

import com.vmp.bms.common.page.PageData;
import com.vmp.bms.common.service.BaseService;
import com.vmp.bms.oss.entity.SysOssEntity;

import java.util.Map;

/**
 * 文件上传
 * 
 * @author Mark xiejn@qq.com
 */
public interface SysOssService extends BaseService<SysOssEntity> {

	PageData<SysOssEntity> page(Map<String, Object> params);
}
