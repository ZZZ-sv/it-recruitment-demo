package com.it_springboot.mapper;

import com.it_springboot.entity.DeliveryRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface DeliveryRecordMapper {
    
    /**
     * 根据ID查询投递记录
     */
    DeliveryRecord findById(@Param("id") Long id);
    
    /**
     * 根据求职者ID查询投递记录
     */
    List<DeliveryRecord> findBySeekerId(@Param("seekerId") Long seekerId);
    
    /**
     * 根据职位ID查询投递记录
     */
    List<DeliveryRecord> findByPositionId(@Param("positionId") Long positionId);
    
    /**
     * 根据求职者ID和状态查询投递记录
     */
    List<DeliveryRecord> findBySeekerIdAndStatus(@Param("seekerId") Long seekerId, @Param("status") Integer status);
    
    /**
     * 插入投递记录
     */
    int insert(DeliveryRecord deliveryRecord);
    
    /**
     * 更新投递记录
     */
    int updateById(DeliveryRecord deliveryRecord);
    
    /**
     * 更新投递记录状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 删除投递记录
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据求职者ID和职位ID删除投递记录
     */
    int deleteBySeekerIdAndPositionId(@Param("seekerId") Long seekerId, @Param("positionId") Long positionId);
    
    /**
     * 检查投递记录是否存在
     */
    boolean exists(@Param("seekerId") Long seekerId, @Param("positionId") Long positionId);
    
    /**
     * 统计职位投递数量
     */
    int countByPositionId(@Param("positionId") Long positionId);

    /**
     * 获取投递记录总数
     */
    int getTotal(@Param("whereClause") String whereClause);

    /**
     * 获取企业投递数量
     */
    int getCompanyDeliveryCount(@Param("companyId") Long companyId);

    /**
     * 获取岗位投递热度统计（用于数据可视化）
     */
    List<Map<String, Object>> getJobPopularityStats();
    
    /**
     * 获取投递走势统计（用于数据可视化）
     */
    List<Map<String, Object>> getDeliveryTrend();

    /**
     * 获取企业岗位投递热度统计
     */
    List<Map<String, Object>> getCompanyJobPopularity(@Param("companyId") Long companyId);

    /**
     * 获取企业投递走势统计
     */
    List<Map<String, Object>> getCompanyDeliveryTrend(@Param("companyId") Long companyId);

    /**
     * 获取求职者的投递记录（包含职位和简历信息）
     */
    List<com.it_springboot.dto.DeliveryRecordDTO> findDeliveryRecordsWithDetails(@Param("seekerId") Long seekerId);

    /**
     * 获取企业岗位投递记录（按岗位分组）
     */
    List<Map<String, Object>> findCompanyDeliveryRecordsGroupedByJob(@Param("companyId") Long companyId);

    /**
     * 获取特定岗位的投递记录（包含求职者和简历信息）
     */
    List<Map<String, Object>> findDeliveryRecordsByPositionId(@Param("companyId") Long companyId, @Param("positionId") Long positionId);

    /**
     * 检查简历是否被投递到企业的某个岗位
     */
    boolean checkResumeDeliveredToCompany(@Param("resumeId") Long resumeId, @Param("companyId") Long companyId);

    /**
     * 根据职位ID查询职位信息
     */
    com.it_springboot.entity.JobPosition findJobPositionById(@Param("positionId") Long positionId);

    /**
     * 获取所有岗位投递记录（管理员用）
     */
    List<Map<String, Object>> findAllDeliveryRecordsForAdmin();

    /**
     * 获取所有岗位投递记录（管理员用，支持分页和搜索）
     */
    List<Map<String, Object>> findAllDeliveryRecordsForAdminWithPagination(
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize,
            @Param("keyword") String keyword,
            @Param("searchType") String searchType);

    /**
     * 统计所有岗位投递记录数量（管理员用，支持搜索）
     */
    int countAllDeliveryRecordsForAdmin(
            @Param("keyword") String keyword,
            @Param("searchType") String searchType);

    /**
     * 根据投递记录ID获取简历ID
     */
    Long getResumeIdByDeliveryId(@Param("deliveryId") Long deliveryId);

    /**
     * 获取所有投递记录
     */
    List<DeliveryRecord> findAll();

    /**
     * 获取企业招聘转化率统计（投递→面试→录用）
     */
    List<Map<String, Object>> getRecruitmentConversionRate(@Param("companyId") Long companyId);

    /**
     * 获取企业面试通过率统计
     */
    Map<String, Object> getInterviewPassRate(@Param("companyId") Long companyId);

    /**
     * 获取企业平均招聘周期统计
     */
    Map<String, Object> getAverageRecruitmentCycle(@Param("companyId") Long companyId);

    /**
     * 获取企业简历匹配率统计
     */
    List<Map<String, Object>> getResumeMatchRate(@Param("companyId") Long companyId);

    /**
     * 获取企业招聘漏斗数据
     */
    Map<String, Object> getRecruitmentFunnel(@Param("companyId") Long companyId);

    /**
     * 统计总投递数
     */
    int countTotal();

    /**
     * 统计今日投递数
     */
    int countToday();

    /**
     * 按状态统计投递数
     */
    int countByStatus(@Param("status") Integer status);
}
