package com.it_springboot.service;

import com.it_springboot.dto.ResumeDTO;
import com.it_springboot.entity.Resume;

import java.util.List;

public interface ResumeService {

    /**
     * 根据ID查找简历
     */
    Resume getResumeById(Long id);

    /**
     * 根据求职者ID查找简历列表
     */
    List<Resume> getResumesBySeekerId(Long seekerId);

    /**
     * 创建简历
     */
    boolean createResume(ResumeDTO resumeDTO);

    /**
     * 更新简历
     */
    boolean updateResume(ResumeDTO resumeDTO);

    /**
     * 删除简历
     */
    boolean deleteResume(Long id);

    /**
     * 设置默认简历
     */
    boolean setDefaultResume(Long seekerId, Long id);

    /**
     * 取消默认简历
     */
    boolean cancelDefaultResume(Long id);

    /**
     * 获取求职者的默认简历
     */
    Resume getDefaultResume(Long seekerId);
}
