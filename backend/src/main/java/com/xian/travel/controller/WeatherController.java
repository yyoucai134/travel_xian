package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 天气控制器
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    @Resource
    private WeatherService weatherService;

    /**
     * 获取完整天气信息（实时天气 + 预报）
     * @param cityCode 城市编码，例如西安：610100
     * @return 天气信息
     */
    @GetMapping("/full")
    public ApiResponse<?> getFullWeather(@RequestParam String cityCode) {
        try {
            return ApiResponse.ok(weatherService.getFullWeather(cityCode));
        } catch (Exception e) {
            return ApiResponse.fail(500, e.getMessage());
        }
    }
}
