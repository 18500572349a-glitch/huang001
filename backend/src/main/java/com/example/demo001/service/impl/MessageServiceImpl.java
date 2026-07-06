package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo001.entity.Message;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.MessageMapper;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.mapper.UserMapper;
import com.example.demo001.service.MessageService;
import com.example.demo001.vo.ConversationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageServiceImpl implements MessageService {

    private static final int MESSAGE_UNREAD = 0;
    private static final int MESSAGE_READ = 1;

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;

    @Override
    public List<Message> getMessagesForUser(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getToUserId, userId)
                .or().eq(Message::getFromUserId, userId)
                .orderByDesc(Message::getCreateTime);
        List<Message> list = messageMapper.selectList(wrapper);

        // 补充发送者姓名和商品标题，方便页面展示。
        list.forEach(msg -> {
            User fromUser = userMapper.selectById(msg.getFromUserId());
            if (fromUser != null) {
                msg.setFromUserName(fromUser.getUsername());
            }
            if (msg.getProductId() != null) {
                Product product = productMapper.selectById(msg.getProductId());
                if (product != null) {
                    msg.setProductTitle(product.getTitle());
                }
            }
        });
        return list;
    }

    @Override
    public boolean markAsRead(Long messageId) {
        return messageMapper.update(null,
                new LambdaUpdateWrapper<Message>()
                        .eq(Message::getId, messageId)
                        .set(Message::getIsRead, MESSAGE_READ)
        ) > 0;
    }

    @Override
    public List<ConversationVO> getConversations(Long userId) {
        // 查询当前用户参与过的全部消息，再按对话人聚合成会话列表。
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Message::getFromUserId, userId).or().eq(Message::getToUserId, userId));
        List<Message> all = messageMapper.selectList(wrapper);
        if (all.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, ConversationVO> conversationMap = new HashMap<>();
        for (Message msg : all) {
            Long otherId = msg.getFromUserId().equals(userId) ? msg.getToUserId() : msg.getFromUserId();
            ConversationVO vo = conversationMap.computeIfAbsent(otherId, this::createConversation);

            if (msg.getToUserId().equals(userId) && msg.getIsRead() == MESSAGE_UNREAD) {
                vo.setUnreadCount(vo.getUnreadCount() == null ? 1 : vo.getUnreadCount() + 1);
            }

            if (vo.getLastTime() == null || msg.getCreateTime().isAfter(vo.getLastTime())) {
                fillLastMessage(vo, msg);
            }
        }

        List<ConversationVO> result = new ArrayList<>(conversationMap.values());
        result.sort((a, b) -> b.getLastTime().compareTo(a.getLastTime()));
        return result;
    }

    @Override
    public List<Message> getMessagesBetween(Long userId1, Long userId2, Long productId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Message::getFromUserId, userId1).eq(Message::getToUserId, userId2)
                .or().eq(Message::getFromUserId, userId2).eq(Message::getToUserId, userId1));
        if (productId != null) {
            wrapper.eq(Message::getProductId, productId);
        }
        wrapper.orderByAsc(Message::getCreateTime);
        return messageMapper.selectList(wrapper);
    }

    @Override
    public boolean sendMessage(Message message) {
        message.setCreateTime(LocalDateTime.now());
        message.setIsRead(MESSAGE_UNREAD);
        return messageMapper.insert(message) > 0;
    }

    @Override
    public void markConversationRead(Long userId, Long otherUserId) {
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getToUserId, userId)
                .eq(Message::getFromUserId, otherUserId)
                .eq(Message::getIsRead, MESSAGE_UNREAD)
                .set(Message::getIsRead, MESSAGE_READ);
        messageMapper.update(null, wrapper);
    }

    @Override
    public long countUnread(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getToUserId, userId)
                .eq(Message::getIsRead, MESSAGE_UNREAD);
        return messageMapper.selectCount(wrapper);
    }

    private ConversationVO createConversation(Long otherId) {
        ConversationVO vo = new ConversationVO();
        vo.setOtherUserId(otherId);

        User otherUser = userMapper.selectById(otherId);
        if (otherUser != null) {
            vo.setOtherUserName(otherUser.getUsername());
            vo.setOtherUserAvatar(otherUser.getAvatar());
        }
        return vo;
    }

    private void fillLastMessage(ConversationVO vo, Message msg) {
        vo.setLastMessage(msg.getContent());
        vo.setLastTime(msg.getCreateTime());
        vo.setProductId(msg.getProductId());

        if (msg.getProductId() != null) {
            Product product = productMapper.selectById(msg.getProductId());
            if (product != null) {
                vo.setProductTitle(product.getTitle());
            }
        }
    }
}
