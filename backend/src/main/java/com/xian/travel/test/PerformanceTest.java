package com.xian.travel.test;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xian.travel.domain.Performance;
import com.xian.travel.mapper.PerformanceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PerformanceTest implements CommandLineRunner {

    @Autowired
    private PerformanceMapper performanceMapper;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Testing PerformanceMapper...");
        try {
            QueryWrapper<Performance> wrapper = new QueryWrapper<>();
            List<Performance> performances = performanceMapper.selectList(wrapper);
            System.out.println("Found " + performances.size() + " performances");
            for (Performance performance : performances) {
                System.out.println("Performance: " + performance.getTitle());
            }
        } catch (Exception e) {
            System.err.println("Error testing PerformanceMapper: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
