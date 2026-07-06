package com.example.demo001.service;

import com.example.demo001.entity.User;

public interface UserService {

    /**
     * 用户注册
     * @param user 用户信息
     * @return true-注册成功，false-学号已存在
     */
    boolean register(User user);

    /**
     * 用户登录
     * @param studentId 学号
     * @param password 明文密码
     * @return 登录成功返回User对象，失败返回null
     */
    User login(String studentId, String password);
    User getUserByStudentId(String studentId);
    boolean resetPassword(String studentId, String phone, String newPassword);
    User getUserById(Long id);
    boolean updateUser(User user);
    long countAll();

}
