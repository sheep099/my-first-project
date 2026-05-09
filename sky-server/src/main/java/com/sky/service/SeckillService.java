package com.sky.service;

import com.sky.dto.SeckillCouponDTO;

public interface SeckillService {

    /**
     * 新增优惠券
     * @param seckillCouponDTO
     */
    void save(SeckillCouponDTO seckillCouponDTO);

    /**
     * 优惠券下单
     * @param couponId
     */
    void seckill(Long couponId);
}
