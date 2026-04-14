package com.xian.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Museum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MuseumMapper extends BaseMapper<Museum> {
    
    @Select("SELECT * FROM museums WHERE status = '开放' ORDER BY id")
    List<Museum> findAllActiveMuseums();
    
    @Select("SELECT * FROM museums WHERE id = #{id}")
    Museum findById(Long id);
}
