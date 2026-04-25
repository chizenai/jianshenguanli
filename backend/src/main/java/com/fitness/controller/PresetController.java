package com.fitness.controller;

import com.fitness.common.Result;
import com.fitness.entity.DietPreset;
import com.fitness.entity.WorkoutPreset;
import com.fitness.service.PresetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/presets")
public class PresetController {

    @Autowired
    private PresetService presetService;

    @GetMapping("/workout")
    public Result<List<WorkoutPreset>> getWorkoutPresets(
            @RequestParam(required = false) String category) {
        return presetService.getWorkoutPresets(category);
    }

    @GetMapping("/workout/categories")
    public Result<List<String>> getWorkoutCategories() {
        return presetService.getWorkoutCategories();
    }

    @GetMapping("/diet")
    public Result<List<DietPreset>> getDietPresets(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String mealType) {
        return presetService.getDietPresets(category, mealType);
    }

    @GetMapping("/diet/categories")
    public Result<List<String>> getDietCategories() {
        return presetService.getDietCategories();
    }
}
