package com.rentcar.controller.admin;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.PageResult;
import com.rentcar.common.Result;
import com.rentcar.service.ReviewService;
import com.rentcar.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台评价管理与数据统计
 */
@Tag(name = "16-后台评价与统计")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminReviewStatsController {

    private final ReviewService reviewService;
    private final com.rentcar.service.StatsService statsService;

    @Operation(summary = "评价分页查询")
    @GetMapping("/reviews/page")
    public Result<PageResult<ReviewVO>> reviewPage(@RequestParam(defaultValue = "1") long pageNo,
                                                   @RequestParam(defaultValue = "10") long pageSize) {
        return Result.ok(reviewService.page(pageNo, pageSize));
    }

    @Operation(summary = "删除评价")
    @OpLog(module = "评价管理", operation = "删除评价")
    @DeleteMapping("/reviews/{id}")
    public Result<Void> deleteReview(@PathVariable Long id) {
        reviewService.delete(id);
        return Result.ok("删除成功", null);
    }

    @Operation(summary = "后台首页统计数据")
    @GetMapping("/stats/overview")
    public Result<java.util.Map<String, Object>> overview() {
        return Result.ok(statsService.overview());
    }
}
