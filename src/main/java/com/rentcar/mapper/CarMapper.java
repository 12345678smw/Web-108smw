package com.rentcar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rentcar.entity.Car;
import com.rentcar.vo.CarVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface CarMapper extends BaseMapper<Car> {

    /**
     * 车辆分页查询（关联分类、统计评分），SQL 见 mapper/CarMapper.xml
     */
    IPage<CarVO> selectCarPage(IPage<CarVO> page,
                               @Param("keyword") String keyword,
                               @Param("categoryId") Long categoryId,
                               @Param("minPrice") BigDecimal minPrice,
                               @Param("maxPrice") BigDecimal maxPrice,
                               @Param("status") Integer status,
                               @Param("seats") Integer seats,
                               @Param("gearbox") String gearbox,
                               @Param("sort") String sort);

    /**
     * 热门车辆（按租赁次数排序）
     */
    List<CarVO> selectHotCars(@Param("limit") Integer limit);

    /**
     * 车辆详情（含分类名称与评分）
     */
    CarVO selectCarDetail(@Param("id") Long id);
}
