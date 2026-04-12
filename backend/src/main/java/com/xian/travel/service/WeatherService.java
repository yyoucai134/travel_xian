package com.xian.travel.service;

import com.xian.travel.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

/**
 * 天气服务类
 * 负责调用高德开放平台天气API，获取天气数据
 */
@Service
public class WeatherService {

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;

    /**
     * 构造方法
     * @param restTemplate RestTemplate实例
     */
    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * 获取指定城市的天气信息
     * @param cityCode 城市编码，默认为西安（610100）
     * @return 天气信息
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getWeather(String cityCode) {
        // 参数验证
        if (cityCode == null || cityCode.isEmpty()) {
            cityCode = "610100"; // 默认西安
        }

        // 构建请求URL
        URI url = buildWeatherUrl(cityCode);

        try {
            // 发送请求
            Object responseObj = restTemplate.getForObject(url, Object.class);
            Map<String, Object> response = (Map<String, Object>) responseObj;

            // 处理响应
            if (response == null) {
                throw new BusinessException(500, "获取天气数据失败");
            }

            // 检查API返回状态
            Object statusObj = response.get("status");
            if (statusObj instanceof String) {
                String status = (String) statusObj;
                if (!"1".equals(status)) {
                    String errorMsg = (String) response.get("info");
                    throw new BusinessException(500, "天气API调用失败: " + errorMsg);
                }
            } else {
                throw new BusinessException(500, "天气API返回格式错误");
            }

            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(500, "获取天气数据异常: " + e.getMessage());
        }
    }

    /**
     * 构建天气API请求URL
     * @param cityCode 城市编码
     * @return 完整的请求URL
     */
    private URI buildWeatherUrl(String cityCode) {
        return UriComponentsBuilder.fromUriString(apiUrl)
                .queryParam("key", apiKey)
                .queryParam("city", cityCode)
                .queryParam("extensions", "base") // 基础天气信息
                .queryParam("output", "JSON")
                .build()
                .toUri();
    }

    /**
     * 获取指定城市的天气预报
     * @param cityCode 城市编码，默认为西安（610100）
     * @return 天气预报信息
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getWeatherForecast(String cityCode) {
        // 参数验证
        if (cityCode == null || cityCode.isEmpty()) {
            cityCode = "610100"; // 默认西安
        }

        // 构建请求URL
        URI url = buildForecastUrl(cityCode);

        try {
            // 发送请求
            Object responseObj = restTemplate.getForObject(url, Object.class);
            Map<String, Object> response = (Map<String, Object>) responseObj;

            // 处理响应
            if (response == null) {
                throw new BusinessException(500, "获取天气预报数据失败");
            }

            // 检查API返回状态
            Object statusObj = response.get("status");
            if (statusObj instanceof String) {
                String status = (String) statusObj;
                if (!"1".equals(status)) {
                    String errorMsg = (String) response.get("info");
                    throw new BusinessException(500, "天气API调用失败: " + errorMsg);
                }
            } else {
                throw new BusinessException(500, "天气API返回格式错误");
            }

            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(500, "获取天气预报数据异常: " + e.getMessage());
        }
    }

    /**
     * 构建天气预报API请求URL
     * @param cityCode 城市编码
     * @return 完整的请求URL
     */
    private URI buildForecastUrl(String cityCode) {
        return UriComponentsBuilder.fromUriString(apiUrl)
                .queryParam("key", apiKey)
                .queryParam("city", cityCode)
                .queryParam("extensions", "all") // 完整天气信息（包含预报）
                .queryParam("output", "JSON")
                .build()
                .toUri();
    }
}
