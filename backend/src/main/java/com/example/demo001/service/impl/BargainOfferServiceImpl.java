package com.example.demo001.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo001.entity.BargainOffer;
import com.example.demo001.entity.Product;
import com.example.demo001.entity.User;
import com.example.demo001.mapper.BargainOfferMapper;
import com.example.demo001.mapper.ProductMapper;
import com.example.demo001.mapper.UserMapper;
import com.example.demo001.service.BargainOfferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BargainOfferServiceImpl implements BargainOfferService {

    @Autowired
    private BargainOfferMapper bargainOfferMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public BargainOffer createOffer(BargainOffer offer) {
        offer.setCreateTime(LocalDateTime.now());
        offer.setUpdateTime(LocalDateTime.now());
        bargainOfferMapper.insert(offer);
        return offer;
    }

    @Override
    public BargainOffer getById(Long id) {
        BargainOffer offer = bargainOfferMapper.selectById(id);
        if (offer != null) {
            fillDisplayInfo(List.of(offer));
        }
        return offer;
    }

    @Override
    public List<BargainOffer> getOffersForUser(Long userId) {
        List<BargainOffer> offers = bargainOfferMapper.selectList(new LambdaQueryWrapper<BargainOffer>()
                .and(wrapper -> wrapper.eq(BargainOffer::getBuyerId, userId).or().eq(BargainOffer::getSellerId, userId))
                .orderByDesc(BargainOffer::getCreateTime));
        fillDisplayInfo(offers);
        return offers;
    }

    @Override
    public boolean updateOfferStatus(Long id, Integer status, String sellerReply, Long orderId) {
        LambdaUpdateWrapper<BargainOffer> wrapper = new LambdaUpdateWrapper<BargainOffer>()
                .eq(BargainOffer::getId, id)
                .set(BargainOffer::getStatus, status)
                .set(BargainOffer::getSellerReply, sellerReply)
                .set(BargainOffer::getUpdateTime, LocalDateTime.now());
        if (orderId != null) {
            wrapper.set(BargainOffer::getOrderId, orderId);
        }
        return bargainOfferMapper.update(null, wrapper) > 0;
    }

    private void fillDisplayInfo(List<BargainOffer> offers) {
        offers.stream().filter(offer -> offer != null).forEach(offer -> {
            Product product = productMapper.selectById(offer.getProductId());
            if (product != null) {
                offer.setProductTitle(product.getTitle());
                offer.setProductImage(product.getImageUrl());
            }
            User buyer = userMapper.selectById(offer.getBuyerId());
            if (buyer != null) {
                offer.setBuyerName(buyer.getUsername());
            }
            User seller = userMapper.selectById(offer.getSellerId());
            if (seller != null) {
                offer.setSellerName(seller.getUsername());
            }
        });
    }
}
