package com.habittracker.service;

import com.habittracker.model.*;
import com.habittracker.repository.HabitLogRepository;
import com.habittracker.repository.HabitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class HabitService {

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;

    public HabitService(HabitRepository habitRepository, HabitLogRepository habitLogRepository) {
        this.habitRepository = habitRepository;
        this.habitLogRepository = habitLogRepository;
    }

    public List<Habit> getAllHabits() {
        return habitRepository.findAll();
    }

    public Optional<Habit> getHabitById(Long id) {
        return habitRepository.findById(id);
    }

    public Habit saveHabit(Habit habit) {
        return habitRepository.save(habit);
    }

    public void deleteHabit(Long id) {
        habitRepository.deleteById(id);
    }

    public List<Habit> searchHabits(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return habitRepository.findAll();
        }
        return habitRepository.searchByKeyword(keyword.trim());
    }

    public List<Habit> getHabitsByCategory(HabitCategory category) {
        return habitRepository.findByCategory(category);
    }

    public List<Habit> getHabitsByStatus(HabitStatus status) {
        return habitRepository.findByStatus(status);
    }

    public List<Habit> getBehindScheduleHabits() {
        return habitRepository.findBehindScheduleHabits();
    }

    public Habit incrementProgress(Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found: " + habitId));
        habit.setCurrentCount(habit.getCurrentCount() + 1);
        habit.setStreak(habit.getStreak() + 1);
        if (habit.getStreak() > habit.getBestStreak()) {
            habit.setBestStreak(habit.getStreak());
        }
        if (habit.getCurrentCount() >= habit.getTargetCount()) {
            habit.setStatus(HabitStatus.COMPLETED);
        }

        HabitLog log = new HabitLog();
        log.setHabit(habit);
        log.setLogDate(LocalDate.now());
        log.setCount(1);
        habitLogRepository.save(log);

        return habitRepository.save(habit);
    }

    public List<HabitLog> getHabitLogs(Long habitId) {
        return habitLogRepository.findByHabitIdOrderByLogDateDesc(habitId);
    }

    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();
        long total = habitRepository.count();
        long active = habitRepository.countByStatus(HabitStatus.ACTIVE);
        long completed = habitRepository.countByStatus(HabitStatus.COMPLETED);
        long paused = habitRepository.countByStatus(HabitStatus.PAUSED);
        long behindSchedule = habitRepository.findBehindScheduleHabits().size();

        summary.put("totalHabits", total);
        summary.put("activeHabits", active);
        summary.put("completedHabits", completed);
        summary.put("pausedHabits", paused);
        summary.put("behindSchedule", behindSchedule);
        summary.put("completionRate", total > 0 ? (completed * 100) / total : 0);
        return summary;
    }
}
