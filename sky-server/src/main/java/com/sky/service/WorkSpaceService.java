package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;

import java.time.LocalDateTime;

public interface WorkSpaceService {
    /**
     * 获取今日运营数据
     * @return
     */
    BusinessDataVO getBusinessData(LocalDateTime beginTime, LocalDateTime endTime);

    /**
     * 获取订单管理数据
     * @return
     */
    OrderOverViewVO getOverviewOrders();

    /**
     * 获取菜品总览
     * @return
     */
    DishOverViewVO getOverviewDishes();

    /**
     * 获取套餐总览
     * @return
     */
    SetmealOverViewVO getOverviewSetmeals();
}
