package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class WorkSpaceServiceImpl implements WorkSpaceService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 获取今日运营数据
     * @return
     */
    @Override
    public BusinessDataVO getBusinessData(LocalDateTime beginTime, LocalDateTime endTime) {
        //创建集合存储三个属性
        Map map1 = new HashMap();
        map1.put("begin", beginTime);
        map1.put("end", endTime);
        map1.put("status", Orders.COMPLETED);
        //1.获取今天的营业额
        Double turnover = orderMapper.sumAmountByMap(map1);
        //2.获取今天的有效订单数
        Integer validOrderCount = orderMapper.countOrderByMap(map1);
        //3.获取今天的平均客单价
        Double unitPrice = 0.0;
        if (validOrderCount != 0) {
            unitPrice = turnover / validOrderCount;
        }


        //创建集合存储两个属性
        Map map2 = new HashMap();
        map2.put("begin", beginTime);
        map2.put("end", endTime);
        //获取今天的订单总数
        Integer totalOrderCount = orderMapper.countOrderByMap(map2);
        //4.获取今天的订单完成率
        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = (double) validOrderCount / totalOrderCount;
        }
        //获取今天的新增用户数
        Integer newUsers = userMapper.countUserByMap(map2);

        //封装BusinessDataVO并返回
        return new BusinessDataVO(turnover, validOrderCount, orderCompletionRate, unitPrice, newUsers);
    }

    /**
     * 获取订单管理数据
     * @return
     */
    @Override
    public OrderOverViewVO getOverviewOrders() {
        //获取今天的时间区间
        LocalDateTime beginTime = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        //创建集合存储三个属性
        Map map = new HashMap();
        map.put("begin", beginTime);
        map.put("end", endTime);
        map.put("status", Orders.TO_BE_CONFIRMED);
        //获取待接单数量
        Integer waitingOrders = orderMapper.countOrderByMap(map);

        //修改status属性
        map.put("status",Orders.CONFIRMED);
        //获取待派送数量
        Integer deliveredOrders = orderMapper.countOrderByMap(map);

        //修改status属性
        map.put("status",Orders.COMPLETED);
        //获取已完成数量
        Integer completedOrders = orderMapper.countOrderByMap(map);

        //修改status属性
        map.put("status",Orders.CANCELLED);
        //获取已取消数量
        Integer cancelledOrders = orderMapper.countOrderByMap(map);

        //修改status属性
        map.put("status",null);
        //获取全部订单数量
        Integer allOrders = orderMapper.countOrderByMap(map);

        //封装OrderOverViewVO并返回
        return new OrderOverViewVO(waitingOrders,deliveredOrders,completedOrders,cancelledOrders,allOrders);
    }

    /**
     * 获取菜品总览
     * @return
     */
    @Override
    public DishOverViewVO getOverviewDishes() {
        //创建集合存储一个属性
        Map map = new HashMap();
        map.put("status", StatusConstant.ENABLE);

        //获取已启售数量
        Integer sold = dishMapper.countDishByMap(map);

        //修改status属性
        map.put("status",StatusConstant.DISABLE);
        //获取已停售数量
        Integer discontinued = dishMapper.countDishByMap(map);

        //封装DishOverViewVO并返回
        return new DishOverViewVO(sold,discontinued);
    }

    /**
     * 获取套餐总览
     * @return
     */
    @Override
    public SetmealOverViewVO getOverviewSetmeals() {
        //创建集合存储一个属性
        Map map = new HashMap();
        map.put("status", StatusConstant.ENABLE);

        //获取已启售数量
        Integer sold = setmealMapper.countSetmealByMap(map);

        //修改status属性
        map.put("status",StatusConstant.DISABLE);
        //获取已停售数量
        Integer discontinued = setmealMapper.countSetmealByMap(map);

        //封装SetmealOverViewVO并返回
        return new SetmealOverViewVO(sold,discontinued);
    }
}
