package com.revconnect.creatorservice.repository;

import com.revconnect.creatorservice.model.CreatorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreatorProfileRepository extends JpaRepository<CreatorProfile, Long> {
    CreatorProfile findByUserId(Long userId);
    List<CreatorProfile> findByNicheIgnoreCase(String niche);
}
