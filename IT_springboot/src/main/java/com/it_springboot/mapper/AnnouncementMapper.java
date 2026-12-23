package com.it_springboot.mapper;

import com.it_springboot.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AnnouncementMapper {
    
    /**
     * 分页查询公告列表
     */
    List<Announcement> findWithPagination(@Param("offset") int offset, @Param("pageSize") int pageSize, @Param("whereClause") String whereClause);
    
    /**
     * 查询公告总数
     */
    int countTotal(@Param("whereClause") String whereClause);
    
    /**
     * 插入公告
     */
    int insert(Announcement announcement);
    
    /**
     * 更新公告
     */
    int update(Announcement announcement);
    
    /**
     * 根据ID删除公告
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 批量删除公告
     */
    int batchDelete(@Param("ids") List<Long> ids);
    
    /**
     * 根据ID获取公告
     */
    Announcement getById(@Param("id") Long id);
}