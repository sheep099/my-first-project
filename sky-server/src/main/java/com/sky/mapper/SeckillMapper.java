package com.sky.mapper;

import com.sky.entity.SeckillCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SeckillMapper {
    /**
     * 新增优惠券
     * @param seckillCoupon
     */
    void insert(SeckillCoupon seckillCoupon);

    /**
     * 根据优惠卷id查询优惠卷信息
     * @param id
     * @return
     */
    @Select("select * from seckill_coupon where id = #{id}")
    SeckillCoupon getById(Long id);

    /**
     * 修改优惠卷库存
     * @param id
     */
    @Update("update seckill_coupon set available_stock = available_stock - 1, update_time = now() where id = #{id} and available_stock > 0")
    void updateStock(Long id);
}
