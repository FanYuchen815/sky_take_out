package com.sky.mapper;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;


@Mapper
public interface ReportMapper {

    @Select("select sum(amount) from orders where order_time between #{startOfDay} and #{endOfDay} and status = #{status}")
    Integer getAmountOfDay(LocalDateTime startOfDay, LocalDateTime endOfDay, Integer status);
}
