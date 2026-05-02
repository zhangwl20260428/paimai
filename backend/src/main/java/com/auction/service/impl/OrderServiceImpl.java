package com.auction.service.impl;

import cn.hutool.core.util.StrUtil;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.OrderInfo;
import com.auction.mapper.OrderInfoMapper;
import com.auction.service.OrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderInfoMapper, OrderInfo> implements OrderService {

    @Override
    public Page<OrderInfo> queryPage(PageQueryDTO queryDTO) {
        Page<OrderInfo> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            wrapper.like(OrderInfo::getOrderNo, queryDTO.getKeyword())
                    .or().like(OrderInfo::getItemName, queryDTO.getKeyword())
                    .or().like(OrderInfo::getUserName, queryDTO.getKeyword())
                    .or().like(OrderInfo::getUserPhone, queryDTO.getKeyword());
        }

        if (queryDTO.getStatus() != null) {
            wrapper.eq(OrderInfo::getOrderStatus, queryDTO.getStatus());
        }

        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public OrderInfo getOrderDetail(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long id) {
        OrderInfo order = this.getById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 1) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setOrderStatus(2);
        order.setPayTime(LocalDateTime.now());
        this.updateById(order);

        log.info("订单付款成功: {}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliverOrder(Long id, String remark) {
        OrderInfo order = this.getById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 2) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setOrderStatus(3);
        order.setDeliveryTime(LocalDateTime.now());
        if (StrUtil.isNotBlank(remark)) {
            order.setRemark(remark);
        }
        this.updateById(order);

        log.info("订单发货成功: {}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long id) {
        OrderInfo order = this.getById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 3) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setOrderStatus(4);
        order.setCompleteTime(LocalDateTime.now());
        this.updateById(order);

        log.info("订单完成: {}", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id) {
        OrderInfo order = this.getById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getOrderStatus() != 1 && order.getOrderStatus() != 2) {
            throw new RuntimeException("订单状态不正确，无法取消");
        }

        order.setOrderStatus(5);
        order.setCancelTime(LocalDateTime.now());
        this.updateById(order);

        log.info("订单取消: {}", order.getOrderNo());
    }

    @Override
    public List<OrderInfo> getUserOrders(Long userId) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getUserId, userId)
                .orderByDesc(OrderInfo::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public List<OrderInfo> getUserOrdersByStatus(Long userId, Integer status) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getUserId, userId)
                .eq(OrderInfo::getOrderStatus, status)
                .orderByDesc(OrderInfo::getCreateTime);
        return this.list(wrapper);
    }
}
