package com.xian.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.ItineraryActivity;

import java.util.List;

public interface ItineraryActivityMapper extends BaseMapper<ItineraryActivity> {
    List<ItineraryActivity> selectByDayId(Long dayId);
}
