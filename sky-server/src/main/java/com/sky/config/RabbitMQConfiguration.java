package com.sky.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类 - 秒杀优惠券
 */
@Configuration
public class RabbitMQConfiguration {

    // 交换机名称
    public static final String SECKILL_EXCHANGE = "seckill.exchange";
    
    // 队列名称
    public static final String SECKILL_QUEUE = "seckill.queue";
    
    // 路由键
    public static final String SECKILL_ROUTING_KEY = "seckill.order";

    /**
     * 创建Topic交换机
     */
    @Bean
    public Exchange seckillExchange() {
        return ExchangeBuilder.topicExchange(SECKILL_EXCHANGE).durable(true).build();
    }

    /**
     * 创建队列
     */
    @Bean
    public Queue seckillQueue() {
        return QueueBuilder.durable(SECKILL_QUEUE).build();
    }

    /**
     * 绑定队列和交换机
     */
    @Bean
    public Binding seckillBinding(Queue seckillQueue, Exchange seckillExchange) {
        return BindingBuilder.bind(seckillQueue).to(seckillExchange).with(SECKILL_ROUTING_KEY).noargs();
    }
}