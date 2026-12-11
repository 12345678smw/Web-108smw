package com.rentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rentcar.common.BusinessException;
import com.rentcar.common.CacheConst;
import com.rentcar.common.PageResult;
import com.rentcar.dto.ReviewCreateDTO;
import com.rentcar.entity.RentalOrder;
import com.rentcar.entity.Review;
import com.rentcar.mapper.RentalOrderMapper;
import com.rentcar.mapper.ReviewMapper;
import com.rentcar.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 车辆评价业务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final RentalOrderMapper orderMapper;
    private final StringRedisTemplate redisTemplate;

    /**
     * 提交评价：仅已完成的本人订单可评价，且每单只能评价一次
     */
    public Review create(Long userId, ReviewCreateDTO dto) {
        RentalOrder order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("只能评价自己的订单");
        }
        if (order.getStatus() != OrderService.ORDER_FINISHED) {
            throw new BusinessException("订单完成后才能评价");
        }
        Long exists = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, dto.getOrderId()));
        if (exists != null && exists > 0) {
            throw new BusinessException("该订单已评价，请勿重复提交");
        }

        Review review = new Review();
        review.setOrderId(order.getId());
        review.setUserId(userId);
        review.setCarId(order.getCarId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        reviewMapper.insert(review);
        redisTemplate.delete(CacheConst.CAR_DETAIL_PREFIX + order.getCarId());
        log.info("[提交评价] orderId={}, carId={}, rating={}", order.getId(), order.getCarId(), dto.getRating());
        return review;
    }

    /**
     * 车辆评价列表（前台详情页）
     */
    public List<ReviewVO> listByCar(Long carId) {
        return reviewMapper.selectByCarId(carId);
    }

    /**
     * 判断订单是否已评价
     */
    public boolean isReviewed(Long orderId) {
        Long count = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, orderId));
        return count != null && count > 0;
    }

    /**
     * 车辆评分分布：星级 -> 数量（5 星到 1 星）
     */
    public Map<Integer, Integer> ratingStats(Long carId) {
        Map<Integer, Integer> stats = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            stats.put(star, 0);
        }
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getCarId, carId));
        for (Review review : reviews) {
            Integer rating = review.getRating();
            if (rating != null && stats.containsKey(rating)) {
                stats.put(rating, stats.get(rating) + 1);
            }
        }
        return stats;
    }

    /**
     * 后台评价分页
     */
    public PageResult<ReviewVO> page(long pageNo, long pageSize) {
        long current = pageNo < 1 ? 1 : pageNo;
        long size = pageSize < 1 ? 10 : Math.min(pageSize, 50);
        IPage<ReviewVO> page = reviewMapper.selectReviewPage(new Page<>(current, size));
        return new PageResult<>(page.getTotal(), page.getCurrent(), page.getSize(), page.getPages(), page.getRecords());
    }

    public void delete(Long id) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }
        reviewMapper.deleteById(id);
        redisTemplate.delete(CacheConst.CAR_DETAIL_PREFIX + review.getCarId());
        log.info("[删除评价] id={}", id);
    }
}
