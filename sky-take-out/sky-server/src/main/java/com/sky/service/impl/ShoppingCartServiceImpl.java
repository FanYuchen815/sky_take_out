package com.sky.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.constant.WechatConstant;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.DishService;
import com.sky.service.ShoppingCartService;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;


@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private DishService dishService;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {
        //先查询当前表里有没有这个购物车数据，记住mapper层操作的都是entity，无论是传参还是返回,其实是根据userId动态查询的
        ShoppingCart shoppingCart = new ShoppingCart();
        Long currentId = BaseContext.getCurrentId();
        shoppingCart.setUserId(currentId);
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);
        List<ShoppingCart> list= shoppingCartMapper.get(shoppingCart);

        //如果有,则更新数量和金额
        if (list != null && !list.isEmpty()) {
            ShoppingCart cur_shoppingCart = list.get(0);
            Integer number = cur_shoppingCart.getNumber() + 1;
            cur_shoppingCart.setNumber(number);
            //修改金额
//            BigDecimal amount = cur_shoppingCart.getAmount();
//            amount = amount.multiply(new BigDecimal(number));
//            cur_shoppingCart.setAmount(amount);
            //修改时间
            cur_shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.update(cur_shoppingCart);
        }

        //如果没有,则插入新的数据
        else{
            //如果插入的是菜品,根据菜品表查询图片、 价格
            if (shoppingCartDTO.getDishId() != null) {
                Long dishId = shoppingCartDTO.getDishId();
                DishVO dish = dishService.getById(dishId);
                String image = dish.getImage();
                String name = dish.getName();
                BigDecimal price = dish.getPrice();

                shoppingCart.setImage(image);
                shoppingCart.setAmount(price);
                shoppingCart.setNumber(1);
                shoppingCart.setName(name);
                shoppingCart.setCreateTime(LocalDateTime.now());
                shoppingCartMapper.insert(shoppingCart);
            }

            // 如果是套餐,根据套餐表查询图片、 价格
            else if (shoppingCartDTO.getSetmealId() != null) {
                Long setmealId = shoppingCartDTO.getSetmealId();
                Setmeal setmeal = setmealMapper.getSetmealById(setmealId);
                BigDecimal price = setmeal.getPrice();
                String image = setmeal.getImage();
                String name = setmeal.getName();
                shoppingCart.setAmount(price);
                shoppingCart.setImage(image);
                shoppingCart.setNumber(1);
                shoppingCart.setName(name);
                shoppingCart.setCreateTime(LocalDateTime.now());
                shoppingCartMapper.insert(shoppingCart);
            }
        }
    }
    
    /**
     * 获取购物车列表
     * @return
     */
    @Override
    public List<ShoppingCart> get() {
        ShoppingCart shoppingCart = new ShoppingCart();
        Long currentId = BaseContext.getCurrentId();
        shoppingCart.setUserId(currentId);
        List<ShoppingCart> shoppingCart_list = shoppingCartMapper.get(shoppingCart);
        return shoppingCart_list;
    }

    /**
     * 清空购物车
     * @param
     */
    @Override
    public void clean() {
        Long currentId = BaseContext.getCurrentId();
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(currentId);
        List<ShoppingCart> shoppingCart_list = shoppingCartMapper.get(shoppingCart);
        for (ShoppingCart cart : shoppingCart_list) {
            shoppingCartMapper.deleteById(cart.getId());
        }

    }

    /**
     * 删除购物车数据
     * @param shoppingCartDTO
     */
    @Override
    public void sub(ShoppingCartDTO shoppingCartDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();
        Long currentId = BaseContext.getCurrentId();
        shoppingCart.setUserId(currentId);
        BeanUtils.copyProperties(shoppingCartDTO,shoppingCart);

        // 查询购物车数据
        List<ShoppingCart> list= shoppingCartMapper.get(shoppingCart);
        ShoppingCart cur_shoppingCart = list.get(0);

        // 如果number > 1,则修改数量和时间
        Integer number = cur_shoppingCart.getNumber();
        if (number > 1) {
            number = number - 1;
            cur_shoppingCart.setNumber(number);
            cur_shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.update(cur_shoppingCart);
        }
        else{
            // 直接删除
            shoppingCartMapper.deleteById(cur_shoppingCart.getId());
        }

    }
}
