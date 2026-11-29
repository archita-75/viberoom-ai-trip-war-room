package com.airbnb.backend.repository;

import com.airbnb.backend.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {
    Optional<Trip> findByInviteCode(String inviteCode);
    List<Trip> findByCreatedById(Long userId);
}