package com.auction.service.impl;

import com.auction.entity.Permission;
import com.auction.mapper.PermissionMapper;
import com.auction.service.PermissionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Override
    public List<Map<String, Object>> listMenuTree() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Permission::getSort);
        List<Permission> permissions = this.list(wrapper);

        return buildMenuTree(permissions);
    }

    private List<Map<String, Object>> buildMenuTree(List<Permission> permissions) {
        if (CollectionUtils.isEmpty(permissions)) {
            return new ArrayList<>();
        }

        Map<Long, Map<String, Object>> menuMap = new LinkedHashMap<>();
        List<Map<String, Object>> rootMenus = new ArrayList<>();

        for (Permission permission : permissions) {
            Map<String, Object> menu = new LinkedHashMap<>();
            menu.put("id", permission.getId());
            menu.put("name", permission.getPermissionName());
            menu.put("code", permission.getPermissionCode());
            menu.put("parentId", permission.getParentId());
            menu.put("type", permission.getMenuType());
            menu.put("icon", permission.getIcon());
            menu.put("path", permission.getPath());
            menu.put("sort", permission.getSort());
            menu.put("status", permission.getStatus());

            menuMap.put(permission.getId(), menu);

            if (permission.getParentId() == 0) {
                rootMenus.add(menu);
            }
        }

        for (Permission permission : permissions) {
            if (permission.getParentId() != 0) {
                Map<String, Object> parentMenu = menuMap.get(permission.getParentId());
                if (parentMenu != null) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> children = (List<Map<String, Object>>) parentMenu.computeIfAbsent("children", k -> new ArrayList<>());
                    children.add(menuMap.get(permission.getId()));
                }
            }
        }

        return rootMenus;
    }

    @Override
    public List<Permission> listByParentId(Long parentId) {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getParentId, parentId)
                .orderByAsc(Permission::getSort);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPermission(Permission permission) {
        permission.setStatus(1);
        this.save(permission);
        log.info("新增权限: {}", permission.getPermissionName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(Permission permission) {
        Permission existPermission = this.getById(permission.getId());
        if (existPermission == null) {
            throw new RuntimeException("权限不存在");
        }
        this.updateById(permission);
        log.info("更新权限: {}", permission.getPermissionName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removePermission(Long id) {
        Permission permission = this.getById(id);
        if (permission == null) {
            throw new RuntimeException("权限不存在");
        }

        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Permission::getParentId, id);
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("请先删除子权限");
        }

        this.removeById(id);
        log.info("删除权限: {}", permission.getPermissionName());
    }

    @Override
    public List<Long> getPermissionIdsByAdminId(Long adminId) {
        List<Permission> permissions = baseMapper.selectByAdminId(adminId);
        if (CollectionUtils.isEmpty(permissions)) {
            return new ArrayList<>();
        }
        return permissions.stream().map(Permission::getId).collect(Collectors.toList());
    }
}
