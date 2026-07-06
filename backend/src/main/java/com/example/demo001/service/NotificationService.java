package com.example.demo001.service;

import com.example.demo001.entity.Notification;

import java.util.List;

public interface NotificationService {

    void notifyUser(Long userId, String type, String title, String content, Long relatedId);

    List<Notification> getNotifications(Long userId, int limit);

    List<Notification> getNotifications(Long userId, String type, Integer read, int page, int size);

    long countNotifications(Long userId, String type, Integer read);

    long countUnread(Long userId);

    boolean markAsRead(Long id, Long userId);

    boolean markAllRead(Long userId);

    boolean deleteNotification(Long id, Long userId);
}
