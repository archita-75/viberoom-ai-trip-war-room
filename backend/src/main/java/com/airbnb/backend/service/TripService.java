package com.airbnb.backend.service;

import com.airbnb.backend.model.Trip;
import com.airbnb.backend.model.TripMember;
import com.airbnb.backend.model.User;
import com.airbnb.backend.repository.TripMemberRepository;
import com.airbnb.backend.repository.TripRepository;
import com.airbnb.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripMemberRepository tripMemberRepository;

    public Trip createTrip(Trip trip, Long userId) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        trip.setCreatedBy(creator);
        String randomCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        trip.setInviteCode("WAR-" + randomCode);

        Trip savedTrip = tripRepository.save(trip);

        TripMember adminMember = new TripMember();
        adminMember.setTrip(savedTrip);
        adminMember.setUser(creator);
        adminMember.setRole("ADMIN");
        tripMemberRepository.save(adminMember);

        return savedTrip;
    }

    public TripMember joinTrip(String inviteCode, Long userId) {
        Trip trip = tripRepository.findByInviteCode(inviteCode.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Invalid invite code"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<TripMember> existing = tripMemberRepository.findByTripIdAndUserId(trip.getId(), userId);
        if (existing.isPresent()) {
            return existing.get();
        }

        TripMember member = new TripMember();
        member.setTrip(trip);
        member.setUser(user);
        member.setRole("MEMBER");
        return tripMemberRepository.save(member);
    }

    public List<TripMember> getTripMembers(Long tripId) {
        return tripMemberRepository.findByTripId(tripId);
    }

    public List<Trip> getUserTrips(Long userId) {
        return tripRepository.findByCreatedById(userId);
    }
}