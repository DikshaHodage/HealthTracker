package com.habittracker.repository;

import com.habittracker.model.HabitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HabitLogRepository extends JpaRepository<HabitLog, Long> {

    List<HabitLog> findByHabitIdOrderByLogDateDesc(Long habitId);

    boolean existsByHabitIdAndLogDate(Long habitId, LocalDate logDate);

    Optional<HabitLog> findTopByHabitIdOrderByLogDateDesc(Long habitId);

    List<HabitLog> findByHabitIdAndLogDateBetween(Long habitId, LocalDate start, LocalDate end);

    void deleteByHabitId(Long habitId);

    @Query("SELECT DISTINCT l.habit.id FROM HabitLog l WHERE l.logDate = :date")
    List<Long> findHabitIdsWithLogOnDate(@Param("date") LocalDate date);
}
