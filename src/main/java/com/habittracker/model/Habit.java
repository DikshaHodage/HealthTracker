package com.habittracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "habits")
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @OneToMany(mappedBy = "habit", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HabitLog> logs = new ArrayList<>();

    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    private HabitCategory category;

    @NotNull
    @Enumerated(EnumType.STRING)
    private HabitFrequency frequency;

    private int targetCount;

    private int currentCount;

    @Enumerated(EnumType.STRING)
    private HabitStatus status = HabitStatus.ACTIVE;

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private int streak;

    private int bestStreak;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (startDate == null) startDate = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public HabitCategory getCategory() { return category; }
    public void setCategory(HabitCategory category) { this.category = category; }

    public HabitFrequency getFrequency() { return frequency; }
    public void setFrequency(HabitFrequency frequency) { this.frequency = frequency; }

    public int getTargetCount() { return targetCount; }
    public void setTargetCount(int targetCount) { this.targetCount = targetCount; }

    public int getCurrentCount() { return currentCount; }
    public void setCurrentCount(int currentCount) { this.currentCount = currentCount; }

    public HabitStatus getStatus() { return status; }
    public void setStatus(HabitStatus status) { this.status = status; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public int getBestStreak() { return bestStreak; }
    public void setBestStreak(int bestStreak) { this.bestStreak = bestStreak; }

    public int getProgressPercent() {
        if (targetCount == 0) return 0;
        return Math.min(100, (currentCount * 100) / targetCount);
    }

    public String getCategoryIcon() {
        if (category == null) return "📋";
        return switch (category) {
            case EXERCISE -> "🏋️";
            case NUTRITION -> "🥗";
            case SLEEP -> "😴";
            case HYDRATION -> "💧";
            case MEDITATION -> "🧘";
            case READING -> "📚";
            case OTHER -> "⭐";
        };
    }

    public int getDaysActive() {
        if (startDate == null) return 0;
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, java.time.LocalDate.now()) + 1;
        return (int) Math.max(0, days);
    }

    public boolean isNotStartedYet() {
        return startDate != null && java.time.LocalDate.now().isBefore(startDate);
    }

    public int getDaysUntilStart() {
        if (startDate == null) return 0;
        long days = java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), startDate);
        return (int) Math.max(0, days);
    }

    public boolean isExpired() {
        return endDate != null && java.time.LocalDate.now().isAfter(endDate) && status == HabitStatus.ACTIVE;
    }
}
