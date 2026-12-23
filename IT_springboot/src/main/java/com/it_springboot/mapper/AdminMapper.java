package com.it_springboot.mapper;

import com.it_springboot.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AdminMapper {
    
    /**
     * 根据用户名查找管理员
     */
    Admin findByUsername(@Param("username") String username);
    
    /**
     * 根据ID查找管理员
     */
    Admin findById(@Param("id") Long id);
    
    /**
     * 获取所有管理员列表
     */
    List<Admin> findAll();
    
    /**
     * 分页查询管理员列表（支持搜索）
     */
    List<Admin> findWithPagination(
            @Param("offset") int offset,
            @Param("pageSize") int pageSize,
            @Param("keyword") String keyword,
            @Param("searchType") String searchType);
    
    /**
     * 获取符合条件的管理员总数
     */
    int countWithPagination(
            @Param("keyword") String keyword,
            @Param("searchType") String searchType);
    
    /**
     * 插入管理员
     */
    int insert(Admin admin);
    
    /**
     * 更新最后登录时间
     */
    int updateLastLoginTime(@Param("id") Long id, @Param("lastLoginTime") LocalDateTime lastLoginTime);
    
    /**
     * 批量删除管理员
     */
    int batchDelete(@Param("adminIds") List<Long> adminIds);
    
    /**
     * 根据ID删除管理员
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 重置管理员密码
     */
    int resetPassword(@Param("id") Long id, @Param("password") String password);
    
    /**
     * 更新管理员密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 更新管理员头像
     */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
}