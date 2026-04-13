package com.xian.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Performance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PerformanceMapper extends BaseMapper<Performance> {
    
    @Select("SELECT * FROM performances WHERE category = #{category} ORDER BY start_time ASC")
    List<Performance> selectByCategory(@Param("category") String category);
    
    @Select("SELECT * FROM performances WHERE title LIKE CONCAT('%', #{keyword}, '%') OR venue LIKE CONCAT('%', #{keyword}, '%')")
    List<Performance> selectByKeyword(@Param("keyword") String keyword);
    
    @Select("SELECT * FROM performances WHERE start_time >= #{startTime} AND start_time <= #{endTime} ORDER BY start_time ASC")
    List<Performance> selectByDateRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}