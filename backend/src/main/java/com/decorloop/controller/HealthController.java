package com.decorloop.controller;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/api/v1/health")
public class HealthController {
    
    @GetMapping 
    public ResponseEntity< Map<String, Object> > checkHealth() {
        Map<String, Object> response = Map.of(
            "status", "UP",
            "service", "DecorLoop Backend",
            "timestamp", Instant.now().toString()
        );
        return ResponseEntity.ok(response);
    }

}
