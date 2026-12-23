package com.it_springboot.service.impl;

import com.it_springboot.entity.IndustryInfo;
import com.it_springboot.entity.PageData;
import com.it_springboot.mapper.IndustryInfoMapper;
import com.it_springboot.service.IndustryInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IndustryInfoServiceImpl implements IndustryInfoService {

    @Autowired
    private IndustryInfoMapper industryInfoMapper;

    @Override
    public PageData<IndustryInfo> getIndustryInfoList(Integer page, Integer pageSize, String keyword) {
        int offset = (page - 1) * pageSize;

        String whereClause = "1=1";
        if (keyword != null && !keyword.isEmpty()) {
            whereClause += " AND industry_name LIKE CONCAT('%', '" + keyword + "', '%')";
        }

        List<IndustryInfo> industryInfoList = industryInfoMapper.findWithPagination(offset, pageSize, whereClause);
        int total = industryInfoMapper.countTotal(whereClause);

        PageData<IndustryInfo> pageData = new PageData<>();
        pageData.setList(industryInfoList);
        pageData.setTotal(total);

        return pageData;
    }

    @Override
    public boolean addIndustryInfo(IndustryInfo industryInfo) {
        if (industryInfo == null || industryInfo.getIndustryName() == null || industryInfo.getIndustryName().isEmpty()) {
            return false;
        }
        
        IndustryInfo existing = industryInfoMapper.getByIndustryName(industryInfo.getIndustryName());
        if (existing != null) {
            return false;
        }
        
        return industryInfoMapper.insert(industryInfo) > 0;
    }

    @Override
    public boolean updateIndustryInfo(IndustryInfo industryInfo) {
        if (industryInfo == null || industryInfo.getId() == null ||
                industryInfo.getIndustryName() == null || industryInfo.getIndustryName().isEmpty()) {
            return false;
        }
        
        IndustryInfo existing = industryInfoMapper.getByIndustryName(industryInfo.getIndustryName());
        if (existing != null && !existing.getId().equals(industryInfo.getId())) {
            return false;
        }
        
        return industryInfoMapper.update(industryInfo) > 0;
    }

    @Override
    public boolean deleteIndustryInfoById(Long id) {
        if (id == null) {
            return false;
        }
        return industryInfoMapper.deleteById(id) > 0;
    }

    @Override
    public int batchDeleteIndustryInfo(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return industryInfoMapper.batchDelete(ids);
    }

    @Override
    public IndustryInfo getIndustryInfoById(Long id) {
        if (id == null) {
            return null;
        }
        return industryInfoMapper.getById(id);
    }
    
    @Override
    public IndustryInfo getIndustryInfoByName(String industryName) {
        if (industryName == null || industryName.isEmpty()) {
            return null;
        }
        return industryInfoMapper.getByIndustryName(industryName);
    }
    
    @Override
    public List<IndustryInfo> getAllIndustries() {
        return industryInfoMapper.getAllIndustries();
    }
}
