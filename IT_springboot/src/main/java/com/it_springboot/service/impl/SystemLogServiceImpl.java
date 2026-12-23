package com.it_springboot.service.impl;

import com.it_springboot.entity.SystemLog;
import com.it_springboot.mapper.SystemLogMapper;
import com.it_springboot.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class SystemLogServiceImpl implements SystemLogService {

    @Autowired
    private SystemLogMapper systemLogMapper;

    @Override
    public void recordLog(SystemLog log) {
        systemLogMapper.insert(log);
    }

    @Override
    public List<SystemLog> getLogList(Map<String, Object> params) {
        return systemLogMapper.selectByPage(params);
    }

    @Override
    public int getLogCount(Map<String, Object> params) {
        return systemLogMapper.countByParams(params);
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        systemLogMapper.deleteByIds(ids);
    }
}
