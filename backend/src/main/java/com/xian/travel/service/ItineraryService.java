package com.xian.travel.service;

import com.xian.travel.dto.ItineraryRequest;
import com.xian.travel.dto.ItineraryResponse;
import com.xian.travel.dto.ItineraryResponse.Activity;
import com.xian.travel.dto.ItineraryResponse.DayItinerary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItineraryService {

    private static final Logger log = LoggerFactory.getLogger(ItineraryService.class);
    private final ObjectProvider<ChatClient> chatClient;

    public ItineraryService(ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    public ItineraryResponse generateItinerary(ItineraryRequest request) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            // 返回默认行程
            return generateDefaultItinerary(request);
        }

        try {
            String prompt = buildItineraryPrompt(request);
            String response = client.prompt()
                    .user(prompt)
                    .call()
                    .content();

            return parseItineraryResponse(response, request.days());
        } catch (Exception e) {
            log.warn("AI itinerary generation failed: {}", e.getMessage());
            return generateDefaultItinerary(request);
        }
    }

    private String buildItineraryPrompt(ItineraryRequest request) {
        return "请为我生成一个西安" + request.days() + "天的旅行行程，\n" +
                "兴趣爱好：" + String.join("、", request.interests()) + "\n" +
                "预算类型：" + request.budget() + "\n" +
                "开始日期：" + request.startDate() + "\n" +
                "要求：\n" +
                "1. 每天的行程要合理安排时间，从早上到晚上\n" +
                "2. 包含西安的主要景点和特色美食\n" +
                "3. 行程要符合预算类型\n" +
                "4. 格式要求：按天分隔，每天包含时间、活动、描述\n" +
                "5. 不要有多余的解释，直接输出行程内容\n" +
                "示例格式：\n" +
                "第1天\n" +
                "09:00-11:30 兵马俑博物馆 参观世界第八大奇迹\n" +
                "12:30-13:30 兵马俑附近午餐 品尝当地特色美食\n" +
                "14:30-17:00 华清宫 游览唐代皇家园林\n" +
                "18:00-19:30 回民街 品尝西安特色小吃\n" +
                "第2天\n" +
                "09:00-11:00 陕西历史博物馆 了解陕西历史文化\n" +
                "11:30-12:30 大雁塔北广场 游览亚洲最大的音乐喷泉\n" +
                "12:30-13:30 大雁塔附近午餐 品尝当地特色美食\n" +
                "14:30-17:00 明城墙 骑行游览明代城墙\n";
    }

    private ItineraryResponse parseItineraryResponse(String response, int days) {
        List<DayItinerary> dayItineraries = new ArrayList<>();
        String[] daySections = response.split("第\\d+天");

        for (int i = 1; i < Math.min(daySections.length, days + 1); i++) {
            String daySection = daySections[i];
            List<Activity> activities = new ArrayList<>();

            String[] activityLines = daySection.split("\\n");
            for (String line : activityLines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // 解析活动行：时间 活动 描述
                String[] parts = line.split(" ", 3);
                if (parts.length >= 3) {
                    String time = parts[0];
                    String activity = parts[1];
                    String description = parts[2];
                    activities.add(new Activity(time, activity, description));
                }
            }

            if (!activities.isEmpty()) {
                dayItineraries.add(new DayItinerary(i, activities));
            }
        }

        // 如果解析失败，返回默认行程
        if (dayItineraries.isEmpty()) {
            return generateDefaultItinerary(new ItineraryRequest(days, List.of("历史文化", "美食"), "medium", "2026-04-12"));
        }

        return new ItineraryResponse(dayItineraries);
    }

    private ItineraryResponse generateDefaultItinerary(ItineraryRequest request) {
        List<DayItinerary> days = new ArrayList<>();

        // 第一天行程
        List<Activity> day1Activities = List.of(
                new Activity("09:00-11:30", "兵马俑博物馆", "参观世界第八大奇迹，了解秦代历史"),
                new Activity("12:30-13:30", "兵马俑附近午餐", "品尝当地特色美食"),
                new Activity("14:30-17:00", "华清宫", "游览唐代皇家园林"),
                new Activity("18:00-19:30", "回民街", "品尝西安特色小吃")
        );
        days.add(new DayItinerary(1, day1Activities));

        // 第二天行程
        if (request.days() >= 2) {
            List<Activity> day2Activities = List.of(
                    new Activity("09:00-11:00", "陕西历史博物馆", "了解陕西历史文化"),
                    new Activity("11:30-12:30", "大雁塔北广场", "游览亚洲最大的音乐喷泉"),
                    new Activity("12:30-13:30", "大雁塔附近午餐", "品尝当地特色美食"),
                    new Activity("14:30-17:00", "明城墙", "骑行游览明代城墙")
            );
            days.add(new DayItinerary(2, day2Activities));
        }

        // 第三天行程（如果需要）
        if (request.days() >= 3) {
            List<Activity> day3Activities = List.of(
                    new Activity("09:00-11:00", "小雁塔", "参观唐代佛教建筑"),
                    new Activity("11:30-12:30", "西安博物院", "了解西安历史文化"),
                    new Activity("12:30-13:30", "西安市区午餐", "品尝当地特色美食"),
                    new Activity("14:30-17:00", "大唐芙蓉园", "游览唐代皇家园林"),
                    new Activity("18:00-19:30", "大唐不夜城", "体验唐代文化街区")
            );
            days.add(new DayItinerary(3, day3Activities));
        }

        return new ItineraryResponse(days);
    }
}
