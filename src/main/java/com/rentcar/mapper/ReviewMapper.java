package com.rentcar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rentcar.entity.Review;
import com.rentcar.vo.ReviewVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ReviewMapper extends BaseMapper<Review> {

    @Select("SELECT r.*, u.nickname, u.avatar, c.car_name FROM review r " +
            "LEFT JOIN sys_user u ON r.user_id = u.id " +
            "LEFT JOIN car c ON r.car_id = c.id " +
            "WHERE r.car_id = #{carId} ORDER BY r.create_time DESC")
    List<ReviewVO> selectByCarId(@Param("carId") Long carId);

    @Select("SELECT r.*, u.nickname, u.avatar, c.car_name FROM review r " +
            "LEFT JOIN sys_user u ON r.user_id = u.id " +
            "LEFT JOIN car c ON r.car_id = c.id " +
            "ORDER BY r.create_time DESC")
    IPage<ReviewVO> selectReviewPage(IPage<ReviewVO> page);
}
