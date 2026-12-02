package com.decorloop.dto;

import java.math.BigDecimal;

public record DecorKitResponse(

        Long id,
        String title,
        String category,
        BigDecimal pricePerDay,
        BigDecimal securityDeposit,
        String city) {

}
