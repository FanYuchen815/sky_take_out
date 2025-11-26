package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.mapper.*;
import com.sky.service.OrderService;
import com.sky.vo.OrderSubmitVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;




    /**
     * 用户下单
     * @param
     * @return
     */
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        //处理异常情况，如购物车或地址为空
        //地址
        Long addressBookId = ordersSubmitDTO.getAddressBookId();
        AddressBook addressBook = addressBookMapper.getById(addressBookId);


        //购物车
        Long userId = BaseContext.getCurrentId();
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        List<ShoppingCart> shoppingCart_list = shoppingCartMapper.listByUserId(userId);
        if (addressBook == null){
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        else if (shoppingCart_list == null || shoppingCart_list.isEmpty()) {
            throw new AddressBookBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        //向orders插入为空的数据
        //订单号，暂时用时间戳
        orders.setNumber(String.valueOf(System.currentTimeMillis()));

        //订单状态：待付款
        orders.setStatus(Orders.PENDING_PAYMENT);

        //pay_status
        orders.setPayStatus(Orders.UN_PAID);

        //userId
        orders.setUserId(userId);

        //order_time
        orders.setOrderTime(LocalDateTime.now());


        // phone
        orders.setPhone(addressBook.getPhone());

        // address
        orders.setAddress(addressBook.getDetail());

        // consignee
        orders.setConsignee(addressBook.getConsignee());

        orders.setDeliveryStatus(1);

        //向orders表插入1条数据
        ordersMapper.insert(orders);

        //向orderDetail表插入n条数据
        for (ShoppingCart shoppingCart : shoppingCart_list) {
            OrderDetail orderDetail = new OrderDetail();
            orderDetail.setOrderId(orders.getId());
            BeanUtils.copyProperties(shoppingCart, orderDetail);
            orderDetailMapper.insert(orderDetail);
        }

        //返回OrderSubmitVO
        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
                .id(orders.getId())
                .orderNumber(orders.getNumber())
                .orderAmount(orders.getAmount())
                .orderTime(orders.getOrderTime())
                .build();
        return orderSubmitVO;
    }
}
