package com.xian.travel.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xian.travel.domain.AllAttraction;
import com.xian.travel.dto.AllAttractionResponse;
import com.xian.travel.dto.AttractionTrafficResponse;
import com.xian.travel.mapper.AllAttractionMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AllAttractionService {

    private final AllAttractionMapper allAttractionMapper;
    private final AmapService amapService;
    private final ObjectMapper objectMapper;
    private final DescriptionGeneratorService descriptionGenerator;
    private final AttractionRecyclingService recyclingService;  // 新增：景区回收服务

    @Value("${app.cache.traffic-ttl-seconds:1800}")  // 默认30分钟缓存
    private long trafficTtlSeconds;

    // 修改构造函数，添加 AttractionRecyclingService
    public AllAttractionService(AllAttractionMapper allAttractionMapper,
                                AmapService amapService,
                                ObjectMapper objectMapper,
                                DescriptionGeneratorService descriptionGenerator,
                                AttractionRecyclingService recyclingService) {
        this.allAttractionMapper = allAttractionMapper;
        this.amapService = amapService;
        this.objectMapper = objectMapper;
        this.descriptionGenerator = descriptionGenerator;
        this.recyclingService = recyclingService;
    }

    /**
     * 获取所有景点（优先数据库，数据库为空时从高德同步）
     */
    @Transactional(readOnly = true)
    public List<AllAttractionResponse> getAllAttractions() {
        List<AllAttraction> attractions = allAttractionMapper.selectList(
                Wrappers.<AllAttraction>lambdaQuery()
                        .orderByAsc(AllAttraction::getId)  // 改为升序，优先展示 ID 小的旧数据
        );

        if (attractions.isEmpty()) {
            // 数据库为空，从高德同步
            syncFromAmap("西安");
            attractions = allAttractionMapper.selectList(
                    Wrappers.<AllAttraction>lambdaQuery()
                            .orderByAsc(AllAttraction::getId)  // 改为升序
            );
        }

        return attractions.stream()
                .map(AllAttractionResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 按区县查询景点（优先数据库，无结果时从高德搜索并保存）
     */
    @Transactional
    public List<AllAttractionResponse> getByDistrict(String district) {
        // 先从数据库查询
        List<AllAttraction> attractions = allAttractionMapper.selectList(
                Wrappers.<AllAttraction>lambdaQuery()
                        .like(AllAttraction::getAdname, district)
                        .orderByDesc(AllAttraction::getId)
        );

        if (attractions.isEmpty()) {
            // 数据库无结果，从高德API搜索该区县的景点
            List<Map<String, Object>> amapResults = amapService.searchAttractions(null, district);
            if (amapResults != null && !amapResults.isEmpty()) {
                attractions = saveAmapResultsToDatabase(amapResults);
            }
        }

        return attractions.stream()
                .map(AllAttractionResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 按名称模糊查询景点（优先数据库，无结果时从高德搜索并保存）
     */
    @Transactional
    public List<AllAttractionResponse> getByName(String name) {
        // 先从数据库模糊查询
        List<AllAttraction> attractions = allAttractionMapper.selectList(
                Wrappers.<AllAttraction>lambdaQuery()
                        .like(AllAttraction::getName, name)
                        .orderByDesc(AllAttraction::getId)
        );

        if (attractions.isEmpty()) {
            // 数据库无结果，从高德API精确搜索该景点
            List<Map<String, Object>> amapResults = amapService.searchAttractions(name, null);
            if (amapResults != null && !amapResults.isEmpty()) {
                attractions = saveAmapResultsToDatabase(amapResults);
            }
        }

        return attractions.stream()
                .map(AllAttractionResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 获取景点人流状态（带缓存）
     * @param attractionId 景点ID（从 all_attractions 表）
     */
    public AttractionTrafficResponse getTrafficStatusById(Long attractionId) {
        AllAttraction attraction = allAttractionMapper.selectById(attractionId);
        if (attraction == null) {
            return null;
        }
        return getTrafficStatusForAttraction(attraction);
    }

    /**
     * 按区县查询景点并获取人流状态
     */
    public List<AttractionTrafficResponse> getTrafficStatusByDistrict(String district) {
        List<AllAttractionResponse> attractions = getByDistrict(district);
        return attractions.stream()
                .map(a -> getTrafficStatusById(a.id()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 按名称查询景点并获取人流状态
     */
    public List<AttractionTrafficResponse> getTrafficStatusByName(String name) {
        List<AllAttractionResponse> attractions = getByName(name);
        return attractions.stream()
                .map(a -> getTrafficStatusById(a.id()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 获取热门景点的人流状态
     * @param hotAttractions 热门景点列表（AllAttractionResponse格式）
     */
    public List<AttractionTrafficResponse> getTrafficStatusForHotAttractions(List<AllAttractionResponse> hotAttractions) {
        List<AttractionTrafficResponse> results = new ArrayList<>();

        for (AllAttractionResponse hot : hotAttractions) {
            AttractionTrafficResponse response = null;

            // 优先使用热门景点本身的坐标
            if (hot.longitude() != null && hot.latitude() != null) {
                AllAttraction tempAttraction = new AllAttraction();
                tempAttraction.setId(hot.id());
                tempAttraction.setName(hot.name());
                tempAttraction.setAddress(hot.address() != null ? hot.address() : "");
                tempAttraction.setAdname(hot.district() != null ? hot.district() : "");
                tempAttraction.setLongitude(hot.longitude());
                tempAttraction.setLatitude(hot.latitude());
                try {
                    response = getTrafficStatusForAttraction(tempAttraction);
                } catch (Exception e) {
                    System.err.println("获取 " + hot.name() + " 人流状态失败: " + e.getMessage());
                }
            }

            // 如果没有坐标或获取失败，尝试从 all_attractions 模糊匹配
            if (response == null) {
                try {
                    List<AllAttraction> matches = allAttractionMapper.selectList(
                            Wrappers.<AllAttraction>lambdaQuery()
                                    .like(AllAttraction::getName, hot.name())
                                    .last("LIMIT 1")
                    );
                    if (!matches.isEmpty()) {
                        response = getTrafficStatusForAttraction(matches.get(0));
                    }
                } catch (Exception e) {
                    System.err.println("从数据库查找 " + hot.name() + " 失败: " + e.getMessage());
                }
            }

            // 如果还是失败，创建一个默认的响应
            if (response == null) {
                response = new AttractionTrafficResponse(
                        hot.id(),
                        hot.name(),
                        hot.address() != null ? hot.address() : "",
                        hot.district() != null ? hot.district() : "",
                        hot.longitude(),
                        hot.latitude(),
                        "未知",
                        null,
                        null,
                        "无法获取交通数据",
                        false
                );
            }

            results.add(response);
        }

        return results;
    }

    private AttractionTrafficResponse getTrafficStatusForAttraction(AllAttraction attraction) {
        if (attraction.getLongitude() == null || attraction.getLatitude() == null) {
            System.out.println("景点 " + attraction.getName() + " 无坐标信息");
            return new AttractionTrafficResponse(
                    attraction.getId(), attraction.getName(), attraction.getAddress(),
                    attraction.getAdname(), null, null,
                    "未知", null, null, "该景点无坐标信息", false
            );
        }

        String location = attraction.getLongitude() + "," + attraction.getLatitude();
        System.out.println("正在获取 " + attraction.getName() + " 的人流状态，坐标: " + location);

        try {
            // 调用高德API获取交通态势
            Map<String, Object> trafficData = amapService.getTrafficStatus(location, 1000);

            System.out.println(attraction.getName() + " API返回: " + trafficData);

            AttractionTrafficResponse response = parseTrafficResponse(attraction, trafficData);

            // ========== 新增：如果成功获取人流量数据，更新最后人流量时间 ==========
            if (response.hasTrafficData() != null && response.hasTrafficData()) {
                recyclingService.updateLastTrafficTime(attraction.getId());
                System.out.println("更新景区 " + attraction.getName() + " 的最后人流量时间");
            }
            // =====================================================================

            return response;
        } catch (Exception e) {
            System.err.println("获取 " + attraction.getName() + " 交通数据失败: " + e.getMessage());
            e.printStackTrace();
            // 返回一个友好的默认响应，而不是让整个请求失败
            return new AttractionTrafficResponse(
                    attraction.getId(),
                    attraction.getName(),
                    attraction.getAddress(),
                    attraction.getAdname(),
                    attraction.getLongitude(),
                    attraction.getLatitude(),
                    "未知",
                    null,
                    null,
                    "该区域暂无交通数据",
                    false
            );
        }
    }

    /**
     * 解析高德交通态势响应
     */
    private AttractionTrafficResponse parseTrafficResponse(AllAttraction attraction, Map<String, Object> trafficData) {
        String status = "未知";
        Double congestion = null;
        Integer speed = null;
        String description = "暂无交通数据";
        boolean hasData = false;

        if (trafficData != null && !Boolean.TRUE.equals(trafficData.get("error"))) {
            Object evaluationObj = trafficData.get("evaluation");

            if (evaluationObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> evaluation = (Map<String, Object>) evaluationObj;
                description = (String) trafficData.getOrDefault("description", "");

                // 安全获取 status - 处理各种数据类型，包括空数组
                Object statusObj = evaluation.get("status");
                if (statusObj != null) {
                    if (statusObj instanceof Number) {
                        int statusCode = ((Number) statusObj).intValue();
                        status = String.valueOf(statusCode);
                        hasData = true;
                    } else if (statusObj instanceof String) {
                        String statusStr = (String) statusObj;
                        if (!statusStr.isEmpty()) {
                            status = statusStr;
                            hasData = true;
                        }
                    } else if (statusObj instanceof List) {
                        List<?> statusList = (List<?>) statusObj;
                        if (!statusList.isEmpty()) {
                            Object firstItem = statusList.get(0);
                            if (firstItem instanceof Number) {
                                status = String.valueOf(((Number) firstItem).intValue());
                                hasData = true;
                            } else if (firstItem instanceof String && !((String) firstItem).isEmpty()) {
                                status = (String) firstItem;
                                hasData = true;
                            }
                        }
                        // 如果数组为空，说明没有交通数据，status 保持"未知"
                    } else {
                        String statusStr = String.valueOf(statusObj);
                        if (!statusStr.isEmpty() && !"[]".equals(statusStr)) {
                            status = statusStr;
                            hasData = true;
                        }
                    }
                }

                // 安全获取 congestion
                Object congestionObj = evaluation.get("congestion");
                if (congestionObj instanceof Number) {
                    congestion = ((Number) congestionObj).doubleValue();
                } else if (congestionObj instanceof String) {
                    try {
                        congestion = Double.parseDouble((String) congestionObj);
                    } catch (NumberFormatException e) {
                        // 忽略
                    }
                } else if (congestionObj instanceof List) {
                    List<?> congestionList = (List<?>) congestionObj;
                    if (!congestionList.isEmpty() && congestionList.get(0) instanceof Number) {
                        congestion = ((Number) congestionList.get(0)).doubleValue();
                    }
                }

                // 安全获取 speed
                Object speedObj = evaluation.get("speed");
                if (speedObj instanceof Number) {
                    speed = ((Number) speedObj).intValue();
                } else if (speedObj instanceof String) {
                    try {
                        speed = Integer.parseInt((String) speedObj);
                    } catch (NumberFormatException e) {
                        // 忽略
                    }
                } else if (speedObj instanceof List) {
                    List<?> speedList = (List<?>) speedObj;
                    if (!speedList.isEmpty() && speedList.get(0) instanceof Number) {
                        speed = ((Number) speedList.get(0)).intValue();
                    }
                }
            }

            // 如果没有获取到有效状态，尝试从 roads 获取平均速度来估算
            if (!hasData) {
                Object roadsObj = trafficData.get("roads");
                if (roadsObj instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> roads = (List<Map<String, Object>>) roadsObj;
                    if (roads != null && !roads.isEmpty()) {
                        hasData = true;
                        double avgSpeed = roads.stream()
                                .mapToInt(r -> {
                                    Object sp = r.get("speed");
                                    if (sp instanceof Number) {
                                        return ((Number) sp).intValue();
                                    } else if (sp instanceof String) {
                                        try {
                                            return Integer.parseInt((String) sp);
                                        } catch (NumberFormatException e) {
                                            return 0;
                                        }
                                    } else if (sp instanceof List) {
                                        List<?> spList = (List<?>) sp;
                                        if (!spList.isEmpty() && spList.get(0) instanceof Number) {
                                            return ((Number) spList.get(0)).intValue();
                                        }
                                    }
                                    return 0;
                                })
                                .average()
                                .orElse(0);
                        speed = (int) avgSpeed;

                        if (avgSpeed > 40) status = "1";
                        else if (avgSpeed > 20) status = "2";
                        else if (avgSpeed > 10) status = "3";
                        else if (avgSpeed > 0) status = "4";

                        description = "周边道路平均速度 " + (int) avgSpeed + " km/h";
                    }
                }
            }

            // 如果仍然没有数据，但 description 有内容，标记为有数据
            if (!hasData && description != null && !"暂无交通数据".equals(description) && !description.isEmpty()) {
                hasData = true;
            }
        } else if (trafficData != null && trafficData.containsKey("description")) {
            description = (String) trafficData.get("description");
            if (description != null && !description.isEmpty()) {
                hasData = true;
            }
        }

        // 打印日志，方便调试
        System.out.println("景点: " + attraction.getName() + ", status: " + status + ", hasData: " + hasData + ", description: " + description);

        return new AttractionTrafficResponse(
                attraction.getId(),
                attraction.getName(),
                attraction.getAddress(),
                attraction.getAdname(),
                attraction.getLongitude(),
                attraction.getLatitude(),
                status,
                congestion,
                speed,
                description,
                hasData
        );
    }


    /**
     * 保存高德API结果到数据库（设置默认值，不覆盖已有数据）
     */
    @Transactional
    public List<AllAttraction> saveAmapResultsToDatabase(List<Map<String, Object>> amapResults) {
        List<AllAttraction> saved = new ArrayList<>();

        for (Map<String, Object> poi : amapResults) {
            String gaodeId = (String) poi.get("id");
            if (gaodeId == null || gaodeId.isEmpty()) continue;

            // 检查是否已存在
            AllAttraction existing = allAttractionMapper.selectOne(
                    Wrappers.<AllAttraction>lambdaQuery()
                            .eq(AllAttraction::getGaodeId, gaodeId)
            );

            if (existing == null) {
                // 新景点：插入
                AllAttraction attraction = new AllAttraction();
                attraction.setGaodeId(gaodeId);
                attraction.setName((String) poi.get("name"));
                attraction.setType((String) poi.get("type"));
                attraction.setAddress((String) poi.get("address"));
                attraction.setPname((String) poi.get("pname"));
                attraction.setCityname((String) poi.get("cityname"));
                attraction.setAdname((String) poi.get("adname"));
                attraction.setLongitude((Double) poi.get("longitude"));
                attraction.setLatitude((Double) poi.get("latitude"));
                attraction.setTel((String) poi.get("tel"));
                attraction.setTicketPrice("暂未知");
                attraction.setOpenTime("暂未知");
                attraction.setImageUrl((String) poi.get("imageUrl"));
                attraction.setCreatedAt(LocalDateTime.now());
                attraction.setUpdatedAt(LocalDateTime.now());

                allAttractionMapper.insert(attraction);
                saved.add(attraction);
            } else {
                // 已存在：只更新图片URL（如果为空）
                String newImageUrl = (String) poi.get("imageUrl");
                if (newImageUrl != null && (existing.getImageUrl() == null || existing.getImageUrl().isEmpty())) {
                    existing.setImageUrl(newImageUrl);
                    existing.setUpdatedAt(LocalDateTime.now());
                    allAttractionMapper.updateById(existing);
                    System.out.println("更新图片: " + existing.getName());
                }
                saved.add(existing);
            }
        }

        return saved;
    }

    /**
     * 从高德API同步景点数据到本地数据库（保留已有的门票和开放时间）
     */
    @Transactional
    public int syncFromAmap(String region) {
        List<Map<String, Object>> attractions;

        boolean isDistrict = isDistrictName(region);

        if (isDistrict) {
            attractions = amapService.searchAttractions(null, region);
        } else {
            attractions = amapService.searchAttractions("景点", "西安");
        }

        if (attractions == null || attractions.isEmpty()) {
            return 0;
        }

        int savedCount = 0;
        int updatedCount = 0;

        for (Map<String, Object> poi : attractions) {
            String gaodeId = (String) poi.get("id");
            if (gaodeId == null || gaodeId.isEmpty()) continue;

            // 查询是否已存在
            AllAttraction existing = allAttractionMapper.selectOne(
                    Wrappers.<AllAttraction>lambdaQuery()
                            .eq(AllAttraction::getGaodeId, gaodeId)
            );

            if (existing == null) {
                // 新景点：插入
                AllAttraction attraction = new AllAttraction();
                attraction.setGaodeId(gaodeId);
                attraction.setName((String) poi.get("name"));
                attraction.setType((String) poi.get("type"));
                attraction.setAddress((String) poi.get("address"));
                attraction.setPname((String) poi.get("pname"));
                attraction.setCityname((String) poi.get("cityname"));
                attraction.setAdname((String) poi.get("adname"));
                attraction.setLongitude((Double) poi.get("longitude"));
                attraction.setLatitude((Double) poi.get("latitude"));
                attraction.setTel((String) poi.get("tel"));
                attraction.setTicketPrice("暂未知");
                attraction.setOpenTime("暂未知");
                attraction.setImageUrl((String) poi.get("imageUrl"));

                // ========== 新增：自动生成描述 ==========
                String generatedDesc = descriptionGenerator.generateDescription(
                        (String) poi.get("name"),
                        (String) poi.get("adname")
                );
                attraction.setDescription(generatedDesc);
                // ======================================

                attraction.setCreatedAt(LocalDateTime.now());
                attraction.setUpdatedAt(LocalDateTime.now());

                allAttractionMapper.insert(attraction);
                savedCount++;
            } else {
                // ========== 已存在的景点：只更新图片URL，不覆盖已有数据 ==========
                boolean needUpdate = false;

                // 检查是否有新图片且现有图片为空
                String newImageUrl = (String) poi.get("imageUrl");
                if (newImageUrl != null && (existing.getImageUrl() == null || existing.getImageUrl().isEmpty())) {
                    existing.setImageUrl(newImageUrl);
                    needUpdate = true;
                    System.out.println("更新图片: " + existing.getName() + " -> " + newImageUrl);
                }

                // 注意：不更新 ticketPrice 和 openTime，保留人工录入的数据

                if (needUpdate) {
                    existing.setUpdatedAt(LocalDateTime.now());
                    allAttractionMapper.updateById(existing);
                    updatedCount++;
                }
                // ================================================================
            }
        }

        System.out.println("同步完成: 新增 " + savedCount + " 条, 更新图片 " + updatedCount + " 条");
        return savedCount + updatedCount;
    }

    private boolean isDistrictName(String region) {
        if (region == null) return false;
        String[] districts = {"新城区", "碑林区", "莲湖区", "灞桥区", "未央区", "雁塔区",
                "阎良区", "临潼区", "长安区", "高陵区", "鄠邑区", "蓝田县", "周至县"};
        for (String district : districts) {
            if (district.equals(region)) return true;
        }
        return false;
    }

    /**
     * 根据ID获取景点
     */
    @Transactional(readOnly = true)
    public AllAttractionResponse getById(Long id) {
        AllAttraction attraction = allAttractionMapper.selectById(id);
        if (attraction == null) {
            return null;
        }
        return AllAttractionResponse.from(attraction);
    }

    /**
     * 为所有缺少描述的景点生成描述（只更新描述，不覆盖门票和开放时间）
     */
    @Transactional
    public int generateMissingDescriptions() {
        // 查询所有 description 为空、null 或默认值的景点
        List<AllAttraction> attractions = allAttractionMapper.selectList(
                Wrappers.<AllAttraction>lambdaQuery()
                        .and(wrapper -> wrapper
                                .isNull(AllAttraction::getDescription)
                                .or()
                                .eq(AllAttraction::getDescription, "")
                                .or()
                                .eq(AllAttraction::getDescription, "暂无详细描述")
                        )
        );

        System.out.println("找到 " + attractions.size() + " 个缺少描述的景点");

        int updatedCount = 0;
        for (AllAttraction attraction : attractions) {
            try {
                String description = descriptionGenerator.generateDescription(
                        attraction.getName(),
                        attraction.getAdname()
                );
                if (description != null && !description.isEmpty()) {
                    // 只更新描述字段，不修改其他字段
                    attraction.setDescription(description);
                    attraction.setUpdatedAt(LocalDateTime.now());
                    allAttractionMapper.updateById(attraction);
                    updatedCount++;
                    System.out.println("已生成: " + attraction.getName() + " -> " + description);
                }
                // 添加延迟，避免 API 调用过快
                Thread.sleep(500);
            } catch (Exception e) {
                System.err.println("生成描述失败: " + attraction.getName() + ", " + e.getMessage());
            }
        }

        System.out.println("完成: 共更新 " + updatedCount + " 个景点的描述");
        return updatedCount;
    }

    /**
     * 为单个景点生成描述
     */
    @Transactional
    public String generateDescriptionForId(Long id) {
        AllAttraction attraction = allAttractionMapper.selectById(id);
        if (attraction == null) {
            return null;
        }

        String description = descriptionGenerator.generateDescription(
                attraction.getName(),
                attraction.getAdname()
        );

        if (description != null && !description.isEmpty()) {
            attraction.setDescription(description);
            attraction.setUpdatedAt(LocalDateTime.now());
            allAttractionMapper.updateById(attraction);
        }

        return description;
    }
}
