package com.it_springboot.mapper;

import com.it_springboot.entity.SystemLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface SystemLogMapper {
    /**
     * 插入系统日志
     * @param log 系统日志实体
     * @return 影响行数
     */
    int insert(SystemLog log);

    /**
     * 分页查询系统日志
     * @param params 查询参数
     * @return 系统日志列表
     */
    List<SystemLog> selectByPage(Map<String, Object> params);

    /**
     * 查询系统日志总数
     * @param params 查询参数
     * @return 日志总数
     */
    int countByParams(Map<String, Object> params);

    /**
     * 批量删除日志
     * @param ids 日志ID列表
     * @return 影响行数
     */
    int deleteByIds(@Param("ids") List<Long> ids);
}
