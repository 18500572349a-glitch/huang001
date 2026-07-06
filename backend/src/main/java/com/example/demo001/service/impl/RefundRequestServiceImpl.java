package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.RefundRequest;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.mapper.RefundRequestMapper;
import com.example.demo001.mapper.UserMapper;
import com.example.demo001.service.RefundRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundRequestServiceImpl implements RefundRequestService {

    @Autowired
    private RefundRequestMapper refundRequestMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public RefundRequest createRequest(RefundRequest request) {
        request.setCreateTime(LocalDateTime.now());
        request.setUpdateTime(LocalDateTime.now());
        refundRequestMapper.insert(request);
        return request;
    }

    @Override
    public RefundRequest getById(Long id) {
        RefundRequest request = refundRequestMapper.selectById(id);
        if (request != null) {
            fillDisplayInfo(List.of(request));
        }
        return request;
    }

    @Override
    public List<RefundRequest> getRequestsForUser(Long userId) {
        List<RefundRequest> requests = refundRequestMapper.selectList(new LambdaQueryWrapper<RefundRequest>()
                .and(wrapper -> wrapper.eq(RefundRequest::getBuyerId, userId)
                        .or().eq(RefundRequest::getSellerId, userId)
                        .or().eq(RefundRequest::getApplicantId, userId))
                .orderByDesc(RefundRequest::getCreateTime));
        fillDisplayInfo(requests);
        return requests;
    }

    @Override
    public Page<RefundRequest> getRequests(Integer status, int page, int size) {
        LambdaQueryWrapper<RefundRequest> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(RefundRequest::getStatus, status);
        }
        wrapper.orderByDesc(RefundRequest::getCreateTime);
        Page<RefundRequest> result = refundRequestMapper.selectPage(new Page<>(page, size), wrapper);
        fillDisplayInfo(result.getRecords());
        return result;
    }

    @Override
    public boolean updateStatus(Long id, Integer status, String handleNote) {
        return refundRequestMapper.update(null, new LambdaUpdateWrapper<RefundRequest>()
                .eq(RefundRequest::getId, id)
                .set(RefundRequest::getStatus, status)
                .set(RefundRequest::getHandleNote, handleNote)
                .set(RefundRequest::getUpdateTime, LocalDateTime.now())) > 0;
    }

    @Override
    public long countByStatus(Integer status) {
        return refundRequestMapper.selectCount(new LambdaQueryWrapper<RefundRequest>()
                .eq(RefundRequest::getStatus, status));
    }

    private void fillDisplayInfo(List<RefundRequest> requests) {
        requests.stream().filter(request -> request != null).forEach(request -> {
            Product product = productMapper.selectById(request.getProductId());
            if (product != null) {
                request.setProductTitle(product.getTitle());
            }
            User buyer = userMapper.selectById(request.getBuyerId());
            if (buyer != null) {
                request.setBuyerName(buyer.getUsername());
            }
            User seller = userMapper.selectById(request.getSellerId());
            if (seller != null) {
                request.setSellerName(seller.getUsername());
            }
            User applicant = userMapper.selectById(request.getApplicantId());
            if (applicant != null) {
                request.setApplicantName(applicant.getUsername());
            }
        });
    }
}
