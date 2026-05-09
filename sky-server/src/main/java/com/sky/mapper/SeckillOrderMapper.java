package com.sky.mapper;

import com.sky.entity.SeckillOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SeckillOrderMapper {
    /**
     * 新增优惠卷订单
     * @param seckillOrder
     */
    void insertOrder(SeckillOrder seckillOrder);
}
