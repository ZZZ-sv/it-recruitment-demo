package com.it_springboot.service.impl;

import com.it_springboot.dto.AdminDeliveryDTO;
import com.it_springboot.dto.DeliveryRecordDTO;
import com.it_springboot.dto.JobDeliveryGroupDTO;
import com.it_springboot.dto.ResumeMatchResult;
import com.it_springboot.entity.ChatMessage;
import com.it_springboot.entity.DeliveryRecord;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.entity.Resume;
import com.it_springboot.mapper.ChatMessageMapper;
import com.it_springboot.mapper.DeliveryRecordMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.service.DeliveryRecordService;
import com.it_springboot.service.JobResumeMatcher;
import com.it_springboot.service.MatchWeightConfigService;
import com.it_springboot.websocket.ChatWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class DeliveryRecordServiceImpl implements DeliveryRecordService {

    private static final Logger logger = LoggerFactory.getLogger(DeliveryRecordServiceImpl.class);

    @Autowired
    private DeliveryRecordMapper deliveryRecordMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @Autowired
    private JobResumeMatcher jobResumeMatcher;

    @Autowired
    private MatchWeightConfigService matchWeightConfigService;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Override
    @Transactional
    public boolean deliverResume(Long seekerId, Long positionId, Long resumeId) {
        if (seekerId == null || positionId == null || resumeId == null) {
            return false;
        }

        if (deliveryRecordMapper.exists(seekerId, positionId)) {
            return false;
        }

        DeliveryRecord deliveryRecord = new DeliveryRecord();
        deliveryRecord.setSeekerId(seekerId);
        deliveryRecord.setPositionId(positionId);
        deliveryRecord.setResumeId(resumeId);
        deliveryRecord.setStatus(0);

        int result = deliveryRecordMapper.insert(deliveryRecord);
        return result > 0;
    }

    @Override
    public List<DeliveryRecord> getDeliveryRecordsBySeekerId(Long seekerId) {
        if (seekerId == null) {
            return null;
        }
        return deliveryRecordMapper.findBySeekerId(seekerId);
    }

    @Override
    public List<DeliveryRecordDTO> getDeliveryRecordsWithDetails(Long seekerId) {
        if (seekerId == null) {
            return null;
        }
        return deliveryRecordMapper.findDeliveryRecordsWithDetails(seekerId);
    }

    @Override
    @Transactional
    public boolean cancelDelivery(Long seekerId, Long positionId) {
        if (seekerId == null || positionId == null) {
            return false;
        }
        return deliveryRecordMapper.deleteBySeekerIdAndPositionId(seekerId, positionId) > 0;
    }

    @Override
    public boolean hasDelivered(Long seekerId, Long positionId) {
        if (seekerId == null || positionId == null) {
            return false;
        }
        return deliveryRecordMapper.exists(seekerId, positionId);
    }

    @Override
    @Transactional
    public boolean updateDeliveryStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        return deliveryRecordMapper.updateStatus(id, status) > 0;
    }

    @Override
    public int getDeliveryCountByPositionId(Long positionId) {
        if (positionId == null) {
            return 0;
        }
        return deliveryRecordMapper.countByPositionId(positionId);
    }

    @Override
    public List<JobDeliveryGroupDTO> getCompanyDeliveryRecordsGroupedByJob(Long companyId) {
        if (companyId == null) {
            return new ArrayList<>();
        }

        try {
            List<Map<String, Object>> jobGroups = deliveryRecordMapper.findCompanyDeliveryRecordsGroupedByJob(companyId);
            
            List<JobDeliveryGroupDTO> result = new ArrayList<>();

            for (Map<String, Object> jobGroup : jobGroups) {
                Long positionId = ((Number) jobGroup.get("positionId")).longValue();
                String title = (String) jobGroup.get("title");
                String category = (String) jobGroup.get("category");
                String workCity = (String) jobGroup.get("workCity");
                Integer salaryMin = jobGroup.get("salaryMin") != null ? ((Number) jobGroup.get("salaryMin")).intValue() : null;
                Integer salaryMax = jobGroup.get("salaryMax") != null ? ((Number) jobGroup.get("salaryMax")).intValue() : null;
                String salaryUnit = (String) jobGroup.get("salaryUnit");
                String experienceRequired = jobGroup.get("experienceRequired") != null ? jobGroup.get("experienceRequired").toString() : null;
                String educationRequired = (String) jobGroup.get("educationRequired");
                String workType = (String) jobGroup.get("workType");
                Integer status = jobGroup.get("status") != null ? ((Number) jobGroup.get("status")).intValue() : null;
                Integer deliveryCount = ((Number) jobGroup.get("deliveryCount")).intValue();

                JobDeliveryGroupDTO groupDTO = new JobDeliveryGroupDTO();
                groupDTO.setPositionId(positionId);
                groupDTO.setTitle(title);
                groupDTO.setCategory(category);
                groupDTO.setWorkCity(workCity);
                groupDTO.setSalaryMin(salaryMin);
                groupDTO.setSalaryMax(salaryMax);
                groupDTO.setSalaryUnit(salaryUnit);
                groupDTO.setExperienceRequired(experienceRequired);
                groupDTO.setEducationRequired(educationRequired);
                groupDTO.setWorkType(workType);
                groupDTO.setStatus(status);
                groupDTO.setDeliveryCount(deliveryCount);

                List<Map<String, Object>> deliveryRecords = deliveryRecordMapper.findDeliveryRecordsByPositionId(companyId, positionId);
                
                List<DeliveryRecordDTO> deliveryRecordDTOs = new ArrayList<>();

                for (Map<String, Object> record : deliveryRecords) {
                    DeliveryRecordDTO dto = new DeliveryRecordDTO();
                    dto.setId(((Number) record.get("id")).longValue());
                    dto.setSeekerId(((Number) record.get("seekerId")).longValue());
                    dto.setPositionId(((Number) record.get("positionId")).longValue());
                    dto.setResumeId(((Number) record.get("resumeId")).longValue());
                    dto.setStatus(((Number) record.get("status")).intValue());
                    dto.setDeliveryTime((java.time.LocalDateTime) record.get("deliveryTime"));
                    dto.setUpdateTime((java.time.LocalDateTime) record.get("updateTime"));

                    DeliveryRecordDTO.JobSeekerBasicInfoDTO seekerInfo = new DeliveryRecordDTO.JobSeekerBasicInfoDTO();
                    seekerInfo.setId(((Number) record.get("seekerId")).longValue());
                    seekerInfo.setUsername((String) record.get("seekerUsername"));
                    seekerInfo.setRealName((String) record.get("seekerRealName"));
                    seekerInfo.setPhone((String) record.get("seekerPhone"));
                    seekerInfo.setEmail((String) record.get("seekerEmail"));
                    seekerInfo.setGender(record.get("seekerGender") != null ? record.get("seekerGender").toString() : null);
                    seekerInfo.setAvatar((String) record.get("seekerAvatar"));
                    dto.setJobSeeker(seekerInfo);

                    Resume resume = new Resume();
                    resume.setId(((Number) record.get("resumeId")).longValue());
                    resume.setResumeName((String) record.get("resumeName"));
                    resume.setEducation((String) record.get("resumeEducation"));
                    resume.setMajor((String) record.get("resumeMajor"));
                    dto.setResume(resume);

                    deliveryRecordDTOs.add(dto);
                }

                groupDTO.setDeliveryRecords(deliveryRecordDTOs);
                result.add(groupDTO);
            }

            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    @Transactional
    public boolean markInterested(Long companyId, Long deliveryId) {
        if (companyId == null || deliveryId == null) {
            return false;
        }

        DeliveryRecord deliveryRecord = deliveryRecordMapper.findById(deliveryId);
        if (deliveryRecord == null) {
            return false;
        }

        JobPosition jobPosition = deliveryRecordMapper.findJobPositionById(deliveryRecord.getPositionId());
        if (jobPosition == null || !jobPosition.getCompanyId().equals(companyId)) {
            return false;
        }

        return deliveryRecordMapper.updateStatus(deliveryId, 1) > 0;
    }

    @Override
    @Transactional
    public boolean markSuitable(Long companyId, Long deliveryId) {
        if (companyId == null || deliveryId == null) {
            return false;
        }

        DeliveryRecord deliveryRecord = deliveryRecordMapper.findById(deliveryId);
        if (deliveryRecord == null) {
            return false;
        }

        JobPosition jobPosition = deliveryRecordMapper.findJobPositionById(deliveryRecord.getPositionId());
        if (jobPosition == null || !jobPosition.getCompanyId().equals(companyId)) {
            return false;
        }

        return deliveryRecordMapper.updateStatus(deliveryId, 2) > 0;
    }

    @Override
    @Transactional
    public boolean markUnsuitable(Long companyId, Long deliveryId) {
        if (companyId == null || deliveryId == null) {
            return false;
        }

        DeliveryRecord deliveryRecord = deliveryRecordMapper.findById(deliveryId);
        if (deliveryRecord == null) {
            return false;
        }

        JobPosition jobPosition = deliveryRecordMapper.findJobPositionById(deliveryRecord.getPositionId());
        if (jobPosition == null || !jobPosition.getCompanyId().equals(companyId)) {
            return false;
        }

        return deliveryRecordMapper.updateStatus(deliveryId, 5) > 0;
    }

    @Override
    @Transactional
    public boolean markInterviewing(Long companyId, Long deliveryId) {
        if (companyId == null || deliveryId == null) {
            return false;
        }

        DeliveryRecord deliveryRecord = deliveryRecordMapper.findById(deliveryId);
        if (deliveryRecord == null) {
            return false;
        }

        JobPosition jobPosition = deliveryRecordMapper.findJobPositionById(deliveryRecord.getPositionId());
        if (jobPosition == null || !jobPosition.getCompanyId().equals(companyId)) {
            return false;
        }

        boolean success = deliveryRecordMapper.updateStatus(deliveryId, 3) > 0;
        
        if (success) {
            try {
                String message = "恭喜您通过简历筛选！我们诚挚邀请您参加面试，具体面试安排将另行通知，请保持手机畅通。";
                
                ChatMessage chatMessage = new ChatMessage();
                chatMessage.setSenderId(companyId.intValue());
                chatMessage.setSenderType("company");
                chatMessage.setReceiverId(deliveryRecord.getSeekerId().intValue());
                chatMessage.setReceiverType("jobseeker");
                chatMessage.setContent(message);
                chatMessage.setJobId(deliveryRecord.getPositionId().intValue());
                chatMessage.setCreateTime(java.time.LocalDateTime.now());
                chatMessage.setIsRead(0);
                
                chatMessageMapper.insert(chatMessage);
                
                chatWebSocketHandler.broadcastToUser(
                    deliveryRecord.getSeekerId().intValue(), 
                    "jobseeker", 
                    "{\"type\":\"message\",\"id\":" + (chatMessage.getId() != null ? chatMessage.getId() : 0) + ",\"content\":\"" + message + "\",\"senderId\":" + companyId + ",\"senderType\":\"company\",\"receiverId\":" + deliveryRecord.getSeekerId() + ",\"receiverType\":\"jobseeker\",\"jobId\":" + deliveryRecord.getPositionId() + ",\"createTime\":\"" + chatMessage.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\",\"isRead\":0}"
                );
            } catch (Exception e) {
                logger.error("发送面试邀约消息失败, deliveryId={}, companyId={}, seekerId={}", 
                    deliveryId, companyId, deliveryRecord.getSeekerId(), e);
            }
        }
        
        return success;
    }

    @Override
    @Transactional
    public boolean markHired(Long companyId, Long deliveryId) {
        if (companyId == null || deliveryId == null) {
            return false;
        }

        DeliveryRecord deliveryRecord = deliveryRecordMapper.findById(deliveryId);
        if (deliveryRecord == null) {
            return false;
        }

        JobPosition jobPosition = deliveryRecordMapper.findJobPositionById(deliveryRecord.getPositionId());
        if (jobPosition == null || !jobPosition.getCompanyId().equals(companyId)) {
            return false;
        }

        boolean success = deliveryRecordMapper.updateStatus(deliveryId, 4) > 0;
        
        if (success) {
            try {
                String message = "恭喜您！我们很高兴地通知您，经过面试评估，我们决定录用您。";
                
                ChatMessage chatMessage = new ChatMessage();
                chatMessage.setSenderId(companyId.intValue());
                chatMessage.setSenderType("company");
                chatMessage.setReceiverId(deliveryRecord.getSeekerId().intValue());
                chatMessage.setReceiverType("jobseeker");
                chatMessage.setContent(message);
                chatMessage.setJobId(deliveryRecord.getPositionId().intValue());
                chatMessage.setCreateTime(java.time.LocalDateTime.now());
                chatMessage.setIsRead(0);
                
                chatMessageMapper.insert(chatMessage);
                
                chatWebSocketHandler.broadcastToUser(
                    deliveryRecord.getSeekerId().intValue(), 
                    "jobseeker", 
                    "{\"type\":\"message\",\"id\":" + (chatMessage.getId() != null ? chatMessage.getId() : 0) + ",\"content\":\"" + message + "\",\"senderId\":" + companyId + ",\"senderType\":\"company\",\"receiverId\":" + deliveryRecord.getSeekerId() + ",\"receiverType\":\"jobseeker\",\"jobId\":" + deliveryRecord.getPositionId() + ",\"createTime\":\"" + chatMessage.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\",\"isRead\":0}"
                );
            } catch (Exception e) {
                logger.error("发送聘用通知消息失败, deliveryId={}, companyId={}, seekerId={}", 
                    deliveryId, companyId, deliveryRecord.getSeekerId(), e);
            }
        }
        
        return success;
    }

    @Override
    public List<AdminDeliveryDTO> getAllDeliveryRecordsForAdmin() {
        List<Map<String, Object>> records = deliveryRecordMapper.findAllDeliveryRecordsForAdmin();
        List<AdminDeliveryDTO> result = new ArrayList<>();

        for (Map<String, Object> record : records) {
            AdminDeliveryDTO dto = new AdminDeliveryDTO();
            dto.setId(((Number) record.get("id")).longValue());
            if (record.get("companyId") != null) {
                dto.setCompanyId(((Number) record.get("companyId")).longValue());
            }
            if (record.get("positionId") != null) {
                dto.setPositionId(((Number) record.get("positionId")).longValue());
            }
            dto.setCompanyName((String) record.get("companyName"));
            dto.setJobTitle((String) record.get("jobTitle"));
            dto.setJobSeekerName((String) record.get("jobSeekerName"));
            dto.setResume((String) record.get("resume"));
            if (record.get("status") != null) {
                dto.setStatus(((Number) record.get("status")).intValue());
            }
            dto.setDeliveryTime((java.time.LocalDateTime) record.get("deliveryTime"));
            result.add(dto);
        }

        return result;
    }

    @Override
    public DeliveryRecord getDeliveryRecordById(Long deliveryId) {
        return deliveryRecordMapper.findById(deliveryId);
    }

    @Override
    public Map<String, Object> getAllDeliveryRecordsForAdmin(Integer page, Integer pageSize, String keyword, String searchType) {
        Map<String, Object> result = new HashMap<>();
        
        int offset = (page - 1) * pageSize;
        
        List<Map<String, Object>> records = deliveryRecordMapper.findAllDeliveryRecordsForAdminWithPagination(offset, pageSize, keyword, searchType);
        int total = deliveryRecordMapper.countAllDeliveryRecordsForAdmin(keyword, searchType);
        
        List<AdminDeliveryDTO> deliveryRecords = new ArrayList<>();
        for (Map<String, Object> record : records) {
            AdminDeliveryDTO dto = new AdminDeliveryDTO();
            dto.setId(((Number) record.get("id")).longValue());
            if (record.get("companyId") != null) {
                dto.setCompanyId(((Number) record.get("companyId")).longValue());
            }
            if (record.get("positionId") != null) {
                dto.setPositionId(((Number) record.get("positionId")).longValue());
            }
            dto.setCompanyName((String) record.get("companyName"));
            dto.setJobTitle((String) record.get("jobTitle"));
            dto.setJobSeekerName((String) record.get("jobSeekerName"));
            dto.setResume((String) record.get("resume"));
            if (record.get("status") != null) {
                dto.setStatus(((Number) record.get("status")).intValue());
            }
            dto.setDeliveryTime((java.time.LocalDateTime) record.get("deliveryTime"));
            deliveryRecords.add(dto);
        }
        
        result.put("list", deliveryRecords);
        result.put("total", total);
        
        return result;
    }

    @Override
    public List<JobDeliveryGroupDTO> getCompanyDeliveryRecordsGroupedByJobWithMatch(Long companyId, Long positionId) {
        if (companyId == null || positionId == null) {
            return new ArrayList<>();
        }

        try {
            JobPosition jobPosition = jobPositionMapper.findById(positionId);
            if (jobPosition == null || !jobPosition.getCompanyId().equals(companyId)) {
                return new ArrayList<>();
            }

            List<Map<String, Object>> deliveryRecords = deliveryRecordMapper.findDeliveryRecordsByPositionId(companyId, positionId);
            
            if (deliveryRecords.isEmpty()) {
                return new ArrayList<>();
            }

            List<Long> resumeIds = new ArrayList<>();
            for (Map<String, Object> record : deliveryRecords) {
                resumeIds.add(((Number) record.get("resumeId")).longValue());
            }

            Integer displayLimit = matchWeightConfigService.getDisplayLimit(companyId, positionId);
            List<ResumeMatchResult> matchResults = jobResumeMatcher.matchResumesForJob(companyId, positionId, resumeIds, displayLimit);
            
            Map<Long, ResumeMatchResult> matchResultMap = new java.util.HashMap<>();
            for (ResumeMatchResult result : matchResults) {
                matchResultMap.put(result.getResumeId(), result);
            }

            List<DeliveryRecordDTO> deliveryRecordDTOs = new ArrayList<>();

            for (Map<String, Object> record : deliveryRecords) {
                DeliveryRecordDTO dto = new DeliveryRecordDTO();
                dto.setId(((Number) record.get("id")).longValue());
                dto.setSeekerId(((Number) record.get("seekerId")).longValue());
                dto.setPositionId(((Number) record.get("positionId")).longValue());
                dto.setResumeId(((Number) record.get("resumeId")).longValue());
                dto.setStatus(((Number) record.get("status")).intValue());
                dto.setDeliveryTime((java.time.LocalDateTime) record.get("deliveryTime"));
                dto.setUpdateTime((java.time.LocalDateTime) record.get("updateTime"));

                DeliveryRecordDTO.JobSeekerBasicInfoDTO seekerInfo = new DeliveryRecordDTO.JobSeekerBasicInfoDTO();
                seekerInfo.setId(((Number) record.get("seekerId")).longValue());
                seekerInfo.setUsername((String) record.get("seekerUsername"));
                seekerInfo.setRealName((String) record.get("seekerRealName"));
                seekerInfo.setPhone((String) record.get("seekerPhone"));
                seekerInfo.setEmail((String) record.get("seekerEmail"));
                seekerInfo.setGender(record.get("seekerGender") != null ? record.get("seekerGender").toString() : null);
                seekerInfo.setAvatar((String) record.get("seekerAvatar"));
                dto.setJobSeeker(seekerInfo);

                Resume resume = new Resume();
                resume.setId(((Number) record.get("resumeId")).longValue());
                resume.setResumeName((String) record.get("resumeName"));
                resume.setEducation((String) record.get("resumeEducation"));
                resume.setMajor((String) record.get("resumeMajor"));
                dto.setResume(resume);

                ResumeMatchResult matchResult = matchResultMap.get(dto.getResumeId());
                if (matchResult != null) {
                    dto.setMatchScore(matchResult.getTotalScore());
                    dto.setMatchReason(matchResult.getMatchReason());
                }

                deliveryRecordDTOs.add(dto);
            }

            deliveryRecordDTOs.sort(Comparator.comparing(DeliveryRecordDTO::getMatchScore, Comparator.nullsLast(Comparator.reverseOrder())));

            JobDeliveryGroupDTO groupDTO = new JobDeliveryGroupDTO();
            groupDTO.setPositionId(jobPosition.getId());
            groupDTO.setTitle(jobPosition.getTitle());
            groupDTO.setCategory(jobPosition.getCategory());
            groupDTO.setWorkCity(jobPosition.getWorkCity());
            groupDTO.setSalaryMin(jobPosition.getSalaryMin() != null ? jobPosition.getSalaryMin().intValue() : null);
            groupDTO.setSalaryMax(jobPosition.getSalaryMax() != null ? jobPosition.getSalaryMax().intValue() : null);
            groupDTO.setSalaryUnit(jobPosition.getSalaryUnit());
            groupDTO.setExperienceRequired(jobPosition.getExperienceRequired() != null ? jobPosition.getExperienceRequired().toString() : null);
            groupDTO.setEducationRequired(jobPosition.getEducationRequired());
            groupDTO.setWorkType(jobPosition.getWorkType());
            groupDTO.setStatus(jobPosition.getStatus());
            groupDTO.setDeliveryCount(deliveryRecordDTOs.size());
            groupDTO.setDeliveryRecords(deliveryRecordDTOs);

            List<JobDeliveryGroupDTO> result = new ArrayList<>();
            result.add(groupDTO);

            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public List<JobDeliveryGroupDTO> getCompanyInterviewingRecordsGroupedByJob(Long companyId) {
        if (companyId == null) {
            return new ArrayList<>();
        }

        try {
            List<Map<String, Object>> jobGroups = deliveryRecordMapper.findCompanyDeliveryRecordsGroupedByJob(companyId);
            
            List<JobDeliveryGroupDTO> result = new ArrayList<>();

            for (Map<String, Object> jobGroup : jobGroups) {
                Long positionId = ((Number) jobGroup.get("positionId")).longValue();
                String title = (String) jobGroup.get("title");
                String category = (String) jobGroup.get("category");
                String workCity = (String) jobGroup.get("workCity");
                Integer salaryMin = jobGroup.get("salaryMin") != null ? ((Number) jobGroup.get("salaryMin")).intValue() : null;
                Integer salaryMax = jobGroup.get("salaryMax") != null ? ((Number) jobGroup.get("salaryMax")).intValue() : null;
                String salaryUnit = (String) jobGroup.get("salaryUnit");
                String experienceRequired = jobGroup.get("experienceRequired") != null ? jobGroup.get("experienceRequired").toString() : null;
                String educationRequired = (String) jobGroup.get("educationRequired");
                String workType = (String) jobGroup.get("workType");
                Integer status = jobGroup.get("status") != null ? ((Number) jobGroup.get("status")).intValue() : null;
                Integer deliveryCount = ((Number) jobGroup.get("deliveryCount")).intValue();

                List<Map<String, Object>> deliveryRecords = deliveryRecordMapper.findDeliveryRecordsByPositionId(companyId, positionId);
                
                List<DeliveryRecordDTO> deliveryRecordDTOs = new ArrayList<>();

                for (Map<String, Object> record : deliveryRecords) {
                    Integer recordStatus = ((Number) record.get("status")).intValue();
                    
                    if (recordStatus != 3) {
                        continue;
                    }

                    DeliveryRecordDTO dto = new DeliveryRecordDTO();
                    dto.setId(((Number) record.get("id")).longValue());
                    dto.setSeekerId(((Number) record.get("seekerId")).longValue());
                    dto.setPositionId(((Number) record.get("positionId")).longValue());
                    dto.setResumeId(((Number) record.get("resumeId")).longValue());
                    dto.setStatus(((Number) record.get("status")).intValue());
                    dto.setDeliveryTime((java.time.LocalDateTime) record.get("deliveryTime"));
                    dto.setUpdateTime((java.time.LocalDateTime) record.get("updateTime"));

                    DeliveryRecordDTO.JobSeekerBasicInfoDTO seekerInfo = new DeliveryRecordDTO.JobSeekerBasicInfoDTO();
                    seekerInfo.setId(((Number) record.get("seekerId")).longValue());
                    seekerInfo.setUsername((String) record.get("seekerUsername"));
                    seekerInfo.setRealName((String) record.get("seekerRealName"));
                    seekerInfo.setPhone((String) record.get("seekerPhone"));
                    seekerInfo.setEmail((String) record.get("seekerEmail"));
                    seekerInfo.setGender(record.get("seekerGender") != null ? record.get("seekerGender").toString() : null);
                    seekerInfo.setAvatar((String) record.get("seekerAvatar"));
                    dto.setJobSeeker(seekerInfo);

                    Resume resume = new Resume();
                    resume.setId(((Number) record.get("resumeId")).longValue());
                    resume.setResumeName((String) record.get("resumeName"));
                    resume.setEducation((String) record.get("resumeEducation"));
                    resume.setMajor((String) record.get("resumeMajor"));
                    dto.setResume(resume);

                    deliveryRecordDTOs.add(dto);
                }

                if (deliveryRecordDTOs.isEmpty()) {
                    continue;
                }

                JobDeliveryGroupDTO groupDTO = new JobDeliveryGroupDTO();
                groupDTO.setPositionId(positionId);
                groupDTO.setTitle(title);
                groupDTO.setCategory(category);
                groupDTO.setWorkCity(workCity);
                groupDTO.setSalaryMin(salaryMin);
                groupDTO.setSalaryMax(salaryMax);
                groupDTO.setSalaryUnit(salaryUnit);
                groupDTO.setExperienceRequired(experienceRequired);
                groupDTO.setEducationRequired(educationRequired);
                groupDTO.setWorkType(workType);
                groupDTO.setStatus(status);
                groupDTO.setDeliveryCount(deliveryRecordDTOs.size());
                groupDTO.setDeliveryRecords(deliveryRecordDTOs);

                result.add(groupDTO);
            }

            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @Override
    public List<JobDeliveryGroupDTO> getCompanyHiredRecordsGroupedByJob(Long companyId) {
        if (companyId == null) {
            return new ArrayList<>();
        }

        try {
            List<Map<String, Object>> jobGroups = deliveryRecordMapper.findCompanyDeliveryRecordsGroupedByJob(companyId);
            
            List<JobDeliveryGroupDTO> result = new ArrayList<>();

            for (Map<String, Object> jobGroup : jobGroups) {
                Long positionId = ((Number) jobGroup.get("positionId")).longValue();
                String title = (String) jobGroup.get("title");
                String category = (String) jobGroup.get("category");
                String workCity = (String) jobGroup.get("workCity");
                Integer salaryMin = jobGroup.get("salaryMin") != null ? ((Number) jobGroup.get("salaryMin")).intValue() : null;
                Integer salaryMax = jobGroup.get("salaryMax") != null ? ((Number) jobGroup.get("salaryMax")).intValue() : null;
                String salaryUnit = (String) jobGroup.get("salaryUnit");
                String experienceRequired = jobGroup.get("experienceRequired") != null ? jobGroup.get("experienceRequired").toString() : null;
                String educationRequired = (String) jobGroup.get("educationRequired");
                String workType = (String) jobGroup.get("workType");
                Integer status = jobGroup.get("status") != null ? ((Number) jobGroup.get("status")).intValue() : null;
                Integer deliveryCount = ((Number) jobGroup.get("deliveryCount")).intValue();

                List<Map<String, Object>> deliveryRecords = deliveryRecordMapper.findDeliveryRecordsByPositionId(companyId, positionId);
                
                List<DeliveryRecordDTO> deliveryRecordDTOs = new ArrayList<>();

                for (Map<String, Object> record : deliveryRecords) {
                    Integer recordStatus = ((Number) record.get("status")).intValue();
                    
                    if (recordStatus != 4 && recordStatus != 6) {
                        continue;
                    }

                    DeliveryRecordDTO dto = new DeliveryRecordDTO();
                    dto.setId(((Number) record.get("id")).longValue());
                    dto.setSeekerId(((Number) record.get("seekerId")).longValue());
                    dto.setPositionId(((Number) record.get("positionId")).longValue());
                    dto.setResumeId(((Number) record.get("resumeId")).longValue());
                    dto.setStatus(((Number) record.get("status")).intValue());
                    dto.setDeliveryTime((java.time.LocalDateTime) record.get("deliveryTime"));
                    dto.setUpdateTime((java.time.LocalDateTime) record.get("updateTime"));

                    DeliveryRecordDTO.JobSeekerBasicInfoDTO seekerInfo = new DeliveryRecordDTO.JobSeekerBasicInfoDTO();
                    seekerInfo.setId(((Number) record.get("seekerId")).longValue());
                    seekerInfo.setUsername((String) record.get("seekerUsername"));
                    seekerInfo.setRealName((String) record.get("seekerRealName"));
                    seekerInfo.setPhone((String) record.get("seekerPhone"));
                    seekerInfo.setEmail((String) record.get("seekerEmail"));
                    seekerInfo.setGender(record.get("seekerGender") != null ? record.get("seekerGender").toString() : null);
                    seekerInfo.setAvatar((String) record.get("seekerAvatar"));
                    dto.setJobSeeker(seekerInfo);

                    Resume resume = new Resume();
                    resume.setId(((Number) record.get("resumeId")).longValue());
                    resume.setResumeName((String) record.get("resumeName"));
                    resume.setEducation((String) record.get("resumeEducation"));
                    resume.setMajor((String) record.get("resumeMajor"));
                    dto.setResume(resume);

                    deliveryRecordDTOs.add(dto);
                }

                if (deliveryRecordDTOs.isEmpty()) {
                    continue;
                }

                JobDeliveryGroupDTO groupDTO = new JobDeliveryGroupDTO();
                groupDTO.setPositionId(positionId);
                groupDTO.setTitle(title);
                groupDTO.setCategory(category);
                groupDTO.setWorkCity(workCity);
                groupDTO.setSalaryMin(salaryMin);
                groupDTO.setSalaryMax(salaryMax);
                groupDTO.setSalaryUnit(salaryUnit);
                groupDTO.setExperienceRequired(experienceRequired);
                groupDTO.setEducationRequired(educationRequired);
                groupDTO.setWorkType(workType);
                groupDTO.setStatus(status);
                groupDTO.setDeliveryCount(deliveryRecordDTOs.size());
                groupDTO.setDeliveryRecords(deliveryRecordDTOs);

                result.add(groupDTO);
            }

            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
}
