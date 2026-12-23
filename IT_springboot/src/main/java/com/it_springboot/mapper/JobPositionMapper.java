package com.it_springboot.mapper;

import com.it_springboot.entity.JobPosition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface JobPositionMapper {
    
    /**
     * 根据企业ID查询职位列表
     */
    List<JobPosition> findByCompanyId(@Param("companyId") Long companyId);
    
    /**
     * 根据ID查询职位
     */
    JobPosition findById(@Param("id") Long id);
    
    /**
     * 插入职位
     */
    int insert(JobPosition jobPosition);
    
    /**
     * 更新职位
     */
    int updateById(JobPosition jobPosition);
    
    /**
     * 删除职位
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据企业ID分页查询职位列表
     */
    List<JobPosition> findByCompanyIdWithPagination(@Param("companyId") Long companyId, 
                                                     @Param("offset") int offset, 
                                                     @Param("pageSize") int pageSize);
    
    /**
     * 根据企业ID统计职位总数
     */
    int countByCompanyId(@Param("companyId") Long companyId);
    
    /**
     * 查询所有职位（管理员用）
     */
    List<JobPosition> findAllJobs();
    
    /**
     * 根据状态查询职位（管理员用）
     */
    List<JobPosition> findByStatus(@Param("status") Integer status);
    
    /**
     * 分页查询所有职位（管理员用）
     */
    List<JobPosition> findAllJobsWithPagination(@Param("offset") int offset, @Param("pageSize") int pageSize);
    
    /**
     * 根据状态分页查询职位（管理员用）
     */
    List<JobPosition> findByStatusWithPagination(@Param("status") Integer status, @Param("offset") int offset, @Param("pageSize") int pageSize);
    
    /**
     * 统计所有职位总数（管理员用）
     */
    int countAllJobs();
    
    /**
     * 根据状态统计职位总数（管理员用）
     */
    int countByStatus(@Param("status") Integer status);
    
    /**
     * 企业搜索职位（支持按标题、类别、城市搜索）
     */
    List<JobPosition> findByCompanyIdWithSearch(@Param("companyId") Long companyId,
                                                  @Param("searchType") String searchType,
                                                  @Param("keyword") String keyword,
                                                  @Param("offset") int offset,
                                                  @Param("pageSize") int pageSize);
    
    /**
     * 企业搜索职位统计
     */
    int countByCompanyIdWithSearch(@Param("companyId") Long companyId,
                                    @Param("searchType") String searchType,
                                    @Param("keyword") String keyword);
    
    /**
     * 管理员搜索职位（支持按标题、企业名称、类别、城市搜索）
     */
    List<JobPosition> findAllJobsWithSearch(@Param("searchType") String searchType,
                                             @Param("keyword") String keyword,
                                             @Param("offset") int offset,
                                             @Param("pageSize") int pageSize);
    
    /**
     * 管理员搜索职位统计
     */
    int countAllJobsWithSearch(@Param("searchType") String searchType,
                                @Param("keyword") String keyword);

    /**
     * 公开搜索职位（根据职位名称，只返回已发布的职位）
     */
    List<JobPosition> findPublicJobs(@Param("keyword") String keyword, @Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 统计公开搜索职位数量
     */
    int countPublicJobs(@Param("keyword") String keyword);

    /**
     * 根据行业类别分页查询职位（公开查询，只返回已发布的职位）
     */
    List<JobPosition> findJobsByCategory(@Param("category") String category, @Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 根据行业类别统计职位数量
     */
    int countJobsByCategory(@Param("category") String category);

    /**
     * 获取最新发布的职位（公开查询，只返回已发布的职位）
     */
    List<JobPosition> findLatestJobs(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 统计最新发布的职位数量
     */
    int countLatestJobs();

    /**
     * 根据企业ID查询已审核的职位列表（公开查询）
     */
    List<JobPosition> findApprovedJobsByCompanyId(@Param("companyId") Long companyId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 根据企业ID统计已审核的职位数量
     */
    int countApprovedJobsByCompanyId(@Param("companyId") Long companyId);

    /**
     * 根据职位ID列表查询职位
     */
    List<JobPosition> findByIds(@Param("ids") List<Long> ids);

    /**
     * 获取行业岗位统计（用于数据可视化）
     */
    List<Map<String, Object>> getIndustryJobStats();

    /**
     * 获取职位总数
     */
    int getTotal(@Param("whereClause") String whereClause);

    /**
     * 多参数查询职位（公开查询，只返回已发布的职位）
     * 支持按经验要求、工作类型、学历要求、薪资范围等多个条件筛选
     */
    List<JobPosition> findJobsWithFilters(@Param("keyword") String keyword,
                                           @Param("experienceRequired") String experienceRequired,
                                           @Param("workType") String workType,
                                           @Param("educationRequired") String educationRequired,
                                           @Param("salaryRange") String salaryRange,
                                           @Param("offset") int offset,
                                           @Param("pageSize") int pageSize);

    /**
     * 多参数查询职位统计
     */
    int countJobsWithFilters(@Param("keyword") String keyword,
                              @Param("experienceRequired") String experienceRequired,
                              @Param("workType") String workType,
                              @Param("educationRequired") String educationRequired,
                              @Param("salaryRange") String salaryRange);

    /**
     * 统计总岗位数
     */
    int countTotal();

    /**
     * 按日期统计新增岗位数
     */
    int countNewByDate(@Param("date") String date);

    /**
     * 统计今日新增岗位数
     */
    int countNewToday();

    /**
     * 增加职位浏览量
     */
    void incrementViewCount(@Param("id") Long id);

    /**
     * 增加职位收藏量
     */
    void incrementCollectCount(@Param("id") Long id);

    /**
     * 减少职位收藏量
     */
    void decrementCollectCount(@Param("id") Long id);

    /**
     * 多条件搜索职位（公开查询）
     */
    List<JobPosition> searchJobs(@Param("keyword") String keyword,
                                  @Param("workCity") String workCity,
                                  @Param("workType") String workType,
                                  @Param("educationRequired") String educationRequired,
                                  @Param("experienceRequired") String experienceRequired,
                                  @Param("offset") int offset,
                                  @Param("pageSize") int pageSize);

    /**
     * 多条件搜索职位统计
     */
    int countSearchJobs(@Param("keyword") String keyword,
                         @Param("workCity") String workCity,
                         @Param("workType") String workType,
                         @Param("educationRequired") String educationRequired,
                         @Param("experienceRequired") String experienceRequired);
}
