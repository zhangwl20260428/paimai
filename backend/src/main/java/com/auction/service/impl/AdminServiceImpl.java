package com.auction.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.auction.dto.AdminLoginDTO;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.Admin;
import com.auction.entity.AdminRole;
import com.auction.entity.Permission;
import com.auction.mapper.AdminMapper;
import com.auction.mapper.AdminRoleMapper;
import com.auction.mapper.PermissionMapper;
import com.auction.service.AdminService;
import com.auction.util.JwtUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AdminRoleMapper adminRoleMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Map<String, Object> login(AdminLoginDTO loginDTO) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, loginDTO.getUsername());
        Admin admin = this.getOne(wrapper);

        if (admin == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (admin.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), admin.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), "admin");

        List<Permission> permissions = permissionMapper.selectByAdminId(admin.getId());
        List<Map<String, Object>> menus = buildMenuTree(permissions);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("adminInfo", admin);
        result.put("menus", menus);

        log.info("管理员登录成功: {}", admin.getUsername());
        return result;
    }

    private List<Map<String, Object>> buildMenuTree(List<Permission> permissions) {
        if (CollectionUtils.isEmpty(permissions)) {
            return new ArrayList<>();
        }

        Map<Long, Map<String, Object>> menuMap = new HashMap<>();
        List<Map<String, Object>> rootMenus = new ArrayList<>();

        for (Permission permission : permissions) {
            Map<String, Object> menu = new HashMap<>();
            menu.put("id", permission.getId());
            menu.put("name", permission.getPermissionName());
            menu.put("code", permission.getPermissionCode());
            menu.put("parentId", permission.getParentId());
            menu.put("type", permission.getMenuType());
            menu.put("icon", permission.getIcon());
            menu.put("path", permission.getPath());
            menu.put("sort", permission.getSort());
            menu.put("children", new ArrayList<>());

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
                    List<Map<String, Object>> children = (List<Map<String, Object>>) parentMenu.get("children");
                    children.add(menuMap.get(permission.getId()));
                }
            }
        }

        rootMenus.sort(Comparator.comparing(m -> (Integer) m.get("sort")));
        return rootMenus;
    }

    @Override
    public void logout(Long adminId) {
        log.info("管理员登出: {}", adminId);
    }

    @Override
    public Page<Admin> queryPage(PageQueryDTO queryDTO) {
        Page<Admin> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            wrapper.like(Admin::getUsername, queryDTO.getKeyword())
                    .or().like(Admin::getRealName, queryDTO.getKeyword());
        }

        if (queryDTO.getStatus() != null) {
            wrapper.eq(Admin::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByDesc(Admin::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAdmin(Admin admin, List<Long> roleIds) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, admin.getUsername());
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setStatus(1);
        this.save(admin);

        if (!CollectionUtils.isEmpty(roleIds)) {
            for (Long roleId : roleIds) {
                AdminRole adminRole = new AdminRole();
                adminRole.setAdminId(admin.getId());
                adminRole.setRoleId(roleId);
                adminRoleMapper.insert(adminRole);
            }
        }

        log.info("新增管理员: {}", admin.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdmin(Admin admin, List<Long> roleIds) {
        Admin existAdmin = this.getById(admin.getId());
        if (existAdmin == null) {
            throw new RuntimeException("管理员不存在");
        }

        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, admin.getUsername())
                .ne(Admin::getId, admin.getId());
        if (this.count(wrapper) > 0) {
            throw new RuntimeException("用户名已存在");
        }

        admin.setPassword(null);
        this.updateById(admin);

        LambdaQueryWrapper<AdminRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(AdminRole::getAdminId, admin.getId());
        adminRoleMapper.delete(deleteWrapper);

        if (!CollectionUtils.isEmpty(roleIds)) {
            for (Long roleId : roleIds) {
                AdminRole adminRole = new AdminRole();
                adminRole.setAdminId(admin.getId());
                adminRole.setRoleId(roleId);
                adminRoleMapper.insert(adminRole);
            }
        }

        log.info("更新管理员: {}", admin.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeAdmin(Long id) {
        Admin admin = this.getById(id);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        this.removeById(id);

        LambdaQueryWrapper<AdminRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AdminRole::getAdminId, id);
        adminRoleMapper.delete(wrapper);

        log.info("删除管理员: {}", admin.getUsername());
    }

    @Override
    public Admin getAdminDetail(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long adminId, String oldPassword, String newPassword) {
        Admin admin = this.getById(adminId);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }

        if (!passwordEncoder.matches(oldPassword, admin.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        admin.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(admin);

        log.info("管理员修改密码: {}", admin.getUsername());
    }
}
