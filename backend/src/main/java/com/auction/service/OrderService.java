package com.auction.service;

import com.auction.dto.PageQueryDTO;
import com.auction.entity.OrderInfo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface OrderService extends IService<OrderInfo> {
    Page<OrderInfo> queryPage(PageQueryDTO queryDTO);
    OrderInfo getOrderDetail(Long id);
    void payOrder(Long id);
    void deliverOrder(Long id, String remark);
    void completeOrder(Long id);
    void cancelOrder(Long id);
    List<OrderInfo> getUserOrders(Long userId);
    List<OrderInfo> getUserOrdersByStatus(Long userId, Integer status);
}
