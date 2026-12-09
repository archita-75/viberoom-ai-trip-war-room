package com.airbnb.backend.controller;

import com.airbnb.backend.model.ItineraryItem;
import com.airbnb.backend.model.Trip;
import com.airbnb.backend.model.User;
import com.airbnb.backend.repository.ItineraryItemRepository;
import com.airbnb.backend.repository.TripRepository;
import com.airbnb.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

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

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();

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
        String engineUsed = "Budget-Tiered Heuristic Fallback Engine";

        // 1. Primary LLM Integration: Call Google Gemini API if API key is configured
        if (geminiApiKey != null && !geminiApiKey.isBlank()) {
            try {
                aiItems = callGeminiLlm(trip, user, dest, budget);
                if (!aiItems.isEmpty()) {
                    engineUsed = "Google Gemini LLM (gemini-2.5-flash)";
                }
            } catch (Exception e) {
                System.err.println("Gemini API fallback triggered: " + e.getMessage());
            }
        }

        // 2. Deterministic Smart Fallback: Tiered recommendations tailored to destination & budget
        if (aiItems.isEmpty()) {
            aiItems = generateBudgetTieredFallback(trip, user, dest, budget);
        }

        // Broadcast live update to all room members via WebSocket
        messagingTemplate.convertAndSend(
                "/topic/trip/" + tripId + "/updates",
                Map.of("type", "AI_ITINERARY_GENERATED", "engine", engineUsed)
        );

        return ResponseEntity.ok(aiItems);
    }

    private List<ItineraryItem> callGeminiLlm(Trip trip, User user, String dest, double budget) throws Exception {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + geminiApiKey;

        String prompt = String.format(
                "Create 3 travel recommendations (1 STAY, 1 ACTIVITY, 1 FOOD) for a group trip to %s from %s to %s with a total budget of INR %.0f. " +
                "Return ONLY a raw JSON array of 3 objects with keys: title, category (STAY|ACTIVITY|FOOD), estimatedCost (number), dayTag, notes. No markdown.",
                dest, trip.getStartDate(), trip.getEndDate(), budget
        );

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.postForEntity(url, new HttpEntity<>(requestBody, headers), String.class);

        List<ItineraryItem> generated = new ArrayList<>();
        JsonNode root = objectMapper.readTree(response.getBody());
        String rawText = root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
        rawText = rawText.replaceAll("```json", "").replaceAll("```", "").trim();

        JsonNode itemsArray = objectMapper.readTree(rawText);
        for (JsonNode node : itemsArray) {
            ItineraryItem item = new ItineraryItem();
            item.setTrip(trip);
            item.setSuggestedBy(user);
            item.setTitle("AI Pick: " + node.path("title").asText());
            item.setCategory(node.path("category").asText("ACTIVITY"));
            item.setEstimatedCost(node.path("estimatedCost").asDouble(Math.round(budget * 0.15)));
            item.setDayTag(node.path("dayTag").asText("Day 1"));
            item.setNotes(node.path("notes").asText("Curated by Gemini AI"));
            generated.add(itineraryRepository.save(item));
        }
        return generated;
    }

    private List<ItineraryItem> generateBudgetTieredFallback(Trip trip, User user, String dest, double budget) {
        List<ItineraryItem> fallbackItems = new ArrayList<>();
        boolean isLuxury = budget >= 40000;

        ItineraryItem stay = new ItineraryItem();
        stay.setTrip(trip);
        stay.setSuggestedBy(user);
        stay.setTitle(isLuxury ? "AI Pick: Private Pool Villa in " + dest : "AI Pick: Boutique Group Stay in " + dest);
        stay.setCategory("STAY");
        stay.setEstimatedCost((double) Math.round(budget * 0.40));
        stay.setDayTag("Day 1-3");
        stay.setNotes(isLuxury ? "4.9★ Superhost • Private Pool & Wi-Fi" : "4.8★ Top-rated • Central location for groups");
        fallbackItems.add(itineraryRepository.save(stay));

        ItineraryItem activity = new ItineraryItem();
        activity.setTrip(trip);
        activity.setSuggestedBy(user);
        activity.setTitle("AI Pick: Guided Sunset & Adventure Tour in " + dest);
        activity.setCategory("ACTIVITY");
        activity.setEstimatedCost((double) Math.round(budget * 0.15));
        activity.setDayTag("Day 2");
        activity.setNotes("Curated group experience with local guide");
        fallbackItems.add(itineraryRepository.save(activity));

        ItineraryItem food = new ItineraryItem();
        food.setTrip(trip);
        food.setSuggestedBy(user);
        food.setTitle("AI Pick: Signature Local Tasting Dinner in " + dest);
        food.setCategory("FOOD");
        food.setEstimatedCost((double) Math.round(budget * 0.10));
        food.setDayTag("Day 1");
        food.setNotes("Authentic regional menu & group seating");
        fallbackItems.add(itineraryRepository.save(food));

        return fallbackItems;
    }
}