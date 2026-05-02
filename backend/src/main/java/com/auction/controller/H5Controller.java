package com.auction.controller;

import com.auction.common.Result;
import com.auction.dto.H5UserLoginDTO;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.*;
import com.auction.service.H5Service;
import com.auction.util.JwtUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/h5")
public class H5Controller {

    @Autowired
    private H5Service h5Service;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody H5UserLoginDTO loginDTO) {
        Map<String, Object> result = h5Service.login(loginDTO);
        return Result.success("登录成功", result);
    }

    @GetMapping("/user/info")
    public Result<H5User> getUserInfo(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        H5User user = h5Service.getUserInfo(userId);
        return Result.success(user);
    }

    @GetMapping("/item/list")
    public Result<Page<Item>> getItemList(PageQueryDTO queryDTO) {
        Page<Item> page = h5Service.getAuctionList(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/item/{id}")
    public Result<Map<String, Object>> getItemDetail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        Map<String, Object> detail = h5Service.getItemDetail(id, userId);
        return Result.success(detail);
    }

    @PostMapping("/item/{id}/bid")
    public Result<Void> placeBid(@PathVariable Long id, @RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        BigDecimal bidPrice = new BigDecimal(params.get("bidPrice"));
        h5Service.placeBid(id, userId, bidPrice);
        return Result.success();
    }

    @PostMapping("/item/{id}/buyNow")
    public Result<Void> buyNow(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        h5Service.buyNow(id, userId);
        return Result.success();
    }

    @GetMapping("/item/{id}/records")
    public Result<List<AuctionRecord>> getAuctionRecords(@PathVariable Long id) {
        List<AuctionRecord> records = h5Service.getAuctionRecords(id);
        return Result.success(records);
    }

    @GetMapping("/order/list")
    public Result<List<OrderInfo>> getOrderList(
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        List<OrderInfo> orders = h5Service.getUserOrders(userId, status);
        return Result.success(orders);
    }

    @GetMapping("/order/{id}")
    public Result<OrderInfo> getOrderDetail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        OrderInfo order = h5Service.getOrderDetail(id, userId);
        return Result.success(order);
    }

    @PostMapping("/order/{id}/pay")
    public Result<Void> payOrder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        h5Service.payOrder(id, userId);
        return Result.success();
    }

    @PostMapping("/order/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        h5Service.cancelOrder(id, userId);
        return Result.success();
    }

    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.getUserId(token);
        }
        return null;
    }
}
