package com.auction.service;

import com.auction.dto.PageQueryDTO;
import com.auction.entity.Role;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface RoleService extends IService<Role> {
    Page<Role> queryPage(PageQueryDTO queryDTO);
    List<Role> listAllRoles();
    void addRole(Role role, List<Long> permissionIds);
    void updateRole(Role role, List<Long> permissionIds);
    void removeRole(Long id);
    Role getRoleDetail(Long id);
    List<Long> getPermissionIdsByRoleId(Long roleId);
}
