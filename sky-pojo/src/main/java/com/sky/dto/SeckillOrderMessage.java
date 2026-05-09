package com.sky.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 秒杀订单消息DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeckillOrderMessage {
    private Long userId;

    private Long seckillCouponId;

    private Integer couponType;

    private Integer payAmount;

    private Integer discountAmount;

    private LocalDateTime expireTime;
}