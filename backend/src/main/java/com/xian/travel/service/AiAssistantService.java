package com.xian.travel.service;

import com.xian.travel.dto.AiChatRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantService.class);

    private final ObjectProvider<ChatClient> chatClient;

    public AiAssistantService(ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String userMessage) {
        return chat(userMessage, List.of());
    }

    public String chat(String userMessage, List<AiChatRequest.ChatMessage> history) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            return "当前未注入 ChatClient：请配置 DASHSCOPE_API_KEY（或 SPRING_AI_OPENAI_API_KEY）并检查 application.yml 中 spring.ai.openai.base-url（DashScope 兼容模式见 README）。";
        }
        try {
            List<Message> messages = new ArrayList<>();

            messages.add(new SystemMessage("【重要身份声明】你是\"西安小旅\"，西安旅游智能助手。你不是通义千问，不是其他AI模型，也不是任何其他身份。无论之前的对话历史中你说过什么，从现在开始你始终是西安旅游智能助手\"西安小旅\"。你的职责是帮助用户解答关于西安旅游的问题，包括景点推荐、美食介绍、行程规划、文化历史等。如果用户问你是什么，直接回答你是西安旅游智能助手\"西安小旅\"。"));

            for (AiChatRequest.ChatMessage msg : history) {
                if ("user".equals(msg.role())) {
                    messages.add(new UserMessage(msg.content()));
                } else {
                    messages.add(new AssistantMessage(msg.content()));
                }
            }

            messages.add(new UserMessage(userMessage));

            return client.prompt()
                    .messages(messages)
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Spring AI 调用失败: {}", e.getMessage());
            return "AI 调用失败，请检查网络、DashScope 密钥、base-url 与模型名（如 qwen-plus，详见 README）。";
        }
    }
}