package com.auction.service;

import com.auction.dto.PageQueryDTO;
import com.auction.entity.H5User;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

public interface H5UserManageService extends IService<H5User> {
    Page<H5User> queryPage(PageQueryDTO queryDTO);
    void updateStatus(Long id, Integer status);
}
