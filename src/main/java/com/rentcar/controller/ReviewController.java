package com.rentcar.controller;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.Result;
import com.rentcar.common.UserContext;
import com.rentcar.dto.ReviewCreateDTO;
import com.rentcar.entity.Review;
import com.rentcar.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 用户评价接口
 */
@Tag(name = "05-车辆评价接口")
@RestController
@RequestMapping("/api/user/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "提交车辆评价")
    @OpLog(module = "评价管理", operation = "用户评价")
    @PostMapping
    public Result<Review> create(@Valid @RequestBody ReviewCreateDTO dto) {
        return Result.ok("评价提交成功", reviewService.create(UserContext.getUserId(), dto));
    }

    @Operation(summary = "查询订单是否已评价")
    @GetMapping("/check/{orderId}")
    public Result<Boolean> check(@PathVariable Long orderId) {
        return Result.ok(reviewService.isReviewed(orderId));
    }
}
