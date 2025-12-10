package com.sky.mapper;


import com.sky.dto.GoodsSalesDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Mapper
public interface ReportMapper {
    
    /**
     * 统计营业额
     * @param startOfDay
     * @param endOfDay
     * @param status
     * @return
     */
    @Select("select sum(amount) from orders where order_time between #{startOfDay} and #{endOfDay} and status = #{status}")
    Integer getAmountOfDay(LocalDateTime startOfDay, LocalDateTime endOfDay, Integer status);
    
    /**
     * 统计用户数量
     * @param endOfDay
     * @return
     */
    @Select("select count(id) from user where create_time < #{endOfDay}")
    Integer getTotalUser(LocalDateTime endOfDay);

    /**
     * 统计新用户数量
     * @param startOfDay
     * @param endOfDay
     * @return
     */
    @Select("select count(id) from user where create_time between #{startOfDay} and #{endOfDay}")
    Integer getNewUser(LocalDateTime startOfDay, LocalDateTime endOfDay);

    /**
     * 统计订单数量
     * @param startOfDay
     * @param endOfDay
     * @return
     */
    @Select("select count(id) from orders where order_time between #{startOfDay} and #{endOfDay}")
    Integer getTotalOrderCount(LocalDateTime startOfDay, LocalDateTime endOfDay);

    /**
     * 统计有效订单数量
     * @param startOfDay
     * @param endOfDay
     * @param status
     * @return
     */
    @Select("select count(id) from orders where order_time between #{startOfDay} and #{endOfDay} and status = #{status}")
    Integer getValidOrderCount(LocalDateTime startOfDay, LocalDateTime endOfDay, int status);

    /**
     * 统计商品销量排名
     * @param begin
     * @param end
     * @return
     */
    List<GoodsSalesDTO> salesTop10(LocalDate begin, LocalDate end);
}
