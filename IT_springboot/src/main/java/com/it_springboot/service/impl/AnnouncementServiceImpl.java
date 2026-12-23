package com.it_springboot.service.impl;

import com.it_springboot.entity.Announcement;
import com.it_springboot.entity.PageData;
import com.it_springboot.mapper.AnnouncementMapper;
import com.it_springboot.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class                                                               AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Override
    public PageData<Announcement> getAnnouncementList(Integer page, Integer pageSize, String keyword) {
        // 计算偏移量
        int offset = (page - 1) * pageSize;

        // 构建查询条件
        String whereClause = "1=1";
        if (keyword != null && !keyword.isEmpty()) {
            whereClause += " AND title LIKE CONCAT('%', '" + keyword + "', '%')";
        }

        // 获取分页数据
        List<Announcement> announcementList = announcementMapper.findWithPagination(offset, pageSize, whereClause);
        // 获取总数
        int total = announcementMapper.countTotal(whereClause);

        PageData<Announcement> pageData = new PageData<>();
        pageData.setList(announcementList);
        pageData.setTotal(total);

        return pageData;
    }

    @Override
    public List<Announcement> getPublishedAnnouncements() {
        String whereClause = "status = 1";
        return announcementMapper.findWithPagination(0, 100, whereClause);
    }

    @Override
    public boolean addAnnouncement(Announcement announcement) {
        if (announcement == null || announcement.getTitle() == null || announcement.getTitle().isEmpty() ||
                announcement.getContent() == null || announcement.getContent().isEmpty()) {
            return false;
        }
        return announcementMapper.insert(announcement) > 0;
    }

    @Override
    public boolean updateAnnouncement(Announcement announcement) {
        if (announcement == null || announcement.getId() == null ||
                announcement.getTitle() == null || announcement.getTitle().isEmpty() ||
                announcement.getContent() == null || announcement.getContent().isEmpty() ||
                announcement.getPublishTime() == null) {
            return false;
        }
        return announcementMapper.update(announcement) > 0;
    }

    @Override
    public boolean deleteAnnouncementById(Long id) {
        if (id == null) {
            return false;
        }
        return announcementMapper.deleteById(id) > 0;
    }

    @Override
    public int batchDeleteAnnouncement(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return announcementMapper.batchDelete(ids);
    }

    @Override
    public Announcement getAnnouncementById(Long id) {
        if (id == null) {
            return null;
        }
        return announcementMapper.getById(id);
    }
    
    @Override
    public boolean updateAnnouncementStatus(Long id, Integer status) {
        if (id == null || status == null) {
            return false;
        }
        
        // 获取现有公告
        Announcement announcement = announcementMapper.getById(id);
        if (announcement == null) {
            return false;
        }
        
        // 更新状态
        announcement.setStatus(status);
        return announcementMapper.update(announcement) > 0;
    }
}