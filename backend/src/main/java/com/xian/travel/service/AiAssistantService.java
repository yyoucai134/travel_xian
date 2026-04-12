package com.xian.travel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

/**
 * Spring AI（OpenAI 兼容协议）对话：默认对接阿里云百炼 DashScope，密钥可用环境变量 {@code DASHSCOPE_API_KEY}。
 */
@Service
public class AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantService.class);

    private final ObjectProvider<ChatClient> chatClient;

    public AiAssistantService(ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String userMessage) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            return "当前未注入 ChatClient：请配置 DASHSCOPE_API_KEY（或 SPRING_AI_OPENAI_API_KEY）并检查 application.yml 中 spring.ai.openai.base-url（DashScope 兼容模式见 README）。";
        }
        try {
            return client.prompt()
                    .user(userMessage)
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Spring AI 调用失败: {}", e.getMessage());
            return "AI 调用失败，请检查网络、DashScope 密钥、base-url 与模型名（如 qwen-plus，详见 README）。";
        }
    }
}
