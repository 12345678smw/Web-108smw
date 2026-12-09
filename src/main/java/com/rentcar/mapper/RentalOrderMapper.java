package com.rentcar.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rentcar.entity.RentalOrder;
import com.rentcar.vo.OrderVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface RentalOrderMapper extends BaseMapper<RentalOrder> {

    /**
     * 订单分页查询（关联车辆、用户），SQL 见 mapper/RentalOrderMapper.xml
     */
    IPage<OrderVO> selectOrderPage(IPage<OrderVO> page,
                                   @Param("userId") Long userId,
                                   @Param("status") Integer status,
                                   @Param("keyword") String keyword);

    /**
     * 订单详情
     */
    OrderVO selectOrderDetail(@Param("id") Long id);

    /**
     * 已支付订单总额（平台营收）
     */
    @Select("SELECT IFNULL(SUM(total_amount), 0) FROM rental_order WHERE status = 3")
    BigDecimal sumRevenue();

    /**
     * 近 7 天下单量趋势
     */
    @Select("SELECT DATE_FORMAT(create_time, '%m-%d') AS label, COUNT(*) AS value " +
            "FROM rental_order WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
            "GROUP BY label ORDER BY label")
    List<Map<String, Object>> selectWeekTrend();

    /**
     * 各分类车辆数量分布
     */
    @Select("SELECT cc.name AS label, COUNT(c.id) AS value FROM car_category cc " +
            "LEFT JOIN car c ON c.category_id = cc.id GROUP BY cc.id, cc.name ORDER BY cc.sort")
    List<Map<String, Object>> selectCategoryStat();

    /**
     * 车辆在指定日期区间内是否已有有效订单（排除已取消/已完成）
     */
    @Select("SELECT COUNT(*) FROM rental_order WHERE car_id = #{carId} AND status IN (0, 1, 2) " +
            "AND start_date <= #{endDate} AND end_date >= #{startDate}")
    int countOverlapOrder(@Param("carId") Long carId,
                          @Param("startDate") String startDate,
                          @Param("endDate") String endDate);
}
