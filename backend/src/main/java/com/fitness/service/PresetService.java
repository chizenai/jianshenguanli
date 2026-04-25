package com.fitness.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fitness.common.Result;
import com.fitness.entity.DietPreset;
import com.fitness.entity.WorkoutPreset;
import com.fitness.mapper.DietPresetMapper;
import com.fitness.mapper.WorkoutPresetMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PresetService {

    @Autowired
    private WorkoutPresetMapper workoutPresetMapper;

    @Autowired
    private DietPresetMapper dietPresetMapper;

    public Result<List<WorkoutPreset>> getWorkoutPresets(String category) {
        LambdaQueryWrapper<WorkoutPreset> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty() && !"all".equals(category)) {
            wrapper.eq(WorkoutPreset::getCategory, category);
        }
        wrapper.orderByAsc(WorkoutPreset::getId);
        List<WorkoutPreset> presets = workoutPresetMapper.selectList(wrapper);
        return Result.success(presets);
    }

    public Result<List<DietPreset>> getDietPresets(String category, String mealType) {
        LambdaQueryWrapper<DietPreset> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty() && !"all".equals(category)) {
            wrapper.eq(DietPreset::getCategory, category);
        }
        if (mealType != null && !mealType.isEmpty() && !"all".equals(mealType)) {
            wrapper.eq(DietPreset::getMealType, mealType);
        }
        wrapper.orderByAsc(DietPreset::getId);
        List<DietPreset> presets = dietPresetMapper.selectList(wrapper);
        return Result.success(presets);
    }

    public Result<List<String>> getWorkoutCategories() {
        LambdaQueryWrapper<WorkoutPreset> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(WorkoutPreset::getCategory).groupBy(WorkoutPreset::getCategory);
        List<WorkoutPreset> presets = workoutPresetMapper.selectList(wrapper);
        List<String> categories = presets.stream()
                .map(WorkoutPreset::getCategory)
                .filter(c -> c != null && !c.isEmpty())
                .toList();
        return Result.success(categories);
    }

    public Result<List<String>> getDietCategories() {
        LambdaQueryWrapper<DietPreset> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(DietPreset::getCategory).groupBy(DietPreset::getCategory);
        List<DietPreset> presets = dietPresetMapper.selectList(wrapper);
        List<String> categories = presets.stream()
                .map(DietPreset::getCategory)
                .filter(c -> c != null && !c.isEmpty())
                .toList();
        return Result.success(categories);
    }
}
