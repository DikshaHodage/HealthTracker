package com.habittracker.controller;

import com.habittracker.model.*;
import com.habittracker.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    private static final String[] QUOTES = {
        "The secret of getting ahead is getting started. — Mark Twain",
        "We are what we repeatedly do. Excellence is not an act, but a habit. — Aristotle",
        "Small daily improvements are the key to staggering long-term results. — Robin Sharma",
        "Success is the sum of small efforts repeated day in and day out. — Robert Collier",
        "Motivation is what gets you started. Habit is what keeps you going. — Jim Ryun",
        "Your net worth to the world is usually determined by what remains after your bad habits are subtracted from your good ones. — Benjamin Franklin",
        "Good habits formed at youth make all the difference. — Aristotle",
        "Take care of your body. It's the only place you have to live. — Jim Rohn"
    };

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Habit> allHabits = habitService.getAllHabits();
        List<Habit> activeHabits = allHabits.stream()
                .filter(h -> h.getStatus() == HabitStatus.ACTIVE)
                .collect(Collectors.toList());
        List<Habit> inactiveHabits = allHabits.stream()
                .filter(h -> h.getStatus() != HabitStatus.ACTIVE)
                .collect(Collectors.toList());
        model.addAttribute("activeHabits", activeHabits);
        model.addAttribute("inactiveHabits", inactiveHabits);
        model.addAttribute("habits", allHabits);
        model.addAttribute("summary", habitService.getDashboardSummary());
        model.addAttribute("categories", HabitCategory.values());
        model.addAttribute("todayDate", LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
        model.addAttribute("quote", QUOTES[(int)(System.currentTimeMillis() / 86400000 % QUOTES.length)]);
        model.addAttribute("loggedTodayIds", habitService.getHabitIdsLoggedToday());
        return "dashboard";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) String category,
                         @RequestParam(required = false) String status,
                         Model model) {
        List<Habit> results;
        if (keyword != null && !keyword.isEmpty()) {
            results = habitService.searchHabits(keyword);
        } else if (category != null && !category.isEmpty()) {
            results = habitService.getHabitsByCategory(HabitCategory.valueOf(category));
        } else if (status != null && !status.isEmpty()) {
            results = habitService.getHabitsByStatus(HabitStatus.valueOf(status));
        } else {
            results = habitService.getAllHabits();
        }
        model.addAttribute("habits", results);
        model.addAttribute("activeHabits", results.stream()
                .filter(h -> h.getStatus() == HabitStatus.ACTIVE).collect(Collectors.toList()));
        model.addAttribute("inactiveHabits", results.stream()
                .filter(h -> h.getStatus() != HabitStatus.ACTIVE).collect(Collectors.toList()));
        model.addAttribute("summary", habitService.getDashboardSummary());
        model.addAttribute("categories", HabitCategory.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("loggedTodayIds", habitService.getHabitIdsLoggedToday());
        return "dashboard";
    }

    @GetMapping("/habits/new")
    public String showCreateForm(Model model) {
        Habit habit = new Habit();
        habit.setStartDate(LocalDate.now());
        model.addAttribute("habit", habit);
        model.addAttribute("categories", HabitCategory.values());
        model.addAttribute("frequencies", HabitFrequency.values());
        model.addAttribute("todayDate", LocalDate.now().toString());
        return "habit-form";
    }

    @PostMapping("/habits")
    public String createHabit(@Valid @ModelAttribute Habit habit,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", HabitCategory.values());
            model.addAttribute("frequencies", HabitFrequency.values());
            model.addAttribute("todayDate", LocalDate.now().toString());
            return "habit-form";
        }
        try {
            habitService.validateHabit(habit, true);
        } catch (IllegalArgumentException e) {
            model.addAttribute("validationError", e.getMessage());
            model.addAttribute("categories", HabitCategory.values());
            model.addAttribute("frequencies", HabitFrequency.values());
            model.addAttribute("todayDate", LocalDate.now().toString());
            return "habit-form";
        }
        habitService.saveHabit(habit);
        redirectAttributes.addFlashAttribute("message", "Habit created successfully!");
        return "redirect:/";
    }

    @GetMapping("/habits/{id}")
    public String viewHabit(@PathVariable Long id, Model model) {
        return habitService.getHabitById(id).map(habit -> {
            model.addAttribute("habit", habit);
            model.addAttribute("logs", habitService.getHabitLogs(id));
            model.addAttribute("heatmap", habitService.getYearHeatmapData(id));

            Set<Long> loggedToday = habitService.getHabitIdsLoggedToday();
            model.addAttribute("loggedToday", loggedToday.contains(id));

            return "habit-detail";
        }).orElse("redirect:/");
    }

    @GetMapping("/habits/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        return habitService.getHabitById(id).map(habit -> {
            model.addAttribute("habit", habit);
            model.addAttribute("categories", HabitCategory.values());
            model.addAttribute("frequencies", HabitFrequency.values());
            model.addAttribute("statuses", HabitStatus.values());
            model.addAttribute("todayDate", LocalDate.now().toString());
            return "habit-form";
        }).orElse("redirect:/");
    }

    @PostMapping("/habits/{id}")
    public String updateHabit(@PathVariable Long id,
                              @Valid @ModelAttribute Habit habit,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", HabitCategory.values());
            model.addAttribute("frequencies", HabitFrequency.values());
            model.addAttribute("statuses", HabitStatus.values());
            model.addAttribute("todayDate", LocalDate.now().toString());
            return "habit-form";
        }

        Habit existing = habitService.getHabitById(id).orElse(null);
        if (existing == null) {
            return "redirect:/";
        }

        habit.setStartDate(existing.getStartDate());

        try {
            habitService.validateHabit(habit, false);
        } catch (IllegalArgumentException e) {
            model.addAttribute("validationError", e.getMessage());
            model.addAttribute("categories", HabitCategory.values());
            model.addAttribute("frequencies", HabitFrequency.values());
            model.addAttribute("statuses", HabitStatus.values());
            model.addAttribute("todayDate", LocalDate.now().toString());
            return "habit-form";
        }

        habit.setId(id);
        habit.setCurrentCount(existing.getCurrentCount());
        habit.setStreak(existing.getStreak());
        habit.setBestStreak(existing.getBestStreak());
        habitService.saveHabit(habit);
        redirectAttributes.addFlashAttribute("message", "Habit updated successfully!");
        return "redirect:/habits/" + id;
    }

    @PostMapping("/habits/{id}/increment")
    public String incrementProgress(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            habitService.incrementProgress(id);
            redirectAttributes.addFlashAttribute("message", "Progress logged!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/habits/{id}/renew")
    public String renewHabit(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        habitService.renewHabit(id);
        redirectAttributes.addFlashAttribute("message", "Habit renewed! Start fresh today.");
        return "redirect:/";
    }

    @PostMapping("/habits/{id}/resume")
    public String resumeHabit(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            habitService.resumeHabit(id);
            redirectAttributes.addFlashAttribute("message", "Habit resumed!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/habits/{id}/delete")
    public String deleteHabit(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        habitService.deleteHabit(id);
        redirectAttributes.addFlashAttribute("message", "Habit deleted.");
        return "redirect:/";
    }

    @GetMapping("/alerts")
    public String alerts(Model model) {
        model.addAttribute("habits", habitService.getBehindScheduleHabits());
        model.addAttribute("summary", habitService.getDashboardSummary());
        return "alerts";
    }
}
