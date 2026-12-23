package com.it_springboot.mapper;

import com.it_springboot.entity.JobMatchWeightConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface JobMatchWeightConfigMapper {
    
    List<JobMatchWeightConfig> findByCompanyIdAndPositionId(@Param("companyId") Long companyId, 
                                                             @Param("positionId") Long positionId);
    
    List<JobMatchWeightConfig> findByPositionId(@Param("positionId") Long positionId);
    
    JobMatchWeightConfig findByCompanyIdPositionIdAndFeatureCode(@Param("companyId") Long companyId,
                                                                   @Param("positionId") Long positionId,
                                                                   @Param("featureCode") String featureCode);
    
    Integer findDisplayLimitByCompanyIdAndPositionId(@Param("companyId") Long companyId,
                                                      @Param("positionId") Long positionId);
    
    int insert(JobMatchWeightConfig config);
    
    int update(JobMatchWeightConfig config);
    
    int deleteByCompanyIdAndPositionId(@Param("companyId") Long companyId, 
                                        @Param("positionId") Long positionId);
}