package com.it_springboot.mapper;

import com.it_springboot.entity.Company;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CompanyMapper {
    
    /**
     * 根据用户名查找企业
     */
    Company findByUsername(@Param("username") String username);
    
    /**
     * 根据公司名称查找企业
     */
    Company findByCompanyName(@Param("companyName") String companyName);
    
    /**
     * 插入企业
     */
    int insert(Company company);
    
    /**
     * 更新最后登录时间
     */
    int updateLastLoginTime(@Param("id") Long id, @Param("lastLoginTime") LocalDateTime lastLoginTime);
    
    /**
     * 根据条件分页查询企业列表
     */
    List<Company> findWithPagination(@Param("whereClause") String whereClause, @Param("offset") int offset, @Param("pageSize") int pageSize);
    
    /**
     * 根据条件获取企业总数
     */
    int getTotal(@Param("whereClause") String whereClause);
    
    /**
     * 批量删除企业
     */
    int batchDelete(@Param("ids") List<Long> ids);
    
    /**
     * 更新企业密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    
    /**
     * 更新企业状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 更新企业审核状态
     */
    int updateAuditStatus(@Param("id") Long id, @Param("auditStatus") Integer auditStatus);
    
    /**
     * 根据ID删除企业
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据ID查询企业
     */
    Company findById(@Param("id") Long id);

    /**
     * 更新企业logo
     */
    int updateLogo(@Param("id") Long id, @Param("logo") String logo);

    /**
     * 更新企业信息
     */
    int updateById(Company company);

    /**
     * 公开搜索企业（根据企业名称，只返回审核通过的企业）
     */
    List<Company> findPublicCompanies(@Param("keyword") String keyword, @Param("offset") int offset, @Param("pageSize") int pageSize);

    /**
     * 统计公开搜索企业数量
     */
    int countPublicCompanies(@Param("keyword") String keyword);

    /**
     * 根据企业ID列表查询企业
     */
    List<Company> findByIds(@Param("ids") List<Long> ids);

    /**
     * 统计总企业数
     */
    int countTotal();

    /**
     * 统计已审核通过的企业数
     */
    int countApproved();

    /**
     * 统计今日活跃企业数
     */
    int countActiveToday();

    /**
     * 统计今日新增企业数
     */
    int countNewToday();

    /**
     * 按日期统计活跃企业数
     */
    int countActiveByDate(@Param("date") String date);

    /**
     * 按日期统计新增企业数
     */
    int countNewByDate(@Param("date") String date);
}