package com.sky.controller.user;


import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * C端-菜品管理
 */
@RestController("UserDishController")
@RequestMapping("/user/dish")
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 根据分类id查询菜品列表
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    public Result<List<DishVO>> getByCategoryId(Long categoryId){
        log.info("查询菜品：{}",categoryId);
        // 先查询Redis缓存，如果缓存中有，则直接返回，如果没有，则查询数据库
        String key = "dish_"+categoryId;
        List<DishVO> list = (List<DishVO>) redisTemplate.opsForValue().get(key);
        if (list != null && !list.isEmpty()){
            return Result.success(list);
        }
        else{
            List<DishVO> dishVOList = dishService.getDishByCategoryId(categoryId);
            redisTemplate.opsForValue().set(key,dishVOList);
            return Result.success(dishVOList);

        }

    }

}
