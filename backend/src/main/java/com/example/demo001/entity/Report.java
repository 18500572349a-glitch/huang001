package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("report")
@Data
public class Report {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long reportUserId;
    private Integer targetType;
    private Long targetId;
    private String reason;
    private String detail;
    private Integer status;
    private String handleNote;
    private Long adminId;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
