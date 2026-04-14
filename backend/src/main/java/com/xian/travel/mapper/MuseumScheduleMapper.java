package com.xian.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.MuseumSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MuseumScheduleMapper extends BaseMapper<MuseumSchedule> {
    
    @Select("SELECT * FROM museum_schedules WHERE museum_id = #{museumId} AND date >= #{startDate} ORDER BY date, time_slot")
    List<MuseumSchedule> findSchedulesByMuseumId(Long museumId, LocalDate startDate);
    
    @Select("SELECT * FROM museum_schedules WHERE id = #{id}")
    MuseumSchedule findById(Long id);
    
    @Update("UPDATE museum_schedules SET remaining = remaining - #{visitors} WHERE id = #{scheduleId} AND remaining >= #{visitors}")
    int decreaseRemaining(Long scheduleId, Integer visitors);
}
