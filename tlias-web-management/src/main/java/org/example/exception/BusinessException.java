package org.example.exception;

import lombok.Getter;

/**
 * 自定义业务异常类
 * 用于处理业务逻辑中的异常情况
 */
@Getter // Lombok注解，自动生成getter方法
public class BusinessException extends RuntimeException {
    
    // 异常提示信息
    private String message;
    
    // 构造方法，接收异常信息
    public BusinessException(String message) {
        super(message); // 调用父类RuntimeException的构造方法
        this.message = message;
    }
}