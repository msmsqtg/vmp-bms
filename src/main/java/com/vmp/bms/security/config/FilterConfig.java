/**
 * 
 *
 *
 *
 *
 */

package com.vmp.bms.security.config;

import com.vmp.bms.common.xss.XssFilter;
import javax.servlet.DispatcherType;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.DelegatingFilterProxy;


/**
 * Filter配置
 *
 * @author Mark xiejn@qq.com
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean shiroFilterRegistration() {
        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setFilter(new DelegatingFilterProxy("shiroFilter"));
        //该值缺省为false，表示生命周期由SpringApplicationContext管理，设置为true则表示由ServletContainer管理
        registration.addInitParameter("targetFilterLifecycle", "true");
        registration.setEnabled(true);
        registration.setOrder(Integer.MAX_VALUE - 1);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Bean
    public FilterRegistrationBean xssFilterRegistration() {
        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setFilter(new XssFilter());
        registration.addUrlPatterns("/*");
        registration.setName("xssFilter");
        registration.setOrder(Integer.MAX_VALUE);
        return registration;
    }

//    @Bean
//    public FilterRegistrationBean corsFilterRegistration() {
//        FilterRegistrationBean registration = new FilterRegistrationBean();
//        registration.setFilter(new javax.servlet.Filter() {
//            @Override
//            public void doFilter(javax.servlet.ServletRequest request, javax.servlet.ServletResponse response, javax.servlet.FilterChain chain)
//                    throws java.io.IOException, javax.servlet.ServletException {
//                javax.servlet.http.HttpServletResponse res = (javax.servlet.http.HttpServletResponse) response;
//                javax.servlet.http.HttpServletRequest req = (javax.servlet.http.HttpServletRequest) request;
//
//                // 解决跨域的基本头
//                res.setHeader("Access-Control-Allow-Origin", req.getHeader("Origin"));
//                res.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
//                res.setHeader("Access-Control-Allow-Headers", "*");
//                res.setHeader("Access-Control-Allow-Credentials", "true");
//
//                // 【核心】解决 IP 变动带来的 PNA 403 问题
//                res.setHeader("Access-Control-Allow-Private-Network", "true");
//
//                // 如果是预检请求，直接返回 200，不进入后面的 Shiro 逻辑
//                if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
//                    res.setStatus(200);
//                    return;
//                }
//                chain.doFilter(request, response);
//            }
//        });
//        // 必须确保 Order 最小，优先级最高！
//        registration.setOrder(Integer.MIN_VALUE);
//        registration.addUrlPatterns("/*");
//        return registration;
//    }
}
