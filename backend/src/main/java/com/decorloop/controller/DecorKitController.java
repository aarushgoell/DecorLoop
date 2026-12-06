package com.decorloop.controller;

import org.springframework.web.bind.annotation.RestController;

import com.decorloop.dto.CreateDecorKitRequest;
import com.decorloop.dto.DecorKitResponse;
import com.decorloop.dto.UpdateDecorKitRequest;
import com.decorloop.entity.KitCategory;
import com.decorloop.service.DecorKitService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/kits")
public class DecorKitController {

    private final DecorKitService decorKitService;

    DecorKitController(DecorKitService decorKitService) {
        this.decorKitService = decorKitService;
    }

    @GetMapping
    public ResponseEntity<List<DecorKitResponse>> getKits(@RequestParam(required = false) String city,
            @RequestParam(required = false) KitCategory category) {
        return ResponseEntity.status(HttpStatus.OK).body(decorKitService.getKits(city, category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DecorKitResponse> getKitById(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(decorKitService.getKitById(id));
    }

    @PostMapping
    public ResponseEntity<DecorKitResponse> createKit(@Valid @RequestBody CreateDecorKitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(decorKitService.createKit(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DecorKitResponse> updateKit(@PathVariable Long id,
            @Valid @RequestBody UpdateDecorKitRequest request) {

        return ResponseEntity.status(HttpStatus.OK).body(decorKitService.updateKit(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteKit(@PathVariable Long id) {

        decorKitService.deleteKit(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
