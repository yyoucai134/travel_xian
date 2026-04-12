package com.xian.travel.controller;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.service.WeatherService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 天气控制器
 * 提供天气查询相关的API接口
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    /**
     * 构造方法
     * @param weatherService 天气服务实例
     */
    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * 获取实时天气
     * @param cityCode 城市编码，默认为西安（610100）
     * @return 实时天气信息
     */
    @GetMapping("/current")
    public ApiResponse<Map<String, Object>> getCurrentWeather(@RequestParam(required = false, defaultValue = "610100") String cityCode) {
        Map<String, Object> weatherData = weatherService.getWeather(cityCode);
        return ApiResponse.ok(weatherData);
    }

    /**
     * 获取天气预报
     * @param cityCode 城市编码，默认为西安（610100）
     * @return 天气预报信息
     */
    @GetMapping("/forecast")
    public ApiResponse<Map<String, Object>> getWeatherForecast(@RequestParam(required = false, defaultValue = "610100") String cityCode) {
        Map<String, Object> forecastData = weatherService.getWeatherForecast(cityCode);
        return ApiResponse.ok(forecastData);
    }

    /**
     * 获取完整天气信息（实时+预报）
     * @param cityCode 城市编码，默认为西安（610100）
     * @return 完整天气信息
     */
    @GetMapping("/full")
    public ApiResponse<Map<String, Object>> getFullWeather(@RequestParam(required = false, defaultValue = "610100") String cityCode) {
        Map<String, Object> currentWeather = weatherService.getWeather(cityCode);
        Map<String, Object> forecast = weatherService.getWeatherForecast(cityCode);

        // 合并数据
        currentWeather.put("forecasts", forecast.get("forecasts"));
        return ApiResponse.ok(currentWeather);
    }
}
