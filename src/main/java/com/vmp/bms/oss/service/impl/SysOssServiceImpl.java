/**
 * 
 *
 * 
 *
 * 
 */

package com.vmp.bms.oss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vmp.bms.common.constant.Constant;
import com.vmp.bms.common.page.PageData;
import com.vmp.bms.common.service.impl.BaseServiceImpl;
import com.vmp.bms.oss.dao.SysOssDao;
import com.vmp.bms.oss.entity.SysOssEntity;
import com.vmp.bms.oss.service.SysOssService;
import org.springframework.stereotype.Service;

import java.util.Map;


@Service
public class SysOssServiceImpl extends BaseServiceImpl<SysOssDao, SysOssEntity> implements SysOssService {

	@Override
	public PageData<SysOssEntity> page(Map<String, Object> params) {
		IPage<SysOssEntity> page = baseDao.selectPage(
			getPage(params, Constant.CREATE_DATE, false),
			new QueryWrapper<>()
		);
		return getPageData(page, SysOssEntity.class);
	}
}
