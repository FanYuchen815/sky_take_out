package com.sky.mapper;


import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrdersMapper {

    /**
     * 插入订单数据
     * @param orders
     */
    void insert(Orders orders);


    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 用于替换微信支付更新数据库状态的问题
     * @param orderStatus
     * @param orderPaidStatus
     */
    @Update("update orders set status = #{orderStatus},pay_status = #{orderPaidStatus} ,checkout_time = #{check_out_time} " +
            "where number = #{orderNumber}")
    void updateStatus(Integer orderStatus, Integer orderPaidStatus, LocalDateTime check_out_time, String orderNumber);

    /**
     * 获取历史订单
     * @param
     * @return
     */
    Page<Orders> getHistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查询订单
     * @param id
     * @return
     */
    Orders getById(Long id);

    /**
     * 订单搜索
     * @param ordersPageQuery
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQuery);

    /**
     * 各个状态的订单数量统计
     * @return
     */
    @Select("select count(0) from orders where status=#{status}")
    Integer statistics(Integer status);


    List<Orders> getOutOfTimeOrders(LocalDateTime time, Integer status);

    @Select("select * from orders where status = #{status}")
    List<Orders> getDeliveryInProcessOrders(Integer deliveryInProgress);

    @Select("select * from orders where number = #{orderNumber}")
    Orders getOrderByNumber(String orderNumber);
}
