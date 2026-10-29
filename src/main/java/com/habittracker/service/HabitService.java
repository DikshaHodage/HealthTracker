package com.habittracker.service;

import com.habittracker.model.*;
import com.habittracker.repository.HabitLogRepository;
import com.habittracker.repository.HabitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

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

    public void validateHabit(Habit habit, boolean isNew) {
        LocalDate today = LocalDate.now();

        if (isNew) {
            if (habit.getStartDate() != null && habit.getStartDate().isBefore(today)) {
                throw new IllegalArgumentException("Start date cannot be in the past. Choose today or a future date.");
            }
        }

        if (habit.getEndDate() != null) {
            LocalDate start = habit.getStartDate() != null ? habit.getStartDate() : today;
            if (habit.getEndDate().isBefore(start)) {
                throw new IllegalArgumentException("End date must be after the start date.");
            }
            if (isNew && habit.getEndDate().isBefore(today)) {
                throw new IllegalArgumentException("End date cannot be in the past.");
            }
        }

        if (habit.getTargetCount() < 1) {
            throw new IllegalArgumentException("Target count must be at least 1.");
        }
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
        LocalDate today = LocalDate.now();
        Set<Long> loggedToday = getHabitIdsLoggedToday();
        return habitRepository.findByStatus(HabitStatus.ACTIVE).stream()
                .filter(h -> h.getStartDate() == null || !today.isBefore(h.getStartDate()))
                .filter(h -> h.getEndDate() == null || !today.isAfter(h.getEndDate()))
                .filter(h -> !loggedToday.contains(h.getId()))
                .collect(java.util.stream.Collectors.toList());
    }

    public Habit incrementProgress(Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found: " + habitId));

        if (habit.getStatus() != HabitStatus.ACTIVE) {
            throw new IllegalStateException("Cannot log progress for a habit that is " + habit.getStatus() + ".");
        }

        LocalDate today = LocalDate.now();

        if (habit.getStartDate() != null && today.isBefore(habit.getStartDate())) {
            throw new IllegalStateException("This habit hasn't started yet. It begins on " + habit.getStartDate() + ".");
        }

        if (habit.getEndDate() != null && today.isAfter(habit.getEndDate())) {
            throw new IllegalStateException("This habit ended on " + habit.getEndDate() + ". No further progress can be logged.");
        }

        if (habitLogRepository.existsByHabitIdAndLogDate(habitId, today)) {
            throw new IllegalStateException("You've already logged progress for today. Come back tomorrow!");
        }

        Optional<HabitLog> lastLog = habitLogRepository.findTopByHabitIdOrderByLogDateDesc(habitId);
        if (lastLog.isPresent()) {
            LocalDate lastLogDate = lastLog.get().getLogDate();
            long daysSinceLast = java.time.temporal.ChronoUnit.DAYS.between(lastLogDate, today);
            if (daysSinceLast == 1) {
                habit.setStreak(habit.getStreak() + 1);
            } else {
                habit.setStreak(1);
            }
        } else {
            habit.setStreak(1);
        }

        if (habit.getStreak() > habit.getBestStreak()) {
            habit.setBestStreak(habit.getStreak());
        }

        habit.setCurrentCount(habit.getCurrentCount() + 1);
        if (habit.getCurrentCount() >= habit.getTargetCount()) {
            habit.setStatus(HabitStatus.COMPLETED);
        }

        HabitLog log = new HabitLog();
        log.setHabit(habit);
        log.setLogDate(today);
        log.setCount(1);
        habitLogRepository.save(log);

        return habitRepository.save(habit);
    }

    public Habit renewHabit(Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found: " + habitId));
        habit.setCurrentCount(0);
        habit.setStreak(0);
        habit.setStatus(HabitStatus.ACTIVE);
        habit.setStartDate(LocalDate.now());
        habit.setEndDate(null);
        return habitRepository.save(habit);
    }

    public Habit resumeHabit(Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new RuntimeException("Habit not found: " + habitId));
        if (habit.getStatus() != HabitStatus.PAUSED && habit.getStatus() != HabitStatus.ABANDONED) {
            throw new IllegalStateException("Only paused or abandoned habits can be resumed.");
        }
        habit.setStatus(HabitStatus.ACTIVE);
        return habitRepository.save(habit);
    }

    public List<HabitLog> getHabitLogs(Long habitId) {
        return habitLogRepository.findByHabitIdOrderByLogDateDesc(habitId);
    }

    public Set<Long> getHabitIdsLoggedToday() {
        return new HashSet<>(habitLogRepository.findHabitIdsWithLogOnDate(LocalDate.now()));
    }

    public Map<String, Object> getYearHeatmapData(Long habitId) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusYears(1).plusDays(1);
        // Align to Sunday
        while (start.getDayOfWeek() != DayOfWeek.SUNDAY) {
            start = start.minusDays(1);
        }

        Set<LocalDate> completedDates = new HashSet<>();
        List<HabitLog> logs = habitLogRepository.findByHabitIdAndLogDateBetween(habitId, start, today);
        for (HabitLog log : logs) {
            completedDates.add(log.getLogDate());
        }

        // Build 7 rows (Sun=0 .. Sat=6), each row has cells across all week-columns
        List<List<Map<String, Object>>> rows = new ArrayList<>();
        for (int dow = 0; dow < 7; dow++) {
            rows.add(new ArrayList<>());
        }

        // Month labels: list of {name, col}
        List<Map<String, Object>> monthLabels = new ArrayList<>();
        int lastMonthSeen = -1;

        LocalDate cursor = start;
        int col = 0;
        while (!cursor.isAfter(today) || cursor.getDayOfWeek() != DayOfWeek.SUNDAY) {
            // Start of a new week column
            for (int dow = 0; dow < 7; dow++) {
                LocalDate cellDate = cursor.plusDays(dow);
                Map<String, Object> cell = new HashMap<>();

                if (cellDate.isAfter(today) || cellDate.isBefore(start)) {
                    cell.put("empty", true);
                    cell.put("completed", false);
                    cell.put("today", false);
                } else {
                    cell.put("empty", false);
                    cell.put("completed", completedDates.contains(cellDate));
                    cell.put("today", cellDate.equals(today));
                }
                rows.get(dow).add(cell);

                if (dow == 0 && cellDate.getMonthValue() != lastMonthSeen && !cellDate.isAfter(today)) {
                    lastMonthSeen = cellDate.getMonthValue();
                    String monthName = cellDate.getMonth().toString().substring(0, 3);
                    monthName = monthName.charAt(0) + monthName.substring(1).toLowerCase();
                    Map<String, Object> label = new HashMap<>();
                    label.put("name", monthName);
                    label.put("col", col);
                    monthLabels.add(label);
                }
            }
            cursor = cursor.plusWeeks(1);
            col++;
        }

        long totalLogged = completedDates.size();

        Map<String, Object> result = new HashMap<>();
        result.put("rows", rows);
        result.put("monthLabels", monthLabels);
        result.put("totalColumns", col);
        result.put("totalLogged", totalLogged);
        return result;
    }

    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();
        long total = habitRepository.count();
        long active = habitRepository.countByStatus(HabitStatus.ACTIVE);
        long completed = habitRepository.countByStatus(HabitStatus.COMPLETED);
        long paused = habitRepository.countByStatus(HabitStatus.PAUSED);
        List<Habit> activeHabits = habitRepository.findByStatus(HabitStatus.ACTIVE);
        LocalDate today = LocalDate.now();
        Set<Long> loggedToday = getHabitIdsLoggedToday();
        long trackableToday = activeHabits.stream()
                .filter(h -> h.getStartDate() == null || !today.isBefore(h.getStartDate()))
                .filter(h -> h.getEndDate() == null || !today.isAfter(h.getEndDate()))
                .count();
        long doneToday = activeHabits.stream()
                .filter(h -> loggedToday.contains(h.getId()))
                .count();
        long behindSchedule = trackableToday - doneToday;

        summary.put("totalHabits", total);
        summary.put("activeHabits", active);
        summary.put("completedHabits", completed);
        summary.put("pausedHabits", paused);
        summary.put("behindSchedule", behindSchedule);
        summary.put("completionRate", total > 0 ? (completed * 100) / total : 0);
        summary.put("doneToday", doneToday);
        summary.put("trackableToday", trackableToday);
        return summary;
    }
}
