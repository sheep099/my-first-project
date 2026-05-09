package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 秒杀优惠券配置
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillCoupon implements Serializable {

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

    // 剩余可抢库存
    private Integer availableStock;

    // 秒杀开始时间
    private LocalDateTime seckillStartTime;

    // 秒杀结束时间
    private LocalDateTime seckillEndTime;

    // 优惠券领取后有效期(天)
    private Integer validDays;

    // 是否删除：0-否，1-是
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}