package com.xian.travel;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan({"com.xian.travel.mapper", "com.xian.travel.repository"})
public class TravelXiAnApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelXiAnApplication.class, args);
    }
}
