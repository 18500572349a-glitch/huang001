package com.example.demo001.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConversationVO {
    private Long otherUserId;
    private String otherUserName;
    private String lastMessage;
    private LocalDateTime lastTime;
    private Long unreadCount;
    private Long productId;
    private String otherUserAvatar;

    private String productTitle;
}
