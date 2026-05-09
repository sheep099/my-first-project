package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.SeckillService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * C端-优惠券接口
 */
@Slf4j
@RequestMapping("/user/seckill")
@RestController("userSeckillController")
@Api(tags = "C端-秒杀优惠券接口")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    /**
     * 优惠券下单
     *
     * @param id
     * @return
     */
    @PostMapping("/{id}")
    @ApiOperation("优惠券下单")
    public Result seckillOrder(@PathVariable Long id) {
        log.info("优惠券下单:{}", id);
        seckillService.seckill(id);
        return Result.success();
    }
}
