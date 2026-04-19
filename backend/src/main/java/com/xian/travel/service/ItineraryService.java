package com.xian.travel.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xian.travel.domain.Itinerary;
import com.xian.travel.domain.ItineraryActivity;
import com.xian.travel.domain.ItineraryDay;
import com.xian.travel.dto.ItineraryRequest;
import com.xian.travel.dto.ItineraryResponse;
import com.xian.travel.dto.ItineraryResponse.Activity;
import com.xian.travel.dto.ItineraryResponse.DayItinerary;
import com.xian.travel.mapper.ItineraryActivityMapper;
import com.xian.travel.mapper.ItineraryDayMapper;
import com.xian.travel.mapper.ItineraryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ItineraryService {

    private static final Logger log = LoggerFactory.getLogger(ItineraryService.class);
    private final ObjectProvider<ChatClient> chatClient;
    @Resource
    private WeatherService weatherService;
    @Resource
    private ItineraryMapper itineraryMapper;
    @Resource
    private ItineraryDayMapper itineraryDayMapper;
    @Resource
    private ItineraryActivityMapper itineraryActivityMapper;

    public ItineraryService(ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    public ItineraryResponse generateItinerary(ItineraryRequest request) {
        ChatClient client = chatClient.getIfAvailable();
        Map<String, Object> weatherData = null;
        String weatherInfo = "";
        
        try {
            weatherData = weatherService.getFullWeather("610100");
            weatherInfo = getWeatherInfoFromData(weatherData);
        } catch (Exception e) {
            log.warn("获取天气信息失败: {}", e.getMessage());
        }
        
        if (client == null) {
            return generateDefaultItinerary(request, weatherData);
        }

        try {
            String prompt = buildItineraryPrompt(request, weatherInfo);
            String response = client.prompt()
                    .user(prompt)
                    .call()
                    .content();

            return parseItineraryResponse(response, request.days(), weatherData);
        } catch (Exception e) {
            log.warn("AI itinerary generation failed: {}", e.getMessage());
            return generateDefaultItinerary(request, weatherData);
        }
    }

    public ItineraryResponse modifyItinerary(ItineraryRequest request) {
        ChatClient client = chatClient.getIfAvailable();
        Map<String, Object> weatherData = null;
        String weatherInfo = "";
        
        try {
            weatherData = weatherService.getFullWeather("610100");
            weatherInfo = getWeatherInfoFromData(weatherData);
        } catch (Exception e) {
            log.warn("获取天气信息失败: {}", e.getMessage());
        }
        
        if (client == null) {
            return generateDefaultItinerary(request, weatherData);
        }

        try {
            String prompt = buildModifyItineraryPrompt(request, weatherInfo);
            String response = client.prompt()
                    .user(prompt)
                    .call()
                    .content();

            return parseItineraryResponse(response, request.days(), weatherData);
        } catch (Exception e) {
            log.warn("AI itinerary modification failed: {}", e.getMessage());
            return generateDefaultItinerary(request, weatherData);
        }
    }

    public String optimizePost(String content) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            return content; // 如果没有AI客户端，返回原始内容
        }

        try {
            String prompt = buildOptimizePostPrompt(content);
            String response = client.prompt()
                    .user(prompt)
                    .call()
                    .content();

            return response;
        } catch (Exception e) {
            log.warn("AI post optimization failed: {}", e.getMessage());
            return content;
        }
    }

    private String getWeatherInfo(String startDate) {
        try {
            Map<String, Object> weatherData = weatherService.getFullWeather("610100"); // 西安城市编码
            return "天气信息：" + weatherData.toString();
        } catch (Exception e) {
            log.warn("Failed to get weather info: {}", e.getMessage());
            return "天气信息获取失败，使用默认天气";
        }
    }
    
    private String getWeatherInfoFromData(Map<String, Object> weatherData) {
        if (weatherData == null) {
            return "天气信息获取失败";
        }
        StringBuilder info = new StringBuilder("天气信息：\n");
        if (weatherData.get("lives") != null) {
            info.append("实时天气：").append(weatherData.get("lives").toString()).append("\n");
        }
        if (weatherData.get("forecasts") != null) {
            info.append("天气预报：").append(weatherData.get("forecasts").toString());
        }
        return info.toString();
    }

    private String buildItineraryPrompt(ItineraryRequest request, String weatherInfo) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请为我生成一个西安").append(request.days()).append("天的旅行行程，\n");
        prompt.append("出行人数：").append(request.people()).append("人\n");
        prompt.append("预算类型：").append(request.budget()).append("\n");
        prompt.append("兴趣爱好：").append(String.join("、", request.interests())).append("\n");
        prompt.append("开始日期：").append(request.startDate()).append("\n");
        
        if (request.preferences() != null && !request.preferences().isEmpty()) {
            prompt.append("出行偏好：").append(String.join("、", request.preferences())).append("\n");
        }
        
        if (request.specialNeeds() != null && !request.specialNeeds().isEmpty()) {
            prompt.append("特殊需求：").append(String.join("、", request.specialNeeds())).append("\n");
        }
        
        prompt.append(weatherInfo).append("\n");
        
        prompt.append("要求：\n");
        prompt.append("1. 每天的行程要合理安排时间，从早上到晚上\n");
        prompt.append("2. 包含西安的主要景点和特色美食\n");
        prompt.append("3. 行程要符合预算类型\n");
        prompt.append("4. 根据天气情况合理安排室内外活动\n");
        prompt.append("5. 考虑特殊需求，如推轮椅、带宠物等\n");
        prompt.append("6. 格式要求：按天分隔，每天包含时间、活动、描述\n");
        prompt.append("7. 不要有多余的解释，直接输出行程内容\n");
        prompt.append("示例格式：\n");
        prompt.append("第1天\n");
        prompt.append("09:00-11:30 兵马俑博物馆 参观世界第八大奇迹\n");
        prompt.append("12:30-13:30 兵马俑附近午餐 品尝当地特色美食\n");
        prompt.append("14:30-17:00 华清宫 游览唐代皇家园林\n");
        prompt.append("18:00-19:30 回民街 品尝西安特色小吃\n");
        prompt.append("第2天\n");
        prompt.append("09:00-11:00 陕西历史博物馆 了解陕西历史文化\n");
        prompt.append("11:30-12:30 大雁塔北广场 游览亚洲最大的音乐喷泉\n");
        prompt.append("12:30-13:30 大雁塔附近午餐 品尝当地特色美食\n");
        prompt.append("14:30-17:00 明城墙 骑行游览明代城墙\n");
        
        return prompt.toString();
    }

    private String buildModifyItineraryPrompt(ItineraryRequest request, String weatherInfo) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请根据以下信息修改旅行行程：\n");
        prompt.append("出行天数：").append(request.days()).append("天\n");
        prompt.append("出行人数：").append(request.people()).append("人\n");
        prompt.append("预算类型：").append(request.budget()).append("\n");
        prompt.append("兴趣爱好：").append(String.join("、", request.interests())).append("\n");
        prompt.append("开始日期：").append(request.startDate()).append("\n");
        
        if (request.preferences() != null && !request.preferences().isEmpty()) {
            prompt.append("出行偏好：").append(String.join("、", request.preferences())).append("\n");
        }
        
        if (request.specialNeeds() != null && !request.specialNeeds().isEmpty()) {
            prompt.append("特殊需求：").append(String.join("、", request.specialNeeds())).append("\n");
        }
        
        prompt.append(weatherInfo).append("\n");
        
        if (request.existingItinerary() != null && !request.existingItinerary().isEmpty()) {
            prompt.append("现有行程：\n");
            for (ItineraryRequest.DayItinerary day : request.existingItinerary()) {
                prompt.append("第").append(day.day()).append("天\n");
                for (ItineraryRequest.Activity activity : day.activities()) {
                    prompt.append(activity.time()).append(" ").append(activity.activity()).append(" ").append(activity.description()).append("\n");
                }
            }
        }
        
        prompt.append("要求：\n");
        prompt.append("1. 根据用户需求修改行程，保持行程的合理性\n");
        prompt.append("2. 考虑天气情况，合理安排室内外活动\n");
        prompt.append("3. 考虑特殊需求，如推轮椅、带宠物等\n");
        prompt.append("4. 格式要求：按天分隔，每天包含时间、活动、描述\n");
        prompt.append("5. 不要有多余的解释，直接输出修改后的行程内容\n");
        
        return prompt.toString();
    }

    private String buildOptimizePostPrompt(String content) {
        return "请优化以下旅行贴文，使其更加生动、吸引人，同时保持原意：\n" + content;
    }

    private ItineraryResponse parseItineraryResponse(String response, int days, Map<String, Object> weatherData) {
        List<DayItinerary> dayItineraries = new ArrayList<>();
        String[] daySections = response.split("第\\d+天");

        for (int i = 1; i < Math.min(daySections.length, days + 1); i++) {
            String daySection = daySections[i];
            List<Activity> activities = new ArrayList<>();

            String[] activityLines = daySection.split("\\n");
            for (String line : activityLines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(" ", 3);
                if (parts.length >= 3) {
                    String time = parts[0];
                    String activity = parts[1];
                    String description = parts[2];
                    activities.add(new Activity(time, activity, description));
                }
            }

            if (!activities.isEmpty()) {
                String weather = getWeatherForDay(i, weatherData);
                dayItineraries.add(new DayItinerary(i, activities, weather));
            }
        }

        if (dayItineraries.isEmpty()) {
            return generateDefaultItinerary(new ItineraryRequest("默认行程", days, 1, "medium", List.of("历史文化", "美食"), "2026-04-12", null, null, null), weatherData);
        }

        return new ItineraryResponse(dayItineraries);
    }
    
    private String getWeatherForDay(int day, Map<String, Object> weatherData) {
        if (weatherData == null) {
            return "晴，15-25℃";
        }
        try {
            Object forecastsObj = weatherData.get("forecasts");
            if (forecastsObj != null) {
                com.alibaba.fastjson.JSONArray forecasts = (com.alibaba.fastjson.JSONArray) forecastsObj;
                if (forecasts != null && !forecasts.isEmpty()) {
                    Object firstItem = forecasts.get(0);
                    if (firstItem instanceof com.alibaba.fastjson.JSONObject) {
                        com.alibaba.fastjson.JSONObject forecastObj = (com.alibaba.fastjson.JSONObject) firstItem;
                        com.alibaba.fastjson.JSONArray casts = forecastObj.getJSONArray("casts");
                        if (casts != null && day <= casts.size()) {
                            com.alibaba.fastjson.JSONObject dayCast = casts.getJSONObject(day - 1);
                            if (dayCast != null) {
                                String dayWeather = dayCast.getString("daytemp") + "℃";
                                String nightTemp = dayCast.getString("nighttemp") + "℃";
                                String weather = dayCast.getString("dayweather");
                                return weather + "，" + dayWeather + "/" + nightTemp;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("解析天气预报失败: {}", e.getMessage());
        }
        return "晴，15-25℃";
    }

    private ItineraryResponse generateDefaultItinerary(ItineraryRequest request, Map<String, Object> weatherData) {
        List<DayItinerary> days = new ArrayList<>();

        List<Activity> day1Activities = List.of(
                new Activity("09:00-11:30", "兵马俑博物馆", "参观世界第八大奇迹，了解秦代历史"),
                new Activity("12:30-13:30", "兵马俑附近午餐", "品尝当地特色美食"),
                new Activity("14:30-17:00", "华清宫", "游览唐代皇家园林"),
                new Activity("18:00-19:30", "回民街", "品尝西安特色小吃")
        );
        days.add(new DayItinerary(1, day1Activities, getWeatherForDay(1, weatherData)));

        if (request.days() >= 2) {
            List<Activity> day2Activities = List.of(
                    new Activity("09:00-11:00", "陕西历史博物馆", "了解陕西历史文化"),
                    new Activity("11:30-12:30", "大雁塔北广场", "游览亚洲最大的音乐喷泉"),
                    new Activity("12:30-13:30", "大雁塔附近午餐", "品尝当地特色美食"),
                    new Activity("14:30-17:00", "明城墙", "骑行游览明代城墙")
            );
            days.add(new DayItinerary(2, day2Activities, getWeatherForDay(2, weatherData)));
        }

        if (request.days() >= 3) {
            List<Activity> day3Activities = List.of(
                    new Activity("09:00-11:00", "小雁塔", "参观唐代佛教建筑"),
                    new Activity("11:30-12:30", "西安博物院", "了解西安历史文化"),
                    new Activity("12:30-13:30", "西安市区午餐", "品尝当地特色美食"),
                    new Activity("14:30-17:00", "大唐芙蓉园", "游览唐代皇家园林"),
                    new Activity("18:00-19:30", "大唐不夜城", "体验唐代文化街区")
            );
            days.add(new DayItinerary(3, day3Activities, getWeatherForDay(3, weatherData)));
        }

        return new ItineraryResponse(days);
    }

    public Long saveItinerary(Long userId, String name, ItineraryRequest request, ItineraryResponse response) {
        try {
            // 保存行程主表
            Itinerary itinerary = new Itinerary();
            itinerary.setUserId(userId);
            itinerary.setName(name);
            itinerary.setDays(request.days());
            itinerary.setPeople(request.people());
            itinerary.setBudget(request.budget());
            itinerary.setStartDate(LocalDateTime.parse(request.startDate() + "T00:00:00"));
            itinerary.setInterests(String.join(",", request.interests()));
            itinerary.setPreferences(request.preferences() != null ? String.join(",", request.preferences()) : null);
            itinerary.setSpecialNeeds(request.specialNeeds() != null ? String.join(",", request.specialNeeds()) : null);
            
            // 构建行程内容
            StringBuilder content = new StringBuilder();
            for (DayItinerary day : response.days()) {
                content.append("第").append(day.day()).append("天\n");
                for (Activity activity : day.activities()) {
                    content.append(activity.time()).append(" ").append(activity.activity()).append(" ").append(activity.description()).append("\n");
                }
            }
            itinerary.setContent(content.toString());
            
            itineraryMapper.insert(itinerary);
            
            // 保存行程日程
            for (DayItinerary dayItinerary : response.days()) {
                ItineraryDay day = new ItineraryDay();
                day.setItineraryId(itinerary.getId());
                day.setDayNumber(dayItinerary.day());
                day.setWeather(dayItinerary.weather());
                itineraryDayMapper.insert(day);
                
                // 保存活动
                int sortOrder = 1;
                for (Activity activity : dayItinerary.activities()) {
                    ItineraryActivity itineraryActivity = new ItineraryActivity();
                    itineraryActivity.setDayId(day.getId());
                    itineraryActivity.setTimeSlot(activity.time());
                    itineraryActivity.setActivity(activity.activity());
                    itineraryActivity.setDescription(activity.description());
                    itineraryActivity.setSortOrder(sortOrder++);
                    itineraryActivityMapper.insert(itineraryActivity);
                }
            }
            
            return itinerary.getId();
        } catch (Exception e) {
            log.error("保存行程失败: {}", e.getMessage());
            throw new RuntimeException("保存行程失败", e);
        }
    }

    public List<Itinerary> getUserItineraries(Long userId) {
        try {
            QueryWrapper<Itinerary> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId)
                   .orderByDesc("created_at");
            return itineraryMapper.selectList(wrapper);
        } catch (Exception e) {
            log.error("获取用户行程失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    public Itinerary getItineraryById(Long id, Long userId) {
        try {
            QueryWrapper<Itinerary> wrapper = new QueryWrapper<>();
            wrapper.eq("id", id);
            return itineraryMapper.selectOne(wrapper);
        } catch (Exception e) {
            log.error("获取行程详情失败: {}", e.getMessage());
            return null;
        }
    }

    public ItineraryResponse getItineraryDetails(Long id, Long userId) {
        try {
            // 获取行程主表
            Itinerary itinerary = getItineraryById(id, userId);
            if (itinerary == null) {
                return null;
            }
            
            // 直接从行程内容生成响应
            // 这种方式可以避免查询不存在的数据库字段
            String content = itinerary.getContent();
            if (content == null || content.isEmpty()) {
                return null;
            }
            
            List<DayItinerary> dayItineraries = new ArrayList<>();
            String[] daySections = content.split("第\\d+天");
            
            for (int i = 1; i < daySections.length; i++) {
                String daySection = daySections[i];
                List<Activity> activities = new ArrayList<>();
                
                String[] activityLines = daySection.split("\\n");
                for (String line : activityLines) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    
                    String[] parts = line.split(" ", 3);
                    if (parts.length >= 3) {
                        String time = parts[0];
                        String activity = parts[1];
                        String description = parts[2];
                        activities.add(new Activity(time, activity, description));
                    }
                }
                
                if (!activities.isEmpty()) {
                    // 这里可以从数据库中获取天气信息，或者使用默认值
                    String weather = "晴，15-25℃";
                    dayItineraries.add(new DayItinerary(i, activities, weather));
                }
            }
            
            if (dayItineraries.isEmpty()) {
                return null;
            }
            
            return new ItineraryResponse(dayItineraries);
        } catch (Exception e) {
            log.error("获取行程详情失败: {}", e.getMessage());
            return null;
        }
    }
}

