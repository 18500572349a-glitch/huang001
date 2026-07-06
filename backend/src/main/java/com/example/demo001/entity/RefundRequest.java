package com.example.demo001.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("refund_request")
@Data
public class RefundRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long productId;
    private Long buyerId;
    private Long sellerId;
    private Long applicantId;
    /** refund 或 dispute。 */
    private String type;
    private String reason;
    private String detail;
    /** 0-待处理，1-同意，2-拒绝，3-管理员已处理，4-已取消。 */
    private Integer status;
    private String handleNote;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String productTitle;
    @TableField(exist = false)
    private String buyerName;
    @TableField(exist = false)
    private String sellerName;
    @TableField(exist = false)
    private String applicantName;
}
