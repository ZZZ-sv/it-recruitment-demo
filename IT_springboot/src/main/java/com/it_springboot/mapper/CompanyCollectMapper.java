package com.it_springboot.mapper;

import com.it_springboot.entity.CompanyCollect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CompanyCollectMapper {
    int insert(CompanyCollect companyCollect);
    int delete(@Param("seekerId") Long seekerId, @Param("companyId") Long companyId);
    CompanyCollect findBySeekerAndCompany(@Param("seekerId") Long seekerId, @Param("companyId") Long companyId);
    List<CompanyCollect> findBySeekerId(@Param("seekerId") Long seekerId);
    int countBySeekerId(@Param("seekerId") Long seekerId);
}
