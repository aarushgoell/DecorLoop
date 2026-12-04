package com.decorloop.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import com.decorloop.dto.CreateDecorKitRequest;
import com.decorloop.dto.DecorKitResponse;
import com.decorloop.entity.KitCategory;
import com.decorloop.exception.ResourceNotFoundException;

@Service
public class DecorKitService {

    private final List<DecorKitResponse> kits = new CopyOnWriteArrayList<>();

    private final AtomicLong idCounter = new AtomicLong(3);

    public DecorKitService() {

        kits.add(new DecorKitResponse(
                1L,
                "Birthday Balloon Arch Kit",
                KitCategory.BIRTHDAY,
                new BigDecimal("1200.00"),
                new BigDecimal("500.00"),
                "Jaipur"));
        kits.add(new DecorKitResponse(2L,
                "Anniversary Candlelight Backdrop",
                KitCategory.ANNIVERSARY,
                new BigDecimal("1500.00"),
                new BigDecimal("600.00"),
                "Delhi"));

    }

    public List<DecorKitResponse> getKits(String city, KitCategory category) {
        // return List.copyOf(kits);

        return kits.stream()
                .filter(kit -> city == null || city.isBlank() ||
                        kit.city().trim().equalsIgnoreCase(city.trim()))
                .filter(kit -> category == null || kit.category() == category)
                .toList();

    }

    public DecorKitResponse getKitById(Long id) {

        return kits.stream()
                .filter(kit -> kit.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Kit not found with id:" + id));
    }

    public DecorKitResponse createKit(CreateDecorKitRequest request) {

        Long id = idCounter.getAndIncrement();

        DecorKitResponse kit = new DecorKitResponse(
                id,
                request.title(),
                request.category(),
                request.pricePerDay(),
                request.securityDeposit(),
                request.city());

        kits.add(kit);
        return kit;

    }

}
