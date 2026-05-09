package com.sky.dto;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 秒杀优惠券DTO
 */
@Data
public class SeckillCouponDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    // 优惠券名称
    private String couponName;

    // 优惠券类型：1-50抵100，2-100抵200，3-200抵400
    private Integer couponType;

    // 抵扣面额(分)
    private Integer faceValue;

    // 用户实付金额(分)
    private Integer costValue;

    // 总库存
    private Integer totalStock;

    // 秒杀开始时间
    private LocalDateTime seckillStartTime;

    // 秒杀结束时间
    private LocalDateTime seckillEndTime;

    // 优惠券领取后有效期(天)
    private Integer validDays;
}