package com.campus.waste.exception;

import com.campus.waste.dto.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        return Result.error(e.getMessage() != null ? e.getMessage() : "未知运行时错误");
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        e.printStackTrace();
        String msg = e.getMessage();
        if (msg == null) {
            msg = "系统内部错误，请查看控制台日志";
        }
        return Result.error("系统错误：" + msg);
    }
}
