package com.xian.travel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class DescriptionGeneratorService {

    private static final Logger log = LoggerFactory.getLogger(DescriptionGeneratorService.class);

    private final ObjectProvider<ChatClient> chatClient;

    public DescriptionGeneratorService(ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 根据景点名称生成描述（20-50字）
     */
    public String generateDescription(String attractionName, String district) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            log.warn("ChatClient 不可用，使用默认描述");
            return getDefaultDescription(attractionName);
        }

        try {
            String prompt = String.format(
                    "请为西安的景点「%s」写一段简短介绍，20-50个字。要求：简洁、有吸引力、突出景点特色。只输出介绍内容，不要有其他说明。",
                    attractionName
            );

            String description = client.prompt()
                    .user(prompt)
                    .call()
                    .content();

            // 清理和截取
            if (description != null) {
                description = description.trim();
                if (description.length() > 150) {
                    description = description.substring(0, 150);
                }
                return description;
            }
        } catch (Exception e) {
            log.warn("AI 生成描述失败: {}", e.getMessage());
        }

        return getDefaultDescription(attractionName);
    }

    /**
     * 备用默认描述
     */
    private String getDefaultDescription(String name) {
        return name + "是西安著名的旅游景点，历史悠久，文化底蕴深厚，值得一游。";
    }
}