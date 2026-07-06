package com.example.demo001.service;

import com.example.demo001.entity.Admin;

public interface AdminService {

    /**
     * 管理员登录
     */
    Admin login(String username, String password);

    /**
     * 更新最后登录时间
     */
    boolean updateLastLoginTime(Long adminId);
}