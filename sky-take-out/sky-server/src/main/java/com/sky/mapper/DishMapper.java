package com.sky.mapper;


import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.aspectj.lang.annotation.Pointcut;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param categoryId
     * @return
     */
    @Select("select count(*) from dish where category_id=#{categotyId}")
    public int cntDish(Long categoryId);

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 添加菜品基本数据（除了口味数据）
     * @param dish
     */
    @AutoFill(value = OperationType.INSERT)
    void addDish(Dish dish);

    /**
     * 根据id删除菜品
     * @param aLong
     */
    @Insert("delete from dish where id=#{id}")
    void delete(Long aLong);

    /**
     * 根据id查询菜品数据
     * @param id
     * @return
     */
    @Select("select * from dish where id=#{id}")
    DishVO getById(Long id);

    /**
     * 修改菜品基本数据
     * @param dish
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Dish dish);

    /**
     * 根据分类id查询菜品基本数据
     * @param categoryId
     * @return
     */
    @Select("select * from dish where category_id= #{categoryId} and status= 1")
    List<DishVO> getDishByCategoryId(Long categoryId);
}
