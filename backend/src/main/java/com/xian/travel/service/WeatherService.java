package com.xian.travel.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 天气服务
 */
@Service
public class WeatherService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);

    @Resource
    private RestTemplate restTemplate;

    @Value("${weather.api.key}")
    private String weatherApiKey;

    @Value("${weather.api.url}")
    private String weatherApiUrl;

    /**
     * 获取完整天气信息（实时天气 + 预报）
     * @param cityCode 城市编码
     * @return 天气信息
     */
    public Map<String, Object> getFullWeather(String cityCode) {
        logger.info("开始获取天气数据，城市编码: {}", cityCode);
        
        // 检查依赖注入
        if (restTemplate == null) {
            logger.error("RestTemplate未注入");
            throw new RuntimeException("RestTemplate未注入");
        }
        
        if (weatherApiKey == null || weatherApiKey.isEmpty()) {
            logger.error("天气API Key未配置");
            throw new RuntimeException("天气API Key未配置");
        }
        
        if (weatherApiUrl == null || weatherApiUrl.isEmpty()) {
            logger.error("天气API URL未配置");
            throw new RuntimeException("天气API URL未配置");
        }
        
        // 构建请求URL
        String url = weatherApiUrl + "?key=" + weatherApiKey + "&city=" + cityCode + "&extensions=all";
        logger.info("天气API请求URL: {}", url);
        
        try {
            // 发送请求
            logger.info("开始发送天气API请求");
            String response = restTemplate.getForObject(url, String.class);
            logger.info("天气API请求完成，响应: {}", response);
            
            if (response == null) {
                logger.error("天气API返回为空");
                throw new RuntimeException("天气API返回为空");
            }
            
            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            logger.info("天气API响应解析完成: {}", jsonObject);
            
            if (jsonObject == null) {
                logger.error("JSON解析失败，返回为空");
                throw new RuntimeException("JSON解析失败，返回为空");
            }
            
            // 检查API返回状态
            String status = jsonObject.getString("status");
            logger.info("天气API返回状态: {}", status);
            
            if (status == null) {
                logger.error("天气API返回状态为空");
                throw new RuntimeException("天气API返回状态为空");
            }
            
            if (!"1".equals(status)) {
                String info = jsonObject.getString("info");
                logger.error("天气API调用失败: {}", info);
                throw new RuntimeException("天气API调用失败: " + info);
            }
            
            // 构建返回数据
            Map<String, Object> result = Map.of(
                    "status", status,
                    "count", jsonObject.getString("count"),
                    "info", jsonObject.getString("info"),
                    "infocode", jsonObject.getString("infocode"),
                    "lives", jsonObject.getJSONArray("lives") != null ? jsonObject.getJSONArray("lives") : new com.alibaba.fastjson.JSONArray(),
                    "forecasts", jsonObject.getJSONArray("forecasts")
            );
            logger.info("天气数据获取成功: {}", result);
            return result;
        } catch (HttpClientErrorException e) {
            logger.error("HTTP客户端错误: {}", e.getStatusCode(), e);
            throw new RuntimeException("HTTP客户端错误: " + e.getStatusCode() + " " + e.getStatusText());
        } catch (HttpServerErrorException e) {
            logger.error("HTTP服务器错误: {}", e.getStatusCode(), e);
            throw new RuntimeException("HTTP服务器错误: " + e.getStatusCode() + " " + e.getStatusText());
        } catch (Exception e) {
            logger.error("获取天气数据失败", e);
            String errorMessage = "获取天气数据失败";
            if (e.getMessage() != null) {
                errorMessage += ": " + e.getMessage();
            } else if (e.getCause() != null && e.getCause().getMessage() != null) {
                errorMessage += ": " + e.getCause().getMessage();
            } else {
                errorMessage += ": 未知错误";
            }
            throw new RuntimeException(errorMessage);
        }
    }
}
