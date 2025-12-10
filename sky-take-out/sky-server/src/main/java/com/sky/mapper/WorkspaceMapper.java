package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface WorkspaceMapper {

    /**
     * 根据时间查询新增用户数
     * @param begin
     * @param end
     * @return
     */
    @Select("select count(id) from user where create_time between #{begin} and #{end}")
    Integer getNewUsers(LocalDateTime begin, LocalDateTime end);

    /**
     * 根据时间查询订单总数
     *
     * @param begin
     * @param end
     * @return
     */

    Integer getTotalOrderCount(LocalDateTime begin, LocalDateTime end);
    /**
     * 根据时间查询有效订单数
     *
     * @param begin
     * @param end
     * @return
     */
    @Select("select count(id) from orders where order_time between #{begin} and #{end} and status = #{status}")
    Integer getValidOrderCount(LocalDateTime begin, LocalDateTime end, Integer status);

    /**
     * 根据时间统计营业额
     * @param begin
     * @param end
     * @param status
     * @return
     */
    @Select("select sum(amount) from orders where order_time between #{begin} and #{end} and status = #{status}")
    Double getAmountOfDay(LocalDateTime begin, LocalDateTime end, Integer status);

    /**
     * 套餐总览
     * @param disabled
     * @return
     */
    @Select("select count(id) from setmeal where status = #{status}")
    Integer overviewSetmeals(Integer disabled);

    /**
     * 菜品总览
     * @param disabled
     * @return
     */
    @Select("select count(id) from dish where status = #{status}")
    Integer overviewDishes(Integer disabled);
}
