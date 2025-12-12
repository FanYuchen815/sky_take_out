package com.sky.service.impl;


import com.sky.entity.Orders;
import com.sky.mapper.WorkspaceMapper;
import com.sky.service.ReportService;
import com.sky.service.SetmealService;
import com.sky.service.WorkspaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.apache.poi.ss.usermodel.CellRange;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Service
public class WorkspaceImpl implements WorkspaceService {
    @Autowired
    private WorkspaceMapper workspaceMapper;



    @Override
    public BusinessDataVO getBusinessData() {

        LocalDate today = LocalDate.now();
        LocalDateTime begin = today.atStartOfDay();
        LocalDateTime end = LocalDateTime.now();
        Integer status = Orders.COMPLETED;
        //查询新增用户数
        Integer newUsers = workspaceMapper.getNewUsers(begin,end);
        //查询总订单数
        Integer totalOrderCount = workspaceMapper.getTotalOrderCount(begin,end);
        //查询有效订单数
        Integer validOrderCount = workspaceMapper.getValidOrderCount(begin,end,status);
        //查询总营业额
        Double totalTurnover = workspaceMapper.getAmountOfDay(begin,end,status);
        if (totalTurnover == null) {
            totalTurnover = 0.0;
        }

        //计算订单完成率
        double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = (double) (validOrderCount / totalOrderCount);
        }

        //计算平均客单价
        double avgOrderPrice = 0.0;
        if (validOrderCount != 0) {
            avgOrderPrice = (double) (totalTurnover / validOrderCount);
        }

        return BusinessDataVO.builder().newUsers(newUsers)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(avgOrderPrice)
                .turnover(totalTurnover).build();
    }

    /**
     * 套餐总览
     * @return
     */
    @Override
    public SetmealOverViewVO overviewSetmeals() {
        Integer enabled = 1;
        Integer disabled = 0;
        Integer cnt_enabled = workspaceMapper.overviewSetmeals(enabled);
        Integer cnt_disabled = workspaceMapper.overviewSetmeals(disabled);
        return SetmealOverViewVO.builder()
                .sold(cnt_enabled)
                .discontinued(cnt_disabled)
                .build();
    }

    /**
     * 菜品总览
     * @return
     */
    @Override
    public DishOverViewVO overviewDishes() {
        Integer enabled = 1;
        Integer disabled = 0;
        Integer cnt_enabled = workspaceMapper.overviewDishes(enabled);
        Integer cnt_disabled = workspaceMapper.overviewDishes(disabled);
        return DishOverViewVO.builder()
                .sold(cnt_enabled)
                .discontinued(cnt_disabled)
                .build();

    }

    @Override
    public OrderOverViewVO overviewOrders() {

        LocalDate today = LocalDate.now();
        LocalDateTime begin = today.atStartOfDay();
        LocalDateTime end = LocalDateTime.now();

        Integer allOrders = workspaceMapper.getTotalOrderCount(begin, end);
        Integer cancelledOrders = workspaceMapper.getValidOrderCount(begin, end, Orders.CANCELLED);
        Integer completedOrders = workspaceMapper.getValidOrderCount(begin, end, Orders.COMPLETED);
        Integer deliveredOrders = workspaceMapper.getValidOrderCount(begin, end, Orders.DELIVERY_IN_PROGRESS);
        Integer waitingOrders = workspaceMapper.getValidOrderCount(begin, end, Orders.TO_BE_CONFIRMED);

        return OrderOverViewVO.builder()
                .allOrders(allOrders)
                .cancelledOrders(cancelledOrders)
                .completedOrders(completedOrders)
                .deliveredOrders(deliveredOrders)
                .waitingOrders(waitingOrders)
                .build();

    }



}
