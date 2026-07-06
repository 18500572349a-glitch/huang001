package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.UserMapper;
import com.example.demo001.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    private static final int USER_ENABLED = 1;

    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean register(User user) {
        // 学号作为登录账号，注册前必须保证唯一。
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, user.getStudentId());
        if (userMapper.selectCount(wrapper) > 0) {
            return false;
        }

        user.setPassword(encryptPassword(user.getPassword()));
        user.setStatus(USER_ENABLED);
        user.setCreateTime(LocalDateTime.now());
        return userMapper.insert(user) > 0;
    }

    @Override
    public long countAll() {
        return userMapper.selectCount(null);
    }

    @Override
    public User login(String studentId, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, studentId)
                .eq(User::getStatus, USER_ENABLED);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            return null;
        }

        // 登录时使用和注册时相同的加密方式，然后比较密文。
        return encryptPassword(password).equals(user.getPassword()) ? user : null;
    }

    @Override
    public User getUserByStudentId(String studentId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, studentId);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public boolean resetPassword(String studentId, String phone, String newPassword) {
        User user = getUserByStudentId(studentId);
        if (user == null || user.getPhone() == null || !user.getPhone().equals(phone)) {
            return false;
        }

        user.setPassword(encryptPassword(newPassword));
        return userMapper.updateById(user) > 0;
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public boolean updateUser(User user) {
        return userMapper.updateById(user) > 0;
    }

    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
    }
}
