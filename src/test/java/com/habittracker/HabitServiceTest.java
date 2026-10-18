package com.habittracker;

import com.habittracker.model.*;
import com.habittracker.repository.HabitLogRepository;
import com.habittracker.repository.HabitRepository;
import com.habittracker.service.HabitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HabitServiceTest {

    @Autowired
    private HabitService habitService;

    @Autowired
    private HabitRepository habitRepository;

    @Autowired
    private HabitLogRepository habitLogRepository;

    @BeforeEach
    void setUp() {
        habitLogRepository.deleteAll();
        habitRepository.deleteAll();
    }

    @Test
    void testCreateHabit() {
        Habit habit = createSampleHabit("Morning Run", HabitCategory.EXERCISE);
        Habit saved = habitService.saveHabit(habit);
        assertNotNull(saved.getId());
        assertEquals("Morning Run", saved.getName());
    }

    @Test
    void testGetAllHabits() {
        habitService.saveHabit(createSampleHabit("Running", HabitCategory.EXERCISE));
        habitService.saveHabit(createSampleHabit("Reading", HabitCategory.READING));
        List<Habit> habits = habitService.getAllHabits();
        assertEquals(2, habits.size());
    }

    @Test
    void testSearchHabits() {
        habitService.saveHabit(createSampleHabit("Morning Run", HabitCategory.EXERCISE));
        habitService.saveHabit(createSampleHabit("Evening Walk", HabitCategory.EXERCISE));
        List<Habit> results = habitService.searchHabits("Morning");
        assertEquals(1, results.size());
        assertEquals("Morning Run", results.get(0).getName());
    }

    @Test
    void testIncrementProgress() {
        Habit habit = createSampleHabit("Drink Water", HabitCategory.HYDRATION);
        habit.setTargetCount(8);
        Habit saved = habitService.saveHabit(habit);

        habitService.incrementProgress(saved.getId());
        Habit updated = habitService.getHabitById(saved.getId()).orElseThrow();
        assertEquals(1, updated.getCurrentCount());
        assertEquals(1, updated.getStreak());
    }

    @Test
    void testCannotIncrementTwiceInOneDay() {
        Habit habit = createSampleHabit("Test Habit", HabitCategory.EXERCISE);
        habit.setTargetCount(30);
        Habit saved = habitService.saveHabit(habit);

        habitService.incrementProgress(saved.getId());
        assertThrows(IllegalStateException.class, () -> habitService.incrementProgress(saved.getId()));
    }

    @Test
    void testCannotIncrementNonActiveHabit() {
        Habit habit = createSampleHabit("Paused Habit", HabitCategory.EXERCISE);
        habit.setTargetCount(30);
        habit.setStatus(HabitStatus.PAUSED);
        Habit saved = habitService.saveHabit(habit);

        assertThrows(IllegalStateException.class, () -> habitService.incrementProgress(saved.getId()));
    }

    @Test
    void testHabitCompletesWhenTargetReached() {
        Habit habit = createSampleHabit("Read Book", HabitCategory.READING);
        habit.setTargetCount(1);
        Habit saved = habitService.saveHabit(habit);

        habitService.incrementProgress(saved.getId());
        Habit updated = habitService.getHabitById(saved.getId()).orElseThrow();
        assertEquals(HabitStatus.COMPLETED, updated.getStatus());
    }

    @Test
    void testValidateRejectsPastStartDate() {
        Habit habit = createSampleHabit("Bad Habit", HabitCategory.OTHER);
        habit.setStartDate(LocalDate.now().minusDays(5));
        assertThrows(IllegalArgumentException.class, () -> habitService.validateHabit(habit, true));
    }

    @Test
    void testValidateRejectsEndDateBeforeStartDate() {
        Habit habit = createSampleHabit("Bad Dates", HabitCategory.OTHER);
        habit.setStartDate(LocalDate.now().plusDays(5));
        habit.setEndDate(LocalDate.now().plusDays(2));
        assertThrows(IllegalArgumentException.class, () -> habitService.validateHabit(habit, true));
    }

    @Test
    void testValidateAcceptsTodayStartDate() {
        Habit habit = createSampleHabit("Today Habit", HabitCategory.OTHER);
        habit.setStartDate(LocalDate.now());
        assertDoesNotThrow(() -> habitService.validateHabit(habit, true));
    }

    @Test
    void testGetDashboardSummary() {
        habitService.saveHabit(createSampleHabit("Habit 1", HabitCategory.EXERCISE));
        habitService.saveHabit(createSampleHabit("Habit 2", HabitCategory.SLEEP));
        Map<String, Object> summary = habitService.getDashboardSummary();
        assertEquals(2L, summary.get("totalHabits"));
        assertEquals(2L, summary.get("activeHabits"));
    }

    @Test
    void testDeleteHabit() {
        Habit saved = habitService.saveHabit(createSampleHabit("To Delete", HabitCategory.OTHER));
        habitService.deleteHabit(saved.getId());
        assertTrue(habitService.getHabitById(saved.getId()).isEmpty());
    }

    private Habit createSampleHabit(String name, HabitCategory category) {
        Habit habit = new Habit();
        habit.setName(name);
        habit.setCategory(category);
        habit.setFrequency(HabitFrequency.DAILY);
        habit.setTargetCount(30);
        return habit;
    }
}
