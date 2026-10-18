package com.habittracker.controller;

import com.habittracker.model.Habit;
import com.habittracker.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/habits")
public class HabitApiController {

    private final HabitService habitService;

    public HabitApiController(HabitService habitService) {
        this.habitService = habitService;
    }

    @GetMapping
    public List<Habit> getAllHabits() {
        return habitService.getAllHabits();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Habit> getHabit(@PathVariable Long id) {
        return habitService.getHabitById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createHabit(@Valid @RequestBody Habit habit) {
        try {
            habitService.validateHabit(habit, true);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.ok(habitService.saveHabit(habit));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateHabit(@PathVariable Long id, @Valid @RequestBody Habit habit) {
        return habitService.getHabitById(id).map(existing -> {
            habit.setStartDate(existing.getStartDate());
            try {
                habitService.validateHabit(habit, false);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body((Object) Map.of("error", e.getMessage()));
            }
            habit.setId(id);
            habit.setCurrentCount(existing.getCurrentCount());
            habit.setStreak(existing.getStreak());
            habit.setBestStreak(existing.getBestStreak());
            return ResponseEntity.ok((Object) habitService.saveHabit(habit));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHabit(@PathVariable Long id) {
        habitService.deleteHabit(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/increment")
    public ResponseEntity<?> increment(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(habitService.incrementProgress(id));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/renew")
    public ResponseEntity<?> renew(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(habitService.renewHabit(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<?> resume(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(habitService.resumeHabit(id));
        } catch (IllegalStateException | RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return habitService.getDashboardSummary();
    }
}
