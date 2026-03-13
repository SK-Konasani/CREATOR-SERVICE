package com.revconnect.creatorservice.service;

import com.revconnect.creatorservice.client.PostClient;
import com.revconnect.creatorservice.client.UserClient;
import com.revconnect.creatorservice.enums.Handlers;
import com.revconnect.creatorservice.model.PostViewEvent;
import com.revconnect.creatorservice.model.StoryViewEvent;
import com.revconnect.creatorservice.repository.PostViewEventRepository;
import com.revconnect.creatorservice.repository.StoryViewEventRepository;
import com.revconnect.creatorservice.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CreatorAnalyticsService {

    private final PostViewEventRepository postViewEventRepository;
    private final StoryViewEventRepository storyViewEventRepository;
    private final UserClient userClient;
    private final PostClient postClient;

    public CreatorAnalyticsService(PostViewEventRepository postViewEventRepository,
                                   StoryViewEventRepository storyViewEventRepository,
                                   UserClient userClient,
                                   PostClient postClient) {
        this.postViewEventRepository = postViewEventRepository;
        this.storyViewEventRepository = storyViewEventRepository;
        this.userClient = userClient;
        this.postClient = postClient;
    }

    private UserPrincipal getCreatorUser() {
        UserPrincipal user = com.revconnect.creatorservice.util.AuthUtil.getLoggedInUser();
        if (user == null) {
            throw new RuntimeException("Not authenticated");
        }
        if (!Handlers.CREATER.name().equals(user.getRole())) {
            throw new RuntimeException("Only creator accounts can access creator analytics");
        }
        return user;
    }

    public Map<String, Object> getDashboard() {
        UserPrincipal creator = getCreatorUser();
        
        // In a true microservice world, we ask post-service for this user's posts
        List<Object> posts = new ArrayList<>();
        try {
            posts = postClient.getPostsByUserId(creator.getId());
        } catch (Exception e) {
            System.err.println("Failed to fetch posts for analytics: " + e.getMessage());
        }

        // Normally we would map these dynamic objects back to real Post definitions, 
        // or the Feign client would return a PostMetricsDTO object.
        // For demonstration, we'll keep the response structure intact with stubbed values for cross-service data
        List<Map<String, Object>> postMetrics = new ArrayList<>();
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("creatorId", creator.getId());
        response.put("postLevelMetrics", postMetrics);
        
        // Placeholder for Follower Demographics (Requires SocialService integration)
        response.put("followerDemographics", buildPlaceholderFollowerDemographics());
        
        // Placeholder for Best Time To Post (Requires PostService & Interaction Data)
        response.put("bestTimeToPost", Map.of("label", "Not enough cross-service data yet"));
        
        // Placeholder for Follower Growth (Requires SocialService Time-Series Data)
        response.put("followerGrowth", Map.of("windowDays", 30, "growth", 0));
        
        response.put("storyMetrics", buildStoryMetrics(creator.getId()));
        response.put("reelMetrics", Map.of("totalReels", 0, "completionRate", 0.0));
        
        return response;
    }

    public Map<String, Object> recordPostView(Long postId, Double watchSeconds, Boolean completed) {
        UserPrincipal viewer = com.revconnect.creatorservice.util.AuthUtil.getLoggedInUser();
        if (viewer == null) throw new RuntimeException("Not authenticated");

        // Assuming basic validation is done. In a real scenario, we might verify 
        // via PostClient that the Post exists before tracking it.

        PostViewEvent event = new PostViewEvent();
        event.setPostId(postId);
        event.setViewerId(viewer.getId());
        event.setWatchSeconds(normalizeWatchSeconds(watchSeconds));
        event.setCompleted(completed != null && completed);
        postViewEventRepository.save(event);

        return Map.of("message", "Post view tracked");
    }

    public Map<String, Object> recordStoryView(Long storyId, Boolean tapThrough) {
        UserPrincipal viewer = com.revconnect.creatorservice.util.AuthUtil.getLoggedInUser();
        if (viewer == null) throw new RuntimeException("Not authenticated");

        StoryViewEvent event = new StoryViewEvent();
        event.setStoryId(storyId);
        event.setViewerId(viewer.getId());
        event.setTapThrough(tapThrough != null && tapThrough);
        storyViewEventRepository.save(event);

        return Map.of("message", "Story view tracked");
    }

    private Map<String, Object> buildStoryMetrics(Long creatorId) {
        // Here we'd need to gather ALL stories for a creator (via PostClient/StoryClient), 
        // and sum their views. For now, we perform a basic placeholder summary.
        long storyViews = storyViewEventRepository.count();
        double tapThroughRate = 0.0;

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("views", storyViews);
        response.put("tapThroughRate", tapThroughRate);
        return response;
    }

    private Map<String, Object> buildPlaceholderFollowerDemographics() {
        Map<String, Long> ageBuckets = new LinkedHashMap<>();
        ageBuckets.put("13-17", 0L);
        ageBuckets.put("18-24", 0L);
        ageBuckets.put("25-34", 0L);
        ageBuckets.put("35-44", 0L);
        ageBuckets.put("45+", 0L);
        ageBuckets.put("Unknown", 0L);

        Map<String, Object> demographics = new LinkedHashMap<>();
        demographics.put("totalFollowers", 0);
        demographics.put("age", ageBuckets);
        demographics.put("gender", new LinkedHashMap<>());
        demographics.put("topLocations", new ArrayList<>());
        return demographics;
    }

    private double normalizeWatchSeconds(Double watchSeconds) {
        if (watchSeconds == null || watchSeconds < 0) return 0.0;
        if (watchSeconds > 7200) return 7200;
        return watchSeconds;
    }
}
