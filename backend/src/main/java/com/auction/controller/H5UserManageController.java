package com.auction.controller;

import com.auction.common.Result;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.H5User;
import com.auction.service.H5UserManageService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/h5user")
public class H5UserManageController {

    @Autowired
    private H5UserManageService h5UserManageService;

    @GetMapping("/list")
    public Result<Page<H5User>> list(PageQueryDTO queryDTO) {
        Page<H5User> page = h5UserManageService.queryPage(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<H5User> getById(@PathVariable Long id) {
        H5User user = h5UserManageService.getById(id);
        return Result.success(user);
    }

    @PostMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        h5UserManageService.updateStatus(id, status);
        return Result.success();
    }
}
