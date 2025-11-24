package com.sky.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;

import com.sky.vo.DishVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class DishServiceImpl implements DishService {
    private static final Logger log = LoggerFactory.getLogger(DishServiceImpl.class);
    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        int page = dishPageQueryDTO.getPage();
        int pageSize = dishPageQueryDTO.getPageSize();
        PageHelper.startPage(page, pageSize);
        Page<DishVO> page_result = dishMapper.pageQuery(dishPageQueryDTO);
        PageResult pageResult = new PageResult();
        pageResult.setTotal(page_result.getTotal());
        pageResult.setRecords(page_result.getResult());
        return pageResult;
    }

    /**
     * 添加菜品
     * @param dishDTO
     */
    @Override
    public void add(DishDTO dishDTO) {
        Dish dish = new Dish();

        BeanUtils.copyProperties(dishDTO,dish);

        //插入菜品数据
        dishMapper.addDish(dish);

        //插入口味数据
        List<DishFlavor> flavors = dishDTO.getFlavors();
        //给每个口味设置菜品id
        if (flavors != null && !flavors.isEmpty()){
            Long dishId = dish.getId();
            for(DishFlavor flavor : flavors){
                flavor.setDishId(dishId);
            }

            dishFlavorMapper.addFlavors(flavors);
        }

    }

    /**
     * 批量删除菜品
     * @param ids
     */
    @Override
    public void delete(String ids) {
        String[] id_list = ids.split(",");
        for(String id : id_list){
            //新增不能被删除的情况判断
            Long id_long = Long.valueOf(id);

            //1、如果菜品起售，不能删除
            DishVO cur_dish = dishMapper.getById(id_long);
            if (cur_dish.getStatus() == 1){
                throw new RuntimeException(MessageConstant.DISH_ON_SALE);
            }

            //2、如果菜品被套餐关联，不能删除
            int cnt_setmeal = setmealDishMapper.countSetmealsByDishId(id_long);
            if (cnt_setmeal > 0) {
                // 存在套餐，不能删除
                throw new RuntimeException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
            }

            //删除对应的菜品数据（dish表里的数据）
            dishMapper.delete(id_long);

            //删除对应的口味数据（dish_flavor表里的数据）
            dishFlavorMapper.deleteByDishId(id_long);

        }


    }

    /**
     * 根据id查询菜品数据
     * @param id
     * @return
     */
    @Override
    public DishVO getById(Long id) {
        DishVO dishVO = dishMapper.getById(id);

        List<DishFlavor> flavors = dishFlavorMapper.getByDishId(id);
        dishVO.setFlavors(flavors);
        return dishVO;
    }

    /**
     * 修改菜品
     * @param dishDTO
     */
    @Override
    public void update(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);

        //更新基本菜品数据
        dishMapper.update(dish);

        //删除对应的口味数据
        Long dishId = dish.getId();
        dishFlavorMapper.deleteByDishId(dishId);

        //添加新的口味数据
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()){
            for(DishFlavor flavor : flavors){
                flavor.setDishId(dishId);
            }
            dishFlavorMapper.addFlavors(flavors);
        }

    }
    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @Override
    public List<DishVO> getDishByCategoryId(Long categoryId) {


        List<DishVO> dishVOList = dishMapper.getDishByCategoryId(categoryId);
        for (DishVO dishVO : dishVOList) {
            Long dishId = dishVO.getId();
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(dishId);
            dishVO.setFlavors(flavors);
        }


        return dishVOList;

    }

    /**
     * 启售停售
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        DishVO dishVO = dishMapper.getById(id);
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishVO,dish);
        // 菜品停售，那么它关联的套餐也要停售
        if (status == StatusConstant.DISABLE){
             List<SetmealDish> setmealDishes= setmealDishMapper.getSetmealsByDishId(id);
             if (setmealDishes != null && !setmealDishes.isEmpty()){
                 for (SetmealDish setmealDish : setmealDishes) {
                     Long setmealId = setmealDish.getSetmealId();
                     Setmeal setmeal = setmealMapper.getSetmealById(setmealId);
                     setmeal.setStatus(status);
                     setmealMapper.update(setmeal);
                 }
             }
        }


        dish.setStatus(status);
        dishMapper.update(dish);

    }
}
