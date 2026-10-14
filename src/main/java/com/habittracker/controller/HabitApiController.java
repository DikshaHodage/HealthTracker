package com.habittracker.controller;

import com.habittracker.model.Habit;
import com.habittracker.service.HabitService;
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
    public Habit createHabit(@RequestBody Habit habit) {
        return habitService.saveHabit(habit);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Habit> updateHabit(@PathVariable Long id, @RequestBody Habit habit) {
        return habitService.getHabitById(id).map(existing -> {
            habit.setId(id);
            return ResponseEntity.ok(habitService.saveHabit(habit));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHabit(@PathVariable Long id) {
        habitService.deleteHabit(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/increment")
    public ResponseEntity<Habit> increment(@PathVariable Long id) {
        return ResponseEntity.ok(habitService.incrementProgress(id));
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return habitService.getDashboardSummary();
    }
}
