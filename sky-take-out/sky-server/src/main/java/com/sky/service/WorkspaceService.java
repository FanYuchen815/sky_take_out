package com.sky.service;


import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;

import java.io.IOException;

public interface WorkspaceService {

    /**
     * 查询最近7天营业额数据
     * @return
     */
    BusinessDataVO getBusinessData();

    /**
     * 套餐总览
     * @return
     */
    SetmealOverViewVO overviewSetmeals();

    /**
     * 菜品总览
     * @return
     */
    DishOverViewVO overviewDishes();

    /**
     * 订单总览
     * @return
     */
    OrderOverViewVO overviewOrders();

}
