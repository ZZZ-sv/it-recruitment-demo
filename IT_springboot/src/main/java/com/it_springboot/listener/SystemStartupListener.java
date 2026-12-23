package com.it_springboot.listener;

import com.it_springboot.entity.SystemLog;
import com.it_springboot.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class SystemStartupListener {

    @Autowired
    private SystemLogService systemLogService;

    /**
     * 监听系统启动事件
     * @param event 上下文刷新事件
     */
    @EventListener(ContextRefreshedEvent.class)
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 记录系统启动日志
        SystemLog log = new SystemLog();
        log.setAction("系统启动");
        log.setContent("系统成功启动");
        log.setOperator("系统");
        log.setIp("127.0.0.1");
        log.setType("system");
        log.setCreateTime(LocalDateTime.now());
        systemLogService.recordLog(log);
    }
}