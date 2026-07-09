package com.xian.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.ItineraryDay;

import java.util.List;

public interface ItineraryDayMapper extends BaseMapper<ItineraryDay> {
    List<ItineraryDay> selectByItineraryId(Long itineraryId);
}
