package com.fitness.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.Video;
import com.fitness.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

    @Autowired
    private VideoService videoService;

    @GetMapping
    public Result<Page<Video>> getVideos(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size,
            @RequestParam(required = false) String category) {
        return videoService.getVideoList(page, size, category);
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return videoService.getCategories();
    }

    @GetMapping("/recommended")
    public Result<List<Video>> getRecommended() {
        return videoService.getRecommendedVideos();
    }

    @GetMapping("/{id}")
    public Result<Video> getVideoById(@PathVariable Long id) {
        return videoService.getVideoById(id);
    }
}
