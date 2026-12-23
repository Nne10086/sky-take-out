package com.sky.handler;

import com.sky.constant.MessageConstant;
import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }


    //处理用户名重复无法新增员工的异常（sql异常）
    @ExceptionHandler  //声明这是异常处理方法，有异常就自动调用
    public Result exceptionHandler(SQLIntegrityConstraintViolationException sql_ex){  //方法重载+指定异常为sql异常
        //因用户名重复无法新增的异常都是  Duplicate entry 'Xjn' for key 'employee.idx_username  格式
        String message = sql_ex.getMessage();  //获取sql异常
        if(message.contains("Duplicate entry")){  //如果异常包含Duplicate entry，则就是用户名已存在所以报错
            String[] spilt = message.split(" ");  //通过空格分割字符串
            String username = spilt[2];  //拿到已经存在的用户名
            String msg = username + MessageConstant.ALREADY_EXISTS;  //编写提示信息（MessageConstant内含多种提示信息，ALREADY_EXISTS表示账户已存在）
            return Result.error(msg);  //返回提示信息
        }
        else {
            return Result.error(MessageConstant.UNKNOWN_ERROR);  //未知错误
        }
    }


}
