package com.auction.controller;

import com.auction.common.Result;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.Item;
import com.auction.entity.ItemImage;
import com.auction.service.ItemService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/item")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @GetMapping("/list")
    public Result<Page<Item>> list(PageQueryDTO queryDTO) {
        Page<Item> page = itemService.queryPage(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Item> getById(@PathVariable Long id) {
        Item item = itemService.getItemDetail(id);
        return Result.success(item);
    }

    @GetMapping("/{id}/images")
    public Result<List<ItemImage>> getImages(@PathVariable Long id) {
        List<ItemImage> images = itemService.getItemImages(id);
        return Result.success(images);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Map<String, Object> params) {
        Item item = new Item();
        item.setItemName((String) params.get("itemName"));
        item.setDescription((String) params.get("description"));
        item.setMainImage((String) params.get("mainImage"));
        item.setStartPrice(new BigDecimal(params.get("startPrice").toString()));
        item.setMinIncrease(new BigDecimal(params.get("minIncrease").toString()));
        if (params.get("buyNowPrice") != null) {
            item.setBuyNowPrice(new BigDecimal(params.get("buyNowPrice").toString()));
        }
        if (params.get("auctionDuration") != null) {
            item.setAuctionDuration(Integer.valueOf(params.get("auctionDuration").toString()));
        } else {
            item.setAuctionDuration(30);
        }

        @SuppressWarnings("unchecked")
        List<String> imageUrls = (List<String>) params.get("imageUrls");

        itemService.addItem(item, imageUrls);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody Map<String, Object> params) {
        Item item = new Item();
        item.setId(Long.valueOf(params.get("id").toString()));
        item.setItemName((String) params.get("itemName"));
        item.setDescription((String) params.get("description"));
        item.setMainImage((String) params.get("mainImage"));
        item.setStartPrice(new BigDecimal(params.get("startPrice").toString()));
        item.setMinIncrease(new BigDecimal(params.get("minIncrease").toString()));
        if (params.get("buyNowPrice") != null) {
            item.setBuyNowPrice(new BigDecimal(params.get("buyNowPrice").toString()));
        }
        if (params.get("auctionDuration") != null) {
            item.setAuctionDuration(Integer.valueOf(params.get("auctionDuration").toString()));
        }

        @SuppressWarnings("unchecked")
        List<String> imageUrls = (List<String>) params.get("imageUrls");

        itemService.updateItem(item, imageUrls);
        return Result.success();
    }

    @PostMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        itemService.updateStatus(id, status);
        return Result.success();
    }

    @PostMapping("/startAuction/{id}")
    public Result<Void> startAuction(@PathVariable Long id) {
        itemService.startAuction(id);
        return Result.success();
    }

    @PostMapping("/endAuction/{id}")
    public Result<Void> endAuction(@PathVariable Long id) {
        itemService.endAuction(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        itemService.removeItem(id);
        return Result.success();
    }
}
