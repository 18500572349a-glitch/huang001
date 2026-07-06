package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo001.entity.Notification;
import com.example.demo001.mapper.NotificationMapper;
import com.example.demo001.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void notifyUser(Long userId, String type, String title, String content, Long relatedId) {
        if (userId == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setIsRead(0);
        notification.setCreateTime(LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    @Override
    public List<Notification> getNotifications(Long userId, int limit) {
        return notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreateTime)
                .last("LIMIT " + Math.max(1, limit)));
    }

    @Override
    public List<Notification> getNotifications(Long userId, String type, Integer read, int page, int size) {
        int offset = (Math.max(1, page) - 1) * Math.max(1, size);
        return notificationMapper.selectList(notificationQuery(userId, type, read)
                .orderByDesc(Notification::getCreateTime)
                .last("LIMIT " + Math.max(1, size) + " OFFSET " + offset));
    }

    @Override
    public long countNotifications(Long userId, String type, Integer read) {
        return notificationMapper.selectCount(notificationQuery(userId, type, read));
    }

    @Override
    public long countUnread(Long userId) {
        return notificationMapper.selectCount(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }

    @Override
    public boolean markAsRead(Long id, Long userId) {
        return notificationMapper.update(null, new LambdaUpdateWrapper<Notification>()
                .eq(Notification::getId, id)
                .eq(Notification::getUserId, userId)
                .set(Notification::getIsRead, 1)) > 0;
    }

    @Override
    public boolean markAllRead(Long userId) {
        return notificationMapper.update(null, new LambdaUpdateWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0)
                .set(Notification::getIsRead, 1)) > 0;
    }

    @Override
    public boolean deleteNotification(Long id, Long userId) {
        return notificationMapper.delete(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getId, id)
                .eq(Notification::getUserId, userId)) > 0;
    }

    private LambdaQueryWrapper<Notification> notificationQuery(Long userId, String type, Integer read) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<Notification>().eq(Notification::getUserId, userId);
        if (type != null && !type.trim().isEmpty()) {
            wrapper.eq(Notification::getType, type.trim());
        }
        if (read != null) {
            wrapper.eq(Notification::getIsRead, read);
        }
        return wrapper;
    }
}
