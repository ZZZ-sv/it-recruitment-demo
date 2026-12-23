package com.it_springboot.service;

import com.it_springboot.entity.Announcement;
import com.it_springboot.entity.PageData;

import java.util.List;

public interface AnnouncementService {

    /**
     * 分页查询公告列表
     */
    PageData<Announcement> getAnnouncementList(Integer page, Integer pageSize, String keyword);

    /**
     * 获取已发布的公告列表
     */
    List<Announcement> getPublishedAnnouncements();

    /**
     * 新增公告
     */
    boolean addAnnouncement(Announcement announcement);

    /**
     * 更新公告
     */
    boolean updateAnnouncement(Announcement announcement);

    /**
     * 根据ID删除公告
     */
    boolean deleteAnnouncementById(Long id);

    /**
     * 批量删除公告
     */
    int batchDeleteAnnouncement(List<Long> ids);

    /**
     * 根据ID获取公告
     */
    Announcement getAnnouncementById(Long id);
    
    /**
     * 修改公告状态
     */
    boolean updateAnnouncementStatus(Long id, Integer status);
}