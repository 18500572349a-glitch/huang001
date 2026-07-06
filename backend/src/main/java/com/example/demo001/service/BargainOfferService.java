package com.example.demo001.service;

import com.example.demo001.entity.BargainOffer;

import java.util.List;

public interface BargainOfferService {

    BargainOffer createOffer(BargainOffer offer);

    BargainOffer getById(Long id);

    List<BargainOffer> getOffersForUser(Long userId);

    boolean updateOfferStatus(Long id, Integer status, String sellerReply, Long orderId);
}
