package com.revconnect.creatorservice.repository;

import com.revconnect.creatorservice.model.PostViewEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PostViewEventRepository extends JpaRepository<PostViewEvent, Long> {
    
    long countByPostId(Long postId);

    @Query("SELECT COUNT(DISTINCT e.viewerId) FROM PostViewEvent e WHERE e.postId = :postId")
    long countDistinctViewersByPostId(Long postId);

    long countByPostIdAndCompletedTrue(Long postId);

    @Query("SELECT COALESCE(SUM(e.watchSeconds), 0) FROM PostViewEvent e WHERE e.postId = :postId")
    Double sumWatchSecondsByPostId(Long postId);
}
