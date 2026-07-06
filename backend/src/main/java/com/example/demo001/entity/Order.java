package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("`order`")
@Data
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderSn;
    private Long productId;
    private Long buyerId;
    private Long sellerId;
    private BigDecimal amount;
    /** 0-待付款，1-待发货，2-待收货，3-已完成，4-已取消。 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 以下字段只用于页面展示，不保存到数据库。 */
    @TableField(exist = false)
    private String productTitle;

    @TableField(exist = false)
    private String productPlace;

    @TableField(exist = false)
    private String productImage;

    @TableField(exist = false)
    private String buyerName;

    @TableField(exist = false)
    private String sellerName;

    @TableField(exist = false)
    private Boolean reviewed;

    @TableField(exist = false)
    private Integer reviewRating;

    @TableField(exist = false)
    private String reviewContent;
}
