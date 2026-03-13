package com.revconnect.creatorservice.dto;

import com.revconnect.creatorservice.model.CreatorProfile;

import java.util.List;

public class CreatorPostDTO {
    private CreatorProfile creatorProfile;
    // For now, representing posts generically as Objects.
    // In a fully strictly typed system, we would create a PostResponseDTO.
    private List<Object> posts;

    public CreatorPostDTO() {}

    public CreatorPostDTO(CreatorProfile creatorProfile, List<Object> posts) {
        this.creatorProfile = creatorProfile;
        this.posts = posts;
    }

    public CreatorProfile getCreatorProfile() { return creatorProfile; }
    public void setCreatorProfile(CreatorProfile creatorProfile) { this.creatorProfile = creatorProfile; }
    public List<Object> getPosts() { return posts; }
    public void setPosts(List<Object> posts) { this.posts = posts; }
}
