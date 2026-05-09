package com.sky.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.config.RabbitMQConfiguration;
import com.sky.context.BaseContext;
import com.sky.dto.SeckillCouponDTO;
import com.sky.dto.SeckillOrderMessage;
import com.sky.entity.SeckillCoupon;
import com.sky.exception.SeckillException;
import com.sky.mapper.SeckillMapper;
import com.sky.service.SeckillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class SeckillServiceImpl implements SeckillService {

    @Autowired
    private SeckillMapper seckillMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private static final String SECKILL_STOCK = "seckill:stock:";
    private static final String SECKILL_ORDER = "seckill:order:";
    private static final String SECKILL_COUPON = "seckill:coupon:";

    //lua脚本
    private DefaultRedisScript<Long> seckillScript;

    //初始化Lua脚本
    @PostConstruct
    public void init() {
        seckillScript = new DefaultRedisScript<>();
        seckillScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("seckill.lua")));
        seckillScript.setResultType(Long.class);
    }

    /**
     * 新增优惠券
     *
     * @param seckillCouponDTO
     */
    @Override
    public void save(SeckillCouponDTO seckillCouponDTO) {
        //对象属性拷贝
        SeckillCoupon seckillCoupon = new SeckillCoupon();
        BeanUtils.copyProperties(seckillCouponDTO, seckillCoupon);

        //补全剩余属性
        seckillCoupon.setAvailableStock(seckillCouponDTO.getTotalStock());
        seckillCoupon.setIsDeleted(0);
        seckillCoupon.setCreateTime(LocalDateTime.now());
        seckillCoupon.setUpdateTime(LocalDateTime.now());

        seckillMapper.insert(seckillCoupon);

        //预热优惠卷库存信息
        redisTemplate.opsForValue().set(SECKILL_STOCK + seckillCoupon.getId(), seckillCoupon.getAvailableStock());
        //预热优惠卷信息
        try {
            String couponJson = objectMapper.writeValueAsString(seckillCoupon);
            redisTemplate.opsForValue().set(SECKILL_COUPON + seckillCoupon.getId(), couponJson);
        } catch (JsonProcessingException e) {
            log.error("优惠卷信息预热失败", e);
        }
    }

    /**
     * 优惠券下单
     *
     * @param id
     */
    @Override
    public void seckill(Long id) {
        // 1. 从Redis查询优惠券信息
        String couponJson = (String) redisTemplate.opsForValue().get(SECKILL_COUPON + id);

        SeckillCoupon seckillCoupon = null;
        //如果Redis中有数据，解析并校验时间
        if (couponJson != null) {
            try {
                seckillCoupon = objectMapper.readValue(couponJson, SeckillCoupon.class);

                // 校验秒杀时间
                LocalDateTime now = LocalDateTime.now();
                if (now.isBefore(seckillCoupon.getSeckillStartTime())) {
                    throw new SeckillException("秒杀尚未开始");
                }
                if (now.isAfter(seckillCoupon.getSeckillEndTime())) {
                    throw new SeckillException("秒杀已结束");
                }
            } catch (JsonProcessingException e) {
                log.error("优惠卷信息解析失败", e);
            }
        }
        //如果Redis中没有数据，从数据库查询并存入Redis
        if (seckillCoupon == null) {
            seckillCoupon = seckillMapper.getById(id);
            if (seckillCoupon == null) {
                throw new SeckillException("优惠券不存在");
            }

            // 校验秒杀时间
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(seckillCoupon.getSeckillStartTime())) {
                throw new SeckillException("秒杀尚未开始");
            }
            if (now.isAfter(seckillCoupon.getSeckillEndTime())) {
                throw new SeckillException("秒杀已结束");
            }

            //将优惠卷库存信息存入redis
            redisTemplate.opsForValue().set(SECKILL_STOCK + id, seckillCoupon.getAvailableStock());
            //将优惠卷信息存入Redis
            try {
                couponJson = objectMapper.writeValueAsString(seckillCoupon);
                redisTemplate.opsForValue().set(SECKILL_COUPON + id, couponJson);
            } catch (JsonProcessingException e) {
                log.error("优惠券信息缓存失败", e);
            }
        }

        //2.执行Lua脚本（预减库存 + 防重复购买）
        List<String> keys = Arrays.asList(SECKILL_STOCK + id, SECKILL_ORDER + id);
        long result = (long) redisTemplate.execute(
                seckillScript,
                keys,
                String.valueOf(BaseContext.getCurrentId())
        );

        //3.判断lua脚本结果
        if (result == 1) {
            throw new SeckillException("来晚了，优惠卷被抢完了");
        } else if (result == 2) {
            throw new SeckillException("同一个用户只能购买一张优惠卷哟");
        }

        //4.下单成功，发送消息到RabbitMQ异步创建订单
        SeckillOrderMessage seckillOrder = SeckillOrderMessage.builder()
                .userId(BaseContext.getCurrentId())
                .seckillCouponId(id)
                .couponType(seckillCoupon.getCouponType())
                .payAmount(seckillCoupon.getCostValue())
                .discountAmount(seckillCoupon.getFaceValue())
                .expireTime(LocalDateTime.now().plusDays(seckillCoupon.getValidDays()))
                .build();
        try {
            String message = objectMapper.writeValueAsString(seckillOrder);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfiguration.SECKILL_EXCHANGE,
                    RabbitMQConfiguration.SECKILL_ROUTING_KEY,
                    message
            );
            log.info("发送MQ消息成功");
        } catch (JsonProcessingException e) {
            log.error("发送MQ消息失败", e);
            //发送消息失败需要回滚Redis中的库存和用户标识
            redisTemplate.opsForValue().increment(SECKILL_STOCK + id);
            redisTemplate.opsForSet().remove(SECKILL_ORDER + id, String.valueOf(BaseContext.getCurrentId()));
            throw new SeckillException("系统繁忙，请稍后重试");
        }
    }
}
