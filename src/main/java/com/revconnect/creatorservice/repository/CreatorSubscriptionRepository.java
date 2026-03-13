package com.revconnect.creatorservice.repository;

import com.revconnect.creatorservice.model.CreatorSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CreatorSubscriptionRepository extends JpaRepository<CreatorSubscription, Long> {

    Optional<CreatorSubscription> findByCreatorIdAndSubscriberId(Long creatorId, Long subscriberId);

    boolean existsByCreatorIdAndSubscriberIdAndStatus(Long creatorId, Long subscriberId, String status);

    List<CreatorSubscription> findBySubscriberIdAndStatus(Long subscriberId, String status);
    
    void deleteByCreatorIdOrSubscriberId(Long creatorId, Long subscriberId);
}
