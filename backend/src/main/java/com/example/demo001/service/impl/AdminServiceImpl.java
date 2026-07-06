package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo001.entity.Admin;
import com.example.demo001.mapper.AdminMapper;
import com.example.demo001.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
public class AdminServiceImpl implements AdminService {

    private static final int ADMIN_ENABLED = 1;

    @Autowired
    private AdminMapper adminMapper;

    @Override
    public Admin login(String username, String password) {
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, username)
                .eq(Admin::getStatus, ADMIN_ENABLED);
        Admin admin = adminMapper.selectOne(wrapper);
        if (admin == null) {
            return null;
        }

        // 管理员密码和普通用户一样，使用 MD5 密文比对。
        String encryptedPwd = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        return encryptedPwd.equals(admin.getPassword()) ? admin : null;
    }

    @Override
    public boolean updateLastLoginTime(Long adminId) {
        return adminMapper.update(null,
                new LambdaUpdateWrapper<Admin>()
                        .eq(Admin::getId, adminId)
                        .set(Admin::getLastLoginTime, LocalDateTime.now())
        ) > 0;
    }
}
