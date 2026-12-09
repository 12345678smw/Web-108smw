package com.rentcar.controller;

import com.rentcar.annotation.OpLog;
import com.rentcar.common.PageResult;
import com.rentcar.common.Result;
import com.rentcar.common.UserContext;
import com.rentcar.dto.OrderCreateDTO;
import com.rentcar.service.OrderService;
import com.rentcar.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 用户订单接口
 */
@Tag(name = "04-用户订单接口")
@RestController
@RequestMapping("/api/user/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "提交租赁订单")
    @OpLog(module = "订单管理", operation = "用户下单")
    @PostMapping
    public Result<OrderVO> create(@Valid @RequestBody OrderCreateDTO dto) {
        return Result.ok("下单成功，请及时支付", orderService.create(UserContext.getUserId(), dto));
    }

    @Operation(summary = "我的订单分页")
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(@RequestParam(defaultValue = "1") long pageNo,
                                            @RequestParam(defaultValue = "5") long pageSize,
                                            @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.pageForUser(UserContext.getUserId(), pageNo, pageSize, status));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> detail(@PathVariable Long id) {
        return Result.ok(orderService.detailForUser(id, UserContext.getUserId()));
    }

    @Operation(summary = "支付订单")
    @OpLog(module = "订单管理", operation = "订单支付")
    @PutMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.pay(id, UserContext.getUserId());
        return Result.ok("支付成功", null);
    }

    @Operation(summary = "取消订单")
    @OpLog(module = "订单管理", operation = "用户取消订单")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id, UserContext.getUserId());
        return Result.ok("订单已取消", null);
    }
}
