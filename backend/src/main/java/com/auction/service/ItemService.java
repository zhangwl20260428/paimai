package com.auction.service;

import com.auction.dto.PageQueryDTO;
import com.auction.entity.Item;
import com.auction.entity.ItemImage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ItemService extends IService<Item> {
    Page<Item> queryPage(PageQueryDTO queryDTO);
    void addItem(Item item, List<String> imageUrls);
    void updateItem(Item item, List<String> imageUrls);
    void removeItem(Long id);
    Item getItemDetail(Long id);
    List<ItemImage> getItemImages(Long itemId);
    void updateStatus(Long id, Integer status);
    void startAuction(Long id);
    void endAuction(Long id);
}
