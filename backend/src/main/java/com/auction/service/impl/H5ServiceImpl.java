package com.auction.service.impl;

import com.auction.dto.H5UserLoginDTO;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.*;
import com.auction.mapper.*;
import com.auction.service.H5Service;
import com.auction.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class H5ServiceImpl implements H5Service {

    @Autowired
    private H5UserMapper h5UserMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private ItemImageMapper itemImageMapper;

    @Autowired
    private AuctionRecordMapper auctionRecordMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> login(H5UserLoginDTO loginDTO) {
        LambdaQueryWrapper<H5User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(H5User::getPhone, loginDTO.getPhone());
        H5User user = h5UserMapper.selectOne(wrapper);

        if (user == null) {
            user = new H5User();
            user.setRealName(loginDTO.getRealName());
            user.setPhone(loginDTO.getPhone());
            user.setStatus(1);
            h5UserMapper.insert(user);
            log.info("新用户注册: {} - {}", user.getRealName(), user.getPhone());
        } else {
            if (user.getStatus() == 0) {
                throw new RuntimeException("账号已被禁用");
            }
            if (!user.getRealName().equals(loginDTO.getRealName())) {
                user.setRealName(loginDTO.getRealName());
                h5UserMapper.updateById(user);
            }
            log.info("用户登录: {} - {}", user.getRealName(), user.getPhone());
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRealName(), "h5");

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);

        return result;
    }

    @Override
    public H5User getUserInfo(Long userId) {
        return h5UserMapper.selectById(userId);
    }

    @Override
    public Page<Item> getAuctionList(PageQueryDTO queryDTO) {
        Page<Item> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Item::getStatus, 1);
        wrapper.in(Item::getAuctionStatus, 0, 1);
        wrapper.orderByDesc(Item::getCreateTime);

        return itemMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> getItemDetail(Long itemId, Long userId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new RuntimeException("藏品不存在");
        }

        if (item.getAuctionStatus() == 1 && item.getEndTime() != null) {
            LocalDateTime now = LocalDateTime.now();
            if (now.isAfter(item.getEndTime())) {
                item.setAuctionStatus(2);
                itemMapper.updateById(item);
            }
        }

        LambdaQueryWrapper<ItemImage> imageWrapper = new LambdaQueryWrapper<>();
        imageWrapper.eq(ItemImage::getItemId, itemId)
                .orderByAsc(ItemImage::getSort);
        List<ItemImage> images = itemImageMapper.selectList(imageWrapper);

        LambdaQueryWrapper<AuctionRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(AuctionRecord::getItemId, itemId)
                .orderByDesc(AuctionRecord::getBidTime);
        List<AuctionRecord> records = auctionRecordMapper.selectList(recordWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("item", item);
        result.put("images", images);
        result.put("records", records);

        if (item.getAuctionStatus() == 1 && item.getEndTime() != null) {
            Duration remaining = Duration.between(LocalDateTime.now(), item.getEndTime());
            result.put("remainingSeconds", remaining.getSeconds());
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void placeBid(Long itemId, Long userId, BigDecimal bidPrice) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new RuntimeException("藏品不存在");
        }

        if (item.getStatus() == 0) {
            throw new RuntimeException("藏品已下架");
        }

        if (item.getAuctionStatus() != 1) {
            throw new RuntimeException("藏品不在拍卖中");
        }

        if (item.getEndTime() != null && LocalDateTime.now().isAfter(item.getEndTime())) {
            throw new RuntimeException("拍卖已结束");
        }

        BigDecimal currentPrice = item.getCurrentPrice() != null ? item.getCurrentPrice() : item.getStartPrice();
        BigDecimal minIncrease = item.getMinIncrease() != null ? item.getMinIncrease() : BigDecimal.ZERO;

        if (bidPrice.compareTo(currentPrice.add(minIncrease)) < 0) {
            throw new RuntimeException("出价不能低于当前价格加最小加价");
        }

        if (item.getHighestBidderId() != null && item.getHighestBidderId().equals(userId)) {
            throw new RuntimeException("您已经是最高出价者");
        }

        LambdaQueryWrapper<AuctionRecord> updateWrapper = new LambdaQueryWrapper<>();
        updateWrapper.eq(AuctionRecord::getItemId, itemId)
                .eq(AuctionRecord::getIsHighest, 1);
        AuctionRecord oldRecord = new AuctionRecord();
        oldRecord.setIsHighest(0);
        auctionRecordMapper.update(oldRecord, updateWrapper);

        AuctionRecord newRecord = new AuctionRecord();
        newRecord.setItemId(itemId);
        newRecord.setUserId(userId);
        newRecord.setBidPrice(bidPrice);
        newRecord.setBidTime(LocalDateTime.now());
        newRecord.setIsHighest(1);
        auctionRecordMapper.insert(newRecord);

        item.setCurrentPrice(bidPrice);
        item.setHighestBidderId(userId);
        itemMapper.updateById(item);

        log.info("用户出价: itemId={}, userId={}, price={}", itemId, userId, bidPrice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void buyNow(Long itemId, Long userId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new RuntimeException("藏品不存在");
        }

        if (item.getStatus() == 0) {
            throw new RuntimeException("藏品已下架");
        }

        if (item.getBuyNowPrice() == null) {
            throw new RuntimeException("该藏品不支持一口价");
        }

        if (item.getAuctionStatus() == 2) {
            throw new RuntimeException("藏品已成交");
        }

        H5User user = h5UserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setOrderNo(generateOrderNo());
        orderInfo.setItemId(item.getId());
        orderInfo.setItemName(item.getItemName());
        orderInfo.setItemImage(item.getMainImage());
        orderInfo.setUserId(user.getId());
        orderInfo.setUserName(user.getRealName());
        orderInfo.setUserPhone(user.getPhone());
        orderInfo.setOrderType(1);
        orderInfo.setOrderPrice(item.getBuyNowPrice());
        orderInfo.setOrderStatus(1);
        orderInfoMapper.insert(orderInfo);

        item.setAuctionStatus(2);
        item.setCurrentPrice(item.getBuyNowPrice());
        item.setHighestBidderId(userId);
        item.setEndTime(LocalDateTime.now());
        itemMapper.updateById(item);

        log.info("用户一口价购买: itemId={}, userId={}, price={}", itemId, userId, item.getBuyNowPrice());
    }

    private String generateOrderNo() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "A" + timestamp + random;
    }

    @Override
    public List<AuctionRecord> getAuctionRecords(Long itemId) {
        LambdaQueryWrapper<AuctionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuctionRecord::getItemId, itemId)
                .orderByDesc(AuctionRecord::getBidTime);
        return auctionRecordMapper.selectList(wrapper);
    }

    @Override
    public List<OrderInfo> getUserOrders(Long userId, Integer status) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getUserId, userId);
        if (status != null) {
            wrapper.eq(OrderInfo::getOrderStatus, status);
        }
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return orderInfoMapper.selectList(wrapper);
    }

    @Override
    public OrderInfo getOrderDetail(Long orderId, Long userId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权访问此订单");
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, Long userId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getOrderStatus() != 1) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setOrderStatus(2);
        order.setPayTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);

        log.info("用户付款: orderId={}, userId={}", orderId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long userId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此订单");
        }
        if (order.getOrderStatus() != 1) {
            throw new RuntimeException("只有待付款订单可以取消");
        }

        order.setOrderStatus(5);
        order.setCancelTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);

        log.info("用户取消订单: orderId={}, userId={}", orderId, userId);
    }
}
