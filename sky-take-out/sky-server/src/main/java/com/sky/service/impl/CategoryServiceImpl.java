package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.mapper.CategoryMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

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
}
