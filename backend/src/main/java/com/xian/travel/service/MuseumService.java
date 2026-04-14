package com.xian.travel.service;

import com.xian.travel.domain.Museum;
import com.xian.travel.domain.MuseumSchedule;
import com.xian.travel.mapper.MuseumMapper;
import com.xian.travel.mapper.MuseumScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MuseumService {
    
    @Autowired
    private MuseumMapper museumMapper;
    
    @Autowired
    private MuseumScheduleMapper museumScheduleMapper;
    
    public List<Museum> getAllMuseums() {
        return museumMapper.findAllActiveMuseums();
    }
    
    public Museum getMuseumById(Long id) {
        return museumMapper.findById(id);
    }
    
    public List<MuseumSchedule> getSchedulesByMuseumId(Long museumId) {
        LocalDate today = LocalDate.now();
        return museumScheduleMapper.findSchedulesByMuseumId(museumId, today);
    }
    
    public MuseumSchedule getScheduleById(Long id) {
        return museumScheduleMapper.findById(id);
    }
}
