package com.it_springboot.service;

import com.it_springboot.dto.ResumeMatchResult;
import com.it_springboot.entity.JobMatchWeightConfig;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.entity.Resume;
import com.it_springboot.mapper.JobMatchWeightConfigMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.mapper.ResumeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobResumeMatcher {

    @Autowired
    private JobMatchWeightConfigMapper weightConfigMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Autowired
    private ResumeMapper resumeMapper;

    private static final String FEATURE_SKILLS = "skills";
    private static final String FEATURE_EDUCATION = "education";
    private static final String FEATURE_EXPERIENCE = "experience";
    private static final String FEATURE_SALARY = "salary";

    private static final Map<String, Double> DEFAULT_WEIGHTS = new HashMap<>();
    static {
        DEFAULT_WEIGHTS.put(FEATURE_SKILLS, 0.40);
        DEFAULT_WEIGHTS.put(FEATURE_EDUCATION, 0.20);
        DEFAULT_WEIGHTS.put(FEATURE_EXPERIENCE, 0.20);
        DEFAULT_WEIGHTS.put(FEATURE_SALARY, 0.20);
    }

    public List<ResumeMatchResult> matchResumesForJob(Long companyId, Long positionId, List<Long> resumeIds) {
        return matchResumesForJob(companyId, positionId, resumeIds, 0);
    }

    public List<ResumeMatchResult> matchResumesForJob(Long companyId, Long positionId, List<Long> resumeIds, int displayLimit) {
        JobPosition job = jobPositionMapper.findById(positionId);
        if (job == null) {
            return Collections.emptyList();
        }

        Map<String, Double> weights = loadWeights(companyId, positionId);

        List<Resume> resumes = resumeIds.stream()
                .map(resumeMapper::findById)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        List<ResumeMatchResult> results = resumes.stream()
                .map(resume -> calculateMatch(job, resume, weights))
                .filter(result -> result.getTotalScore() > 0)
                .sorted((r1, r2) -> Double.compare(r2.getTotalScore(), r1.getTotalScore()))
                .collect(Collectors.toList());

        if (displayLimit > 0 && results.size() > displayLimit) {
            return results.subList(0, displayLimit);
        }

        return results;
    }

    public List<ResumeMatchResult> matchJobsForResume(Long resumeId, List<Long> positionIds) {
        Resume resume = resumeMapper.findById(resumeId);
        if (resume == null) {
            return Collections.emptyList();
        }

        List<JobPosition> jobs = positionIds.stream()
                .map(jobPositionMapper::findById)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        List<ResumeMatchResult> results = new ArrayList<>();
        for (JobPosition job : jobs) {
            Map<String, Double> weights = loadWeights(job.getCompanyId(), job.getId());
            ResumeMatchResult result = calculateMatch(job, resume, weights);
            if (result.getTotalScore() > 0) {
                results.add(result);
            }
        }

        return results.stream()
                .sorted((r1, r2) -> Double.compare(r2.getTotalScore(), r1.getTotalScore()))
                .collect(Collectors.toList());
    }

    private Map<String, Double> loadWeights(Long companyId, Long positionId) {
        List<JobMatchWeightConfig> configs = weightConfigMapper.findByCompanyIdAndPositionId(companyId, positionId);
        Map<String, Double> weights = new HashMap<>();

        if (configs == null || configs.isEmpty()) {
            return new HashMap<>(DEFAULT_WEIGHTS);
        }

        for (JobMatchWeightConfig config : configs) {
            if (config.getIsEnabled() != null && config.getIsEnabled() == 1) {
                weights.put(config.getFeatureCode(), config.getWeight());
            }
        }

        if (weights.isEmpty()) {
            return new HashMap<>(DEFAULT_WEIGHTS);
        }

        return weights;
    }

    private ResumeMatchResult calculateMatch(JobPosition job, Resume resume, Map<String, Double> weights) {
        ResumeMatchResult result = new ResumeMatchResult();
        result.setResumeId(resume.getId());
        result.setJobId(job.getId());
        result.setResumeName(resume.getResumeName());
        result.setJobTitle(job.getTitle());

        double skillsScore = calculateSkillsMatch(job, resume);
        double educationScore = calculateEducationMatch(job, resume);
        double experienceScore = calculateExperienceMatch(job, resume);
        double salaryScore = calculateSalaryMatch(job, resume);

        result.setSkillsScore(skillsScore);
        result.setEducationScore(educationScore);
        result.setExperienceScore(experienceScore);
        result.setSalaryScore(salaryScore);

        double totalScore = skillsScore * weights.getOrDefault(FEATURE_SKILLS, DEFAULT_WEIGHTS.get(FEATURE_SKILLS)) +
                           educationScore * weights.getOrDefault(FEATURE_EDUCATION, DEFAULT_WEIGHTS.get(FEATURE_EDUCATION)) +
                           experienceScore * weights.getOrDefault(FEATURE_EXPERIENCE, DEFAULT_WEIGHTS.get(FEATURE_EXPERIENCE)) +
                           salaryScore * weights.getOrDefault(FEATURE_SALARY, DEFAULT_WEIGHTS.get(FEATURE_SALARY));

        result.setTotalScore(totalScore);
        result.setMatchReason(generateMatchReason(skillsScore, educationScore, experienceScore, salaryScore));

        return result;
    }

    private double calculateSkillsMatch(JobPosition job, Resume resume) {
        String jobRequirements = job.getRequirements();
        String resumeSkills = resume.getSkills();

        if (jobRequirements == null || jobRequirements.isEmpty() || resumeSkills == null || resumeSkills.isEmpty()) {
            return 0.0;
        }

        Set<String> jobSkillSet = extractSkills(jobRequirements);
        Set<String> resumeSkillSet = extractSkills(resumeSkills);

        if (jobSkillSet.isEmpty()) {
            return 0.0;
        }

        int matchedCount = 0;
        for (String skill : jobSkillSet) {
            for (String resumeSkill : resumeSkillSet) {
                if (skill.toLowerCase().contains(resumeSkill.toLowerCase()) || 
                    resumeSkill.toLowerCase().contains(skill.toLowerCase())) {
                    matchedCount++;
                    break;
                }
            }
        }

        return (double) matchedCount / jobSkillSet.size();
    }

    private Set<String> extractSkills(String text) {
        Set<String> skills = new HashSet<>();
        String[] skillKeywords = {"java", "python", "javascript", "react", "vue", "spring", "mysql", "redis", 
                                  "docker", "kubernetes", "git", "linux", "html", "css", "nodejs", "typescript",
                                  "c++", "c#", "go", "rust", "php", "ruby", "swift", "kotlin", "scala",
                                  "mongodb", "postgresql", "oracle", "sql", "nosql", "微服务", "分布式",
                                  "算法", "数据结构", "设计模式", "架构", "前端", "后端", "全栈", "测试",
                                  "运维", "开发", "产品", "设计", "管理", "沟通", "协作", "学习", "创新"};

        String lowerText = text.toLowerCase();
        for (String keyword : skillKeywords) {
            if (lowerText.contains(keyword.toLowerCase())) {
                skills.add(keyword);
            }
        }

        if (text.contains("、") || text.contains("，") || text.contains(",")) {
            String[] parts = text.split("[、，,\n]");
            for (String part : parts) {
                String trimmed = part.trim();
                if (trimmed.length() > 0 && trimmed.length() < 20) {
                    skills.add(trimmed);
                }
            }
        }

        return skills;
    }

    private double calculateEducationMatch(JobPosition job, Resume resume) {
        String jobEducation = job.getEducationRequired();
        String resumeEducation = resume.getEducationLevel();

        if (jobEducation == null || jobEducation.isEmpty()) {
            return 1.0;
        }

        if (resumeEducation == null || resumeEducation.isEmpty()) {
            return 0.0;
        }

        Map<String, Integer> educationLevels = new HashMap<>();
        educationLevels.put("高中", 1);
        educationLevels.put("中专", 1);
        educationLevels.put("大专", 2);
        educationLevels.put("本科", 3);
        educationLevels.put("硕士", 4);
        educationLevels.put("博士", 5);

        Integer jobLevel = educationLevels.get(jobEducation);
        Integer resumeLevel = educationLevels.get(resumeEducation);

        if (jobLevel == null) {
            jobLevel = 3;
        }

        if (resumeLevel == null) {
            if (resumeEducation.contains("本科")) {
                resumeLevel = 3;
            } else if (resumeEducation.contains("硕士")) {
                resumeLevel = 4;
            } else if (resumeEducation.contains("博士")) {
                resumeLevel = 5;
            } else if (resumeEducation.contains("大专")) {
                resumeLevel = 2;
            } else {
                resumeLevel = 1;
            }
        }

        if (resumeLevel >= jobLevel) {
            return 1.0;
        } else {
            return (double) resumeLevel / jobLevel;
        }
    }

    private double calculateExperienceMatch(JobPosition job, Resume resume) {
        String jobExperienceStr = job.getExperienceRequired();
        String resumeExperienceStr = resume.getWorkExperienceYears();

        if (jobExperienceStr == null || jobExperienceStr.isEmpty() || jobExperienceStr.equals("不限")) {
            return 1.0;
        }

        if (resumeExperienceStr == null || resumeExperienceStr.isEmpty()) {
            return 0.0;
        }

        int jobExperience = parseExperience(jobExperienceStr);
        int resumeExperience = parseExperience(resumeExperienceStr);

        if (resumeExperience >= jobExperience) {
            return 1.0;
        } else {
            return (double) resumeExperience / jobExperience;
        }
    }

    private int parseExperience(String experienceStr) {
        if (experienceStr == null || experienceStr.isEmpty()) {
            return 0;
        }

        String lowerStr = experienceStr.toLowerCase();
        
        if (lowerStr.contains("应届生")) {
            return 0;
        }
        
        if (lowerStr.contains("不限")) {
            return 0;
        }

        try {
            if (lowerStr.contains("以下")) {
                String numStr = experienceStr.replaceAll("[^0-9]", "");
                if (numStr.isEmpty()) {
                    return 0;
                }
                int years = Integer.parseInt(numStr);
                return years - 1;
            }
            
            if (lowerStr.contains("以上")) {
                String numStr = experienceStr.replaceAll("[^0-9]", "");
                if (numStr.isEmpty()) {
                    return 0;
                }
                return Integer.parseInt(numStr);
            }
            
            if (lowerStr.contains("-")) {
                String[] parts = experienceStr.split("-");
                if (parts.length >= 2) {
                    String numStr = parts[1].replaceAll("[^0-9]", "");
                    if (numStr.isEmpty()) {
                        return 0;
                    }
                    return Integer.parseInt(numStr);
                }
            }
            
            String numStr = experienceStr.replaceAll("[^0-9]", "");
            if (numStr.isEmpty()) {
                return 0;
            }
            return Integer.parseInt(numStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double calculateSalaryMatch(JobPosition job, Resume resume) {
        if (job.getSalaryMin() == null || job.getSalaryMax() == null) {
            return 1.0;
        }

        if (resume.getExpectedSalaryMin() == null && resume.getExpectedSalaryMax() == null) {
            return 0.5;
        }

        double jobMin = job.getSalaryMin().doubleValue();
        double jobMax = job.getSalaryMax().doubleValue();
        double resumeMin = resume.getExpectedSalaryMin() != null ? resume.getExpectedSalaryMin().doubleValue() : 0;
        double resumeMax = resume.getExpectedSalaryMax() != null ? resume.getExpectedSalaryMax().doubleValue() : resumeMin * 1.2;

        if (resumeMax < jobMin) {
            double gap = jobMin - resumeMax;
            double range = jobMax - jobMin;
            return Math.max(0, 1.0 - gap / range);
        } else if (resumeMin > jobMax) {
            return 1.0;
        } else {
            return 1.0;
        }
    }

    private String generateMatchReason(double skillsScore, double educationScore, 
                                       double experienceScore, double salaryScore) {
        List<String> reasons = new ArrayList<>();

        if (skillsScore >= 0.7) {
            reasons.add("技能匹配度高");
        }
        if (educationScore >= 0.8) {
            reasons.add("学历符合要求");
        }
        if (experienceScore >= 0.7) {
            reasons.add("工作经验匹配");
        }
        if (salaryScore >= 0.7) {
            reasons.add("薪资期望合理");
        }

        if (reasons.isEmpty()) {
            return "综合匹配";
        }

        return String.join("，", reasons);
    }
}