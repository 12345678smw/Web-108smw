package com.rentcar.controller.admin;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.PageResult;
import com.rentcar.common.Result;
import com.rentcar.service.OrderService;
import com.rentcar.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台订单管理
 */
@Tag(name = "14-后台订单管理")
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "订单分页查询")
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(@RequestParam(defaultValue = "1") long pageNo,
                                            @RequestParam(defaultValue = "10") long pageSize,
                                            @RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String keyword) {
        return Result.ok(orderService.pageForAdmin(pageNo, pageSize, status, keyword));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(id));
    }

    @Operation(summary = "确认取车")
    @OpLog(module = "订单管理", operation = "确认取车")
    @PutMapping("/{id}/pickup")
    public Result<Void> pickup(@PathVariable Long id) {
        orderService.pickup(id);
        return Result.ok("已确认取车", null);
    }

    @Operation(summary = "确认还车")
    @OpLog(module = "订单管理", operation = "确认还车")
    @PutMapping("/{id}/return")
    public Result<Void> returnCar(@PathVariable Long id) {
        orderService.returnCar(id);
        return Result.ok("已确认还车，订单完成", null);
    }

    @Operation(summary = "取消订单")
    @OpLog(module = "订单管理", operation = "管理员取消订单")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.adminCancel(id);
        return Result.ok("订单已取消", null);
    }
}
