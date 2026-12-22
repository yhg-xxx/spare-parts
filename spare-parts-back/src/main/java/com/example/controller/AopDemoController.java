package com.example.controller;

import com.example.annotation.LogExecutionTime;
import com.example.config.BusinessException;
import com.example.dto.ResultDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/aop-demo")
public class AopDemoController {

    @GetMapping("/hello/{name}")
    @LogExecutionTime("欢迎接口")
    public ResultDTO<String> hello(@PathVariable String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        return ResultDTO.success("Hello, " + name + "! 这是 AOP 演示接口");
    }

    @GetMapping("/divide/{a}/{b}")
    @LogExecutionTime("除法运算")
    public ResultDTO<Integer> divide(@PathVariable int a, @PathVariable int b) {
        if (b == 0) {
            throw new BusinessException("除数不能为 0");
        }
        return ResultDTO.success(a / b);
    }

    @GetMapping("/slow")
    @LogExecutionTime
    public ResultDTO<String> slowOperation() throws InterruptedException {
        Thread.sleep(500);
        return ResultDTO.success("慢操作完成");
    }

    @GetMapping("/error")
    public ResultDTO<String> forceError() {
        throw new RuntimeException("故意抛出的运行时异常，用于测试 AOP 统一处理");
    }
}
