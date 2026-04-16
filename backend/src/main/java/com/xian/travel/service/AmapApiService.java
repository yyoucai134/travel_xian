package com.xian.travel.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xian.travel.config.AmapApiConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AmapApiService {
    
    @Autowired
    private AmapApiConfig amapApiConfig;
    
    @Autowired
    private RestTemplate restTemplate;
    
    /**
     * 搜索博物馆
     * @param city 城市编码
     * @param keywords 关键词
     * @param types POI类型编码（可为null或不设置）
     * @param page 页码
     * @param offset 每页结果数
     * @return 博物馆列表
     */
    public List<Map<String, Object>> searchMuseums(String city, String keywords, String types, int page, int offset) {
        System.out.println("=== 调用高德API ===");
        System.out.println("请求参数 - city: " + city + ", keywords: " + keywords + ", types: " + types + ", page: " + page + ", offset: " + offset);
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(amapApiConfig.getBaseUrl() + "/place/text")
                .queryParam("key", amapApiConfig.getApiKey())
                .queryParam("keywords", keywords)
                .queryParam("city", city)
                .queryParam("extensions", "all")
                .queryParam("page", page)
                .queryParam("offset", offset);
        
        if (types != null && !types.isEmpty()) {
            builder.queryParam("types", types);
        }
        
        URI uri = builder.build().encode().toUri();
        
        System.out.println("请求URL: " + uri.toString());
        
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(uri, String.class);
            JSONObject jsonObject = JSON.parseObject(response.getBody());
            
            System.out.println("高德API响应状态: " + jsonObject.getString("status"));
            System.out.println("高德API响应信息: " + jsonObject.getString("info"));
            
            if ("1".equals(jsonObject.getString("status"))) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> result = (List<Map<String, Object>>) (Object) jsonObject.getJSONArray("pois").toJavaList(Map.class);
                System.out.println("解析到POI数量: " + result.size());
                return result;
            } else {
                System.err.println("高德API调用失败: " + jsonObject.getString("info"));
            }
        } catch (Exception e) {
            System.err.println("调用高德API时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        return new ArrayList<>();
    }
    
    /**
     * 搜索西安的博物馆
     * @return 西安博物馆列表
     */
    public List<Map<String, Object>> searchXiAnMuseums() {
        // 西安的城市编码
        String cityCode = "610100";
        // 博物馆的POI类型编码
        String museumType = "140100";
        // 关键词
        String keywords = "博物馆";
        
        List<Map<String, Object>> allMuseums = new ArrayList<>();
        int page = 1;
        int offset = 20;
        
        while (true) {
            List<Map<String, Object>> museums = searchMuseums(cityCode, keywords, museumType, page, offset);
            if (museums.isEmpty()) {
                break;
            }
            allMuseums.addAll(museums);
            page++;
            // 防止请求过于频繁
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        return allMuseums;
    }
}