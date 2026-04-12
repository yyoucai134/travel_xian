package com.xian.travel.service;

import com.xian.travel.dto.PostGenerationRequest;
import com.xian.travel.dto.PostGenerationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class PostGenerationService {

    private static final Logger log = LoggerFactory.getLogger(PostGenerationService.class);
    private final ObjectProvider<ChatClient> chatClient;
    private final Random random = new Random();

    public PostGenerationService(ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    public PostGenerationResponse generatePost(PostGenerationRequest request) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            return generateDefaultPost(request);
        }

        try {
            String prompt = buildPostPrompt(request);
            String response = client.prompt()
                    .user(prompt)
                    .call()
                    .content();

            return parsePostResponse(response, request.includeImage(), request.topic());
        } catch (Exception e) {
            log.warn("AI post generation failed: {}", e.getMessage());
            return generateDefaultPost(request);
        }
    }

    private String buildPostPrompt(PostGenerationRequest request) {
        Map<String, String> platformFormats = new HashMap<>();
        platformFormats.put("wechat", "微信朋友圈风格，简洁有趣，富有感染力，适合分享生活瞬间");
        platformFormats.put("weibo", "微博风格，活泼有趣，带有时尚感，适合吸引关注");
        platformFormats.put("douyin", "抖音风格，简短有力，富有节奏感，适合短视频配文");
        platformFormats.put("小红书", "小红书风格，详细实用，带有个人体验感，适合分享攻略");

        Map<String, String> styleDescriptions = new HashMap<>();
        styleDescriptions.put("casual", "轻松随意，口语化，自然真实");
        styleDescriptions.put("professional", "专业客观，信息丰富，有深度");
        styleDescriptions.put("emotional", "情感丰富，富有感染力，打动人心");
        styleDescriptions.put("humorous", "幽默风趣，轻松愉快，让人会心一笑");

        String platformFormat = platformFormats.getOrDefault(request.platform(), "通用社交媒体风格");
        String styleDescription = styleDescriptions.getOrDefault(request.style(), "自然真实的风格");

        return "请为我生成一篇关于'" + request.topic() + "'的社交媒体贴文，\n" +
                "发布平台：" + request.platform() + "（" + platformFormat + "）\n" +
                "内容风格：" + request.style() + "（" + styleDescription + "）\n" +
                "要求：\n" +
                "1. 生成一个吸引人的标题\n" +
                "2. 生成完整的贴文内容\n" +
                "3. 内容要符合所选平台的格式特点\n" +
                "4. 内容要符合所选的风格要求\n" +
                "5. 内容要与西安旅游相关\n" +
                "6. 格式要求：先输出标题，然后空一行，再输出内容\n" +
                "7. 不要有多余的解释，直接输出标题和内容\n" +
                "示例格式：\n" +
                "标题：西安之行，收获满满！\n" +
                "\n" +
                "内容：今天游览了兵马俑，震撼之余更感慨历史的厚重。中午在回民街品尝了正宗的肉夹馍，味道真是一绝！下午登上明城墙，骑行游览，俯瞰整个西安城，感觉穿越回了古代。西安，一座让人来了就不想走的城市！\n";
    }

    private PostGenerationResponse parsePostResponse(String response, boolean includeImage, String topic) {
        String[] parts = response.split("\\n\\n", 2);
        String title = "";
        String content = "";

        if (parts.length >= 2) {
            title = parts[0].replace("标题：", "").trim();
            content = parts[1].replace("内容：", "").trim();
        } else {
            title = "西安旅游分享";
            content = response;
        }

        String imageUrl = includeImage ? generateImageUrl(topic) : "";
        return new PostGenerationResponse(title, content, imageUrl);
    }

    private PostGenerationResponse generateDefaultPost(PostGenerationRequest request) {
        Map<String, String> defaultPosts = new HashMap<>();
        defaultPosts.put("兵马俑", "标题：震撼！世界第八大奇迹果然名不虚传\n\n今天参观了秦始皇兵马俑，眼前的景象让我惊呆了！几千个形态各异的陶俑排列整齐，仿佛随时准备出征。站在坑边，仿佛穿越回了秦朝，感受到了古代工匠的智慧和历史的厚重。西安，真是一座充满故事的城市！");
        defaultPosts.put("回民街", "标题：西安美食之旅，从回民街开始\n\n回民街真是美食天堂！肉夹馍、凉皮、羊肉泡馍、酸梅汤...每一样都让人回味无穷。推荐大家尝尝老米家的泡馍，味道正宗，分量足。在这里，既能品尝到地道的西安美食，又能感受到浓郁的民族风情。");
        defaultPosts.put("明城墙", "标题：骑行明城墙，俯瞰千年古都\n\n今天租了一辆自行车，在明城墙上骑行。微风拂面，阳光正好，从城墙上俯瞰西安城，古老与现代交织的景象尽收眼底。骑行一圈大约需要2小时，途中可以随时停下来拍照，感受这座城市的历史底蕴。");
        defaultPosts.put("大雁塔", "标题：大雁塔下，感受盛唐气象\n\n大雁塔是西安的标志性建筑，也是唐代佛教文化的重要遗产。站在塔下，仿佛能感受到盛唐时期的繁荣与昌盛。晚上的音乐喷泉表演更是精彩，灯光、音乐、水柱交织在一起，营造出梦幻般的氛围。");

        String defaultPost = defaultPosts.getOrDefault(request.topic(), "标题：西安之旅，难忘的回忆\n\n西安是一座历史悠久的城市，有着丰富的文化遗产和美食。无论是兵马俑、明城墙，还是回民街的小吃，都让人流连忘返。这里的一砖一瓦都承载着历史的故事，值得细细品味。");

        String[] parts = defaultPost.split("\\n\\n", 2);
        String title = parts[0].replace("标题：", "").trim();
        String content = parts[1].replace("内容：", "").trim();

        String imageUrl = request.includeImage() ? generateImageUrl(request.topic()) : "";
        return new PostGenerationResponse(title, content, imageUrl);
    }

    private String generateImageUrl(String topic) {
        Map<String, String> topicPrompts = new HashMap<>();
        topicPrompts.put("兵马俑", "Terracotta Army, ancient Chinese soldiers, museum, tourists visiting, historical site");
        topicPrompts.put("回民街", "Muslim Quarter in Xian, street food, traditional Chinese snacks, crowded street, colorful stalls");
        topicPrompts.put("明城墙", "Xian City Wall, ancient fortification, people cycling, panoramic view, traditional Chinese architecture");
        topicPrompts.put("大雁塔", "Giant Wild Goose Pagoda, Buddhist temple, ancient architecture, tourists, city view");
        topicPrompts.put("华清宫", "Huaqing Palace, Tang Dynasty royal garden, hot springs, historical site, beautiful scenery");
        topicPrompts.put("陕西历史博物馆", "Shaanxi History Museum, ancient artifacts, cultural relics, exhibition halls, visitors");

        String prompt = topicPrompts.getOrDefault(topic, "Xian travel, historical city, cultural heritage, tourists, beautiful scenery");
        return "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=" + prompt + "&image_size=landscape_16_9";
    }
}
