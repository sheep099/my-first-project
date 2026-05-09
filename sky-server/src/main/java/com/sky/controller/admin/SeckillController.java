package com.sky.controller.admin;

import com.sky.dto.SeckillCouponDTO;
import com.sky.result.Result;
import com.sky.service.SeckillService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 优惠券管理
 */
@Slf4j
@RequestMapping("/admin/seckill")
@RestController("adminSeckillController")
@Api(tags = "优惠券相关接口")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    /**
     * 新增优惠券
     * @param seckillCouponDTO
     * @return
     */
    @PostMapping
    @ApiOperation("新增优惠券")
    public Result save(@RequestBody SeckillCouponDTO seckillCouponDTO) {
        log.info("新增优惠券：{}", seckillCouponDTO);
        seckillService.save(seckillCouponDTO);
        return Result.success();
    }
}