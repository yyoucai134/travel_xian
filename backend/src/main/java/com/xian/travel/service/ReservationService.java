package com.xian.travel.service;

import com.xian.travel.domain.MuseumSchedule;
import com.xian.travel.domain.Reservation;
import com.xian.travel.mapper.MuseumScheduleMapper;
import com.xian.travel.mapper.ReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {
    
    @Autowired
    private ReservationMapper reservationMapper;
    
    @Autowired
    private MuseumScheduleMapper museumScheduleMapper;
    
    @Autowired
    private MuseumService museumService;
    
    public Reservation getReservationByCode(String reservationCode) {
        return reservationMapper.findByReservationCode(reservationCode);
    }
    
    public boolean hasUserReservedForMuseumOnDate(String phone, String idCard, Long museumId, LocalDate date) {
    List<Reservation> phoneReservations = reservationMapper.findByPhoneAndMuseumAndDate(phone, museumId, date);
    if (!phoneReservations.isEmpty()) {
        return true;
    }
    
    if (idCard != null && !idCard.isEmpty()) {
        List<Reservation> idCardReservations = reservationMapper.findByIdCardAndMuseumAndDate(idCard, museumId, date);
        if (!idCardReservations.isEmpty()) {
            return true;
        }
    }
    
    return false;
}

@Transactional
public Reservation createReservation(Reservation reservation) {
    MuseumSchedule schedule = museumService.getScheduleById(reservation.getScheduleId());
    if (schedule == null) {
        throw new RuntimeException("预约失败，预约时段不存在");
    }
    
    if (schedule.getRemaining() < reservation.getVisitors()) {
        throw new RuntimeException("预约失败，该时段剩余名额不足");
    }
    
    if (hasUserReservedForMuseumOnDate(reservation.getPhone(), reservation.getIdCard(), reservation.getMuseumId(), schedule.getDate())) {
        throw new RuntimeException("预约失败，您已经预约了" + schedule.getDate() + "的该博物馆门票");
    }
    
    String reservationCode = generateReservationCode();
    reservation.setReservationCode(reservationCode);
    reservation.setStatus("待核销");
    
    int updated = museumScheduleMapper.decreaseRemaining(reservation.getScheduleId(), reservation.getVisitors());
    if (updated == 0) {
        throw new RuntimeException("预约失败，该时段剩余名额不足");
    }
    
    reservationMapper.insert(reservation);
    
    return reservation;
}
    
    private String generateReservationCode() {
        return "RES" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
