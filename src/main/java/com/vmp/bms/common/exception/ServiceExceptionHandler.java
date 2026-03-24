/**
 * Copyright (c) 2018 鼎翰文化股份有限公司 All rights reserved.
 * <p>
 * 
 * <p>
 * 
 */

package com.vmp.bms.common.exception;

import cn.hutool.core.map.MapUtil;
import com.vmp.bms.common.utils.HttpContextUtils;
import com.vmp.bms.common.utils.IpUtils;
import com.vmp.bms.common.utils.JsonUtils;
import com.vmp.bms.common.utils.Result;
import com.vmp.bms.log.entity.SysLogErrorEntity;
import com.vmp.bms.log.service.SysLogErrorService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;


/**
 * 异常处理器
 *
 * @author Mark wenjunchi@csdh.com
 * @since 1.0.0
 */
@Slf4j
@RestControllerAdvice
@AllArgsConstructor
public class ServiceExceptionHandler {
   private final SysLogErrorService sysLogErrorService;
   
   /**
    * 处理自定义异常
    */
   @ExceptionHandler(ServiceException.class)
   public Result handleRenException(ServiceException ex) {
      Result result = new Result();
      result.error(ex.getCode(), ex.getMsg());
      
      return result;
   }
   
   @ExceptionHandler(DuplicateKeyException.class)
   public Result handleDuplicateKeyException(DuplicateKeyException ex) {
      Result result = new Result();
      result.error(ErrorCode.DB_RECORD_EXISTS);
      
      return result;
   }
   
   @ExceptionHandler(Exception.class)
   public Result handleException(Exception ex) {
      log.error(ex.getMessage(), ex);
      
      saveLog(ex);
      return new Result().error(ex.getMessage());
   }
   
//   @ExceptionHandler(Throwable.class)
//   @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//   public Result Throwable(Throwable e) {
//      log.error(e.getMessage(), e);
//      //  return R.fail(ResultCode.INTERNAL_SERVER_ERROR, (Func.isEmpty(e.getMessage()) ? ResultCode.INTERNAL_SERVER_ERROR.getMessage() : e.getMessage()));
//      return new Result().error("服务器内部错误");
//   }
   
   @ExceptionHandler(IllegalArgumentException.class)
   @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
   public Result Throwable(Exception e) {
      log.error(e.getMessage(), e);
      //  return R.fail(ResultCode.INTERNAL_SERVER_ERROR, (Func.isEmpty(e.getMessage()) ? ResultCode.INTERNAL_SERVER_ERROR.getMessage() : e.getMessage()));
      return new Result().error(e.getMessage());
   }
   
   /**
    * 保存异常日志
    */
   private void saveLog(Exception ex) {
      SysLogErrorEntity log = new SysLogErrorEntity();
      
      //请求相关信息
      HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
      log.setIp(IpUtils.getIpAddr(request));
      log.setUserAgent(request.getHeader(HttpHeaders.USER_AGENT));
      log.setRequestUri(request.getRequestURI());
      log.setRequestMethod(request.getMethod());
      Map<String, String> params = HttpContextUtils.getParameterMap(request);
      if (MapUtil.isNotEmpty(params)) {
         log.setRequestParams(JsonUtils.toJsonString(params));
      }
      
      //异常信息
      log.setErrorInfo(ExceptionUtils.getErrorStackTrace(ex));
      
      //保存
      sysLogErrorService.save(log);
   }
}