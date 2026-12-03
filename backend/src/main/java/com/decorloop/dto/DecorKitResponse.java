package com.decorloop.dto;

import java.math.BigDecimal;

import com.decorloop.entity.KitCategory;

public record DecorKitResponse(
        
        Long id,
        String title,
        KitCategory category,
        BigDecimal pricePerDay,
        BigDecimal securityDeposit,
        String city) {

}
