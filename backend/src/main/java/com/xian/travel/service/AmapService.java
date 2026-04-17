package com.xian.travel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AmapService {

    @Value("${gaode.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final String POI_SEARCH_URL = "https://restapi.amap.com/v3/place/text";
    private static final String TRAFFIC_URL = "https://restapi.amap.com/v3/traffic/status/circle";

    // 西安各区县名称列表（用于精确匹配）
    private static final Set<String> XI_AN_DISTRICTS = Set.of(
            "新城区", "碑林区", "莲湖区", "灞桥区", "未央区", "雁塔区",
            "阎良区", "临潼区", "长安区", "高陵区", "鄠邑区",
            "蓝田县", "周至县"
    );

    // 景点相关类型：风景名胜、公园广场、宗教场所、文化场馆、纪念馆、寺庙
    private static final String ATTRACTION_TYPES = "110000|050000|120000|130000|140000|150000";

    public AmapService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 搜索西安景点（支持精确区县过滤、名称精确匹配、分页获取）
     * @param keywords 关键词（景点名称）
     * @param region 地区（如雁塔区、长安区）或城市（如西安）
     * @return 景点列表
     */
    public List<Map<String, Object>> searchAttractions(String keywords, String region) {
        try {
            List<Map<String, Object>> allResults = new ArrayList<>();

            // 判断是否是精确景点名称查询
            boolean isExactAttractionQuery = keywords != null && !keywords.trim().isEmpty()
                    && (region == null || region.trim().isEmpty());

            if (isExactAttractionQuery) {
                allResults = searchWithMultipleStrategies(keywords);
            } else {
                // 如果指定了地区
                if (region != null && !region.trim().isEmpty()) {
                    String districtName = normalizeDistrictName(region);
                    if (districtName != null) {
                        // 是区县，按区县搜索（分页）
                        allResults = searchByDistrict(districtName);
                        if (keywords != null && !keywords.trim().isEmpty()) {
                            allResults = filterByName(allResults, keywords);
                        }
                    } else {
                        // 不是区县（比如"西安"），当作城市处理，用关键词搜索整个城市（分页）
                        String searchKeywords = (keywords != null && !keywords.trim().isEmpty()) ? keywords : "景点";
                        allResults = searchByKeywords(searchKeywords, region);
                    }
                } else if (keywords != null && !keywords.trim().isEmpty()) {
                    // 只有关键词，没有地区
                    allResults = searchByKeywords(keywords, "西安");
                } else {
                    // 默认返回西安景点（分页获取更多）
                    allResults = searchByKeywords("景点", "西安");
                }
            }

            return deduplicateAndLimit(allResults, 500);

        } catch (Exception e) {
            throw new RuntimeException("调用高德POI搜索API失败: " + e.getMessage(), e);
        }
    }

    /**
     * 按关键词搜索（支持分页，获取更多数据）
     */
    private List<Map<String, Object>> searchByKeywords(String keywords, String city) {
        List<Map<String, Object>> allResults = new ArrayList<>();
        int page = 1;
        int pageSize = 50;  // 每页50条（高德最大支持50）
        boolean hasMore = true;

        System.out.println("开始搜索关键词: " + keywords + ", 城市: " + city);

        while (hasMore && page <= 5) {  // 最多获取5页，共250条
            String url = UriComponentsBuilder.fromHttpUrl(POI_SEARCH_URL)
                    .queryParam("key", apiKey)
                    .queryParam("keywords", keywords)
                    .queryParam("types", ATTRACTION_TYPES)
                    .queryParam("city", city)
                    .queryParam("citylimit", "true")
                    .queryParam("offset", pageSize)
                    .queryParam("page", page)
                    .queryParam("extensions", "all")
                    .build()
                    .toUriString();

            try {
                String response = restTemplate.getForObject(url, String.class);
                JsonNode root = objectMapper.readTree(response);
                if (root.path("status").asInt() == 1) {
                    JsonNode pois = root.path("pois");
                    int count = pois.size();
                    for (JsonNode poi : pois) {
                        allResults.add(parsePoiToMap(poi));
                    }
                    System.out.println("第" + page + "页获取到 " + count + " 条数据，累计 " + allResults.size() + " 条");

                    // 如果返回数量少于pageSize，说明没有更多数据了
                    if (count < pageSize) {
                        hasMore = false;
                    } else {
                        page++;
                        // 添加延迟，避免请求过快
                        Thread.sleep(200);
                    }
                } else {
                    String info = root.path("info").asText("未知错误");
                    System.out.println("搜索失败: " + info);
                    hasMore = false;
                }
            } catch (Exception e) {
                System.out.println("搜索失败，页码: " + page + ", 错误: " + e.getMessage());
                hasMore = false;
            }
        }

        System.out.println("关键词搜索完成，共获取 " + allResults.size() + " 条数据");
        return allResults;
    }

    /**
     * 按区县搜索（支持分页）
     */
    private List<Map<String, Object>> searchByDistrict(String districtName) {
        List<Map<String, Object>> allResults = new ArrayList<>();
        int page = 1;
        int pageSize = 50;
        boolean hasMore = true;

        System.out.println("开始搜索区县: " + districtName);

        while (hasMore && page <= 5) {
            String url = UriComponentsBuilder.fromHttpUrl(POI_SEARCH_URL)
                    .queryParam("key", apiKey)
                    .queryParam("keywords", districtName + "景点")
                    .queryParam("types", ATTRACTION_TYPES)
                    .queryParam("city", "西安")
                    .queryParam("citylimit", "true")
                    .queryParam("offset", pageSize)
                    .queryParam("page", page)
                    .queryParam("extensions", "all")
                    .build()
                    .toUriString();

            try {
                String response = restTemplate.getForObject(url, String.class);
                JsonNode root = objectMapper.readTree(response);
                if (root.path("status").asInt() == 1) {
                    JsonNode pois = root.path("pois");
                    int count = pois.size();
                    int matchedCount = 0;
                    for (JsonNode poi : pois) {
                        String adname = poi.path("adname").asText();
                        // 精确匹配区县名称
                        if (adname.equals(districtName) || adname.contains(districtName)) {
                            allResults.add(parsePoiToMap(poi));
                            matchedCount++;
                        }
                    }
                    System.out.println("第" + page + "页获取到 " + count + " 条数据，匹配到 " + matchedCount + " 条，累计 " + allResults.size() + " 条");

                    if (count < pageSize) {
                        hasMore = false;
                    } else {
                        page++;
                        Thread.sleep(200);
                    }
                } else {
                    hasMore = false;
                }
            } catch (Exception e) {
                System.out.println("区县搜索失败: " + e.getMessage());
                hasMore = false;
            }
        }

        System.out.println("区县 " + districtName + " 搜索完成，共获取 " + allResults.size() + " 条数据");
        return allResults;
    }

    /**
     * 多策略搜索（用于精确景点名称查询）
     */
    private List<Map<String, Object>> searchWithMultipleStrategies(String attractionName) {
        Set<String> uniqueIds = new HashSet<>();
        List<Map<String, Object>> results = new ArrayList<>();

        // 策略1：在西安市范围内精确搜索
        List<Map<String, Object>> citySearch = searchByKeywords(attractionName, "西安");
        addUniqueResults(results, uniqueIds, citySearch);

        // 策略2：如果景点名称包含特殊词汇，尝试不同组合
        if (attractionName.contains("秦岭") || attractionName.contains("野生动物")) {
            List<Map<String, Object>> specificSearch = searchByKeywords("秦岭野生动物园", "西安");
            addUniqueResults(results, uniqueIds, specificSearch);
        }

        // 策略3：按相关性排序并过滤
        return results.stream()
                .filter(r -> isRelevantAttraction(r, attractionName))
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * 按名称过滤
     */
    private List<Map<String, Object>> filterByName(List<Map<String, Object>> results, String nameKeyword) {
        if (nameKeyword == null || nameKeyword.trim().isEmpty()) {
            return results;
        }
        String lowerKeyword = nameKeyword.toLowerCase();
        return results.stream()
                .filter(r -> {
                    String poiName = (String) r.get("name");
                    return poiName != null && poiName.toLowerCase().contains(lowerKeyword);
                })
                .collect(Collectors.toList());
    }

    /**
     * 判断是否为相关景点
     */
    private boolean isRelevantAttraction(Map<String, Object> poi, String searchName) {
        String poiName = (String) poi.get("name");
        String poiType = (String) poi.get("type");

        if (poiName == null) return false;

        // 名称包含搜索词
        boolean nameMatch = poiName.contains(searchName) || searchName.contains(poiName);

        // 类型必须是景点相关
        boolean isAttraction = poiType != null &&
                (poiType.contains("风景名胜") || poiType.contains("公园") ||
                        poiType.contains("动物园") || poiType.contains("旅游") ||
                        poiType.contains("寺庙") || poiType.contains("博物馆"));

        return nameMatch && isAttraction;
    }

    /**
     * 解析POI为Map
     */
    /**
     * 解析POI为Map
     */
    private Map<String, Object> parsePoiToMap(JsonNode poi) {
        Map<String, Object> attraction = new HashMap<>();
        attraction.put("id", poi.path("id").asText());
        attraction.put("name", poi.path("name").asText());
        attraction.put("address", poi.path("address").asText());
        attraction.put("location", poi.path("location").asText());
        attraction.put("pname", poi.path("pname").asText());
        attraction.put("cityname", poi.path("cityname").asText());
        attraction.put("adname", poi.path("adname").asText());
        attraction.put("type", poi.path("type").asText());
        attraction.put("tel", poi.path("tel").asText());

        // ========== 新增：获取景点图片 ==========
        JsonNode photos = poi.path("photos");
        if (photos.isArray() && photos.size() > 0) {
            // 取第一张图片
            String photoUrl = photos.get(0).path("url").asText();
            attraction.put("imageUrl", photoUrl);
            System.out.println("获取到图片: " + attraction.get("name") + " -> " + photoUrl);
        } else {
            attraction.put("imageUrl", null);
        }
        // ======================================

        // 解析经纬度
        String location = poi.path("location").asText();
        if (location != null && !location.isEmpty()) {
            String[] lngLat = location.split(",");
            if (lngLat.length == 2) {
                attraction.put("longitude", Double.parseDouble(lngLat[0]));
                attraction.put("latitude", Double.parseDouble(lngLat[1]));
            }
        }
        return attraction;
    }

    /**
     * 规范化区县名称
     */
    private String normalizeDistrictName(String input) {
        if (input == null) return null;

        // 移除"区"字进行匹配
        String normalized = input.replace("区", "");

        for (String district : XI_AN_DISTRICTS) {
            if (district.equals(input) || district.equals(normalized + "区") ||
                    district.contains(normalized)) {
                return district;
            }
        }
        return null;
    }

    /**
     * 去重并限制数量
     */
    private void addUniqueResults(List<Map<String, Object>> results, Set<String> uniqueIds, List<Map<String, Object>> newResults) {
        for (Map<String, Object> item : newResults) {
            String id = (String) item.get("id");
            if (id != null && !uniqueIds.contains(id)) {
                uniqueIds.add(id);
                results.add(item);
            }
        }
    }

    private List<Map<String, Object>> deduplicateAndLimit(List<Map<String, Object>> results, int limit) {
        Set<String> uniqueIds = new HashSet<>();
        List<Map<String, Object>> deduped = new ArrayList<>();

        for (Map<String, Object> item : results) {
            String id = (String) item.get("id");
            if (id != null && !uniqueIds.contains(id)) {
                uniqueIds.add(id);
                deduped.add(item);
            }
        }

        return deduped.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 获取圆形区域交通态势（人流状态）
     */
    public Map<String, Object> getTrafficStatus(String location, Integer radius) {
        try {
            int r = radius != null ? radius : 1000;
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(TRAFFIC_URL)
                    .queryParam("key", apiKey)
                    .queryParam("location", location)
                    .queryParam("radius", r)
                    .queryParam("extensions", "all");

            String url = builder.build().toUriString();
            String response = restTemplate.getForObject(url, String.class);

            JsonNode root = objectMapper.readTree(response);

            Map<String, Object> result = new HashMap<>();

            if (root.path("status").asInt() != 1) {
                String info = root.path("info").asText("未知错误");
                result.put("error", true);
                result.put("description", "交通数据获取失败: " + info);
                return result;
            }

            JsonNode trafficInfo = root.path("trafficinfo");

            if (trafficInfo.isMissingNode() || trafficInfo.size() == 0) {
                result.put("error", true);
                result.put("description", "该区域暂无交通数据");
                return result;
            }

            // 将 JsonNode 转换为 Map
            Map<String, Object> trafficInfoMap = objectMapper.convertValue(trafficInfo, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});

            result.put("evaluation", trafficInfoMap.get("evaluation"));
            result.put("description", trafficInfoMap.getOrDefault("description", "暂无交通描述"));
            result.put("roads", trafficInfoMap.getOrDefault("roads", new ArrayList<>()));
            result.put("hasTrafficData", trafficInfoMap.containsKey("roads") && ((List<?>) trafficInfoMap.get("roads")).size() > 0);

            return result;

        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("error", true);
            errorResult.put("description", "调用高德交通态势API失败: " + e.getMessage());
            return errorResult;
        }
    }
}