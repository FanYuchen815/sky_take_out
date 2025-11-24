package com.sky.controller.user;



import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * C端-套餐管理
 */
@RestController("UserSetmealController")
@RequestMapping("/user/setmeal")
@Slf4j
public class SetmealController {
    @Autowired
    private SetmealService setmealService;

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @Cacheable(cacheNames = "setmealCache", key = "#categoryId")
    public Result<List<SetmealVO> > list(Integer categoryId){
        log.info("查询套餐：{}",categoryId);
        List<SetmealVO> list = setmealService.getSetmealByCategoryId(categoryId);
        return Result.success(list);

    }

    /**
     * 根据套餐id查询包含的菜品列表
     * @param id
     * @return
     */
    @GetMapping("/dish/{id}")
    @Cacheable(cacheNames = "setmealCache", key = "#id")
    public Result<List<DishItemVO>> listWithDish(@PathVariable Long id) {
        log.info("查询id为{}的套餐的菜品：",id);
        List<DishItemVO> list = setmealService.getDishItemsBySetmealId(id);
        return Result.success(list);

    }

}
