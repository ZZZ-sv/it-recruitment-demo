package com.it_springboot.service;

import com.it_springboot.dto.AdminDeliveryDTO;
import com.it_springboot.dto.DeliveryRecordDTO;
import com.it_springboot.dto.JobDeliveryGroupDTO;
import com.it_springboot.entity.DeliveryRecord;

import java.util.List;
import java.util.Map;

public interface DeliveryRecordService {

    /**
     * 投递简历
     */
    boolean deliverResume(Long seekerId, Long positionId, Long resumeId);

    /**
     * 获取求职者的投递记录列表
     */
    List<DeliveryRecord> getDeliveryRecordsBySeekerId(Long seekerId);

    /**
     * 获取求职者的投递记录列表（包含职位和简历信息）
     */
    List<DeliveryRecordDTO> getDeliveryRecordsWithDetails(Long seekerId);

    /**
     * 取消投递
     */
    boolean cancelDelivery(Long seekerId, Long positionId);

    /**
     * 检查是否已投递
     */
    boolean hasDelivered(Long seekerId, Long positionId);

    /**
     * 更新投递状态
     */
    boolean updateDeliveryStatus(Long id, Integer status);

    /**
     * 获取职位投递数量
     */
    int getDeliveryCountByPositionId(Long positionId);

    /**
     * 获取企业岗位投递记录（按岗位分组）
     */
    List<JobDeliveryGroupDTO> getCompanyDeliveryRecordsGroupedByJob(Long companyId);

    /**
     * 标记为感兴趣
     */
    boolean markInterested(Long companyId, Long deliveryId);

    /**
     * 标记为合适
     */
    boolean markSuitable(Long companyId, Long deliveryId);

    /**
     * 标记为不合适
     */
    boolean markUnsuitable(Long companyId, Long deliveryId);

    /**
     * 标记为面试中
     */
    boolean markInterviewing(Long companyId, Long deliveryId);

    /**
     * 标记为已录用
     */
    boolean markHired(Long companyId, Long deliveryId);

    /**
     * 获取所有岗位投递记录（管理员用）
     */
    List<AdminDeliveryDTO> getAllDeliveryRecordsForAdmin();

    /**
     * 获取所有岗位投递记录（管理员用，支持分页和搜索）
     */
    Map<String, Object> getAllDeliveryRecordsForAdmin(Integer page, Integer pageSize, String keyword, String searchType);

    /**
     * 获取企业岗位投递记录（按岗位分组，支持按匹配度排序）
     */
    List<JobDeliveryGroupDTO> getCompanyDeliveryRecordsGroupedByJobWithMatch(Long companyId, Long positionId);

    /**
     * 获取企业面试中的投递记录（按岗位分组）
     */
    List<JobDeliveryGroupDTO> getCompanyInterviewingRecordsGroupedByJob(Long companyId);

    /**
     * 获取企业已录用的投递记录（按岗位分组）
     */
    List<JobDeliveryGroupDTO> getCompanyHiredRecordsGroupedByJob(Long companyId);

    /**
     * 根据ID获取投递记录
     */
    DeliveryRecord getDeliveryRecordById(Long deliveryId);
}
