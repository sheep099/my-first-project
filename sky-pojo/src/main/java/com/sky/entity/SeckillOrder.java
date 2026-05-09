package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 秒杀订单
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    // 订单ID，由RedisIdUtil生成全局唯一ID
    private Long id;

    // 用户id
    private Long userId;

    // 秒杀券ID
    private Long seckillCouponId;

    // 冗余券类型，加速查询
    private Integer couponType;

    // 实付金额(分)
    private Integer payAmount;

    // 优惠面额(分)
    private Integer discountAmount;

    // 0-待支付 1-已支付 2-已取消 3-已过期
    private Integer orderStatus;

    // 下单时间
    private LocalDateTime createTime;

    // 支付时间
    private LocalDateTime payTime;

    // 优惠券过期时间
    private LocalDateTime expireTime;

    // 是否删除
    private Integer isDeleted;

    private LocalDateTime updateTime;
}