package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.sky.constant.MessageConstant.*;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 分类分页查询
     * @param categoryPageQuery
     * @return
     */
    @Override
    public PageResult pageQuery(CategoryPageQueryDTO categoryPageQuery) {
        PageHelper.startPage(categoryPageQuery.getPage(), categoryPageQuery.getPageSize());
        Page<Category> page = categoryMapper.pageQuery(categoryPageQuery);
        return new PageResult(page.getTotal(), page.getResult());

    }

    /**
     * 新增分类
     * @param categoryDTO
     */
    @Override
    public void add(CategoryDTO categoryDTO) {
        Category category = Category.builder()
                .type(categoryDTO.getType())
                .name(categoryDTO.getName())
                .sort(categoryDTO.getSort())
                .status(StatusConstant.ENABLE)
//                .createTime(LocalDateTime.now())
//                .updateTime(LocalDateTime.now())
//                .createUser(BaseContext.getCurrentId())
//                .updateUser(BaseContext.getCurrentId())
                .build();

        categoryMapper.insert(category);

    }

    /**
     * 启用禁用分类
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Category category = Category.builder()
                .id(id)
                .status(status)
                .updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())
                .build();
        categoryMapper.update(category);
    }

    /**
     * 根据id查询分类
     * @param id
     * @return
     */
    @Override
    public Category getById(Long id) {
        return categoryMapper.getById(id);
    }

    /**
     * 修改分类
     * @param categoryDTO
     */
    @Override
    public void update(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtils.copyProperties(categoryDTO,category);
//        category.setUpdateTime(LocalDateTime.now());
//        category.setUpdateUser(BaseContext.getCurrentId());
        categoryMapper.update(category);
    }

    /**
     * 删除分类
     * @param id 分类id，与dish和setmeal里的categoryId相关联
     */
    @Override
    public void delete(Long id) {
        // 先判断能不能删除
        Category category = categoryMapper.getById(id);
        if (category.getStatus().equals(StatusConstant.ENABLE)) {
            // 启用的分类不能删除
            throw new RuntimeException(CATEGORY_ON_SALE);
        }

        // 菜品分类不能删,如果当前分类下存在菜品（也就是统计分类id下有多少菜品）
        int dish_cnt = dishMapper.cntDish(id);
        if (dish_cnt > 0) {
            // 存在菜品，不能删除
            throw new RuntimeException(CATEGORY_BE_RELATED_BY_DISH);
        }

        // 套餐分类不能删,如果当前分类下存在套餐（也就是统计分类id下有多少套餐）
        int cnt_setmeal = setmealMapper.countByCategoryId(id);
        if (cnt_setmeal > 0) {
            // 存在套餐，不能删除
            throw new RuntimeException(CATEGORY_BE_RELATED_BY_SETMEAL);
        }

        categoryMapper.delete(id);



    }

    /**
     * 根据类型查询分类
     * @param type
     * @return
     */
    @Override
    public List<Category> getCategoryByType(Integer type) {
        return categoryMapper.list(type);
    }
}
