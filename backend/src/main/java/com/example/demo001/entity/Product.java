package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("product")
@Data
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer categoryId;
    private Integer condition;
    private Integer tradeType;
    private String place;
    private Integer status;
    private Integer viewCount;
    private Long userId;
    private String imageUrl;
    private Integer favoriteCount;
    @TableField("hot_flag")
    private Boolean hotFlag;
    @TableField("recommend_flag")
    private Boolean recommendFlag;
    private LocalDateTime createTime;

    /** 页面展示用的卖家信息，数据库 product 表中没有这个字段。 */
    @TableField(exist = false)
    private User user;
}
