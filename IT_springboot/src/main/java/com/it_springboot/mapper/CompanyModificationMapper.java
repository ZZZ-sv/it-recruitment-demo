package com.it_springboot.mapper;

import com.it_springboot.entity.CompanyModification;
import com.it_springboot.entity.PageData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CompanyModificationMapper {

    CompanyModification findById(Long id);

    CompanyModification findByCompanyId(Long companyId);

    List<CompanyModification> findPendingModifications(@Param("offset") int offset, @Param("pageSize") int pageSize);

    int countPendingModifications();

    List<CompanyModification> findWithPagination(@Param("whereClause") String whereClause, @Param("offset") int offset, @Param("pageSize") int pageSize);

    int getTotal(@Param("whereClause") String whereClause);

    int insert(CompanyModification modification);

    int updateById(CompanyModification modification);

    int updateAuditStatus(@Param("id") Long id, @Param("auditStatus") Integer auditStatus, @Param("auditRemark") String auditRemark);

    int deleteById(Long id);
}
