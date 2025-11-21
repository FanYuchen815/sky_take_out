package com.sky.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.DishVO;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;


@Service
@Slf4j
public class SetmealServiceImpl implements SetmealService {

    @Autowired
    private SetmealMapper setmealMapper;

    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Autowired
    private DishMapper dishMapper;

    /**
     * 套餐分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());
        Page<SetmealVO> page = setmealMapper.pageQuery(setmealPageQueryDTO);
        List<SetmealVO> records = page.getResult();
        long total = page.getTotal();
        return new PageResult(total, records);
    }

    /**
     * 新增套餐
     * @param setmealDTO
     */
    @Override
    public void addSetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        log.info("新增套餐：{}", setmeal);

        // 插入套餐基本数据
        setmealMapper.insert(setmeal);

        // 插入套餐中菜品数据
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        for (SetmealDish setmealDish : setmealDishes) {
            setmealDish.setSetmealId(setmeal.getId());
            setmealDishMapper.insertDishToSetmeal(setmealDish);

        }

    }

    /**
     * 启用禁用套餐
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        // 根据id查询套餐
        Setmeal setmeal = setmealMapper.getSetmealById(id);
        // 如果套餐中含有禁售的菜品，则不能起售
        if (status == StatusConstant.ENABLE) {
            List<SetmealDish> dishesInSetmeal = setmealDishMapper.getDishesBySetmealId(id);
            for (SetmealDish setmealDish : dishesInSetmeal) {
                Long dishId = setmealDish.getDishId();
                DishVO dishVO = dishMapper.getById(dishId);
                if(dishVO.getStatus() == 0){
                    throw new RuntimeException(MessageConstant.SETMEAL_ENABLE_FAILED);
                }

            }
        }
        setmeal.setStatus(status);
        setmealMapper.update(setmeal);

    }

    /**
     * 根据套餐id查询套餐数据
     * @param id
     * @return
     */
    @Override
    public SetmealVO getSetmealById(Long id) {
        // 查询套餐基本数据
        Setmeal setmeal = setmealMapper.getSetmealById(id);
        SetmealVO setmealVO = new SetmealVO();
        BeanUtils.copyProperties(setmeal, setmealVO);

        // 查询套餐中包含的菜品数据
        List<SetmealDish> setmealDishes = setmealDishMapper.getDishesBySetmealId(id);
        setmealVO.setSetmealDishes(setmealDishes);

        return setmealVO;
    }

    /**
     * 修改套餐
     * @param setmealDTO
     */
    @Override
    public void update(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        // 修改套餐基本数据
        setmealMapper.update(setmeal);

        Long setmealId = setmeal.getId();

        // 删除套餐中菜品数据
        setmealDishMapper.delete(setmealId);

        // 插入套餐中菜品数据
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        for (SetmealDish setmealDish : setmealDishes) {
            setmealDish.setSetmealId(setmealId);
            setmealDishMapper.insertDishToSetmeal(setmealDish);
        }


    }

    /**
     * 批量删除套餐
     * @param ids
     */
    @Override
    public void delete(String ids) {
        String[] id_list = ids.split(",");
        for (String id : id_list) {
            Long id_long = Long.valueOf(id);
            Setmeal setmeal = setmealMapper.getSetmealById(id_long);
            // 判断套餐是否起售
            if(setmeal.getStatus() == 1){
                throw new RuntimeException(MessageConstant.SETMEAL_ON_SALE);
            }
            setmealMapper.delete(id_long);
            setmealDishMapper.delete(id_long);

        }
    }

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @Override
    public List<SetmealVO> getSetmealByCategoryId(Integer categoryId) {
        List<SetmealVO> setmealVOList = new ArrayList<>();
        List<Setmeal> setmealList = setmealMapper.getSetmealByCategoryId(categoryId);
        BeanUtils.copyProperties(setmealList, setmealVOList);
        for (Setmeal setmeal : setmealList) {
            SetmealVO setmealVO = new SetmealVO();
            BeanUtils.copyProperties(setmeal, setmealVO);
            List<SetmealDish> setmealDishes = setmealDishMapper.getSetmealsByDishId(setmeal.getId());
            setmealVO.setSetmealDishes(setmealDishes);
            setmealVOList.add(setmealVO);
        }
        return setmealVOList;


    }

    /**
     * 根据套餐id查询包含的菜品数据
     * @param id
     * @return
     */
    @Override
    public List<DishItemVO> getDishItemsBySetmealId(Long id) {
        return setmealMapper.getDishItemsBySetmealId(id);



    }
}
