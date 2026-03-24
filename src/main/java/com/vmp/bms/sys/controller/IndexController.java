package com.vmp.bms.sys.controller;

import com.vmp.bms.common.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页提示
 *
 * @author Mark xiejn@qq.com
 */
@RestController
public class IndexController {

    @GetMapping("/")
    public Result<String> index(){
        String tips = "你好，已启动，请启动renren-ui，才能访问页面！";
        return new Result<String>().ok(tips);
    }

    @GetMapping("/test")
    public Result<String> indexs(){
        String tips = "hello world!";
        return new Result<String>().ok(tips);
    }
}
