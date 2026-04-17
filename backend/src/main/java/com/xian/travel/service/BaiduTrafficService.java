package com.xian.travel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Service
public class BaiduTrafficService {

    @Value("${baidu.map.ak}")
    private String ak;

    @Value("${baidu.map.traffic-url}")
    private String trafficUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public BaiduTrafficService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 获取景点周边路况（百度地图周边路况API）
     * @param longitude 经度
     * @param latitude 纬度
     * @param radius 半径（米），默认1000
     * @return 路况信息
     */
    public Map<String, Object> getTrafficAround(double longitude, double latitude, Integer radius) {
        try {
            int r = radius != null ? radius : 1000;
            String center = longitude + "," + latitude;

            String url = UriComponentsBuilder.fromHttpUrl(trafficUrl)
                    .queryParam("ak", ak)
                    .queryParam("center", center)
                    .queryParam("radius", r)
                    .queryParam("output", "json")
                    .build()
                    .toUriString();

            System.out.println("=== 百度路况请求URL: " + url);

            String response = restTemplate.getForObject(url, String.class);
            System.out.println("=== 百度路况响应: " + response);
            JsonNode root = objectMapper.readTree(response);

            Map<String, Object> result = new HashMap<>();

            // 检查API返回状态
            if (root.path("status").asInt() != 0) {
                result.put("error", true);
                result.put("description", "获取路况失败: " + root.path("message").asText());
                return result;
            }

            JsonNode trafficInfo = root.path("result");

            // 检查是否有道路数据
            JsonNode roads = trafficInfo.path("roads");
            if (!roads.isArray() || roads.size() == 0) {
                result.put("error", true);
                result.put("description", "该区域暂无道路数据，可能为景区内部道路");
                result.put("hasTrafficData", false);
                return result;
            }

            // 统计拥堵情况
            int smoothCount = 0;      // 畅通 (status=0)
            int slowCount = 0;        // 缓行 (status=1)
            int congestedCount = 0;   // 拥堵 (status=2)
            int blockedCount = 0;     // 严重拥堵 (status=3)
            int totalSpeed = 0;
            int totalJamLength = 0;

            List<Map<String, Object>> roadList = new ArrayList<>();
            for (JsonNode road : roads) {
                Map<String, Object> roadInfo = new HashMap<>();
                int status = road.path("status").asInt();
                int speed = road.path("speed").asInt();
                int jamLength = road.path("jam_length").asInt();

                roadInfo.put("name", road.path("name").asText());
                roadInfo.put("status", status);
                roadInfo.put("statusDesc", convertTrafficStatus(status));
                roadInfo.put("speed", speed);
                roadInfo.put("jamLength", jamLength);
                roadInfo.put("direction", road.path("direction").asText());
                roadList.add(roadInfo);

                // 统计
                switch (status) {
                    case 0: smoothCount++; break;
                    case 1: slowCount++; break;
                    case 2: congestedCount++; break;
                    case 3: blockedCount++; break;
                }
                if (speed > 0) totalSpeed += speed;
                totalJamLength += jamLength;
            }

            int totalRoads = roads.size();

            // 计算平均速度
            int avgSpeed = totalRoads > 0 ? totalSpeed / totalRoads : 0;

            // 计算拥堵指数 (0-1)
            double congestionIndex = (slowCount * 0.3 + congestedCount * 0.7 + blockedCount * 1.0) / totalRoads;
            congestionIndex = Math.min(1.0, congestionIndex);

            // 判断整体拥堵等级
            String overallStatus;
            String suggestion;
            if (blockedCount > 0 || congestedCount > totalRoads / 2) {
                overallStatus = "拥堵";
                suggestion = generateSuggestion("拥堵", avgSpeed);
            } else if (congestedCount > 0 || slowCount > totalRoads / 2) {
                overallStatus = "缓行";
                suggestion = generateSuggestion("缓行", avgSpeed);
            } else {
                overallStatus = "畅通";
                suggestion = generateSuggestion("畅通", avgSpeed);
            }

            result.put("hasTrafficData", true);
            result.put("roadCount", totalRoads);
            result.put("smoothCount", smoothCount);
            result.put("slowCount", slowCount);
            result.put("congestedCount", congestedCount);
            result.put("blockedCount", blockedCount);
            result.put("avgSpeed", avgSpeed);
            result.put("totalJamLength", totalJamLength);
            result.put("congestionIndex", congestionIndex);
            result.put("overallStatus", overallStatus);
            result.put("suggestion", suggestion);
            result.put("description", generateDescription(slowCount, congestedCount, blockedCount, totalRoads, avgSpeed));
            result.put("roads", roadList);

            return result;

        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", true);
            errorResult.put("description", "调用百度路况API失败: " + e.getMessage());
            return errorResult;
        }
    }

