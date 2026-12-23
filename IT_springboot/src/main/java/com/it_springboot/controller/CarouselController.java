package com.it_springboot.controller;

import com.it_springboot.entity.Carousel;
import com.it_springboot.service.CarouselService;
import com.it_springboot.vo.ResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/carousel")
@CrossOrigin
public class CarouselController {

    private static final Logger logger = LoggerFactory.getLogger(CarouselController.class);

    @Autowired
    private CarouselService carouselService;

    /**
     * 获取所有轮播图
     */
    @GetMapping("/list")
    public ResultVO<List<Carousel>> getAllCarousels() {
        try {
            List<Carousel> carousels = carouselService.getAllCarousels();
            return ResultVO.success("获取轮播图列表成功", carousels);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取轮播图列表失败");
        }
    }

    /**
     * 获取启用的轮播图
     */
    @GetMapping("/enabled")
    public ResultVO<List<Carousel>> getEnabledCarousels() {
        try {
            List<Carousel> carousels = carouselService.getEnabledCarousels();
            return ResultVO.success("获取启用轮播图成功", carousels);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取启用轮播图失败");
        }
    }

    /**
     * 根据ID获取轮播图
     */
    @GetMapping("/{id}")
    public ResultVO<Carousel> getCarouselById(@PathVariable Long id) {
        try {
            Carousel carousel = carouselService.getCarouselById(id);
            if (carousel != null) {
                return ResultVO.success("获取轮播图成功", carousel);
            } else {
                return ResultVO.error(404, "轮播图不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "获取轮播图失败");
        }
    }

    /**
     * 添加轮播图
     */
    @PostMapping("/add")
    public ResultVO<String> addCarousel(@RequestBody Carousel carousel) {
        try {
            carousel.setCreateTime(LocalDateTime.now());
            carousel.setUpdateTime(LocalDateTime.now());
            
            boolean success = carouselService.addCarousel(carousel);
            if (success) {
                return ResultVO.success("添加轮播图成功");
            } else {
                return ResultVO.error(500, "添加轮播图失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "添加轮播图失败");
        }
    }

    /**
     * 更新轮播图
     */
    @PutMapping("/update")
    public ResultVO<String> updateCarousel(@RequestBody Carousel carousel) {
        try {
            carousel.setUpdateTime(LocalDateTime.now());
            
            boolean success = carouselService.updateCarousel(carousel);
            if (success) {
                return ResultVO.success("更新轮播图成功");
            } else {
                return ResultVO.error(500, "更新轮播图失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新轮播图失败");
        }
    }

    /**
     * 删除轮播图
     */
    @DeleteMapping("/delete/{id}")
    public ResultVO<String> deleteCarousel(@PathVariable Long id) {
        try {
            boolean success = carouselService.deleteCarousel(id);
            if (success) {
                return ResultVO.success("删除轮播图成功");
            } else {
                return ResultVO.error(500, "删除轮播图失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "删除轮播图失败");
        }
    }

    /**
     * 更新轮播图状态
     */
    @PutMapping("/status/{id}")
    public ResultVO<String> updateCarouselStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            boolean success = carouselService.updateCarouselStatus(id, status);
            if (success) {
                return ResultVO.success("更新状态成功");
            } else {
                return ResultVO.error(500, "更新状态失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新状态失败");
        }
    }

    /**
     * 更新轮播图排序
     */
    @PutMapping("/sort/{id}")
    public ResultVO<String> updateCarouselSortOrder(@PathVariable Long id, @RequestParam Integer sortOrder) {
        try {
            boolean success = carouselService.updateCarouselSortOrder(id, sortOrder);
            if (success) {
                return ResultVO.success("更新排序成功");
            } else {
                return ResultVO.error(500, "更新排序失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.error(500, "更新排序失败");
        }
    }
}