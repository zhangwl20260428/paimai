package com.auction.controller;

import com.auction.common.Result;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.OrderInfo;
import com.auction.service.OrderService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public Result<Page<OrderInfo>> list(PageQueryDTO queryDTO) {
        Page<OrderInfo> page = orderService.queryPage(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<OrderInfo> getById(@PathVariable Long id) {
        OrderInfo order = orderService.getOrderDetail(id);
        return Result.success(order);
    }

    @PostMapping("/pay/{id}")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.payOrder(id);
        return Result.success();
    }

    @PostMapping("/deliver/{id}")
    public Result<Void> deliver(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        String remark = params != null ? params.get("remark") : null;
        orderService.deliverOrder(id, remark);
        return Result.success();
    }

    @PostMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Long id) {
        orderService.completeOrder(id);
        return Result.success();
    }

    @PostMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success();
    }
}
