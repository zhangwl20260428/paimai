package com.auction.service;

import com.auction.dto.AdminLoginDTO;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.Admin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface AdminService extends IService<Admin> {
    Map<String, Object> login(AdminLoginDTO loginDTO);
    void logout(Long adminId);
    Page<Admin> queryPage(PageQueryDTO queryDTO);
    void addAdmin(Admin admin, List<Long> roleIds);
    void updateAdmin(Admin admin, List<Long> roleIds);
    void removeAdmin(Long id);
    Admin getAdminDetail(Long id);
    void updatePassword(Long adminId, String oldPassword, String newPassword);
}
