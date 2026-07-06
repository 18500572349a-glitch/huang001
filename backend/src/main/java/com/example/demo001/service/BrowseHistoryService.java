package com.example.demo001.service;

import com.example.demo001.entity.BrowseHistory;

import java.util.List;

public interface BrowseHistoryService {

    void saveHistory(Long userId, Long productId);

    List<BrowseHistory> getRecent(Long userId, int limit);
}
