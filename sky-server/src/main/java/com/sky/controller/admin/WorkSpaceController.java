package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@RequestMapping("/admin/workspace")
@RestController
@Api(tags = "工作台相关接口")
public class WorkSpaceController {

    @Autowired
    private WorkSpaceService workSpaceService;

    /**
     * 今日运营数据
     * @return
     */
    @GetMapping("/businessData")
    @ApiOperation(value = "今日运营数据")
    public Result<BusinessDataVO> businessData(){
        log.info("今日运营数据");
        //获取今天的时间区间
        LocalDateTime beginTime = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        BusinessDataVO businessDataVO = workSpaceService.getBusinessData(beginTime,endTime);
        return Result.success(businessDataVO);
    }

    /**
     * 订单管理数据
     * @return
     */
    @GetMapping("/overviewOrders")
    @ApiOperation(value = "订单管理数据")
    public Result<OrderOverViewVO> overviewOrders(){
        log.info("订单管理数据");
        OrderOverViewVO orderOverViewVO = workSpaceService.getOverviewOrders();
        return Result.success(orderOverViewVO);
    }

    /**
     * 菜品总览
     */
    @GetMapping("/overviewDishes")
    @ApiOperation(value = "菜品总览")
    public Result<DishOverViewVO> overviewDishes(){
        log.info("菜品总览");
        DishOverViewVO dishOverViewVO = workSpaceService.getOverviewDishes();
        return Result.success(dishOverViewVO);
    }

    /**
     *套餐总览
     * @return
     */
    @GetMapping("/overviewSetmeals")
    @ApiOperation(value = "套餐总览")
    public Result<SetmealOverViewVO> overviewSetmeals(){
        log.info("套餐总览");
        SetmealOverViewVO setmealOverViewVO = workSpaceService.getOverviewSetmeals();
        return Result.success(setmealOverViewVO);
    }
}
