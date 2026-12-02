package com.decorloop.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateDecorKitRequest(
    
    @NotBlank (message = "Title is required")
    String title, 

    @NotBlank (message = "Category is required")
    String category, 

    @NotNull (message = "Price per day is required")
    @Positive (message = "Price per day must be positive")
    BigDecimal pricePerDay, 

    @NotNull (message = "Security deposit is required")
    @PositiveOrZero (message = "Security deposit must be positive or zero")
    BigDecimal securityDeposit, 

    @NotBlank (message = "City is required")
    String city 

) {}
