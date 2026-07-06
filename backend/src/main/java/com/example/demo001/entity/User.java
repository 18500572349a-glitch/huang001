package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@TableName("user")
@Data
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String studentId;
    private String username;
    private String password;
    private String phone;
    private String avatar;
    private String college;
    private String dormitory;
    private String address;
    private Integer status;
    private LocalDateTime createTime;
}
