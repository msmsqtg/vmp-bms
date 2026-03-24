/**
 * Copyright (c) 2018-2020 神雀网络 All rights reserved.
 * <p>
 * https://www.sqqmall.com
 * <p>
 * 
 */

package com.vmp.bms.common.utils;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vmp.bms.common.constant.Constant;

import java.util.Map;

/**
 * 查询参数
 *
 * @author Mark chenff@sqqmall.com
 */
public class Query<T> {
   
   public IPage<T> getPage(Map<String, Object> params) {
      return this.getPage(params, null, false);
   }
   
   public IPage<T> getPage(Map<String, Object> params, String defaultOrderField, boolean isAsc) {
      //分页参数
      long curPage = 1;
      long limit = 10;
      
      if (params.get(Constant.PAGE) != null) {
         curPage = Long.valueOf(params.get(Constant.PAGE) + "");
      }
      if (params.get(Constant.LIMIT) != null) {
         limit = Long.valueOf((params.get(Constant.LIMIT) + ""));
      }
      
      //分页对象
      Page<T> page = new Page<>(curPage, limit);
      
      //分页参数
      params.put(Constant.PAGE, page);
      
      //排序字段
      String orderField = (String) params.get(Constant.ORDER_FIELD);
      String order = (String) params.get(Constant.ORDER);
      
      //前端字段排序
      if (StrUtil.isNotBlank(orderField) && StrUtil.isNotBlank(order)) {
         if (Constant.ASC.equalsIgnoreCase(order)) {
            return page.addOrder(OrderItem.asc(orderField));
         } else {
            return page.addOrder(OrderItem.desc(orderField));
         }
      }
      
      //没有排序字段，则不排序
      if (StrUtil.isBlank(defaultOrderField)) {
         return page;
      }
      
      //默认排序
      if (isAsc) {
         page.addOrder(OrderItem.asc(defaultOrderField));
      } else {
         page.addOrder(OrderItem.desc(defaultOrderField));
      }
      
      return page;
   }
}
