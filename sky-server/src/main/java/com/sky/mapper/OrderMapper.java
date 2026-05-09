package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
    /**
     * 添加一条订单数据
     * @param order
     */
    void insert(Orders order);

    /**
     * 根据订单号查询订单数据(模拟订单支付功能)
     * @param orderNumber
     * @return
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 分页查询订单数据
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据订单id查询订单数据
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 修改订单数据
     * @param orders
     */
    void update(Orders orders);

    /**
     * 统计各状态订单的数量
     * @param status
     * @return
     */
    @Select("select count(*) from orders where status = #{status}")
    Integer countStatus(Integer status);

    /**
     * 根据订单状态和下单时间查询订单
     * @param status
     * @param time
     * @return
     */
    @Select("select * from orders where status = #{status} and order_time < #{time}")
    List<Orders> getByStatusAndOrderTime(Integer status, LocalDateTime time);

    /**
     * 统计每天的营业额
     * @param map
     * @return
     */
    Double sumAmountByMap(Map map);

    /**
     * 统计每天的订单数
     * @return
     */
    Integer countOrderByMap(Map map);

    /**
     * 统计指定时间区间内销量排名top10
     * @param map
     * @return
     */
    List<GoodsSalesDTO> getSalesTop10(Map map);
}
