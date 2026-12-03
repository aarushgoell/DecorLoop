package com.decorloop.dto;

import java.math.BigDecimal;

import com.decorloop.entity.KitCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateDecorKitRequest(
    
    @NotBlank (message = "Title is required")
    String title, 

    @NotNull (message = "Category is required")
    KitCategory category, 

    @NotNull (message = "Price per day is required")
    @Positive (message = "Price per day must be positive")
    BigDecimal pricePerDay, 

    @NotNull (message = "Security deposit is required")
    @PositiveOrZero (message = "Security deposit must be positive or zero")
    BigDecimal securityDeposit, 

    @NotBlank (message = "City is required")
    String city 

) {}
