package com.airbnb.backend.controller;

import com.airbnb.backend.model.Trip;
import com.airbnb.backend.model.TripMember;
import com.airbnb.backend.service.TripService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    @Autowired
    private TripService tripService;

    @PostMapping("/create/{userId}")
    public ResponseEntity<?> createTrip(@PathVariable Long userId, @RequestBody Trip trip) {
        try {
            return ResponseEntity.ok(tripService.createTrip(trip, userId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/join/{inviteCode}/user/{userId}")
    public ResponseEntity<?> joinTrip(@PathVariable String inviteCode, @PathVariable Long userId) {
        try {
            TripMember member = tripService.joinTrip(inviteCode, userId);
            return ResponseEntity.ok(member);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{tripId}/members")
    public ResponseEntity<List<TripMember>> getMembers(@PathVariable Long tripId) {
        return ResponseEntity.ok(tripService.getTripMembers(tripId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Trip>> getUserTrips(@PathVariable Long userId) {
        return ResponseEntity.ok(tripService.getUserTrips(userId));
    }
}