package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rentcar.common.PageResult;
import com.rentcar.entity.Car;
import com.rentcar.entity.RentalOrder;
import com.rentcar.entity.SysUser;
import com.rentcar.mapper.CarMapper;
import com.rentcar.mapper.RentalOrderMapper;
import com.rentcar.mapper.SysUserMapper;
import com.rentcar.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 后台数据统计
 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final SysUserMapper userMapper;
    private final CarMapper carMapper;
    private final RentalOrderMapper orderMapper;

    public Map<String, Object> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "user")));
        data.put("carCount", carMapper.selectCount(null));
        data.put("availableCarCount", carMapper.selectCount(new LambdaQueryWrapper<Car>()
                .eq(Car::getStatus, 1)));
        data.put("orderCount", orderMapper.selectCount(null));
        data.put("unpaidOrderCount", orderMapper.selectCount(new LambdaQueryWrapper<RentalOrder>()
                .eq(RentalOrder::getStatus, 0)));
        data.put("rentingOrderCount", orderMapper.selectCount(new LambdaQueryWrapper<RentalOrder>()
                .eq(RentalOrder::getStatus, 2)));
        data.put("revenue", orderMapper.sumRevenue());
        data.put("weekTrend", orderMapper.selectWeekTrend());
        data.put("categoryStat", orderMapper.selectCategoryStat());

        IPage<OrderVO> recent = orderMapper.selectOrderPage(new Page<>(1, 5), null, null, null);
        data.put("recentOrders", recent.getRecords());
        return data;
    }
}
