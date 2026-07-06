package com.example.demo001.service;

import com.example.demo001.vo.ConversationVO;
import com.example.demo001.entity.Message;
import java.util.List;

public interface MessageService {
    List<Message> getMessagesForUser(Long userId);
    boolean sendMessage(Message message);
    boolean markAsRead(Long messageId);
    List<ConversationVO> getConversations(Long userId);
    // 获取与某用户的聊天记录
    List<Message> getMessagesBetween(Long userId1, Long userId2, Long productId);
    // 发送消息
    // 标记消息为已读（按对话标记）
    void markConversationRead(Long userId, Long otherUserId);
    // 获取未读消息总数
    long countUnread(Long userId);
}