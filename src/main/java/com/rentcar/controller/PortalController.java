package com.rentcar.controller;

import com.rentcar.common.PageResult;
import com.rentcar.common.Result;
import com.rentcar.entity.Banner;
import com.rentcar.entity.CarCategory;
import com.rentcar.service.BannerService;
import com.rentcar.service.CarService;
import com.rentcar.service.CategoryService;
import com.rentcar.service.ReviewService;
import com.rentcar.vo.CarVO;
import com.rentcar.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 前台公开接口：轮播图、分类、车辆、评价
 */
@Tag(name = "03-前台展示接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PortalController {

    private final BannerService bannerService;
    private final CategoryService categoryService;
    private final CarService carService;
    private final ReviewService reviewService;

    @Operation(summary = "轮播图列表")
    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.ok(bannerService.list());
    }

    @Operation(summary = "车型分类列表")
    @GetMapping("/categories")
    public Result<List<CarCategory>> categories() {
        return Result.ok(categoryService.list(1));
    }

    @Operation(summary = "车辆分页查询（支持关键词、分类、价格区间、排序）")
    @GetMapping("/cars/page")
    public Result<PageResult<CarVO>> carPage(@RequestParam(defaultValue = "1") long pageNo,
                                             @RequestParam(defaultValue = "8") long pageSize,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(required = false) BigDecimal minPrice,
                                             @RequestParam(required = false) BigDecimal maxPrice,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) Integer seats,
                                             @RequestParam(required = false) String gearbox,
                                             @RequestParam(defaultValue = "default") String sort) {
        return Result.ok(carService.page(pageNo, pageSize, keyword, categoryId, minPrice, maxPrice, status, seats, gearbox, sort));
    }

    @Operation(summary = "热门车辆")
    @GetMapping("/cars/hot")
    public Result<List<CarVO>> hotCars(@RequestParam(defaultValue = "6") int limit) {
        return Result.ok(carService.hotCars(limit));
    }

    @Operation(summary = "车辆详情（Redis 缓存）")
    @GetMapping("/cars/{id}")
    public Result<CarVO> carDetail(@PathVariable Long id) {
        return Result.ok(carService.detail(id));
    }

    @Operation(summary = "车辆评分分布")
    @GetMapping("/cars/{id}/review-stats")
    public Result<Map<Integer, Integer>> carReviewStats(@PathVariable Long id) {
        return Result.ok(reviewService.ratingStats(id));
    }

    @Operation(summary = "车辆评价列表")
    @GetMapping("/cars/{id}/reviews")
    public Result<List<ReviewVO>> carReviews(@PathVariable Long id) {
        return Result.ok(reviewService.listByCar(id));
    }
}
