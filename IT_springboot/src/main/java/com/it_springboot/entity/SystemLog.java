package com.it_springboot.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SystemLog {
    private Long id;
    private String action;
    private String content;
    private String operator;
    private String ip;
    private String type; // 日志类型：operation(操作日志), system(系统日志), error(异常日志)
    private LocalDateTime createTime;
}