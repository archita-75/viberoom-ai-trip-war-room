package com.airbnb.backend.controller;

import com.airbnb.backend.model.ItineraryItem;
import com.airbnb.backend.model.Trip;
import com.airbnb.backend.model.User;
import com.airbnb.backend.repository.ItineraryItemRepository;
import com.airbnb.backend.repository.TripRepository;
import com.airbnb.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/itinerary")
public class ItineraryController {

    @Autowired
    private ItineraryItemRepository itineraryRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/trip/{tripId}/user/{userId}")
    public ResponseEntity<?> addItem(@PathVariable Long tripId, @PathVariable Long userId, @RequestBody ItineraryItem item) {
        Trip trip = tripRepository.findById(tripId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);
        if (trip == null || user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Trip or User not found"));
        }
        item.setTrip(trip);
        item.setSuggestedBy(user);
        return ResponseEntity.ok(itineraryRepository.save(item));
    }

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<ItineraryItem>> getTripItems(@PathVariable Long tripId) {
        return ResponseEntity.ok(itineraryRepository.findByTripIdOrderByUpvotesDesc(tripId));
    }

    @PostMapping("/{itemId}/upvote")
    public ResponseEntity<?> upvoteItem(@PathVariable Long itemId) {
        return itineraryRepository.findById(itemId).map(item -> {
            item.setUpvotes(item.getUpvotes() + 1);
            return ResponseEntity.ok(itineraryRepository.save(item));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{itemId}/downvote")
    public ResponseEntity<?> downvoteItem(@PathVariable Long itemId) {
        return itineraryRepository.findById(itemId).map(item -> {
            if (item.getUpvotes() > 0) {
                item.setUpvotes(item.getUpvotes() - 1);
            }
            return ResponseEntity.ok(itineraryRepository.save(item));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{itemId}/finalize")
    public ResponseEntity<?> finalizeItem(@PathVariable Long itemId) {
        return itineraryRepository.findById(itemId).map(item -> {
            item.setStatus("FINALIZED");
            return ResponseEntity.ok(itineraryRepository.save(item));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @PostMapping("/{itemId}/unlock")
    public ResponseEntity<?> unlockItem(@PathVariable Long itemId) {
        return itineraryRepository.findById(itemId).map(item -> {
            item.setStatus("PROPOSED");
            return ResponseEntity.ok(itineraryRepository.save(item));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }
}