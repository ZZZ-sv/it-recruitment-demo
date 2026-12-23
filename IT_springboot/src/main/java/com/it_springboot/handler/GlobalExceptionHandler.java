package com.it_springboot.handler;

import com.it_springboot.entity.SystemLog;
import com.it_springboot.service.SystemLogService;
import com.it_springboot.vo.ResultVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private SystemLogService systemLogService;

    /**
     * 全局异常处理
     * @param e 异常对象
     * @param request HTTP请求
     * @return 错误响应
     */
    @ExceptionHandler(Exception.class)
    public ResultVO handleException(Exception e, HttpServletRequest request) {
        // 记录异常日志
        SystemLog log = new SystemLog();
        log.setAction("系统异常");
        log.setContent("异常信息: " + e.getMessage() + "\n请求路径: " + request.getRequestURI() + "\n请求方法: " + request.getMethod());
        log.setOperator("系统");
        log.setIp(request.getRemoteAddr());
        log.setType("error");
        log.setCreateTime(LocalDateTime.now());
        systemLogService.recordLog(log);

        // 打印异常堆栈
        e.printStackTrace();

        // 返回错误响应
        return ResultVO.error(500, "系统内部错误，请稍后重试");
    }
}