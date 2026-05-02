package com.auction.service;

import com.auction.dto.H5UserLoginDTO;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.*;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface H5Service {
    Map<String, Object> login(H5UserLoginDTO loginDTO);
    H5User getUserInfo(Long userId);
    Page<Item> getAuctionList(PageQueryDTO queryDTO);
    Map<String, Object> getItemDetail(Long itemId, Long userId);
    void placeBid(Long itemId, Long userId, BigDecimal bidPrice);
    void buyNow(Long itemId, Long userId);
    List<AuctionRecord> getAuctionRecords(Long itemId);
    List<OrderInfo> getUserOrders(Long userId, Integer status);
    OrderInfo getOrderDetail(Long orderId, Long userId);
    void payOrder(Long orderId, Long userId);
    void cancelOrder(Long orderId, Long userId);
}
