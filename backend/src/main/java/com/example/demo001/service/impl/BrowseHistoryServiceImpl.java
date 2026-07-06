package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo001.entity.BrowseHistory;
import com.example.demo001.mapper.BrowseHistoryMapper;
import com.example.demo001.service.BrowseHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BrowseHistoryServiceImpl implements BrowseHistoryService {

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    @Override
    public void saveHistory(Long userId, Long productId) {
        BrowseHistory existing = browseHistoryMapper.selectOne(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId)
                .eq(BrowseHistory::getProductId, productId)
                .last("LIMIT 1"));
        if (existing != null) {
            browseHistoryMapper.update(null, new LambdaUpdateWrapper<BrowseHistory>()
                    .eq(BrowseHistory::getId, existing.getId())
                    .set(BrowseHistory::getCreateTime, LocalDateTime.now()));
            return;
        }

        BrowseHistory history = new BrowseHistory();
        history.setUserId(userId);
        history.setProductId(productId);
        history.setCreateTime(LocalDateTime.now());
        browseHistoryMapper.insert(history);
    }

    @Override
    public List<BrowseHistory> getRecent(Long userId, int limit) {
        return browseHistoryMapper.selectList(new LambdaQueryWrapper<BrowseHistory>()
                .eq(BrowseHistory::getUserId, userId)
                .orderByDesc(BrowseHistory::getCreateTime)
                .last("LIMIT " + Math.max(1, limit)));
    }
}
