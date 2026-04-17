package com.xian.travel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AmapApiConfig {
    
    @Value("${gaode.api.key}")
    private String apiKey;
    
    @Value("${gaode.api.base-url:https://restapi.amap.com/v3}")
    private String baseUrl;
    
    @Value("${gaode.api.timeout:5000}")
    private int timeout;
    
    public String getApiKey() {
        return apiKey;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
    
    public int getTimeout() {
        return timeout;
    }
}