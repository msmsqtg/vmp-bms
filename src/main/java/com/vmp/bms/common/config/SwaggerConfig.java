/**
 *
 * <p>
 *
 * <p>
 *
 */

package com.vmp.bms.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

/**
 * Swagger配置
 *
 * @author Mark xiejn@qq.com
 */
@EnableSwagger2
@Configuration
public class SwaggerConfig {
    @Bean
    public Docket createRestApi(){
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                // 使用正则表达式：匹配 sys.controller 或 xbox.controller
                .apis(RequestHandlerSelectors.basePackage("com.imp.rms.sys.controller")
                        .or(RequestHandlerSelectors.basePackage("com.imp.rms.xbox.controller")))
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 此处主要是API文档页面显示信息
     */
    private ApiInfo apiInfo(){
        return new ApiInfoBuilder()
                .title("报表")
                .description("报表服务")
                .version("1.0")
                .build();
    }
}
