package com.airbnb.backend.controller;

import com.airbnb.backend.model.ChatMessage;
import com.airbnb.backend.model.Trip;
import com.airbnb.backend.model.User;
import com.airbnb.backend.repository.ChatMessageRepository;
import com.airbnb.backend.repository.TripRepository;
import com.airbnb.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatMessageRepository chatRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/trip/{tripId}/user/{userId}")
    public ResponseEntity<?> sendMessage(@PathVariable Long tripId, @PathVariable Long userId, @RequestBody Map<String, String> payload) {
        Trip trip = tripRepository.findById(tripId).orElse(null);
        User sender = userRepository.findById(userId).orElse(null);
        if (trip == null || sender == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Trip or User not found"));
        }
        ChatMessage msg = new ChatMessage();
        msg.setTrip(trip);
        msg.setSender(sender);
        msg.setContent(payload.get("content"));
        return ResponseEntity.ok(chatRepository.save(msg));
    }

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<ChatMessage>> getMessages(@PathVariable Long tripId) {
        return ResponseEntity.ok(chatRepository.findByTripIdOrderBySentAtAsc(tripId));
    }
}