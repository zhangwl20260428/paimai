package com.auction.controller;

import com.auction.common.Result;
import com.auction.dto.AdminLoginDTO;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.Admin;
import com.auction.service.AdminService;
import com.auction.util.JwtUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody AdminLoginDTO loginDTO) {
        Map<String, Object> result = adminService.login(loginDTO);
        return Result.success("登录成功", result);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        Long adminId = getAdminIdFromRequest(request);
        adminService.logout(adminId);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo(HttpServletRequest request) {
        Long adminId = getAdminIdFromRequest(request);
        Admin admin = adminService.getById(adminId);
        if (admin == null) {
            return Result.error("用户不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("id", admin.getId());
        result.put("username", admin.getUsername());
        result.put("realName", admin.getRealName());
        result.put("phone", admin.getPhone());
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<Page<Admin>> list(PageQueryDTO queryDTO) {
        Page<Admin> page = adminService.queryPage(queryDTO);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Admin> getById(@PathVariable Long id) {
        Admin admin = adminService.getAdminDetail(id);
        return Result.success(admin);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Map<String, Object> params) {
        Admin admin = new Admin();
        admin.setUsername((String) params.get("username"));
        admin.setRealName((String) params.get("realName"));
        admin.setPhone((String) params.get("phone"));
        admin.setStatus((Integer) params.get("status"));

        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) params.get("roleIds");

        adminService.addAdmin(admin, roleIds);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody Map<String, Object> params) {
        Admin admin = new Admin();
        admin.setId(Long.valueOf(params.get("id").toString()));
        admin.setUsername((String) params.get("username"));
        admin.setRealName((String) params.get("realName"));
        admin.setPhone((String) params.get("phone"));
        admin.setStatus((Integer) params.get("status"));

        @SuppressWarnings("unchecked")
        List<Long> roleIds = (List<Long>) params.get("roleIds");

        adminService.updateAdmin(admin, roleIds);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        adminService.removeAdmin(id);
        return Result.success();
    }

    @PostMapping("/updatePassword")
    public Result<Void> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long adminId = getAdminIdFromRequest(request);
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        adminService.updatePassword(adminId, oldPassword, newPassword);
        return Result.success();
    }

    private Long getAdminIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtil.getUserId(token);
        }
        return null;
    }
}
