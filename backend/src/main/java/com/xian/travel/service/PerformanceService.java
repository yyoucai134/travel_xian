package com.xian.travel.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xian.travel.domain.Performance;
import com.xian.travel.mapper.PerformanceMapper;
import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PerformanceService {
    
    private final PerformanceMapper performanceMapper;
    
    @Autowired
    public PerformanceService(PerformanceMapper performanceMapper) {
        this.performanceMapper = performanceMapper;
    }
    
    public List<Performance> getAllPerformances() {
        QueryWrapper<Performance> wrapper = new QueryWrapper<>();
        wrapper.orderByAsc("start_time");
        return performanceMapper.selectList(wrapper);
    }
    
    public List<Performance> getPerformancesByCategory(String category) {
        if (category == null || category.equals("all")) {
            return getAllPerformances();
        }
        return performanceMapper.selectByCategory(category);
    }
    
    public List<Performance> searchPerformances(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllPerformances();
        }
        return performanceMapper.selectByKeyword(keyword);
    }
    
    public List<Performance> getPerformancesByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null && endTime == null) {
            return getAllPerformances();
        }
        return performanceMapper.selectByDateRange(startTime, endTime);
    }
    
    public Performance getPerformanceById(Long id) {
        return performanceMapper.selectById(id);
    }
    
    public List<Performance> filterPerformances(String category, String keyword, LocalDateTime startTime, LocalDateTime endTime, String sortBy, String sortOrder) {
        try {
            QueryWrapper<Performance> wrapper = new QueryWrapper<>();
            
            if (category != null && !category.equals("all")) {
                wrapper.eq("category", category);
            }
            
            if (startTime != null) {
                wrapper.ge("start_time", startTime);
            }
            
            if (endTime != null) {
                wrapper.le("start_time", endTime);
            }
            
            if (keyword != null && !keyword.trim().isEmpty()) {
                wrapper.and(w -> w.like("title", keyword).or().like("venue", keyword));
            }
            
            if (sortBy != null && !sortBy.isEmpty()) {
                if ("desc".equals(sortOrder)) {
                    wrapper.orderByDesc(sortBy);
                } else {
                    wrapper.orderByAsc(sortBy);
                }
            } else {
                wrapper.orderByAsc("start_time");
            }
            
            return performanceMapper.selectList(wrapper);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("查询演出数据失败: " + e.getMessage());
        }
    }
}