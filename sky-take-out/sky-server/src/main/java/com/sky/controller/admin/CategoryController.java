package com.sky.controller.admin;


import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Category;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.impl.CategoryServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理
 */
@RestController
@RequestMapping("/admin/category")
@Slf4j
public class CategoryController {

    @Autowired
    private CategoryServiceImpl categoryService;

    /**
     * 分类分页查询
     * @param categoryPageQuery
     * @return
     */
    @GetMapping("/page")
    public Result<PageResult> page(CategoryPageQueryDTO categoryPageQuery){
        log.info("分页查询：{}",categoryPageQuery);
        PageResult pageResult = categoryService.pageQuery(categoryPageQuery);
        return Result.success(pageResult);
    }
    /**
     * 新增分类
     * @param categoryDTO
     * @return
     */
    @PostMapping
    public Result addCategory(@RequestBody CategoryDTO categoryDTO){
        log.info("新增分类：{}",categoryDTO);
        categoryService.add(categoryDTO);

        return Result.success();
    }

    /**
     * 启用禁用分类
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    public Result startOrStop(@PathVariable Integer status,Long id){
        log.info("启用或禁用分类：{}",id);
        categoryService.startOrStop(status,id);
        return Result.success();
    }

//    /**
//     * 根据id查询分类
//     * @param id
//     * @return
//     */
//    @GetMapping("/list")
//    public Result<Category> getById(Long id){
//        log.info("根据id查询分类：{}",id);
//        Category category = categoryService.getById(id);
//        return Result.success(category);
//    }

    /**
     * 修改分类
     * @param categoryDTO
     * @return
     */
    @PutMapping
    public Result update(@RequestBody CategoryDTO categoryDTO){
        log.info("修改分类：{}",categoryDTO);
        categoryService.update(categoryDTO);
        return Result.success();
    }
    /**
     * 删除分类
     * @param id
     * @return
     */
    @DeleteMapping
    public Result delete(Long id){
        log.info("删除分类：{}",id);
        categoryService.delete(id);
        return Result.success();
    }


    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    @GetMapping("/list")
    public Result getCategoryByType(Integer type){
        log.info("根据类型查询分类");
        List<Category> list = categoryService.getCategoryByType(type);
        return Result.success(list);

    }




}
