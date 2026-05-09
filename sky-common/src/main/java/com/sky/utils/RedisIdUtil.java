package com.sky.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * 基于Redis的全局唯一ID生成器工具类
 */
@Component
public class RedisIdUtil {

    @Autowired
    private RedisTemplate redisTemplate;

    // 起始时间戳（2024-01-01 00:00:00），用于减少时间戳位数
    private static final long BEGIN_TIMESTAMP = 1704067200L;

    // 序列号的位数
    private static final int COUNT_BITS = 32;

    /**
     * 生成全局唯一ID
     *
     * @return 全局唯一ID
     */
    public long nextId(String keyPrefix) {
        //1. 生成秒级时间戳（相对于起始时间）
        LocalDateTime now = LocalDateTime.now();
        long nowSecond = now.toEpochSecond(ZoneOffset.UTC);
        long timestamp = nowSecond - BEGIN_TIMESTAMP;

        //2. 生成当天的日期字符串
        String date = now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));

        //3. 构建Redis的key
        String key = "inc:" + keyPrefix + ":" + date;

        //4. 使用Redis的increment命令生成自增序列号
        // increment返回的是Long类型，从1开始递增
        Long count = redisTemplate.opsForValue().increment(key);

        //5. 如果count为null，说明Redis操作失败
        if (count == null) {
            throw new RuntimeException("生成全局唯一ID失败");
        }

        //6. 将时间戳左移32位，然后与序列号进行或运算
        // 时间戳占用高32位，序列号占用低32位
        return timestamp << COUNT_BITS | count;
    }
}
