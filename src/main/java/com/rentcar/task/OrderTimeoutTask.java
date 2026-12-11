package com.rentcar.task;

import com.rentcar.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 订单定时任务：自动取消超时未支付的订单，释放被占用的车辆
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutTask {

    private final OrderService orderService;

    @Scheduled(initialDelay = 30 * 1000, fixedDelay = 5 * 60 * 1000)
    public void cancelTimeoutOrders() {
        try {
            int count = orderService.cancelTimeoutOrders();
            if (count > 0) {
                log.info("[定时任务] 自动取消超时未支付订单 {} 笔", count);
            }
        } catch (Exception e) {
            log.error("[定时任务] 超时订单取消失败", e);
        }
    }
}
