package com.fitness.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.User;
import com.fitness.entity.WorkoutRecord;
import com.fitness.mapper.UserMapper;
import com.fitness.mapper.WorkoutRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class WorkoutRecordService {

    @Autowired
    private WorkoutRecordMapper workoutRecordMapper;

    @Autowired
    private UserMapper userMapper;

    public Result<WorkoutRecord> addRecord(String username, WorkoutRecord record) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        WorkoutRecord newRecord = new WorkoutRecord();
        newRecord.setUserId(user.getId());
        newRecord.setName(record.getName());
        newRecord.setCategory(record.getCategory());
        newRecord.setDuration(record.getDuration());
        newRecord.setCalories(record.getCalories());
        newRecord.setNotes(record.getNotes());
        newRecord.setRecordDate(record.getRecordDate() != null ? record.getRecordDate() : LocalDate.now());
        newRecord.setCreateTime(LocalDateTime.now());
        newRecord.setUpdateTime(LocalDateTime.now());
        newRecord.setDeleted(0);

        workoutRecordMapper.insert(newRecord);
        return Result.success(newRecord);
    }

    public Result<Page<WorkoutRecord>> getRecordList(String username, Integer page, Integer size) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Page<WorkoutRecord> recordPage = new Page<>(page, size);
        LambdaQueryWrapper<WorkoutRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkoutRecord::getUserId, user.getId())
                .orderByDesc(WorkoutRecord::getRecordDate);

        workoutRecordMapper.selectPage(recordPage, wrapper);
        return Result.success(recordPage);
    }

    public Result<List<WorkoutRecord>> getRecentRecords(String username, Integer days) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        LocalDate startDate = LocalDate.now().minusDays(days);
        LambdaQueryWrapper<WorkoutRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkoutRecord::getUserId, user.getId())
                .ge(WorkoutRecord::getRecordDate, startDate)
                .orderByAsc(WorkoutRecord::getRecordDate);

        List<WorkoutRecord> records = workoutRecordMapper.selectList(wrapper);
        return Result.success(records);
    }

    public Result<WorkoutRecord> updateRecord(String username, Long id, WorkoutRecord record) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        WorkoutRecord existing = workoutRecordMapper.selectById(id);
        if (existing == null || !existing.getUserId().equals(user.getId())) {
            return Result.error("记录不存在");
        }

        existing.setName(record.getName() != null ? record.getName() : existing.getName());
        existing.setCategory(record.getCategory() != null ? record.getCategory() : existing.getCategory());
        existing.setDuration(record.getDuration() != null ? record.getDuration() : existing.getDuration());
        existing.setCalories(record.getCalories() != null ? record.getCalories() : existing.getCalories());
        existing.setNotes(record.getNotes() != null ? record.getNotes() : existing.getNotes());
        existing.setRecordDate(record.getRecordDate() != null ? record.getRecordDate() : existing.getRecordDate());
        existing.setUpdateTime(LocalDateTime.now());

        workoutRecordMapper.updateById(existing);
        return Result.success(existing);
    }

    public Result<Boolean> deleteRecord(String username, Long id) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        WorkoutRecord existing = workoutRecordMapper.selectById(id);
        if (existing == null || !existing.getUserId().equals(user.getId())) {
            return Result.error("记录不存在");
        }

        workoutRecordMapper.deleteById(id);
        return Result.success(true);
    }

    private User findUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }
}
