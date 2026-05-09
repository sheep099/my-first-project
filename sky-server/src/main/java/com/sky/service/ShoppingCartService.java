package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService {
    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查看购物车商品信息
     * @return
     */
    List<ShoppingCart> showShoppingCart();

    /**
     * 清空购物车是商品信息
     */
    void cleanShoppingCart();

    /**
     * 删除购物车的一个商品
     */
    void subShoppingCart(ShoppingCartDTO shoppingCartDTO);
}
