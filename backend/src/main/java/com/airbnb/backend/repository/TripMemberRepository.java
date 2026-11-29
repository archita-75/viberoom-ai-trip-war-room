package com.airbnb.backend.repository;

import com.airbnb.backend.model.TripMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TripMemberRepository extends JpaRepository<TripMember, Long> {
    List<TripMember> findByTripId(Long tripId);
    List<TripMember> findByUserId(Long userId);
    Optional<TripMember> findByTripIdAndUserId(Long tripId, Long userId);
}