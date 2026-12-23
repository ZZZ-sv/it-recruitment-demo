package com.it_springboot.service.impl;

import com.it_springboot.dto.ResumeDTO;
import com.it_springboot.entity.Resume;
import com.it_springboot.mapper.ResumeMapper;
import com.it_springboot.service.ResumeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResumeServiceImpl implements ResumeService {

    @Autowired
    private ResumeMapper resumeMapper;

    @Override
    public Resume getResumeById(Long id) {
        if (id == null) {
            return null;
        }
        return resumeMapper.findById(id);
    }

    @Override
    public List<Resume> getResumesBySeekerId(Long seekerId) {
        if (seekerId == null) {
            return null;
        }
        return resumeMapper.findBySeekerId(seekerId);
    }

    @Override
    @Transactional
    public boolean createResume(ResumeDTO resumeDTO) {
        if (resumeDTO == null) {
            return false;
        }

        Resume resume = new Resume();
        BeanUtils.copyProperties(resumeDTO, resume);

        resume.setIsDefault(0);

        autoFillFields(resume);

        int result = resumeMapper.insert(resume);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean updateResume(ResumeDTO resumeDTO) {
        if (resumeDTO == null || resumeDTO.getId() == null) {
            return false;
        }

        Resume existingResume = resumeMapper.findById(resumeDTO.getId());
        if (existingResume == null) {
            return false;
        }

        Resume resume = new Resume();
        BeanUtils.copyProperties(resumeDTO, resume);

        autoFillFields(resume);

        int result = resumeMapper.update(resume);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean deleteResume(Long id) {
        if (id == null) {
            return false;
        }
        return resumeMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional
    public boolean setDefaultResume(Long seekerId, Long id) {
        if (seekerId == null || id == null) {
            return false;
        }

        List<Resume> resumes = resumeMapper.findBySeekerId(seekerId);
        if (resumes == null || resumes.isEmpty()) {
            return false;
        }

        boolean found = false;
        for (Resume resume : resumes) {
            if (resume.getId().equals(id)) {
                resume.setIsDefault(1);
                found = true;
            } else {
                resume.setIsDefault(0);
            }
            resumeMapper.update(resume);
        }

        return found;
    }

    @Override
    @Transactional
    public boolean cancelDefaultResume(Long id) {
        if (id == null) {
            return false;
        }

        Resume resume = resumeMapper.findById(id);
        if (resume == null) {
            return false;
        }

        resume.setIsDefault(0);
        int result = resumeMapper.update(resume);
        return result > 0;
    }

    @Override
    public Resume getDefaultResume(Long seekerId) {
        if (seekerId == null) {
            return null;
        }

        List<Resume> resumes = resumeMapper.findBySeekerId(seekerId);
        if (resumes == null || resumes.isEmpty()) {
            return null;
        }

        for (Resume resume : resumes) {
            if (resume.getIsDefault() != null && resume.getIsDefault() == 1) {
                return resume;
            }
        }

        return resumes.get(0);
    }

    private void autoFillFields(Resume resume) {
        if (resume.getEducationLevel() != null && !resume.getEducationLevel().isEmpty()) {
            resume.setEducation(resume.getEducationLevel());
        }

        if (resume.getMajorName() != null && !resume.getMajorName().isEmpty()) {
            resume.setMajor(resume.getMajorName());
        }
    }
}
