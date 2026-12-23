package com.it_springboot.service;

import com.it_springboot.entity.SystemLog;
import java.util.Map;
import java.util.List;

public interface SystemLogService {
    /**
     * 记录系统日志
     * @param log 系统日志实体
     */
    void recordLog(SystemLog log);

    /**
     * 分页查询系统日志
     * @param params 查询参数
     * @return 日志列表
     */
    List<SystemLog> getLogList(Map<String, Object> params);

    /**
     * 查询系统日志总数
     * @param params 查询参数
     * @return 日志总数
     */
    int getLogCount(Map<String, Object> params);

    /**
     * 批量删除日志
     * @param ids 日志ID列表
     */
    void deleteByIds(List<Long> ids);
}
