package com.fitness.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.DietRecord;
import com.fitness.service.DietRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diet-records")
public class DietRecordController {

    @Autowired
    private DietRecordService dietRecordService;

    @PostMapping
    public Result<DietRecord> addRecord(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody DietRecord record) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return dietRecordService.addRecord(userDetails.getUsername(), record);
    }

    @GetMapping
    public Result<Page<DietRecord>> getRecords(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return dietRecordService.getRecordList(userDetails.getUsername(), page, size);
    }

    @GetMapping("/recent")
    public Result<List<DietRecord>> getRecentRecords(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "30") Integer days) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return dietRecordService.getRecentRecords(userDetails.getUsername(), days);
    }

    @PutMapping("/{id}")
    public Result<DietRecord> updateRecord(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody DietRecord record) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return dietRecordService.updateRecord(userDetails.getUsername(), id, record);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteRecord(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return dietRecordService.deleteRecord(userDetails.getUsername(), id);
    }
}
