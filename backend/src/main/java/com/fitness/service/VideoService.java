package com.fitness.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.Video;
import com.fitness.mapper.VideoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoService {

    @Autowired
    private VideoMapper videoMapper;

    public Result<Page<Video>> getVideoList(Integer page, Integer size, String category) {
        Page<Video> videoPage = new Page<>(page, size);
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        
        if (category != null && !category.isEmpty() && !"all".equals(category)) {
            wrapper.eq(Video::getCategory, category);
        }
        
        wrapper.orderByAsc(Video::getSort).orderByDesc(Video::getCreateTime);
        videoMapper.selectPage(videoPage, wrapper);
        return Result.success(videoPage);
    }

    public Result<Video> getVideoById(Long id) {
        Video video = videoMapper.selectById(id);
        if (video == null) {
            return Result.error("视频不存在");
        }
        video.setViews(video.getViews() + 1);
        videoMapper.updateById(video);
        return Result.success(video);
    }

    public Result<List<String>> getCategories() {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Video::getCategory).groupBy(Video::getCategory);
        List<Video> videos = videoMapper.selectList(wrapper);
        List<String> categories = videos.stream()
                .map(Video::getCategory)
                .filter(c -> c != null && !c.isEmpty())
                .toList();
        return Result.success(categories);
    }

    public Result<List<Video>> getRecommendedVideos() {
        LambdaQueryWrapper<Video> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Video::getViews).last("LIMIT 6");
        List<Video> videos = videoMapper.selectList(wrapper);
        return Result.success(videos);
    }
}
