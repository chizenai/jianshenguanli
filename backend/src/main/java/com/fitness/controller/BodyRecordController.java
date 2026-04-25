package com.fitness.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.BodyRecord;
import com.fitness.service.BodyRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/body-records")
public class BodyRecordController {

    @Autowired
    private BodyRecordService bodyRecordService;

    @PostMapping
    public Result<BodyRecord> addRecord(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody BodyRecord record) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return bodyRecordService.addRecord(userDetails.getUsername(), record);
    }

    @GetMapping
    public Result<Page<BodyRecord>> getRecords(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return bodyRecordService.getRecordList(userDetails.getUsername(), page, size);
    }

    @GetMapping("/recent")
    public Result<List<BodyRecord>> getRecentRecords(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "30") Integer days) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return bodyRecordService.getRecentRecords(userDetails.getUsername(), days);
    }

    @GetMapping("/latest")
    public Result<BodyRecord> getLatestRecord(
            @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return Result.error(401, "未登录");
        }
        return bodyRecordService.getLatestRecord(userDetails.getUsername());
    }
}
