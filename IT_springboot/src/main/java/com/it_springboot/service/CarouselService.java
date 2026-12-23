package com.it_springboot.service;

import com.it_springboot.entity.Carousel;
import java.util.List;

/**
 * 轮播图服务接口
 */
public interface CarouselService {

    /**
     * 获取所有轮播图
     */
    List<Carousel> getAllCarousels();

    /**
     * 根据ID获取轮播图
     */
    Carousel getCarouselById(Long id);

    /**
     * 获取启用的轮播图
     */
    List<Carousel> getEnabledCarousels();

    /**
     * 添加轮播图
     */
    boolean addCarousel(Carousel carousel);

    /**
     * 更新轮播图
     */
    boolean updateCarousel(Carousel carousel);

    /**
     * 删除轮播图
     */
    boolean deleteCarousel(Long id);

    /**
     * 更新轮播图状态
     */
    boolean updateCarouselStatus(Long id, Integer status);

    /**
     * 更新轮播图排序
     */
    boolean updateCarouselSortOrder(Long id, Integer sortOrder);
}