    /**
     * 获取景点周边拥堵等级（简化版，用于人流状态展示）
     */
    public CrowdEstimation getCrowdLevel(double longitude, double latitude) {
        Map<String, Object> traffic = getTrafficAround(longitude, latitude, 1000);
        CrowdEstimation estimation = new CrowdEstimation();

        if (traffic.containsKey("error") && (Boolean) traffic.get("error")) {
            estimation.level = "未知";
            estimation.congestionIndex = 0.0;
            estimation.description = (String) traffic.get("description");
            estimation.suggestion = "请关注实时路况";
            return estimation;
        }

        estimation.congestionIndex = (Double) traffic.getOrDefault("congestionIndex", 0.0);
        estimation.level = (String) traffic.getOrDefault("overallStatus", "未知");
        estimation.description = (String) traffic.getOrDefault("description", "暂无数据");
        estimation.suggestion = (String) traffic.getOrDefault("suggestion", "请关注实时路况");
        estimation.avgSpeed = (Integer) traffic.getOrDefault("avgSpeed", 0);

        return estimation;
    }

    /**
     * 转换交通状态码
     */
    private String convertTrafficStatus(int status) {
        switch (status) {
            case 0: return "畅通";
            case 1: return "缓行";
            case 2: return "拥堵";
            case 3: return "严重拥堵";
            default: return "未知";
        }
    }

    /**
     * 生成描述信息
     */
    private String generateDescription(int slowCount, int congestedCount, int blockedCount, int totalRoads, int avgSpeed) {
        if (totalRoads == 0) return "暂无道路数据";

        StringBuilder desc = new StringBuilder();
        if (blockedCount > 0) {
            desc.append(blockedCount).append("条道路严重拥堵");
            if (congestedCount > 0) desc.append("，").append(congestedCount).append("条道路拥堵");
        } else if (congestedCount > 0) {
            desc.append(congestedCount).append("条道路拥堵");
            if (slowCount > 0) desc.append("，").append(slowCount).append("条道路缓行");
        } else if (slowCount > 0) {
            desc.append(slowCount).append("条道路缓行");
        } else {
            desc.append("周边道路基本畅通");
        }

        if (avgSpeed > 0) {
            desc.append("，平均时速").append(avgSpeed).append("km/h");
        }

        return desc.toString();
    }

    /**
     * 生成建议
     */
    private String generateSuggestion(String status, int avgSpeed) {
        switch (status) {
            case "畅通":
                return "周边道路畅通，适合前往";
            case "缓行":
                return "周边道路缓行，建议错峰出行或预留充足时间";
            case "拥堵":
                if (avgSpeed < 10) {
                    return "周边道路严重拥堵，强烈建议公共交通出行";
                }
                return "周边道路拥堵，建议公共交通出行";
            default:
                return "请关注实时路况";
        }
    }

    // 内部类
    public static class CrowdEstimation {
        public String level;
        public Double congestionIndex;
        public String description;
        public String suggestion;
        public Integer avgSpeed;
    }
}