package com.auction.service.impl;

import cn.hutool.core.util.StrUtil;
import com.auction.dto.PageQueryDTO;
import com.auction.entity.H5User;
import com.auction.mapper.H5UserMapper;
import com.auction.service.H5UserManageService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class H5UserManageServiceImpl extends ServiceImpl<H5UserMapper, H5User> implements H5UserManageService {

    @Override
    public Page<H5User> queryPage(PageQueryDTO queryDTO) {
        Page<H5User> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<H5User> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            wrapper.like(H5User::getRealName, queryDTO.getKeyword())
                    .or().like(H5User::getPhone, queryDTO.getKeyword());
        }

        if (queryDTO.getStatus() != null) {
            wrapper.eq(H5User::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByDesc(H5User::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        H5User user = this.getById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setStatus(status);
        this.updateById(user);

        log.info("更新H5用户状态: {} - {}", user.getRealName(), status);
    }
}
