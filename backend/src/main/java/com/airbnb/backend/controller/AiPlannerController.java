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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiPlannerController {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItineraryItemRepository itineraryRepository;

    @PostMapping("/generate/{tripId}/user/{userId}")
    public ResponseEntity<?> generateAiPlan(@PathVariable Long tripId, @PathVariable Long userId) {
        Trip trip = tripRepository.findById(tripId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);
        if (trip == null || user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Trip or User not found"));
        }

        String dest = trip.getDestination();
        double budget = trip.getTotalBudget() != null ? trip.getTotalBudget() : 30000.0;

        List<ItineraryItem> aiItems = new ArrayList<>();

        ItineraryItem stay = new ItineraryItem();
        stay.setTrip(trip);
        stay.setSuggestedBy(user);
        stay.setTitle("AI Pick: Luxury Airbnb Villa in " + dest);
        stay.setCategory("STAY");
        stay.setEstimatedCost((double) Math.round(budget * 0.40));
        stay.setDayTag("Day 1-3");
        stay.setNotes("4.9★ Superhost • Pool & Wi-Fi • Best for groups");
        aiItems.add(itineraryRepository.save(stay));

        ItineraryItem activity = new ItineraryItem();
        activity.setTrip(trip);
        activity.setSuggestedBy(user);
        activity.setTitle("AI Pick: Sunset Cruise & Water Sports at " + dest);
        activity.setCategory("ACTIVITY");
        activity.setEstimatedCost((double) Math.round(budget * 0.15));
        activity.setDayTag("Day 2");
        activity.setNotes("Top-rated group adventure with photo package");
        aiItems.add(itineraryRepository.save(activity));

        ItineraryItem food = new ItineraryItem();
        food.setTrip(trip);
        food.setSuggestedBy(user);
        food.setTitle("AI Pick: Beachfront Cabana Dinner & Local Tasting");
        food.setCategory("FOOD");
        food.setEstimatedCost((double) Math.round(budget * 0.10));
        food.setDayTag("Day 1");
        food.setNotes("Authentic local cuisine with live music");
        aiItems.add(itineraryRepository.save(food));

        return ResponseEntity.ok(aiItems);
    }
}