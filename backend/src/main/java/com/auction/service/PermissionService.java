package com.auction.service;

import com.auction.entity.Permission;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface PermissionService extends IService<Permission> {
    List<Map<String, Object>> listMenuTree();
    List<Permission> listByParentId(Long parentId);
    void addPermission(Permission permission);
    void updatePermission(Permission permission);
    void removePermission(Long id);
    List<Long> getPermissionIdsByAdminId(Long adminId);
}
