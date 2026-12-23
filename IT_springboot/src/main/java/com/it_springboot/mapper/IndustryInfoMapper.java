package com.it_springboot.mapper;

import com.it_springboot.entity.IndustryInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IndustryInfoMapper {
    
    List<IndustryInfo> findWithPagination(@Param("offset") int offset, @Param("pageSize") int pageSize, @Param("whereClause") String whereClause);
    
    int countTotal(@Param("whereClause") String whereClause);
    
    int insert(IndustryInfo industryInfo);
    
    int update(IndustryInfo industryInfo);
    
    int deleteById(@Param("id") Long id);
    
    int batchDelete(@Param("ids") List<Long> ids);
    
    IndustryInfo getById(@Param("id") Long id);
    
    IndustryInfo getByIndustryName(@Param("industryName") String industryName);
    
    List<IndustryInfo> getAllIndustries();
}
