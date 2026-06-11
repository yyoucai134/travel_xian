package com.xian.travel;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan({"com.xian.travel.mapper", "com.xian.travel.repository"})
@EnableScheduling  // 启用定时任务功能（用于景区回收）
public class TravelXiAnApplication {
    public static void main(String[] args) {
        SpringApplication.run(TravelXiAnApplication.class, args);
    }
}
