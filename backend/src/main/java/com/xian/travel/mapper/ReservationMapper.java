package com.xian.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
    
    @Select("SELECT r.* FROM reservations r " +
            "JOIN museum_schedules s ON r.schedule_id = s.id " +
            "WHERE r.phone = #{phone} AND s.date = #{date} AND r.status IN ('待核销', '已核销')")
    List<Reservation> findByPhoneAndVisitDate(@Param("phone") String phone, @Param("date") LocalDate date);
    
    @Select("SELECT r.* FROM reservations r " +
            "JOIN museum_schedules s ON r.schedule_id = s.id " +
            "WHERE r.id_card = #{idCard} AND s.date = #{date} AND r.status IN ('待核销', '已核销')")
    List<Reservation> findByIdCardAndVisitDate(@Param("idCard") String idCard, @Param("date") LocalDate date);
    
    @Select("SELECT r.* FROM reservations r " +
            "JOIN museum_schedules s ON r.schedule_id = s.id " +
            "WHERE r.phone = #{phone} AND s.museum_id = #{museumId} AND s.date = #{date} AND r.status IN ('待核销', '已核销')")
    List<Reservation> findByPhoneAndMuseumAndDate(@Param("phone") String phone, @Param("museumId") Long museumId, @Param("date") LocalDate date);
    
    @Select("SELECT r.* FROM reservations r " +
            "JOIN museum_schedules s ON r.schedule_id = s.id " +
            "WHERE r.id_card = #{idCard} AND s.museum_id = #{museumId} AND s.date = #{date} AND r.status IN ('待核销', '已核销')")
    List<Reservation> findByIdCardAndMuseumAndDate(@Param("idCard") String idCard, @Param("museumId") Long museumId, @Param("date") LocalDate date);
    
    @Select("SELECT * FROM reservations WHERE reservation_code = #{reservationCode}")
    Reservation findByReservationCode(String reservationCode);
}
