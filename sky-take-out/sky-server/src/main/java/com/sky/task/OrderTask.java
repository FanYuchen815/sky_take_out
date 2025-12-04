package com.sky.task;

import com.sky.constant.MessageConstant;
import com.sky.entity.Orders;
import com.sky.mapper.OrdersMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class OrderTask {
    @Autowired
    private OrdersMapper ordersMapper;

    /**
     * 处理支付超时订单
     */
    @Scheduled(cron = "0 * * * * ?")
    public void processTimeoutOrders() {
        log.info("处理支付超时订单：{}", System.currentTimeMillis());

        // 查询数据库中下单时间<当前时间-15min的订单
        LocalDateTime expected_delete_time = LocalDateTime.now().minusMinutes(15);
        List<Orders> ordersList = ordersMapper.getOutOfTimeOrders(expected_delete_time, Orders.PENDING_PAYMENT);
        for (Orders orders : ordersList) {
            orders.setStatus(Orders.CANCELLED);
            orders.setCancelReason(MessageConstant.PATMENT_OUT_OF_TIME);
            ordersMapper.update(orders);
        }
    }

    /**
     * 每日零点处理待派送的订单，自动修改为完成状态
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void processCompletedOrders() {
        log.info("处理待派送的订单：{}", System.currentTimeMillis());

        // 查询数据库中订单状态为派送中的订单
        List<Orders> ordersList = ordersMapper.getDeliveryInProcessOrders(Orders.DELIVERY_IN_PROGRESS);
        for (Orders orders : ordersList) {
            orders.setStatus(Orders.COMPLETED);
            orders.setDeliveryTime(LocalDateTime.now());
            ordersMapper.update(orders);
        }
    }
}
