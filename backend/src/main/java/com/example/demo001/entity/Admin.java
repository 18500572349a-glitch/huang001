package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("admin")
@Data
public class Admin {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    /** 1-超级管理员，2-普通管理员。 */
    private Integer role;
    /** 1-启用，0-禁用。 */
    private Integer status;
    private String avatar;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}
