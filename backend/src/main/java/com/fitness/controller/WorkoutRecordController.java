package com.fitness.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.WorkoutRecord;
import com.fitness.service.WorkoutRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workout-records")
public class WorkoutRecordController {

    @Autowired
    private WorkoutRecordService workoutRecordService;

    @PostMapping
    public Result<WorkoutRecord> addRecord(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody WorkoutRecord record) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return workoutRecordService.addRecord(userDetails.getUsername(), record);
    }

    @GetMapping
    public Result<Page<WorkoutRecord>> getRecords(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return workoutRecordService.getRecordList(userDetails.getUsername(), page, size);
    }

    @GetMapping("/recent")
    public Result<List<WorkoutRecord>> getRecentRecords(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "30") Integer days) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return workoutRecordService.getRecentRecords(userDetails.getUsername(), days);
    }

    @PutMapping("/{id}")
    public Result<WorkoutRecord> updateRecord(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody WorkoutRecord record) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return workoutRecordService.updateRecord(userDetails.getUsername(), id, record);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteRecord(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return workoutRecordService.deleteRecord(userDetails.getUsername(), id);
    }
}
