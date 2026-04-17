package com.xian.travel.service;

import com.xian.travel.dto.PostGenerationRequest;
import com.xian.travel.dto.PostGenerationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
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
            log.warn("ChatClient not available, using default post");
            return generateRandomDefaultPost(request);
        }

        try {
            String prompt = buildPostPrompt(request);
            log.debug("Generating post with prompt: {}", prompt);
            String response = client.prompt()
                    .user(prompt)
                    .call()
                    .content();
            log.debug("AI response: {}", response);

            return parsePostResponse(response, request.includeImage(), request.topic());
        } catch (Exception e) {
            log.error("AI post generation failed: {}", e.getMessage(), e);
            return generateRandomDefaultPost(request);
        }
    }

    private PostGenerationResponse generateRandomDefaultPost(PostGenerationRequest request) {
        String topic = request.topic();
        String length = request.length();
        log.debug("根据主题生成随机帖子: {}, 长度: {}", topic, length);

        // 提取关键词
        String keyword = extractKeyword(topic);

        // 生成随机标题和内容
        String title = generateRandomTitle(keyword, topic);
        String content = generateRandomContent(keyword, topic, length);

        log.debug("生成的标题: {}", title);
        log.debug("生成的内容: {}", content);

        String imageUrl = request.includeImage() ? generateImageUrl(keyword) : "";
        return new PostGenerationResponse(title, content, imageUrl);
    }

    private String extractKeyword(String topic) {
        // 简单的关键词提取逻辑
        Map<String, String> keywordMap = new HashMap<>();
        keywordMap.put("兵马俑", "兵马俑");
        keywordMap.put("回民街", "回民街");
        keywordMap.put("明城墙", "明城墙");
        keywordMap.put("大雁塔", "大雁塔");
        keywordMap.put("华清宫", "华清宫");
        keywordMap.put("陕西历史博物馆", "陕西历史博物馆");

        for (Map.Entry<String, String> entry : keywordMap.entrySet()) {
            if (topic.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return "西安"; // 默认关键词
    }

    private String generateRandomTitle(String keyword, String topic) {
        List<String> titleTemplates = Arrays.asList(
            "%s，%s之旅",
            "探索%s的%s",
            "%s，%s的魅力",
            "%s，一场%s的邂逅",
            "%s，%s的惊喜",
            "%s，%s的故事",
            "%s，%s的记忆",
            "%s，%s的发现"
        );

        String template = titleTemplates.get(random.nextInt(titleTemplates.size()));

        // 根据关键词和主题生成标题
        if (keyword.equals("西安")) {
            return String.format(template, topic, "西安");
        } else {
            String secondPart = topic.replace(keyword, "").trim();
            if (secondPart.isEmpty()) {
                secondPart = "西安";
            }
            return String.format(template, keyword, secondPart);
        }
    }

    private String generateRandomContent(String keyword, String topic, String length) {
        List<String> contentTemplates = Arrays.asList(
            "今天来到了%s，%s。这里的景色真是太美了，让人流连忘返。站在这里，仿佛能感受到历史的厚重与文化的底蕴。",
            "%s是西安的标志性景点之一，%s。在这里，我感受到了西安的独特魅力，也学到了很多历史知识。",
            "终于来到了%s，%s。这里的一切都让我感到新奇和兴奋，是一次难忘的旅行体验。",
            "%s的景色真是令人惊叹，%s。每一处都充满了故事，等待着人们去发现和探索。",
            "在%s，%s。这里的历史文化底蕴深厚，是了解西安历史的重要窗口。",
            "%s之旅，%s。这里的风景如画，让我感受到了大自然的魅力和历史的韵味。",
            "来到%s，%s。这里的建筑风格独特，文化内涵丰富，是西安不可错过的景点。",
            "%s的美景让我陶醉，%s。在这里，我度过了一段美好的时光，留下了难忘的回忆。"
        );

        String template = contentTemplates.get(random.nextInt(contentTemplates.size()));

        // 根据关键词和主题生成内容
        String description = generateDescription(keyword);
        String content = String.format(template, keyword, description);

        // 根据长度参数扩展内容
        int lengthNum = Integer.parseInt(length.replace("字", ""));
        if (content.length() < lengthNum - 10) {
            content = expandContent(content, keyword, lengthNum);
        }

        return content;
    }

    private String expandContent(String content, String keyword, int lengthNum) {
        List<String> generalExpansions = Arrays.asList(
            "这里的空气清新怡人，让人心旷神怡。",
            "阳光透过树叶洒下斑驳的光影，美不胜收。",
            "微风拂过，带来阵阵清香，令人陶醉。",
            "站在这里，能够感受到历史的厚重与文化的底蕴。",
            "周围的游客们都在拍照留念，我也忍不住拍了几张。",
            "这里的氛围非常独特，让人流连忘返。",
            "我特意穿了舒适的鞋子来这里，慢慢走慢慢看。",
            "这次旅行让我对西安有了更深的了解和感情。",
            "我建议大家安排足够的时间在这里细细品味。",
            "这里的交通很便利，可以轻松到达。",
            "门票价格合理，性价比很高。",
            "服务人员态度很好，讲解也很专业。",
            "周边设施完善，休息区干净整洁。",
            "这次游览让我收获满满，不虚此行。",
            "我会把这里推荐给更多的朋友。"
        );

        Map<String, List<String>> keywordSpecificExpansions = new HashMap<>();
        keywordSpecificExpansions.put("兵马俑", Arrays.asList(
            "那些陶俑排列整齐，气势恢宏，让人震撼。",
            "每一个陶俑的表情都不同，栩栩如生，令人惊叹。",
            "考古学家们的智慧和努力让我敬佩不已。",
            "在这里，我仿佛穿越到了秦朝，感受到了那个时代的辉煌。",
            "二号坑和三号坑各有特色，都值得细细观看。",
            "秦始皇陵的建造展现了古代中国的强大国力。",
            "这些文物是中华文明的瑰宝，承载着厚重的历史。",
            "听导游讲解了很多关于秦朝的历史故事，收获颇丰。",
            "站在这些陶俑面前，我感受到了中华文明的伟大。",
            "这里的展示方式很先进，让我更好地了解了历史。"
        ));

        keywordSpecificExpansions.put("回民街", Arrays.asList(
            "街道两旁的店铺琳琅满目，各种美食让人目不暇接。",
            "空气中弥漫着各种小吃的香味，让人垂涎欲滴。",
            "我尝了肉夹馍，外酥里嫩，味道超级棒。",
            "凉皮爽滑可口，酸辣适中，非常解馋。",
            "羊肉泡馍的汤底浓郁，羊肉鲜嫩无比。",
            "这里汇聚了西安各种特色美食，吃货的天堂。",
            "我买了很多特产带回家，家人朋友都很喜欢。",
            "晚上的回民街灯火通明，更加热闹非凡。",
            "当地人的热情好客让我感到温暖。",
            "这里的物价比较实惠，可以放开吃。"
        ));

        keywordSpecificExpansions.put("明城墙", Arrays.asList(
            "城墙高大雄伟，漫步其上，仿佛穿越回了古代。",
            "租一辆自行车环城骑行，是最好的游览方式。",
            "从城墙上俯瞰西安城，现代与古老交相辉映。",
            "城墙上的箭楼和城门楼保存完好，很有历史感。",
            "傍晚时分在城墙上骑车，看夕阳西下，非常浪漫。",
            "城墙全长13多公里，骑行一周大约需要两个小时。",
            "这里的夜景也很美，灯火辉煌，别有一番风味。",
            "我遇到了很多同样爱好摄影的游客，互相交流经验。",
            "城墙见证了西安的沧桑变化，让人感慨万千。",
            "建议傍晚时分来，既可以看到日落，又可以看夜景。"
        ));

        keywordSpecificExpansions.put("大雁塔", Arrays.asList(
            "大雁塔是唐代建筑的杰出代表，体现了古代工匠的智慧。",
            "塔身高大挺拔，在阳光下显得格外庄严。",
            "音乐喷泉表演非常壮观，水柱随着音乐舞动。",
            "晚上的灯光秀让大雁塔更加璀璨夺目。",
            "我登上了塔顶，俯瞰整个西安城，视野开阔。",
            "这里是为纪念玄奘法师取经归来而建的。",
            "塔内的楼梯狭窄陡峭，攀爬时要注意安全。",
            "广场上的鸽子成群结队，游客们都在喂食拍照。",
            "大慈恩寺的环境清幽，是个静心的好地方。",
            "这里的文化底蕴深厚，让我对佛教有了更多了解。"
        ));

        keywordSpecificExpansions.put("华清宫", Arrays.asList(
            "华清宫是唐代皇家园林，这里曾是杨贵妃沐浴的地方。",
            "温泉水滑洗凝脂，让人浮想联翩。",
            "《长恨歌》实景演出非常震撼，演绎了唐玄宗和杨贵妃的爱情故事。",
            "这里的园林景色优美，亭台楼阁错落有致。",
            "我泡了温泉，身心都得到了放松。",
            "五间厅的墙壁上还保留着当年的弹孔痕迹。",
            "西安事变的历史在这里发生，让人回忆那段峥嵘岁月。",
            "御汤遗址博物馆展示了古代温泉设施的精巧设计。",
            "这里的建筑华丽精美，体现了盛唐时期的繁荣。",
            "晚上的华清宫灯火通明，更加神秘美丽。"
        ));

        keywordSpecificExpansions.put("陕西历史博物馆", Arrays.asList(
            "博物馆的馆藏丰富，件件都是稀世珍宝。",
            "我在这里看到了珍贵的青铜器，每一件都精美绝伦。",
            "唐代壁画展厅让我感受到了盛唐的繁荣与辉煌。",
            "讲解员的专业讲解让我对历史有了更深的理解。",
            "这里是中国第一座大型现代化博物馆。",
            "我用了整整一天的时间才勉强看完所有展厅。",
            "文创产品很有特色，我买了几件作为纪念。",
            "免费参观但需要提前预约，建议提前做好准备。",
            "电子讲解器很实用，可以随时了解文物背后的故事。",
            "这里的文物涵盖了从远古到近代的漫长历史。"
        ));

        keywordSpecificExpansions.put("西安", Arrays.asList(
            "西安是中华文明的重要发祥地之一，历史悠久。",
            "这座古城承载着十三朝古都的辉煌记忆。",
            "城内外古迹众多，处处都是历史的痕迹。",
            "西安的美食文化源远流长，让人回味无穷。",
            "这座城市的现代与古老完美融合，别有魅力。",
            "我在这里遇到了很多热情的当地人，感受到了西安人的好客。",
            "西安的夜景很美，灯火辉煌中的古城墙更显韵味。",
            "这座城市有着独特的魅力，让人来了就不想走。",
            "我对西安的历史文化有了更深入的了解和热爱。",
            "西安，一座来了就不想走的城市！"
        ));

        int currentLength = content.length();
        log.debug("初始内容长度: {}, 目标长度: {}", currentLength, lengthNum);

        List<String> usedExpansions = new ArrayList<>();
        int maxIterations = 100;
        int iterations = 0;

        while (currentLength < lengthNum - 5 && iterations < maxIterations) {
            List<String> specificExpansions = keywordSpecificExpansions.getOrDefault(keyword, generalExpansions);
            List<String> availableExpansions = new ArrayList<>(specificExpansions);
            availableExpansions.addAll(generalExpansions);
            availableExpansions.removeAll(usedExpansions);

            if (availableExpansions.isEmpty()) {
                availableExpansions = specificExpansions;
                usedExpansions.clear();
            }

            String expansion = availableExpansions.get(random.nextInt(availableExpansions.size()));
            usedExpansions.add(expansion);
            content += " " + expansion;
            currentLength = content.length();
            iterations++;
            log.debug("添加扩展后长度: {}", currentLength);
        }

        if (currentLength < lengthNum - 5) {
            List<String> finalExpansions = Arrays.asList(
                "这次西安之旅给我留下了深刻的印象，我会永远铭记这段美好的回忆。",
                "如果你也想去西安旅游，我强烈推荐这个地方，一定会让你收获满满。",
                "西安的美需要你亲自来体验，相信你一定会爱上这座城市。",
                "这次旅行让我感受到了中华文明的博大精深，强烈推荐大家来看看。"
            );
            String finalExpansion = finalExpansions.get(random.nextInt(finalExpansions.size()));
            content += " " + finalExpansion;
        }

        log.debug("最终内容长度: {}", content.length());
        return content;
    }

    private String generateDescription(String keyword) {
        Map<String, List<String>> descriptions = new HashMap<>();

        descriptions.put("兵马俑", Arrays.asList(
            "看到了震撼的陶俑阵容，仿佛穿越回了秦朝",
            "感受到了古代工匠的智慧和历史的厚重",
            "参观了世界第八大奇迹，被眼前的景象惊呆了",
            "了解了秦始皇陵的历史，对古代文明有了更深的认识",
            "看到了形态各异的陶俑，每一个都栩栩如生"
        ));

        descriptions.put("回民街", Arrays.asList(
            "品尝了各种美食，肉夹馍、凉皮、羊肉泡馍都很美味",
            "感受到了浓郁的民族风情，街道上人来人往很热闹",
            "找到了很多特色小吃，味道正宗，价格实惠",
            "体验了西安的美食文化，大饱口福",
            "在小吃街上逛了很久，买了很多当地特产"
        ));

        descriptions.put("明城墙", Arrays.asList(
            "骑自行车环游了城墙，俯瞰整个西安城",
            "感受到了古代城防的宏伟，历史感十足",
            "在城墙上散步，欣赏了西安的城市风光",
            "了解了明城墙的历史，对古代建筑有了更深的认识",
            "在城墙上看了日落，景色非常美丽"
        ));

        descriptions.put("大雁塔", Arrays.asList(
            "参观了唐代建筑的杰作，感受到了盛唐气象",
            "看到了音乐喷泉表演，灯光、音乐、水柱交织在一起",
            "了解了玄奘法师的故事，对佛教文化有了更深的认识",
            "在大雁塔周围散步，欣赏了美丽的景色",
            "登上了大雁塔，俯瞰了整个西安城"
        ));

        descriptions.put("华清宫", Arrays.asList(
            "参观了唐代皇家园林，感受到了皇家气派",
            "看到了美丽的园林景色，湖水清澈，绿树成荫",
            "了解了唐明皇和杨贵妃的故事，感受到了历史的韵味",
            "在温泉区放松了身心，体验了皇家温泉",
            "欣赏了《长恨歌》表演，场面宏大，非常震撼"
        ));

        descriptions.put("陕西历史博物馆", Arrays.asList(
            "参观了丰富的文物展览，了解了陕西的历史文化",
            "看到了很多珍贵的历史文物，如兵马俑、青铜器等",
            "感受到了陕西历史的厚重，对中国古代文明有了更深的认识",
            "在博物馆里学习了很多历史知识，收获颇丰",
            "欣赏了精美的古代艺术品，感受到了古代工匠的智慧"
        ));

        descriptions.put("西安", Arrays.asList(
            "感受到了这座历史名城的独特魅力",
            "参观了很多历史景点，了解了西安的历史文化",
            "品尝了当地美食，体验了西安的饮食文化",
            "在古城里散步，感受到了浓厚的历史氛围",
            "认识了很多当地朋友，了解了西安的风土人情"
        ));

        List<String> descList = descriptions.getOrDefault(keyword, descriptions.get("西安"));
        return descList.get(random.nextInt(descList.size()));
    }

    private String buildPostPrompt(PostGenerationRequest request) {
        Map<String, String> platformFormats = new HashMap<>();
        platformFormats.put("微信朋友圈", "微信朋友圈风格，简洁有趣，富有感染力，适合分享生活瞬间");
        platformFormats.put("微博", "微博风格，活泼有趣，带有时尚感，适合吸引关注");
        platformFormats.put("抖音", "抖音风格，简短有力，富有节奏感，适合短视频配文");
        platformFormats.put("小红书", "小红书风格，详细实用，带有个人体验感，适合分享攻略");
        platformFormats.put("wechat", "微信朋友圈风格，简洁有趣，富有感染力，适合分享生活瞬间");
        platformFormats.put("weibo", "微博风格，活泼有趣，带有时尚感，适合吸引关注");
        platformFormats.put("douyin", "抖音风格，简短有力，富有节奏感，适合短视频配文");
        platformFormats.put("xiaohongshu", "小红书风格，详细实用，带有个人体验感，适合分享攻略");

        Map<String, String> styleDescriptions = new HashMap<>();
        styleDescriptions.put("轻松随意", "轻松随意，口语化，自然真实");
        styleDescriptions.put("生动有趣", "生动有趣，活泼愉快，富有感染力");
        styleDescriptions.put("专业详细", "专业客观，信息丰富，有深度");
        styleDescriptions.put("诗意浪漫", "诗意浪漫，情感丰富，富有感染力");
        styleDescriptions.put("casual", "轻松随意，口语化，自然真实");
        styleDescriptions.put("professional", "专业客观，信息丰富，有深度");
        styleDescriptions.put("emotional", "情感丰富，富有感染力，打动人心");
        styleDescriptions.put("humorous", "幽默风趣，轻松愉快，让人会心一笑");

        String platformFormat = platformFormats.getOrDefault(request.platform(), "通用社交媒体风格");
        String styleDescription = styleDescriptions.getOrDefault(request.style(), "自然真实的风格");

        return "请为我生成一篇关于'" + request.topic() + "'的社交媒体贴文，\n" +
                "发布平台：" + request.platform() + "（" + platformFormat + "）\n" +
                "内容风格：" + request.style() + "（" + styleDescription + "）\n" +
                "内容长度：" + request.length() + "\n" +
                "要求：\n" +
                "1. 生成一个吸引人的标题\n" +
                "2. 生成完整的贴文内容\n" +
                "3. 内容要符合所选平台的格式特点\n" +
                "4. 内容要符合所选的风格要求\n" +
                "5. 内容要与西安旅游相关，并且要紧密围绕主题'" + request.topic() + "'\n" +
                "6. 内容要新颖，不要重复之前的内容\n" +
                "7. 内容长度要符合要求的" + request.length() + "\n" +
                "8. 格式要求：先输出标题，然后空一行，再输出内容\n" +
                "9. 不要有多余的解释，直接输出标题和内容\n" +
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
