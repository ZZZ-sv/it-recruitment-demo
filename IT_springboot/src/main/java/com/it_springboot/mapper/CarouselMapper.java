package com.it_springboot.mapper;

import com.it_springboot.entity.Carousel;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CarouselMapper {

    /**
     * 查询所有轮播图
     */
    @Select("SELECT * FROM carousel ORDER BY sort_order ASC")
    List<Carousel> findAll();

    /**
     * 根据ID查询轮播图
     */
    @Select("SELECT * FROM carousel WHERE id = #{id}")
    Carousel findById(@Param("id") Long id);

    /**
     * 查询启用的轮播图
     */
    @Select("SELECT * FROM carousel WHERE status = 1 AND (start_time IS NULL OR start_time <= NOW()) AND (end_time IS NULL OR end_time >= NOW()) ORDER BY sort_order ASC")
    List<Carousel> findEnabled();

    /**
     * 插入轮播图
     */
    @Insert("INSERT INTO carousel (title, image_url, sort_order, status, start_time, end_time, create_time, update_time) " +
            "VALUES (#{title}, #{imageUrl}, #{sortOrder}, #{status}, #{startTime}, #{endTime}, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Carousel carousel);

    /**
     * 更新轮播图
     */
    @Update("UPDATE carousel SET title = #{title}, image_url = #{imageUrl}, sort_order = #{sortOrder}, " +
            "status = #{status}, start_time = #{startTime}, end_time = #{endTime}, update_time = NOW() WHERE id = #{id}")
    int update(Carousel carousel);

    /**
     * 删除轮播图
     */
    @Delete("DELETE FROM carousel WHERE id = #{id}")
    int delete(@Param("id") Long id);

    /**
     * 更新轮播图状态
     */
    @Update("UPDATE carousel SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 更新轮播图排序
     */
    @Update("UPDATE carousel SET sort_order = #{sortOrder}, update_time = NOW() WHERE id = #{id}")
    int updateSortOrder(@Param("id") Long id, @Param("sortOrder") Integer sortOrder);
}