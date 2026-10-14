package com.habittracker.repository;

import com.habittracker.model.Habit;
import com.habittracker.model.HabitCategory;
import com.habittracker.model.HabitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface HabitRepository extends JpaRepository<Habit, Long> {

    List<Habit> findByStatus(HabitStatus status);

    List<Habit> findByCategory(HabitCategory category);

    @Query("SELECT h FROM Habit h WHERE LOWER(h.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(h.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Habit> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT h FROM Habit h WHERE h.status = 'ACTIVE' AND h.currentCount < h.targetCount")
    List<Habit> findBehindScheduleHabits();

    long countByStatus(HabitStatus status);
}
