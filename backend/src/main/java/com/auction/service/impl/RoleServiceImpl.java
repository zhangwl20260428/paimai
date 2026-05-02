package com.auction.service.impl;

import cn.hutool.core.util.StrUtil;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.Role;
import com.auction.entity.RolePermission;
import com.auction.mapper.RoleMapper;
import com.auction.mapper.RolePermissionMapper;
import com.auction.service.RoleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Slf4j
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public Page<Role> queryPage(PageQueryDTO queryDTO) {
        Page<Role> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            wrapper.like(Role::getRoleName, queryDTO.getKeyword())
                    .or().like(Role::getRoleCode, queryDTO.getKeyword());
        }

        if (queryDTO.getStatus() != null) {
            wrapper.eq(Role::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByDesc(Role::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<Role> listAllRoles() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getStatus, 1)
                .orderByAsc(Role::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(Role role, List<Long> permissionIds) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, role.getRoleCode());
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("角色编码已存在");
        }

        role.setStatus(1);
        this.save(role);

        saveRolePermissions(role.getId(), permissionIds);

        log.info("新增角色: {}", role.getRoleName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Role role, List<Long> permissionIds) {
        Role existRole = this.getById(role.getId());
        if (existRole == null) {
            throw new RuntimeException("角色不存在");
        }

        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, role.getRoleCode())
                .ne(Role::getId, role.getId());
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("角色编码已存在");
        }

        this.updateById(role);

        LambdaQueryWrapper<RolePermission> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(RolePermission::getRoleId, role.getId());
        rolePermissionMapper.delete(deleteWrapper);

        saveRolePermissions(role.getId(), permissionIds);

        log.info("更新角色: {}", role.getRoleName());
    }

    private void saveRolePermissions(Long roleId, List<Long> permissionIds) {
        if (!CollectionUtils.isEmpty(permissionIds)) {
            for (Long permissionId : permissionIds) {
                RolePermission rolePermission = new RolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                rolePermissionMapper.insert(rolePermission);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeRole(Long id) {
        Role role = this.getById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }

        this.removeById(id);

        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, id);
        rolePermissionMapper.delete(wrapper);

        log.info("删除角色: {}", role.getRoleName());
    }

    @Override
    public Role getRoleDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        return rolePermissionMapper.selectPermissionIdsByRoleId(roleId);
    }
}
