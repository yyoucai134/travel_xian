package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.domain.Reservation;
import com.xian.travel.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;
    
    @PostMapping
    public ApiResponse<Reservation> createReservation(@RequestBody Reservation reservation) {
        try {
            Reservation createdReservation = reservationService.createReservation(reservation);
            return ApiResponse.ok(createdReservation);
        } catch (RuntimeException e) {
            return ApiResponse.fail(400, e.getMessage());
        }
    }
    
    @GetMapping("/{code}")
    public ApiResponse<Reservation> getReservationByCode(@PathVariable String code) {
        Reservation reservation = reservationService.getReservationByCode(code);
        if (reservation == null) {
            return ApiResponse.fail(404, "预约记录不存在");
        }
        return ApiResponse.ok(reservation);
    }
}
