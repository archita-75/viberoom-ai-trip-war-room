package com.airbnb.backend.controller;

import com.airbnb.backend.model.Expense;
import com.airbnb.backend.model.Trip;
import com.airbnb.backend.model.User;
import com.airbnb.backend.repository.ExpenseRepository;
import com.airbnb.backend.repository.TripMemberRepository;
import com.airbnb.backend.repository.TripRepository;
import com.airbnb.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TripMemberRepository memberRepository;

    @PostMapping("/trip/{tripId}/user/{userId}")
    public ResponseEntity<?> addExpense(@PathVariable Long tripId, @PathVariable Long userId, @RequestBody Expense expense) {
        Trip trip = tripRepository.findById(tripId).orElse(null);
        User payer = userRepository.findById(userId).orElse(null);
        if (trip == null || payer == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Trip or User not found"));
        }
        expense.setTrip(trip);
        expense.setPaidBy(payer);
        return ResponseEntity.ok(expenseRepository.save(expense));
    }

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<?> getTripExpenses(@PathVariable Long tripId) {
        List<Expense> expenses = expenseRepository.findByTripIdOrderByCreatedAtDesc(tripId);
        double totalSpent = expenses.stream().mapToDouble(Expense::getAmount).sum();
        int memberCount = Math.max(1, memberRepository.findByTripId(tripId).size());
        double perPersonShare = Math.round((totalSpent / memberCount) * 100.0) / 100.0;

        return ResponseEntity.ok(Map.of(
            "expenses", expenses,
            "totalSpent", totalSpent,
            "memberCount", memberCount,
            "perPersonShare", perPersonShare
        ));
    }
}