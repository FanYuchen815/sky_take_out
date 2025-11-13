package com.sky.mapper;


import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.SetmealDish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealDishMapper {

    /**
     * 根据菜品id查询套餐数量
     * @param id
     * @return
     */
    int countSetmealsByDishId(Long id);

    /**
     * 批量插入套餐菜品关系数据
     * @param setmealDish
     */
    void insertDishToSetmeal(SetmealDish setmealDish);

    /**
     * 根据套餐id查询菜品选项
     * @param id
     * @return
     */
    List<SetmealDish> getDishesBySetmealId(Long id);

    /**
     * 删除套餐关联的菜品信息
     * @param id
     */
    void delete(Long id);

    /**
     * 根据菜品id查询套餐信息
     * @param id
     * @return
     */
    @Select("select * from setmeal_dish where dish_id = #{dishId}")
    List<SetmealDish> getSetmealsByDishId(Long id);
}
