package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rentcar.common.BusinessException;
import com.rentcar.common.CacheConst;
import com.rentcar.common.PageResult;
import com.rentcar.dto.OrderCreateDTO;
import com.rentcar.entity.Car;
import com.rentcar.entity.RentalOrder;
import com.rentcar.mapper.CarMapper;
import com.rentcar.mapper.RentalOrderMapper;
import com.rentcar.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 租赁订单业务：下单、支付、取消、取车、还车、查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    /** 车辆状态：1可租 2已预定 3租赁中 4维护中 */
    private static final int CAR_AVAILABLE = 1;
    private static final int CAR_BOOKED = 2;
    private static final int CAR_RENTING = 3;

    /** 订单状态：0待支付 1待取车 2租赁中 3已完成 4已取消 */
    public static final int ORDER_UNPAID = 0;
    public static final int ORDER_PAID = 1;
    public static final int ORDER_RENTING = 2;
    public static final int ORDER_FINISHED = 3;
    public static final int ORDER_CANCELED = 4;

    /** 待支付订单超时时间（分钟），与前台倒计时保持一致 */
    public static final int PAY_TIMEOUT_MINUTES = 30;

    private final RentalOrderMapper orderMapper;
    private final CarMapper carMapper;
    private final StringRedisTemplate redisTemplate;

    /**
     * 创建订单
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderVO create(Long userId, OrderCreateDTO dto) {
        Car car = carMapper.selectById(dto.getCarId());
        if (car == null) {
            throw new BusinessException("车辆不存在");
        }
        if (car.getStatus() != CAR_AVAILABLE) {
            throw new BusinessException("该车辆当前不可租赁（已预定 / 租赁中 / 维护中）");
        }
        if (!dto.getEndDate().isAfter(dto.getStartDate())) {
            throw new BusinessException("还车日期必须晚于取车日期");
        }
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate());
        if (days > 60) {
            throw new BusinessException("单次租赁不能超过 60 天");
        }
        int overlap = orderMapper.countOverlapOrder(car.getId(),
                dto.getStartDate().toString(), dto.getEndDate().toString());
        if (overlap > 0) {
            throw new BusinessException("所选租期内该车辆已被预订，请更换车辆或日期");
        }

        BigDecimal total = car.getDailyPrice().multiply(BigDecimal.valueOf(days));

        RentalOrder order = new RentalOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setCarId(car.getId());
        order.setStartDate(dto.getStartDate());
        order.setEndDate(dto.getEndDate());
        order.setDays((int) days);
        order.setDailyPrice(car.getDailyPrice());
        order.setDeposit(car.getDeposit());
        order.setTotalAmount(total);
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setStatus(ORDER_UNPAID);
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        // 下单成功后把车辆置为“已预定”，避免重复下单
        Car update = new Car();
        update.setId(car.getId());
        update.setStatus(CAR_BOOKED);
        carMapper.updateById(update);
        evictCarCache(car.getId());

        log.info("[创建订单] orderNo={}, userId={}, carId={}, total={}",
                order.getOrderNo(), userId, car.getId(), total);
        return orderMapper.selectOrderDetail(order.getId());
    }

    /**
     * 支付订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long orderId, Long userId) {
        RentalOrder order = getOwnOrder(orderId, userId);
        if (order.getStatus() != ORDER_UNPAID) {
            throw new BusinessException("只有待支付订单可以支付");
        }
        RentalOrder update = new RentalOrder();
        update.setId(orderId);
        update.setStatus(ORDER_PAID);
        orderMapper.updateById(update);

        Car car = carMapper.selectById(order.getCarId());
        if (car != null) {
            Car carUpdate = new Car();
            carUpdate.setId(car.getId());
            carUpdate.setRentCount((car.getRentCount() == null ? 0 : car.getRentCount()) + 1);
            carMapper.updateById(carUpdate);
            evictCarCache(car.getId());
        }
        log.info("[订单支付] orderNo={}, userId={}", order.getOrderNo(), userId);
    }

    /**
     * 取消订单（用户）
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId, Long userId) {
        RentalOrder order = getOwnOrder(orderId, userId);
        if (order.getStatus() != ORDER_UNPAID && order.getStatus() != ORDER_PAID) {
            throw new BusinessException("当前订单状态不允许取消");
        }
        RentalOrder update = new RentalOrder();
        update.setId(orderId);
        update.setStatus(ORDER_CANCELED);
        orderMapper.updateById(update);
        releaseCar(order.getCarId());
        log.info("[取消订单] orderNo={}, userId={}", order.getOrderNo(), userId);
    }

    /**
     * 管理员确认取车
     */
    @Transactional(rollbackFor = Exception.class)
    public void pickup(Long orderId) {
        RentalOrder order = getOrder(orderId);
        if (order.getStatus() != ORDER_PAID) {
            throw new BusinessException("只有待取车订单可以确认取车");
        }
        RentalOrder update = new RentalOrder();
        update.setId(orderId);
        update.setStatus(ORDER_RENTING);
        orderMapper.updateById(update);

        Car carUpdate = new Car();
        carUpdate.setId(order.getCarId());
        carUpdate.setStatus(CAR_RENTING);
        carMapper.updateById(carUpdate);
        evictCarCache(order.getCarId());
        log.info("[确认取车] orderNo={}", order.getOrderNo());
    }

    /**
     * 管理员确认还车，订单完成
     */
    @Transactional(rollbackFor = Exception.class)
    public void returnCar(Long orderId) {
        RentalOrder order = getOrder(orderId);
        if (order.getStatus() != ORDER_RENTING) {
            throw new BusinessException("只有租赁中的订单可以办理还车");
        }
        RentalOrder update = new RentalOrder();
        update.setId(orderId);
        update.setStatus(ORDER_FINISHED);
        orderMapper.updateById(update);
        releaseCar(order.getCarId());
        log.info("[确认还车] orderNo={}", order.getOrderNo());
    }

    /**
     * 管理员取消订单
     */
    @Transactional(rollbackFor = Exception.class)
    public void adminCancel(Long orderId) {
        RentalOrder order = getOrder(orderId);
        if (order.getStatus() == ORDER_FINISHED || order.getStatus() == ORDER_CANCELED) {
            throw new BusinessException("已完成或已取消的订单不能再取消");
        }
        RentalOrder update = new RentalOrder();
        update.setId(orderId);
        update.setStatus(ORDER_CANCELED);
        orderMapper.updateById(update);
        releaseCar(order.getCarId());
        log.info("[管理员取消订单] orderNo={}", order.getOrderNo());
    }

    /**
     * 用户订单分页
     */
    public PageResult<OrderVO> pageForUser(Long userId, long pageNo, long pageSize, Integer status) {
        IPage<OrderVO> page = orderMapper.selectOrderPage(new Page<>(normalize(pageNo), normalizePageSize(pageSize)),
                userId, status, null);
        return toPageResult(page);
    }

    /**
     * 管理员订单分页
     */
    public PageResult<OrderVO> pageForAdmin(long pageNo, long pageSize, Integer status, String keyword) {
        IPage<OrderVO> page = orderMapper.selectOrderPage(new Page<>(normalize(pageNo), normalizePageSize(pageSize)),
                null, status, keyword);
        return toPageResult(page);
    }

    public OrderVO detailForUser(Long orderId, Long userId) {
        getOwnOrder(orderId, userId);
        return orderMapper.selectOrderDetail(orderId);
    }

    public OrderVO detail(Long orderId) {
        OrderVO vo = orderMapper.selectOrderDetail(orderId);
        if (vo == null) {
            throw new BusinessException("订单不存在");
        }
        return vo;
    }

    public RentalOrder getOrder(Long orderId) {
        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private RentalOrder getOwnOrder(Long orderId, Long userId) {
        RentalOrder order = getOrder(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作他人订单");
        }
        return order;
    }

    private void releaseCar(Long carId) {
        Long active = orderMapper.selectCount(new LambdaQueryWrapper<RentalOrder>()
                .eq(RentalOrder::getCarId, carId)
                .in(RentalOrder::getStatus, ORDER_UNPAID, ORDER_PAID, ORDER_RENTING));
        if (active != null && active > 0) {
            return;
        }
        Car car = carMapper.selectById(carId);
        if (car != null && car.getStatus() != null && car.getStatus() != CAR_AVAILABLE) {
            Car update = new Car();
            update.setId(carId);
            update.setStatus(CAR_AVAILABLE);
            carMapper.updateById(update);
            evictCarCache(carId);
        }
    }

    /**
     * 自动取消超时未支付的订单（由定时任务调用）
     */
    @Transactional(rollbackFor = Exception.class)
    public int cancelTimeoutOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(PAY_TIMEOUT_MINUTES);
        List<RentalOrder> timeoutOrders = orderMapper.selectList(new LambdaQueryWrapper<RentalOrder>()
                .eq(RentalOrder::getStatus, ORDER_UNPAID)
                .lt(RentalOrder::getCreateTime, deadline));
        for (RentalOrder order : timeoutOrders) {
            RentalOrder update = new RentalOrder();
            update.setId(order.getId());
            update.setStatus(ORDER_CANCELED);
            orderMapper.updateById(update);
            releaseCar(order.getCarId());
            log.info("[超时自动取消订单] orderNo={}, carId={}", order.getOrderNo(), order.getCarId());
        }
        return timeoutOrders.size();
    }

    /**
     * 车辆状态/租赁次数变化后清理详情缓存，保证前台数据一致
     */
    private void evictCarCache(Long carId) {
        redisTemplate.delete(CacheConst.CAR_DETAIL_PREFIX + carId);
    }

    private String generateOrderNo() {
        return "RC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }

    private long normalize(long pageNo) {
        return pageNo < 1 ? 1 : pageNo;
    }

    private long normalizePageSize(long pageSize) {
        return pageSize < 1 ? 10 : Math.min(pageSize, 50);
    }

    private PageResult<OrderVO> toPageResult(IPage<OrderVO> page) {
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getPages(), page.getRecords());
    }
}
