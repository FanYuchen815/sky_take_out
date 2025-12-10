package com.sky.service;


import com.sky.vo.BusinessDataVO;

public interface WorkspaceService {

    /**
     * 查询最近7天营业额数据
     * @return
     */
    BusinessDataVO getBusinessData();
}
