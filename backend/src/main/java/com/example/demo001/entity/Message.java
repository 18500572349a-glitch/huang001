package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("message")
@Data
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fromUserId;
    private Long toUserId;
    private Long productId;
    private String content;
    /** 0-未读，1-已读。 */
    private Integer isRead;
    private LocalDateTime createTime;

    /** 以下字段只用于页面展示，不保存到数据库。 */
    @TableField(exist = false)
    private String fromUserName;

    @TableField(exist = false)
    private String toUserName;

    @TableField(exist = false)
    private String productTitle;
}
