package com.it_springboot.mapper;

import com.it_springboot.entity.Resume;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ResumeMapper {
    
    /**
     * 根据ID查找简历
     */
    Resume findById(@Param("id") Long id);
    
    /**
     * 根据求职者ID查找简历列表
     */
    List<Resume> findBySeekerId(@Param("seekerId") Long seekerId);
    
    /**
     * 插入简历
     */
    int insert(Resume resume);
    
    /**
     * 更新简历
     */
    int update(Resume resume);
    
    /**
     * 删除简历
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 设置默认简历
     */
    int setDefaultResume(@Param("seekerId") Long seekerId, @Param("id") Long id);
}
