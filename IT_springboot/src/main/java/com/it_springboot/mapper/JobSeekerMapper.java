package com.it_springboot.mapper;

import com.it_springboot.entity.JobSeeker;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface JobSeekerMapper {
    
    /**
     * 根据用户名查找求职者
     */
    JobSeeker findByUsername(@Param("username") String username);
    
    /**
     * 根据手机号查找求职者
     */
    JobSeeker findByPhone(@Param("phone") String phone);
    
    /**
     * 根据邮箱查找求职者
     */
    JobSeeker findByEmail(@Param("email") String email);
    
    /**
     * 插入求职者
     */
    int insert(JobSeeker jobSeeker);
    
    /**
     * 更新最后登录时间
     */
    int updateLastLoginTime(@Param("id") Long id, @Param("lastLoginTime") LocalDateTime lastLoginTime);
    
    /**
     * 分页查询求职者列表
     */
    List<JobSeeker> findWithPagination(@Param("offset") int offset, @Param("pageSize") int pageSize, @Param("whereClause") String whereClause);
    
    /**
     * 查询求职者总数
     */
    int countTotal(@Param("whereClause") String whereClause);
    
    /**
     * 更新求职者状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 重置求职者密码
     */
    int resetPassword(@Param("id") Long id, @Param("newPassword") String newPassword);

    /**
     * 更新求职者密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 根据ID查找求职者
     */
    JobSeeker findById(@Param("id") Long id);

    /**
     * 删除求职者
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 批量删除求职者
     */
    int batchDelete(@Param("ids") List<Long> ids);

    /**
     * 更新求职者信息
     */
    int updateProfile(@Param("id") Long id, @Param("realName") String realName, @Param("phone") String phone, @Param("email") String email, @Param("gender") Integer gender);

    /**
     * 更新求职者头像
     */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /**
     * 更新求职者手机号
     */
    int updatePhone(@Param("id") Long id, @Param("phone") String phone);

    /**
     * 获取求职者总数
     */
    int getTotal(@Param("whereClause") String whereClause);

    /**
     * 统计总求职者数
     */
    int countTotal();

    /**
     * 统计今日活跃求职者数
     */
    int countActiveToday();

    /**
     * 统计今日新增求职者数
     */
    int countNewToday();

    /**
     * 按日期统计活跃求职者数
     */
    int countActiveByDate(@Param("date") String date);

    /**
     * 按日期统计新增求职者数
     */
    int countNewByDate(@Param("date") String date);
}