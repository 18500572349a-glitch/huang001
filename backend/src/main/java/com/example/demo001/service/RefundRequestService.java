package com.example.demo001.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.entity.RefundRequest;

import java.util.List;

public interface RefundRequestService {

    RefundRequest createRequest(RefundRequest request);

    RefundRequest getById(Long id);

    List<RefundRequest> getRequestsForUser(Long userId);

    Page<RefundRequest> getRequests(Integer status, int page, int size);

    boolean updateStatus(Long id, Integer status, String handleNote);

    long countByStatus(Integer status);
}
