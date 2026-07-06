package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("bargain_offer")
@Data
public class BargainOffer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long buyerId;
    private Long sellerId;
    private BigDecimal amount;
    private String message;
    /** 0-待处理，1-已接受，2-已拒绝。 */
    private Integer status;
    private String sellerReply;
    private Long orderId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String productTitle;
    @TableField(exist = false)
    private String productImage;
    @TableField(exist = false)
    private String buyerName;
    @TableField(exist = false)
    private String sellerName;
}
