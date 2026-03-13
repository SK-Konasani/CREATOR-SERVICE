package com.revconnect.creatorservice.service;

import com.revconnect.creatorservice.client.UserClient;
import com.revconnect.creatorservice.dto.UserResponseDTO;
import com.revconnect.creatorservice.enums.Handlers;
import com.revconnect.creatorservice.model.CreatorSubscription;
import com.revconnect.creatorservice.repository.CreatorSubscriptionRepository;
import com.revconnect.creatorservice.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CreatorSubscriptionService {

    private final CreatorSubscriptionRepository creatorSubscriptionRepository;
    private final UserClient userClient;

    public CreatorSubscriptionService(CreatorSubscriptionRepository creatorSubscriptionRepository,
                                      UserClient userClient) {
        this.creatorSubscriptionRepository = creatorSubscriptionRepository;
        this.userClient = userClient;
    }

    private UserPrincipal getLoggedInUser() {
        return com.revconnect.creatorservice.util.AuthUtil.getLoggedInUser();
    }

    public Map<String, Object> subscribeToCreator(Long creatorId) {
        UserPrincipal subscriber = getLoggedInUser();
        if (subscriber == null) throw new RuntimeException("Not authenticated");
        
        if (subscriber.getId().equals(creatorId)) {
            throw new RuntimeException("You cannot subscribe to yourself");
        }

        UserResponseDTO creator;
        try {
            creator = userClient.getUserById(creatorId);
        } catch (Exception e) {
            throw new RuntimeException("Creator not found", e);
        }

        if (creator.getRole() != Handlers.CREATER) {
            throw new RuntimeException("Subscriptions are available for creator profiles only");
        }

        CreatorSubscription subscription = creatorSubscriptionRepository
                .findByCreatorIdAndSubscriberId(creatorId, subscriber.getId())
                .orElseGet(CreatorSubscription::new);

        subscription.setCreatorId(creatorId);
        subscription.setSubscriberId(subscriber.getId());
        subscription.setStatus("ACTIVE");
        creatorSubscriptionRepository.save(subscription);

        return Map.of("message", "Subscribed successfully");
    }

    public Map<String, Object> unsubscribeFromCreator(Long creatorId) {
        UserPrincipal subscriber = getLoggedInUser();
        if (subscriber == null) throw new RuntimeException("Not authenticated");

        CreatorSubscription subscription = creatorSubscriptionRepository
                .findByCreatorIdAndSubscriberId(creatorId, subscriber.getId())
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        creatorSubscriptionRepository.delete(subscription);
        return Map.of("message", "Unsubscribed successfully");
    }

    public Map<String, Object> getSubscriptionStatus(Long creatorId) {
        UserPrincipal subscriber = getLoggedInUser();
        if (subscriber == null) throw new RuntimeException("Not authenticated");

        boolean subscribed = creatorSubscriptionRepository
                .existsByCreatorIdAndSubscriberIdAndStatus(creatorId, subscriber.getId(), "ACTIVE");

        return Map.of("subscribed", subscribed);
    }

    public List<Map<String, Object>> getMySubscriptions() {
        UserPrincipal user = getLoggedInUser();
        if (user == null) throw new RuntimeException("Not authenticated");

        return creatorSubscriptionRepository.findBySubscriberIdAndStatus(user.getId(), "ACTIVE")
                .stream()
                .map(subscription -> {
                    Map<String, Object> data = new LinkedHashMap<>();
                    data.put("creatorId", subscription.getCreatorId());
                    
                    // Fetch creator username via Feign
                    try {
                        UserResponseDTO creatorDTO = userClient.getUserById(subscription.getCreatorId());
                        if (creatorDTO != null) {
                            data.put("creatorUsername", creatorDTO.getUsername());
                        }
                    } catch (Exception e) {
                        data.put("creatorUsername", "Unknown");
                    }
                    data.put("createdAt", subscription.getCreatedAt());
                    return data;
                })
                .toList();
    }
}
