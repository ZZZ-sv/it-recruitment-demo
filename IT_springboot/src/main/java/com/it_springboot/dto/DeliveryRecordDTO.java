package com.it_springboot.dto;

import com.it_springboot.entity.DeliveryRecord;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.entity.Resume;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeliveryRecordDTO {
    private Long id;
    private Long seekerId;
    private Long positionId;
    private Long resumeId;
    private Integer status;
    private LocalDateTime deliveryTime;
    private LocalDateTime updateTime;
    private Double matchScore;
    private String matchReason;

    private JobPosition jobPosition;
    private Resume resume;
    private JobSeekerBasicInfoDTO jobSeeker;

    @Data
    public static class JobSeekerBasicInfoDTO {
        private Long id;
        private String username;
        private String realName;
        private String phone;
        private String email;
        private String gender;
        private String avatar;
    }

    public static DeliveryRecordDTO fromEntity(DeliveryRecord record, JobPosition jobPosition, Resume resume) {
        DeliveryRecordDTO dto = new DeliveryRecordDTO();
        dto.setId(record.getId());
        dto.setSeekerId(record.getSeekerId());
        dto.setPositionId(record.getPositionId());
        dto.setResumeId(record.getResumeId());
        dto.setStatus(record.getStatus());
        dto.setDeliveryTime(record.getDeliveryTime());
        dto.setUpdateTime(record.getUpdateTime());
        dto.setJobPosition(jobPosition);
        dto.setResume(resume);
        return dto;
    }
}
