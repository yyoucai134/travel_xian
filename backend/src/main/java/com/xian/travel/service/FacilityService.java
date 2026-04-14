package com.xian.travel.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 设施服务
 */
@Service
public class FacilityService {

    @Resource
    private RestTemplate restTemplate;

    @Value("${gaode.api.key}")
    private String gaodeApiKey;

    @Value("${gaode.api.nearby-url}")
    private String gaodeNearbyUrl;

    /**
     * 获取附近设施
     * @param latitude 纬度
     * @param longitude 经度
     * @param type 设施类型
     * @return 附近设施列表
     */
    public Map<String, Object> getNearbyFacilities(double latitude, double longitude, String type) {
        // 参数验证
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("设施类型不能为空");
        }
        
        // 根据类型映射高德地图的POI类型
        String keyword = "";
        String types = "";
        
        switch (type) {
            case "toilet":
                keyword = "卫生间";
                types = ""; // 不使用类型码，只使用关键词
                break;
            case "parking":
                keyword = "停车场";
                types = ""; // 不使用类型码，只使用关键词
                break;
            case "hospital":
                keyword = "医院";
                types = ""; // 不使用类型码，只使用关键词
                break;
            default:
                throw new IllegalArgumentException("不支持的设施类型");
        }
        
        try {
            // 构建请求URL
            StringBuilder urlBuilder = new StringBuilder(gaodeNearbyUrl);
            urlBuilder.append("?key=").append(gaodeApiKey);
            urlBuilder.append("&location=").append(longitude).append(",").append(latitude);
            urlBuilder.append("&keywords=").append(keyword);
            if (!types.isEmpty()) {
                urlBuilder.append("&types=").append(types);
            }
            urlBuilder.append("&radius=1000&offset=20&extensions=base");
            String url = urlBuilder.toString();
            
            // 发送请求
            String response = restTemplate.getForObject(url, String.class);
            
            if (response == null) {
                throw new RuntimeException("获取附近设施失败");
            }
            
            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            
            // 检查API返回状态
            String status = jsonObject.getString("status");
            if (!"1".equals(status)) {
                String info = jsonObject.getString("info");
                throw new RuntimeException("高德地图API调用失败: " + info);
            }
            
            // 构建返回数据
            return Map.of(
                    "pois", jsonObject.getJSONArray("pois")
            );
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("获取附近设施异常: " + e.getMessage());
        }
    }
}
