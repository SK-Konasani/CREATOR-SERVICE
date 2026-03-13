package com.revconnect.creatorservice.repository;

import com.revconnect.creatorservice.model.StoryViewEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StoryViewEventRepository extends JpaRepository<StoryViewEvent, Long> {
    // Basic counts; we would likely need more complex queries for the Dashboard 
    // depending on what metrics are passed back from the social-service.
    long countByStoryId(Long storyId);
}
