package com.sky.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.utils.HttpClientUtil;
import com.sky.vo.*;
import com.sky.webSocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static com.sky.entity.Orders.*;


@Service
@Slf4j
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

    @Autowired
    private WebSocketServer webSocketServer;

    @Value("${sky.shop.address}")
    private String shopAddress;
    @Value("${sky.baidu.ak}")
    private String ak;


    /**
     * 用户下单
     *
     * @param
     * @return
     */
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        //处理异常情况，如购物车或地址为空
        //地址
        Long addressBookId = ordersSubmitDTO.getAddressBookId();
        AddressBook addressBook = addressBookMapper.getById(addressBookId);

        checkOutOfRange(addressBook.getCityName()+addressBook.getDistrictName()+addressBook.getDetail());

        //购物车
        Long userId = BaseContext.getCurrentId();
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        List<ShoppingCart> shoppingCart_list = shoppingCartMapper.listByUserId(userId);
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        } else if (shoppingCart_list == null || shoppingCart_list.isEmpty()) {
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

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.getById(userId);

        //调用微信支付接口，生成预支付交易单
//        JSONObject jsonObject = weChatPayUtil.pay(
//                ordersPaymentDTO.getOrderNumber(), //商户订单号
//                new BigDecimal(0.01), //支付金额，单位 元
//                "苍穹外卖订单", //商品描述
//                user.getOpenid() //微信用户的openid
//        );
//
//        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
//            throw new OrderBusinessException("该订单已支付");
//        }

//        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
//        vo.setPackageStr(jsonObject.getString("package"));
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", "ORDERPAID");
        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));

        //为替代微信支付成功后的数据库订单状态更新，多定义一个方法进行修改
        Integer OrderPaidStatus = Orders.PAID; //支付状态，已支付
        Integer OrderStatus = TO_BE_CONFIRMED;  //订单状态，待接单

        //发现没有将支付时间 check_out属性赋值，所以在这里更新
        LocalDateTime check_out_time = LocalDateTime.now();

        //获取订单号码
        String orderNumber = ordersPaymentDTO.getOrderNumber();

        log.info("调用updateStatus，用于替换微信支付更新数据库状态的问题");
        ordersMapper.updateStatus(OrderStatus, OrderPaidStatus, check_out_time, orderNumber);

        //查询订单id
        Orders orderByNumber = ordersMapper.getOrderByNumber(orderNumber);
        Long orderId = orderByNumber.getId();

        log.info("调用sendToAllClient，用于发送消息给客户端");
        Map map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", orderId);
        map.put("content", "订单号"+orderNumber);
        String json = JSONArray.toJSONString(map);
        webSocketServer.sendToAllClient(json);

        return vo;
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = ordersMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        ordersMapper.update(orders);

        //通过websocket推送消息给客户端,传参是一个包含选项（1是来单提醒，2是用户催单）、orderId、订单号的Json
        Map map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", ordersDB.getId());
        map.put("content", "订单号"+outTradeNo);

        String json = JSONArray.toJSONString(map);
        webSocketServer.sendToAllClient(json);

    }

    /**
     * 历史订单查询
     *
     * @param page
     * @param pageSize
     * @param status
     * @return
     */
    @Override
    public PageResult getHistoryOrders(Integer page, Integer pageSize, Integer status) {
        PageHelper.startPage(page, pageSize);

        OrdersPageQueryDTO ordersPageQueryDTO = new OrdersPageQueryDTO();
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        ordersPageQueryDTO.setStatus(status);
        Page<Orders> orders = ordersMapper.getHistoryOrders(ordersPageQueryDTO);

        List<Orders> order_list = orders.getResult();
        ArrayList<OrderVO> orderVO_list = new ArrayList<>();
        for (Orders order : order_list) {
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(order, orderVO);
            //查询订单详细信息
            List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(order.getId());
            orderVO.setOrderDetailList(orderDetailList);
            orderVO_list.add(orderVO);
        }
        return new PageResult(orders.getTotal(), orderVO_list);

    }

    /**
     * 订单详情
     *
     * @param id
     * @return
     */
    @Override
    public OrderVO getOrderById(Long id) {
        Orders order = ordersMapper.getById(id);
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(order, orderVO);
        List<OrderDetail> orderDetails = orderDetailMapper.listByOrderId(id);
        orderVO.setOrderDetailList(orderDetails);
        return orderVO;
    }

    /**
     * 取消订单
     *
     * @param id
     */
    @Override
    public void cancel(Long id) {
        // 查询当前订单状态
        Orders order = ordersMapper.getById(id);

        // 只有状态为“待接单/待派送”的订单才能取消
        if (order.getStatus() > 2) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        // 更新订单状态为“取消状态”
        order.setCancelTime(LocalDateTime.now());
        order.setStatus(Orders.CANCELLED);
        order.setPayStatus(Orders.REFUND);
        order.setCancelReason(MessageConstant.USER_CANCELED_ORDER);

        ordersMapper.update(order);
    }

    /**
     * 再来一单
     *
     * @param id
     */
    @Override
    public void repeat(Long id) {
        // 根据id查询订单信息
        Orders orders = ordersMapper.getById(id);


        //查询订单详情表
        //Long new_id = orders.getId();
        List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(id);

        //回显在购物车中
        for (OrderDetail orderDetail : orderDetailList) {
            ShoppingCart shoppingCart = new ShoppingCart();
            shoppingCart.setName(orderDetail.getName());
            shoppingCart.setUserId(BaseContext.getCurrentId());
            shoppingCart.setDishId(orderDetail.getDishId());
            shoppingCart.setSetmealId(orderDetail.getSetmealId());
            shoppingCart.setDishFlavor(orderDetail.getDishFlavor());
            shoppingCart.setNumber(orderDetail.getNumber());
            shoppingCart.setAmount(orderDetail.getAmount());
            shoppingCart.setImage(orderDetail.getImage());
            shoppingCartMapper.insert(shoppingCart);
        }


        //向orders表中插入数据
        ordersMapper.insert(orders);

        //插入订单详情表
        for (OrderDetail orderDetail : orderDetailList) {
            orderDetail.setOrderId(orders.getId());
            orderDetailMapper.insert(orderDetail);

        }

    }

    /**
     * 条件搜索订单
     *
     * @param ordersPageQuery
     * @return
     */
    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQuery) {
        PageHelper.startPage(ordersPageQuery.getPage(), ordersPageQuery.getPageSize());
        Page<Orders> page = ordersMapper.pageQuery(ordersPageQuery);
        //部分还需要返回菜品信息，定义OrderSearchVO返回
        List<Orders> orderList = page.getResult();
        ArrayList<OrderSearchVO> orderSearchVOList = new ArrayList<>();
        for (Orders order : orderList) {
            OrderSearchVO orderSearchVO = new OrderSearchVO();
            BeanUtils.copyProperties(order, orderSearchVO);
            Long orderId = order.getId();
            List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orderId);
            String current_order_dish = "";
            for (OrderDetail orderDetail : orderDetailList) {
                current_order_dish += orderDetail.getName() + "*" + orderDetail.getNumber() + ";";
                orderSearchVO.setOrderDishes(current_order_dish);

            }
            orderSearchVOList.add(orderSearchVO);
        }
        return new PageResult(page.getTotal(), orderSearchVOList);


    }

    /**
     * 各个状态的订单数量统计
     *
     * @return
     */
    @Override
    public OrderStatisticsVO statistics() {
        //分别查询后封装
        Integer to_be_confirmed = ordersMapper.statistics(TO_BE_CONFIRMED);
        Integer confirmed = ordersMapper.statistics(CONFIRMED);
        Integer delivery_in_progress = ordersMapper.statistics(DELIVERY_IN_PROGRESS);

        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();
        orderStatisticsVO.setToBeConfirmed(to_be_confirmed);
        orderStatisticsVO.setConfirmed(confirmed);
        orderStatisticsVO.setDeliveryInProgress(delivery_in_progress);
        return orderStatisticsVO;

    }

    /**
     * 接单
     *
     * @param ordersConfirmDTO
     */
    @Override
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        Orders order = ordersMapper.getById(ordersConfirmDTO.getId());
        Integer status = CONFIRMED;
        order.setStatus(status);
        ordersMapper.updateStatus(status, Orders.PAID, LocalDateTime.now(), order.getNumber());

    }

    /**
     * 拒单
     *
     * @param ordersRejectionDTO
     */
    @Override
    public void reject(OrdersRejectionDTO ordersRejectionDTO) {
        Orders order = ordersMapper.getById(ordersRejectionDTO.getId());
        //只有待接单状态的订单才可被拒单
        if (!Objects.equals(order.getStatus(), TO_BE_CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        order.setRejectionReason(ordersRejectionDTO.getRejectionReason());
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(ordersRejectionDTO.getRejectionReason());
        order.setStatus(Orders.CANCELLED);

        ordersMapper.update(order);

    }

    /**
     * 订单取消
     *
     * @param ordersCancelDTO
     */
    @Override
    public void cancelOrder(OrdersCancelDTO ordersCancelDTO) {
        Long id = ordersCancelDTO.getId();
        Orders order = ordersMapper.getById(id);
        if (order == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!Objects.equals(order.getStatus(), CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        order.setCancelReason(ordersCancelDTO.getCancelReason());
        order.setCancelTime(LocalDateTime.now());
        order.setStatus(Orders.CANCELLED);
        ordersMapper.update(order);
    }

    /**
     * 订单派送
     *
     * @param id
     */
    @Override
    public void delivery(Long id) {
        //只有待派送状态的订单才可被派送
        Orders order = ordersMapper.getById(id);
        if (!Objects.equals(order.getStatus(), CONFIRMED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        order.setStatus(DELIVERY_IN_PROGRESS);
        ordersMapper.update(order);

    }

    /**
     * 完成订单
     *
     * @param id
     */
    @Override
    public void complete(Long id) {
        //只有派送中的订单才可被完成
        Orders order = ordersMapper.getById(id);
        if (!Objects.equals(order.getStatus(), DELIVERY_IN_PROGRESS)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        order.setStatus(COMPLETED);
        order.setDeliveryTime(LocalDateTime.now());
        ordersMapper.update(order);

    }

    /**
     * 检查客户的收货地址是否超出配送范围
     * @param address
     */
    private void checkOutOfRange(String address) {
        Map map = new HashMap();
        map.put("address",shopAddress);
        map.put("output","json");
        map.put("ak",ak);

        //获取店铺的经纬度坐标
        String shopCoordinate = HttpClientUtil.doGet("https://api.map.baidu.com/geocoding/v3", map);

        JSONObject jsonObject = JSON.parseObject(shopCoordinate);
        if(!jsonObject.getString("status").equals("0")){
            throw new OrderBusinessException("店铺地址解析失败");
        }

        //数据解析
        JSONObject location = jsonObject.getJSONObject("result").getJSONObject("location");
        String lat = location.getString("lat");
        String lng = location.getString("lng");
        //店铺经纬度坐标
        String shopLngLat = lat + "," + lng;

        map.put("address",address);
        //获取用户收货地址的经纬度坐标
        String userCoordinate = HttpClientUtil.doGet("https://api.map.baidu.com/geocoding/v3", map);

        jsonObject = JSON.parseObject(userCoordinate);
        if(!jsonObject.getString("status").equals("0")){
            throw new OrderBusinessException("收货地址解析失败");
        }

        //数据解析
        location = jsonObject.getJSONObject("result").getJSONObject("location");
        lat = location.getString("lat");
        lng = location.getString("lng");
        //用户收货地址经纬度坐标
        String userLngLat = lat + "," + lng;

        map.put("origin",shopLngLat);
        map.put("destination",userLngLat);
        map.put("steps_info","0");

        //路线规划
        String json = HttpClientUtil.doGet("https://api.map.baidu.com/directionlite/v1/driving", map);

        jsonObject = JSON.parseObject(json);
        if(!jsonObject.getString("status").equals("0")){
            throw new OrderBusinessException("配送路线规划失败");
        }

        //数据解析
        JSONObject result = jsonObject.getJSONObject("result");
        JSONArray jsonArray = (JSONArray) result.get("routes");
        Integer distance = (Integer) ((JSONObject) jsonArray.get(0)).get("distance");

        if(distance > 5000){
            //配送距离超过5000米
            throw new OrderBusinessException("超出配送范围");
        }
    }

    /**
     * 订单催单
     * @param id
     */
    @Override
    public void remind(Long id) {
        Orders orders = ordersMapper.getById(id);

        Map map = new HashMap<>();
        map.put("type",2);
        map.put("orderId",id);
        map.put("content","订单号："+orders.getNumber());
        String json = JSON.toJSONString(map);

        webSocketServer.sendToAllClient(json);

    }


}
