package com.revconnect.creatorservice.controller;

import com.revconnect.creatorservice.service.CreatorSubscriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/creator/subscriptions")
public class CreatorSubscriptionController {

    private final CreatorSubscriptionService creatorSubscriptionService;

    public CreatorSubscriptionController(CreatorSubscriptionService creatorSubscriptionService) {
        this.creatorSubscriptionService = creatorSubscriptionService;
    }

    @PostMapping("/{creatorId}")
    public ResponseEntity<?> subscribe(@PathVariable Long creatorId) {
        try {
            return ResponseEntity.ok(creatorSubscriptionService.subscribeToCreator(creatorId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{creatorId}")
    public ResponseEntity<?> unsubscribe(@PathVariable Long creatorId) {
        try {
            return ResponseEntity.ok(creatorSubscriptionService.unsubscribeFromCreator(creatorId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{creatorId}/status")
    public ResponseEntity<?> status(@PathVariable Long creatorId) {
        try {
            return ResponseEntity.ok(creatorSubscriptionService.getSubscriptionStatus(creatorId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> mySubscriptions() {
        try {
            return ResponseEntity.ok(creatorSubscriptionService.getMySubscriptions());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
