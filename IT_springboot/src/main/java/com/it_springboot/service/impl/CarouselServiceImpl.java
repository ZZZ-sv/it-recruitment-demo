package com.it_springboot.service.impl;

import com.it_springboot.entity.Carousel;
import com.it_springboot.mapper.CarouselMapper;
import com.it_springboot.service.CarouselService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CarouselServiceImpl implements CarouselService {

    @Autowired
    private CarouselMapper carouselMapper;

    @Override
    public List<Carousel> getAllCarousels() {
        return carouselMapper.findAll();
    }

    @Override
    public Carousel getCarouselById(Long id) {
        return carouselMapper.findById(id);
    }

    @Override
    public List<Carousel> getEnabledCarousels() {
        return carouselMapper.findEnabled();
    }

    @Override
    public boolean addCarousel(Carousel carousel) {
        try {
            int result = carouselMapper.insert(carousel);
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateCarousel(Carousel carousel) {
        try {
            int result = carouselMapper.update(carousel);
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteCarousel(Long id) {
        try {
            int result = carouselMapper.delete(id);
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateCarouselStatus(Long id, Integer status) {
        try {
            int result = carouselMapper.updateStatus(id, status);
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updateCarouselSortOrder(Long id, Integer sortOrder) {
        try {
            int result = carouselMapper.updateSortOrder(id, sortOrder);
            return result > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}