package com.auction.controller;

import com.auction.common.Result;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.Role;
import com.auction.service.RoleService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping("/list")
    public Result<Page<Role>> list(PageQueryDTO queryDTO) {
        Page<Role> page = roleService.queryPage(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/all")
    public Result<List<Role>> listAll() {
        List<Role> roles = roleService.listAllRoles();
        return Result.success(roles);
    }

    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        Role role = roleService.getRoleDetail(id);
        return Result.success(role);
    }

    @GetMapping("/{id}/permissions")
    public Result<List<Long>> getPermissionIds(@PathVariable Long id) {
        List<Long> permissionIds = roleService.getPermissionIdsByRoleId(id);
        return Result.success(permissionIds);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Map<String, Object> params) {
        Role role = new Role();
        role.setRoleName((String) params.get("roleName"));
        role.setRoleCode((String) params.get("roleCode"));
        role.setDescription((String) params.get("description"));
        role.setStatus((Integer) params.get("status"));

        @SuppressWarnings("unchecked")
        List<Long> permissionIds = (List<Long>) params.get("permissionIds");

        roleService.addRole(role, permissionIds);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody Map<String, Object> params) {
        Role role = new Role();
        role.setId(Long.valueOf(params.get("id").toString()));
        role.setRoleName((String) params.get("roleName"));
        role.setRoleCode((String) params.get("roleCode"));
        role.setDescription((String) params.get("description"));
        role.setStatus((Integer) params.get("status"));

        @SuppressWarnings("unchecked")
        List<Long> permissionIds = (List<Long>) params.get("permissionIds");

        roleService.updateRole(role, permissionIds);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        roleService.removeRole(id);
        return Result.success();
    }
}
