package com.fitness.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.DietRecord;
import com.fitness.entity.User;
import com.fitness.mapper.DietRecordMapper;
import com.fitness.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DietRecordService {

    @Autowired
    private DietRecordMapper dietRecordMapper;

    @Autowired
    private UserMapper userMapper;

    public Result<DietRecord> addRecord(String username, DietRecord record) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        DietRecord newRecord = new DietRecord();
        newRecord.setUserId(user.getId());
        newRecord.setName(record.getName());
        newRecord.setCategory(record.getCategory());
        newRecord.setMealType(record.getMealType());
        newRecord.setCalories(record.getCalories());
        newRecord.setProtein(record.getProtein());
        newRecord.setCarbs(record.getCarbs());
        newRecord.setFat(record.getFat());
        newRecord.setNotes(record.getNotes());
        newRecord.setRecordDate(record.getRecordDate() != null ? record.getRecordDate() : LocalDate.now());
        newRecord.setCreateTime(LocalDateTime.now());
        newRecord.setUpdateTime(LocalDateTime.now());
        newRecord.setDeleted(0);

        dietRecordMapper.insert(newRecord);
        return Result.success(newRecord);
    }

    public Result<Page<DietRecord>> getRecordList(String username, Integer page, Integer size) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Page<DietRecord> recordPage = new Page<>(page, size);
        LambdaQueryWrapper<DietRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DietRecord::getUserId, user.getId())
                .orderByDesc(DietRecord::getRecordDate);

        dietRecordMapper.selectPage(recordPage, wrapper);
        return Result.success(recordPage);
    }

    public Result<List<DietRecord>> getRecentRecords(String username, Integer days) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        LocalDate startDate = LocalDate.now().minusDays(days);
        LambdaQueryWrapper<DietRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DietRecord::getUserId, user.getId())
                .ge(DietRecord::getRecordDate, startDate)
                .orderByAsc(DietRecord::getRecordDate);

        List<DietRecord> records = dietRecordMapper.selectList(wrapper);
        return Result.success(records);
    }

    public Result<DietRecord> updateRecord(String username, Long id, DietRecord record) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        DietRecord existing = dietRecordMapper.selectById(id);
        if (existing == null || !existing.getUserId().equals(user.getId())) {
            return Result.error("记录不存在");
        }

        existing.setName(record.getName() != null ? record.getName() : existing.getName());
        existing.setCategory(record.getCategory() != null ? record.getCategory() : existing.getCategory());
        existing.setMealType(record.getMealType() != null ? record.getMealType() : existing.getMealType());
        existing.setCalories(record.getCalories() != null ? record.getCalories() : existing.getCalories());
        existing.setProtein(record.getProtein() != null ? record.getProtein() : existing.getProtein());
        existing.setCarbs(record.getCarbs() != null ? record.getCarbs() : existing.getCarbs());
        existing.setFat(record.getFat() != null ? record.getFat() : existing.getFat());
        existing.setNotes(record.getNotes() != null ? record.getNotes() : existing.getNotes());
        existing.setRecordDate(record.getRecordDate() != null ? record.getRecordDate() : existing.getRecordDate());
        existing.setUpdateTime(LocalDateTime.now());

        dietRecordMapper.updateById(existing);
        return Result.success(existing);
    }

    public Result<Boolean> deleteRecord(String username, Long id) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        DietRecord existing = dietRecordMapper.selectById(id);
        if (existing == null || !existing.getUserId().equals(user.getId())) {
            return Result.error("记录不存在");
        }

        dietRecordMapper.deleteById(id);
        return Result.success(true);
    }

    private User findUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }
}
