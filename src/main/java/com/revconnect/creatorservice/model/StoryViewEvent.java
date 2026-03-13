package com.revconnect.creatorservice.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "story_view_events")
public class StoryViewEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "story_id", nullable = false)
    private Long storyId;

    @Column(name = "viewer_id", nullable = false)
    private Long viewerId;

    @Column(nullable = false)
    private boolean tapThrough = false;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime timestamp;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getStoryId() { return storyId; }
    public void setStoryId(Long storyId) { this.storyId = storyId; }
    
    public Long getViewerId() { return viewerId; }
    public void setViewerId(Long viewerId) { this.viewerId = viewerId; }
    
    public boolean isTapThrough() { return tapThrough; }
    public void setTapThrough(boolean tapThrough) { this.tapThrough = tapThrough; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
}
