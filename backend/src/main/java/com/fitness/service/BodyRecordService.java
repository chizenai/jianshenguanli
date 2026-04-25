package com.fitness.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitness.common.Result;
import com.fitness.entity.BodyRecord;
import com.fitness.entity.User;
import com.fitness.mapper.BodyRecordMapper;
import com.fitness.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BodyRecordService {

    @Autowired
    private BodyRecordMapper bodyRecordMapper;

    @Autowired
    private UserMapper userMapper;

    private BigDecimal calculateBMI(BigDecimal height, BigDecimal weight) {
        if (height == null || weight == null || height.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal heightM = height.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
        return weight.divide(heightM.multiply(heightM), 2, RoundingMode.HALF_UP);
    }

    public Result<BodyRecord> addRecord(String username, BodyRecord record) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        LambdaQueryWrapper<BodyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BodyRecord::getUserId, user.getId())
                .eq(BodyRecord::getRecordDate, record.getRecordDate() != null ? record.getRecordDate() : LocalDate.now());
        BodyRecord existing = bodyRecordMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setHeight(record.getHeight() != null ? record.getHeight() : existing.getHeight());
            existing.setWeight(record.getWeight() != null ? record.getWeight() : existing.getWeight());
            existing.setBmi(calculateBMI(existing.getHeight(), existing.getWeight()));
            existing.setUpdateTime(LocalDateTime.now());
            bodyRecordMapper.updateById(existing);
            return Result.success(existing);
        }

        BodyRecord newRecord = new BodyRecord();
        newRecord.setUserId(user.getId());
        newRecord.setHeight(record.getHeight());
        newRecord.setWeight(record.getWeight());
        newRecord.setBmi(calculateBMI(record.getHeight(), record.getWeight()));
        newRecord.setRecordDate(record.getRecordDate() != null ? record.getRecordDate() : LocalDate.now());
        newRecord.setCreateTime(LocalDateTime.now());
        newRecord.setUpdateTime(LocalDateTime.now());
        newRecord.setDeleted(0);

        bodyRecordMapper.insert(newRecord);
        return Result.success(newRecord);
    }

    public Result<Page<BodyRecord>> getRecordList(String username, Integer page, Integer size) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        Page<BodyRecord> recordPage = new Page<>(page, size);
        LambdaQueryWrapper<BodyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BodyRecord::getUserId, user.getId())
                .orderByDesc(BodyRecord::getRecordDate);

        bodyRecordMapper.selectPage(recordPage, wrapper);
        return Result.success(recordPage);
    }

    public Result<List<BodyRecord>> getRecentRecords(String username, Integer days) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        LocalDate startDate = LocalDate.now().minusDays(days);
        LambdaQueryWrapper<BodyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BodyRecord::getUserId, user.getId())
                .ge(BodyRecord::getRecordDate, startDate)
                .orderByAsc(BodyRecord::getRecordDate);

        List<BodyRecord> records = bodyRecordMapper.selectList(wrapper);
        return Result.success(records);
    }

    public Result<BodyRecord> getLatestRecord(String username) {
        User user = findUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        LambdaQueryWrapper<BodyRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BodyRecord::getUserId, user.getId())
                .orderByDesc(BodyRecord::getRecordDate)
                .last("LIMIT 1");

        BodyRecord record = bodyRecordMapper.selectOne(wrapper);
        return Result.success(record);
    }

    private User findUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }
}
