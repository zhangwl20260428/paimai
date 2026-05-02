package com.auction.controller;

import com.auction.common.Result;
import com.auction.entity.Permission;
import com.auction.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/permission")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> tree() {
        List<Map<String, Object>> menuTree = permissionService.listMenuTree();
        return Result.success(menuTree);
    }

    @GetMapping("/list/{parentId}")
    public Result<List<Permission>> listByParentId(@PathVariable Long parentId) {
        List<Permission> permissions = permissionService.listByParentId(parentId);
        return Result.success(permissions);
    }

    @GetMapping("/{id}")
    public Result<Permission> getById(@PathVariable Long id) {
        Permission permission = permissionService.getById(id);
        return Result.success(permission);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Permission permission) {
        permissionService.addPermission(permission);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody Permission permission) {
        permissionService.updatePermission(permission);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        permissionService.removePermission(id);
        return Result.success();
    }
}
