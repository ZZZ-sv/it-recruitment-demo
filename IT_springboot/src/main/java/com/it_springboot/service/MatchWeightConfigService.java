package com.it_springboot.service;

import com.it_springboot.dto.MatchWeightConfigDTO;
import com.it_springboot.entity.JobMatchWeightConfig;
import com.it_springboot.mapper.JobMatchWeightConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MatchWeightConfigService {

    @Autowired
    private JobMatchWeightConfigMapper weightConfigMapper;

    @Transactional
    public void saveMatchWeightConfig(Long companyId, MatchWeightConfigDTO configDTO) {
        Long positionId = configDTO.getPositionId();
        Integer displayLimit = configDTO.getDisplayLimit() != null ? configDTO.getDisplayLimit() : 0;
        
        List<JobMatchWeightConfig> configs = new ArrayList<>();
        
        configs.add(createConfig(companyId, positionId, "技能匹配", "skills", configDTO.getSkillsWeight(), 1, displayLimit));
        configs.add(createConfig(companyId, positionId, "学历匹配", "education", configDTO.getEducationWeight(), 2, displayLimit));
        configs.add(createConfig(companyId, positionId, "经验匹配", "experience", configDTO.getExperienceWeight(), 3, displayLimit));
        configs.add(createConfig(companyId, positionId, "薪资匹配", "salary", configDTO.getSalaryWeight(), 4, displayLimit));
        
        weightConfigMapper.deleteByCompanyIdAndPositionId(companyId, positionId);
        
        for (JobMatchWeightConfig config : configs) {
            weightConfigMapper.insert(config);
        }
    }

    private JobMatchWeightConfig createConfig(Long companyId, Long positionId, String featureName, 
                                               String featureCode, Integer weight, Integer sortOrder, Integer displayLimit) {
        JobMatchWeightConfig config = new JobMatchWeightConfig();
        config.setCompanyId(companyId);
        config.setPositionId(positionId);
        config.setFeatureName(featureName);
        config.setFeatureCode(featureCode);
        config.setWeight(weight / 100.0);
        config.setMinWeight(0.0);
        config.setMaxWeight(1.0);
        config.setDescription(featureName + "权重配置");
        config.setDisplayName(featureName);
        config.setIsEnabled(1);
        config.setSortOrder(sortOrder);
        config.setDisplayLimit(displayLimit);
        config.setCreatedBy("company");
        return config;
    }

    public Integer getDisplayLimit(Long companyId, Long positionId) {
        Integer displayLimit = weightConfigMapper.findDisplayLimitByCompanyIdAndPositionId(companyId, positionId);
        return displayLimit != null ? displayLimit : 0;
    }
}
