package com.sky.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.gson.JsonObject;
import com.sky.constant.MessageConstant;
import com.sky.constant.WechatConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.JwtProperties;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import nonapi.io.github.classgraph.json.JSONUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;


@Service
public class UserServiceImpl implements UserService {
    private  static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private UserMapper usermapper;

    /**
     * 微信登录,包含新用户注册
     * @param userLoginDTO
     * @return
     */
    @Override
    public User login(UserLoginDTO userLoginDTO){
        // 访问微信平台接口，获取用户的openid
        String openid = getOpenid(userLoginDTO.getCode());

        // 判断openid是否为空
        if (openid == null || openid.isEmpty()){
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }

        User user = usermapper.getByOpenid(openid);

        if (user == null){
            // 新用户注册
            user = User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            usermapper.insert(user);
        }


        return user;
    }

    private String getOpenid(String code) {
        HashMap<String,String> paramMap = new HashMap<>();
        paramMap.put(WechatConstant.APP_ID,weChatProperties.getAppid());
        paramMap.put(WechatConstant.APP_SECRET,weChatProperties.getSecret());
        paramMap.put(WechatConstant.JS_CODE,code);
        paramMap.put(WechatConstant.GRANT_TYPE,"authorization_code");
        String json = HttpClientUtil.doGet(WX_LOGIN_URL, paramMap);
        JSONObject jsonObject = JSONObject.parseObject(json);
        return jsonObject.getString("openid");

    }

}
