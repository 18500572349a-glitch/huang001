package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("cart")
@Data
public class Cart {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private LocalDateTime createTime;

    /** 以下字段只用于页面展示，不保存到数据库。 */
    @TableField(exist = false)
    private String productTitle;

    @TableField(exist = false)
    private String productPlace;

    @TableField(exist = false)
    private String productImage;

    @TableField(exist = false)
    private BigDecimal price;
}
