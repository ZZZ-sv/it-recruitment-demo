package com.it_springboot.controller;

import com.it_springboot.entity.Company;
import com.it_springboot.entity.JobPosition;
import com.it_springboot.entity.PageData;
import com.it_springboot.mapper.CompanyMapper;
import com.it_springboot.mapper.JobPositionMapper;
import com.it_springboot.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicSearchController {

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private JobPositionMapper jobPositionMapper;

    @GetMapping("/search/companies")
    public ResultVO<PageData<Company>> searchCompanies(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            if (keyword == null || keyword.trim().isEmpty()) {
                return ResultVO.error(400, "搜索关键词不能为空");
            }

            int offset = (page - 1) * pageSize;

            List<Company> companyList = companyMapper.findPublicCompanies(keyword, offset, pageSize);
            int total = companyMapper.countPublicCompanies(keyword);

            PageData<Company> pageData = new PageData<>();
            pageData.setList(companyList);
            pageData.setTotal(total);

            return ResultVO.success("搜索企业成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "搜索企业失败");
        }
    }

    @GetMapping("/search/jobs")
    public ResultVO<PageData<JobPosition>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String workCity,
            @RequestParam(required = false) String workType,
            @RequestParam(required = false) String educationRequired,
            @RequestParam(required = false) String experienceRequired,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            int offset = (page - 1) * pageSize;

            List<JobPosition> jobList = jobPositionMapper.searchJobs(
                    keyword, workCity, workType, educationRequired, experienceRequired, offset, pageSize);
            int total = jobPositionMapper.countSearchJobs(
                    keyword, workCity, workType, educationRequired, experienceRequired);

            PageData<JobPosition> pageData = new PageData<>();
            pageData.setList(jobList);
            pageData.setTotal(total);

            return ResultVO.success("搜索职位成功", pageData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "搜索职位失败");
        }
    }
}
