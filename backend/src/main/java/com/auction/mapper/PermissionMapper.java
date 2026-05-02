package com.auction.mapper;

import com.auction.entity.Permission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    @Select("<script>" +
            "SELECT DISTINCT p.* FROM permission p " +
            "INNER JOIN role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN admin_role ar ON rp.role_id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId} AND p.is_deleted = 0 " +
            "ORDER BY p.sort ASC" +
            "</script>")
    List<Permission> selectByAdminId(@Param("adminId") Long adminId);

    @Select("<script>" +
            "SELECT DISTINCT p.permission_code FROM permission p " +
            "INNER JOIN role_permission rp ON p.id = rp.permission_id " +
            "INNER JOIN admin_role ar ON rp.role_id = ar.role_id " +
            "WHERE ar.admin_id = #{adminId} AND p.is_deleted = 0" +
            "</script>")
    List<String> selectCodesByAdminId(@Param("adminId") Long adminId);
}
