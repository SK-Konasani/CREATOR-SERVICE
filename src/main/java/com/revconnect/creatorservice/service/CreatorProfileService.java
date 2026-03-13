package com.revconnect.creatorservice.service;

import com.revconnect.creatorservice.client.PostClient;
import com.revconnect.creatorservice.client.UserClient;
import com.revconnect.creatorservice.dto.CreatorPostDTO;
import com.revconnect.creatorservice.dto.UserResponseDTO;
import com.revconnect.creatorservice.enums.Handlers;
import com.revconnect.creatorservice.model.CreatorProfile;
import com.revconnect.creatorservice.repository.CreatorProfileRepository;
import com.revconnect.creatorservice.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CreatorProfileService {

    private final CreatorProfileRepository creatorProfileRepository;
    private final UserClient userClient;
    private final PostClient postClient;

    public CreatorProfileService(CreatorProfileRepository creatorProfileRepository,
                                 UserClient userClient,
                                 PostClient postClient) {
        this.creatorProfileRepository = creatorProfileRepository;
        this.userClient = userClient;
        this.postClient = postClient;
    }

    private UserPrincipal getLoggedInUser() {
        return com.revconnect.creatorservice.util.AuthUtil.getLoggedInUser();
    }

    public CreatorProfile saveCreatorProfile(CreatorProfile profile) {
        UserPrincipal user = getLoggedInUser();

        if (user == null) throw new RuntimeException("User not found");

        if (!Handlers.CREATER.name().equals(user.getRole())) {
            throw new RuntimeException("Only CREATER role users can have a creator profile");
        }

        CreatorProfile existing = creatorProfileRepository.findByUserId(user.getId());
        if (existing != null) {
            existing.setDisplayName(profile.getDisplayName());
            existing.setBio(profile.getBio());
            existing.setNiche(profile.getNiche());
            existing.setCreatorCategoryLabel(profile.getCreatorCategoryLabel());
            existing.setProfileGridLayout(
                    profile.getProfileGridLayout() == null || profile.getProfileGridLayout().isBlank()
                            ? "CLASSIC"
                            : profile.getProfileGridLayout().trim().toUpperCase());
            existing.setLinkInBioLinks(sanitizeLinks(profile.getLinkInBioLinks()));
            return creatorProfileRepository.save(existing);
        }

        if (profile.getProfileGridLayout() == null || profile.getProfileGridLayout().isBlank()) {
            profile.setProfileGridLayout("CLASSIC");
        } else {
            profile.setProfileGridLayout(profile.getProfileGridLayout().trim().toUpperCase());
        }
        profile.setLinkInBioLinks(sanitizeLinks(profile.getLinkInBioLinks()));
        profile.setUserId(user.getId());
        return creatorProfileRepository.save(profile);
    }

    public CreatorProfile getMyCreatorProfile() {
        UserPrincipal user = getLoggedInUser();

        if (user == null) throw new RuntimeException("User not found");

        CreatorProfile profile = creatorProfileRepository.findByUserId(user.getId());

        if (profile == null) throw new RuntimeException("Creator profile not found. Please create one first.");
        
        profile.setUsername(user.getUsername());
        return profile;
    }

    public CreatorProfile getCreatorProfileByUserId(Long userId) {
        CreatorProfile profile = creatorProfileRepository.findByUserId(userId);

        if (profile == null) throw new RuntimeException("This user does not have a creator profile.");
        
        try {
            UserResponseDTO userDTO = userClient.getUserById(userId);
            if (userDTO != null) profile.setUsername(userDTO.getUsername());
        } catch (Exception ignored) {}

        return profile;
    }

    public CreatorPostDTO getCreatorWithPosts(Long userId) {
        CreatorProfile profile = getCreatorProfileByUserId(userId);

        List<Object> posts;
        try {
            posts = postClient.getPostsByUserId(userId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch posts from post-service", e);
        }

        return new CreatorPostDTO(profile, posts);
    }

    public List<CreatorProfile> searchByNiche(String niche) {
        List<CreatorProfile> results = creatorProfileRepository.findByNicheIgnoreCase(niche);

        if (results.isEmpty()) throw new RuntimeException("No creators found for niche: " + niche);

        return results.stream().map(this::populateUsername).toList();
    }

    public List<CreatorProfile> getAllCreators() {
        return creatorProfileRepository.findAll().stream().map(this::populateUsername).toList();
    }

    public String deleteCreatorProfile() {
        UserPrincipal user = getLoggedInUser();

        if (user == null) throw new RuntimeException("User not found");

        CreatorProfile profile = creatorProfileRepository.findByUserId(user.getId());

        if (profile == null) throw new RuntimeException("No creator profile found to delete.");

        creatorProfileRepository.delete(profile);
        return "Creator profile deleted successfully";
    }

    public String updateProfilePicture(String profilePicUrl) {
        UserPrincipal user = getLoggedInUser();

        if (user == null) throw new RuntimeException("User not found");

        CreatorProfile profile = creatorProfileRepository.findByUserId(user.getId());
        if (profile == null) throw new RuntimeException("Creator profile not found");

        profile.setProfilepicURL(profilePicUrl);
        creatorProfileRepository.save(profile);
        return "Profile picture updated";
    }

    public Map<String, Object> getMyVerifiedEligibility() {
        UserPrincipal user = getLoggedInUser();
        if (user == null) throw new RuntimeException("User not found");
        
        if (!Handlers.CREATER.name().equals(user.getRole())) {
            throw new RuntimeException("Only CREATER users can view creator eligibility");
        }

        CreatorProfile profile = creatorProfileRepository.findByUserId(user.getId());
        if (profile == null) throw new RuntimeException("Creator profile not found");

        // We would normally fetch follow/post counts via Feign to Social/Post services here.
        // For now, since the monolith aggregated this directly, we'll placeholder the calls.
        long followerCount = 150; // TODO: socialClient.getFollowerCount(user.getId());
        long postCount = 10;      // TODO: postClient.getPostCount(user.getId());
        
        boolean hasBio = profile.getBio() != null && !profile.getBio().isBlank();
        boolean hasProfilePhoto = profile.getProfilepicURL() != null && !profile.getProfilepicURL().isBlank();
        boolean hasCategory = profile.getCreatorCategoryLabel() != null && !profile.getCreatorCategoryLabel().isBlank();

        boolean eligible = followerCount >= 100 && postCount >= 5 && hasBio && hasProfilePhoto && hasCategory;

        Map<String, Object> criteria = new LinkedHashMap<>();
        criteria.put("minimumFollowers100", followerCount >= 100);
        criteria.put("minimumPosts5", postCount >= 5);
        criteria.put("hasBio", hasBio);
        criteria.put("hasProfilePhoto", hasProfilePhoto);
        criteria.put("hasCategoryLabel", hasCategory);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("eligible", eligible);
        response.put("followerCount", followerCount);
        response.put("postCount", postCount);
        response.put("criteria", criteria);
        response.put("message", eligible ? "Eligible for verified badge review." : "Complete missing criteria to become eligible.");
        return response;
    }

    private CreatorProfile populateUsername(CreatorProfile profile) {
        try {
            UserResponseDTO user = userClient.getUserById(profile.getUserId());
            if (user != null) profile.setUsername(user.getUsername());
        } catch (Exception ignored) {}
        return profile;
    }

    private List<String> sanitizeLinks(List<String> links) {
        if (links == null) return List.of();
        return links.stream()
                .map(link -> link == null ? "" : link.trim())
                .filter(link -> !link.isBlank())
                .limit(8)
                .toList();
    }
}
