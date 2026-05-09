package com.sky.MQConsumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import com.sky.config.RabbitMQConfiguration;
import com.sky.dto.SeckillOrderMessage;
import com.sky.entity.SeckillOrder;
import com.sky.mapper.SeckillMapper;
import com.sky.mapper.SeckillOrderMapper;
import com.sky.utils.RedisIdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 秒杀优惠券消费者
 * 异步处理秒杀订单
 */
@Slf4j
@Component
public class SeckillConsumer {

    @Autowired
    private SeckillMapper seckillMapper;

    @Autowired
    private SeckillOrderMapper seckillOrderMapper;

    @Autowired
    private RedisIdUtil redisIdUtil;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 监听队列，处理订单
     * @param messageJson
     * @param message
     * @param channel
     */
    @RabbitListener(queues = RabbitMQConfiguration.SECKILL_QUEUE)
    public void handleSeckillOrder(String messageJson, Message message, Channel channel) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            // 1. 反序列化JSON
            SeckillOrderMessage seckillOrderMessage = objectMapper.readValue(messageJson, SeckillOrderMessage.class);
            log.info("开始处理秒杀订单");

            //2.创建订单
            SeckillOrder seckillOrder = SeckillOrder.builder()
                    .id(redisIdUtil.nextId("seckill_order"))
                    .userId(seckillOrderMessage.getUserId())
                    .seckillCouponId(seckillOrderMessage.getSeckillCouponId())
                    .couponType(seckillOrderMessage.getCouponType())
                    .payAmount(seckillOrderMessage.getPayAmount())
                    .discountAmount(seckillOrderMessage.getDiscountAmount())
                    .orderStatus(0)
                    .createTime(LocalDateTime.now())
                    .expireTime(seckillOrderMessage.getExpireTime())
                    .isDeleted(0)
                    .updateTime(LocalDateTime.now())
                    .build();

            //3.将订单插入数据库
            seckillOrderMapper.insertOrder(seckillOrder);
            //4.修改数据库库存
            seckillMapper.updateStock(seckillOrder.getSeckillCouponId());

            //5.手动确认消息
            channel.basicAck(deliveryTag, false);
            log.info("秒杀订单创建成功");

        } catch (Exception e) {
            log.error("处理秒杀订单异常", e);
            try {
                //6.拒绝消息（不重新入队，避免无限重试）
                channel.basicNack(deliveryTag, false, false);
                log.warn("消息已拒绝，deliveryTag: {}", deliveryTag);
            } catch (Exception ex) {
                log.error("拒绝消息失败", ex);
            }
        }
    }
}
