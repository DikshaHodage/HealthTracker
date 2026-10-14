package com.habittracker.controller;

import com.habittracker.model.*;
import com.habittracker.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HabitController {

    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("habits", habitService.getAllHabits());
        model.addAttribute("summary", habitService.getDashboardSummary());
        model.addAttribute("categories", HabitCategory.values());
        return "dashboard";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) String category,
                         @RequestParam(required = false) String status,
                         Model model) {
        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("habits", habitService.searchHabits(keyword));
        } else if (category != null && !category.isEmpty()) {
            model.addAttribute("habits", habitService.getHabitsByCategory(HabitCategory.valueOf(category)));
        } else if (status != null && !status.isEmpty()) {
            model.addAttribute("habits", habitService.getHabitsByStatus(HabitStatus.valueOf(status)));
        } else {
            model.addAttribute("habits", habitService.getAllHabits());
        }
        model.addAttribute("summary", habitService.getDashboardSummary());
        model.addAttribute("categories", HabitCategory.values());
        model.addAttribute("keyword", keyword);
        return "dashboard";
    }

    @GetMapping("/habits/new")
    public String showCreateForm(Model model) {
        model.addAttribute("habit", new Habit());
        model.addAttribute("categories", HabitCategory.values());
        model.addAttribute("frequencies", HabitFrequency.values());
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
            return "habit-form";
        }
        habit.setId(id);
        habitService.saveHabit(habit);
        redirectAttributes.addFlashAttribute("message", "Habit updated successfully!");
        return "redirect:/habits/" + id;
    }

    @PostMapping("/habits/{id}/increment")
    public String incrementProgress(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        habitService.incrementProgress(id);
        redirectAttributes.addFlashAttribute("message", "Progress logged!");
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
