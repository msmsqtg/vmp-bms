package com.vmp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 *
 * @author Mark xiejn@qq.com
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan({"com.vmp.bms.**.dao","com.vmp.bms.**.mapper"})
public class VmpBmsApplication extends SpringBootServletInitializer {
	public static void main(String[] args) {
		SpringApplication.run(VmpBmsApplication.class, args);
	}
}