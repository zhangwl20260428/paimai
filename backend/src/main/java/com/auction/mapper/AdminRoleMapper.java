package com.auction.mapper;

import com.auction.entity.AdminRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AdminRoleMapper extends BaseMapper<AdminRole> {

    @Select("SELECT role_id FROM admin_role WHERE admin_id = #{adminId}")
    List<Long> selectRoleIdsByAdminId(@Param("adminId") Long adminId);
}
