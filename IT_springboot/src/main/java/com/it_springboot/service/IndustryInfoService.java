package com.it_springboot.service;

import com.it_springboot.entity.IndustryInfo;
import com.it_springboot.entity.PageData;

import java.util.List;

public interface IndustryInfoService {

    PageData<IndustryInfo> getIndustryInfoList(Integer page, Integer pageSize, String keyword);

    boolean addIndustryInfo(IndustryInfo industryInfo);

    boolean updateIndustryInfo(IndustryInfo industryInfo);

    boolean deleteIndustryInfoById(Long id);

    int batchDeleteIndustryInfo(List<Long> ids);

    IndustryInfo getIndustryInfoById(Long id);
    
    IndustryInfo getIndustryInfoByName(String industryName);
    
    List<IndustryInfo> getAllIndustries();
}
