package com.habittracker;

import com.habittracker.model.*;
import com.habittracker.repository.HabitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final HabitRepository habitRepository;

    public DataInitializer(HabitRepository habitRepository) {
        this.habitRepository = habitRepository;
    }

    @Override
    public void run(String... args) {
        if (habitRepository.count() == 0) {
            Habit h1 = new Habit();
            h1.setName("Morning Jog");
            h1.setDescription("30-minute jog every morning");
            h1.setCategory(HabitCategory.EXERCISE);
            h1.setFrequency(HabitFrequency.DAILY);
            h1.setTargetCount(30);
            h1.setCurrentCount(12);
            h1.setStreak(12);
            h1.setBestStreak(12);
            habitRepository.save(h1);

            Habit h2 = new Habit();
            h2.setName("Drink 8 Glasses of Water");
            h2.setDescription("Stay hydrated throughout the day");
            h2.setCategory(HabitCategory.HYDRATION);
            h2.setFrequency(HabitFrequency.DAILY);
            h2.setTargetCount(30);
            h2.setCurrentCount(25);
            h2.setStreak(25);
            h2.setBestStreak(25);
            habitRepository.save(h2);

            Habit h3 = new Habit();
            h3.setName("Read for 30 Minutes");
            h3.setDescription("Read a book before bed");
            h3.setCategory(HabitCategory.READING);
            h3.setFrequency(HabitFrequency.DAILY);
            h3.setTargetCount(30);
            h3.setCurrentCount(5);
            h3.setStreak(3);
            h3.setBestStreak(5);
            habitRepository.save(h3);

            Habit h4 = new Habit();
            h4.setName("Meditate");
            h4.setDescription("10-minute mindfulness meditation");
            h4.setCategory(HabitCategory.MEDITATION);
            h4.setFrequency(HabitFrequency.DAILY);
            h4.setTargetCount(30);
            h4.setCurrentCount(30);
            h4.setStreak(30);
            h4.setBestStreak(30);
            h4.setStatus(HabitStatus.COMPLETED);
            habitRepository.save(h4);

            Habit h5 = new Habit();
            h5.setName("Sleep 8 Hours");
            h5.setDescription("Maintain consistent sleep schedule");
            h5.setCategory(HabitCategory.SLEEP);
            h5.setFrequency(HabitFrequency.DAILY);
            h5.setTargetCount(30);
            h5.setCurrentCount(20);
            h5.setStreak(8);
            h5.setBestStreak(15);
            habitRepository.save(h5);
        }
    }
}
