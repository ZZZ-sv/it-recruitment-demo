package com.it_springboot.mapper;

import com.it_springboot.entity.JobCollect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobCollectMapper {
    int insert(JobCollect jobCollect);
    int delete(@Param("seekerId") Long seekerId, @Param("positionId") Long positionId);
    JobCollect findBySeekerAndPosition(@Param("seekerId") Long seekerId, @Param("positionId") Long positionId);
    List<JobCollect> findBySeekerId(@Param("seekerId") Long seekerId);
    int countBySeekerId(@Param("seekerId") Long seekerId);
    List<JobCollect> findAll();
}
