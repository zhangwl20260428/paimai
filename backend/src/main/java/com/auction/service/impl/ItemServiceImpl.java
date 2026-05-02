package com.auction.service.impl;

import cn.hutool.core.util.StrUtil;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.*;
import com.auction.mapper.*;
import com.auction.service.ItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements ItemService {

    @Autowired
    private ItemImageMapper itemImageMapper;

    @Autowired
    private AuctionRecordMapper auctionRecordMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    @Autowired
    private H5UserMapper h5UserMapper;

    @Override
    public Page<Item> queryPage(PageQueryDTO queryDTO) {
        Page<Item> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            wrapper.like(Item::getItemName, queryDTO.getKeyword());
        }

        if (queryDTO.getStatus() != null) {
            wrapper.eq(Item::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByDesc(Item::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addItem(Item item, List<String> imageUrls) {
        item.setAuctionStatus(0);
        item.setCurrentPrice(item.getStartPrice());
        item.setStatus(1);
        this.save(item);

        saveItemImages(item.getId(), imageUrls);

        log.info("新增藏品: {}", item.getItemName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateItem(Item item, List<String> imageUrls) {
        Item existItem = this.getById(item.getId());
        if (existItem == null) {
            throw new RuntimeException("藏品不存在");
        }

        this.updateById(item);

        if (imageUrls != null) {
            LambdaQueryWrapper<ItemImage> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(ItemImage::getItemId, item.getId());
            itemImageMapper.delete(deleteWrapper);

            saveItemImages(item.getId(), imageUrls);
        }

        log.info("更新藏品: {}", item.getItemName());
    }

    private void saveItemImages(Long itemId, List<String> imageUrls) {
        if (!CollectionUtils.isEmpty(imageUrls)) {
            for (int i = 0; i < imageUrls.size(); i++) {
                ItemImage itemImage = new ItemImage();
                itemImage.setItemId(itemId);
                itemImage.setImageUrl(imageUrls.get(i));
                itemImage.setSort(i);
                itemImageMapper.insert(itemImage);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeItem(Long id) {
        Item item = this.getById(id);
        if (item == null) {
            throw new RuntimeException("藏品不存在");
        }

        if (item.getAuctionStatus() == 1) {
            throw new RuntimeException("拍卖中的藏品不能删除");
        }

        this.removeById(id);

        LambdaQueryWrapper<ItemImage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItemImage::getItemId, id);
        itemImageMapper.delete(wrapper);

        log.info("删除藏品: {}", item.getItemName());
    }

    @Override
    public Item getItemDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<ItemImage> getItemImages(Long itemId) {
        LambdaQueryWrapper<ItemImage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItemImage::getItemId, itemId)
                .orderByAsc(ItemImage::getSort);
        return itemImageMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Item item = this.getById(id);
        if (item == null) {
            throw new RuntimeException("藏品不存在");
        }

        item.setStatus(status);
        this.updateById(item);

        log.info("更新藏品状态: {} - {}", item.getItemName(), status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startAuction(Long id) {
        Item item = this.getById(id);
        if (item == null) {
            throw new RuntimeException("藏品不存在");
        }

        if (item.getAuctionStatus() == 1) {
            throw new RuntimeException("藏品已经在拍卖中");
        }

        if (item.getStatus() == 0) {
            throw new RuntimeException("藏品已下架，无法开始拍卖");
        }

        item.setAuctionStatus(1);
        item.setStartTime(LocalDateTime.now());
        item.setEndTime(LocalDateTime.now().plusMinutes(item.getAuctionDuration() != null ? item.getAuctionDuration() : 30));
        item.setCurrentPrice(item.getStartPrice());
        item.setHighestBidderId(null);
        this.updateById(item);

        log.info("开始拍卖藏品: {}", item.getItemName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endAuction(Long id) {
        Item item = this.getById(id);
        if (item == null) {
            throw new RuntimeException("藏品不存在");
        }

        if (item.getAuctionStatus() != 1) {
            throw new RuntimeException("藏品不在拍卖中");
        }

        item.setAuctionStatus(2);
        item.setEndTime(LocalDateTime.now());
        this.updateById(item);

        if (item.getHighestBidderId() != null) {
            createOrderFromAuction(item);
        }

        log.info("结束拍卖藏品: {}", item.getItemName());
    }

    private void createOrderFromAuction(Item item) {
        H5User user = h5UserMapper.selectById(item.getHighestBidderId());
        if (user == null) {
            log.warn("用户不存在，无法创建订单: {}", item.getHighestBidderId());
            return;
        }

        OrderInfo orderInfo = new OrderInfo();
        orderInfo.setOrderNo(generateOrderNo());
        orderInfo.setItemId(item.getId());
        orderInfo.setItemName(item.getItemName());
        orderInfo.setItemImage(item.getMainImage());
        orderInfo.setUserId(user.getId());
        orderInfo.setUserName(user.getRealName());
        orderInfo.setUserPhone(user.getPhone());
        orderInfo.setOrderType(2);
        orderInfo.setOrderPrice(item.getCurrentPrice());
        orderInfo.setOrderStatus(1);
        orderInfoMapper.insert(orderInfo);

        log.info("拍卖成交，创建订单: {} - 价格: {}", orderInfo.getOrderNo(), orderInfo.getOrderPrice());
    }

    private String generateOrderNo() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "A" + timestamp + random;
    }
}
