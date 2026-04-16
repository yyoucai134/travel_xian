package com.xian.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Museum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface MuseumMapper extends BaseMapper<Museum> {
    
    @Select("SELECT * FROM museums WHERE status = '开放' ORDER BY id")
    List<Museum> findAllActiveMuseums();
    
    @Select("SELECT * FROM museums WHERE id = #{id}")
    Museum findById(Long id);
    
    @Select("SELECT * FROM museums WHERE name = #{name}")
    Museum findByName(String name);
    
    @Update("UPDATE museums SET name = #{name}, address = #{address}, contact = #{contact}, opening_hours = #{openingHours}, ticket_price = #{ticketPrice}, description = #{description}, image_url = #{imageUrl}, max_daily_visitors = #{maxDailyVisitors}, status = #{status}, updated_at = #{updatedAt} WHERE id = #{id}")
    int update(Museum museum);
    
    @Select("SELECT * FROM museums WHERE status = '开放' AND name LIKE CONCAT('%', #{keyword}, '%') ORDER BY id")
    List<Museum> searchByName(String keyword);
}
