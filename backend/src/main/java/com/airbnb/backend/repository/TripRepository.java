package com.airbnb.backend.repository;

import com.airbnb.backend.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {
    Optional<Trip> findByInviteCode(String inviteCode);
    List<Trip> findByCreatedById(Long userId);

    @Query("select distinct t from Trip t join TripMember tm on tm.trip = t where tm.user.id = :userId order by t.createdAt desc")
    List<Trip> findTripsForUser(@Param("userId") Long userId);
}
