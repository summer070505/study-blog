package com.xuyiming.study_blog.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice // 这个注解表示：全局的异常处理器
public class GlobalExceptionHandler {

    // 捕获所有类型的异常
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        // 打印错误日志（方便你调试）
        e.printStackTrace();

        // 返回统一的错误格式
        return Result.error("系统繁忙，请稍后再试");
    }
}