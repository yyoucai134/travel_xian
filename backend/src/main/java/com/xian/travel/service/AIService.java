package com.xian.travel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Arrays;
import java.util.Random;

@Service
public class AIService {

    private static final Logger log = LoggerFactory.getLogger(AIService.class);
    private final ObjectProvider<ChatClient> chatClient;

    public AIService(ObjectProvider<ChatClient> chatClient) {
        this.chatClient = chatClient;
    }

    // 生成旅游贴文
    public String generatePost(String topic, String style, String length) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            log.warn("ChatClient not available, using default response");
            return defaultGeneratePost(topic, style, length);
        }

        try {
            String prompt = String.format("请生成一篇关于西安旅游的贴文，主题是%s，风格是%s，长度%s。内容要生动有趣，包含具体的旅游体验和建议。",
                    topic, style, length);
            
            return client.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI post generation failed: {}", e.getMessage(), e);
            return defaultGeneratePost(topic, style, length);
        }
    }

    // 默认生成逻辑，当 AI 不可用时使用
    private String defaultGeneratePost(String topic, String style, String length) {
        // 根据不同主题、风格和长度生成不同的默认内容
        Map<String, Map<String, Map<String, List<String>>>> defaultPosts = new HashMap<>();
        
        // 主题：大雁塔
        Map<String, Map<String, List<String>>> dayanPosts = new HashMap<>();
        
        // 大雁塔 - 生动有趣风格
        Map<String, List<String>> dayanLively = new HashMap<>();
        dayanLively.put("短", Arrays.asList(
            "大雁塔真的太震撼了！站在塔下抬头仰望，仿佛能感受到千年前的盛唐气象。傍晚时分，北广场的音乐喷泉表演更是精彩，绝对是西安必打卡的景点！"
        ));
        dayanLively.put("中", Arrays.asList(
            "大雁塔真的太震撼了！站在塔下抬头仰望，仿佛能感受到千年前的盛唐气象。傍晚时分，北广场的音乐喷泉表演更是精彩，灯光、音乐、水柱交织在一起，营造出梦幻般的氛围。在这里，你不仅能感受到历史的厚重，还能体验到现代的活力，绝对是西安必打卡的景点！",
            "今天游览了大雁塔，感觉太棒了！塔身高大宏伟，周围环境优美，特别是傍晚的音乐喷泉表演，简直是一场视觉盛宴。站在塔下，仿佛能听到历史的回音，感受到盛唐的繁华。这是一次难忘的旅行体验，推荐给所有来西安的朋友！"
        ));
        dayanLively.put("长", Arrays.asList(
            "大雁塔真的太震撼了！站在塔下抬头仰望，仿佛能感受到千年前的盛唐气象。这座塔是唐代高僧玄奘为保存从印度带回的佛经而建造的，历经千年风雨，依然屹立不倒。傍晚时分，北广场的音乐喷泉表演更是精彩，灯光、音乐、水柱交织在一起，营造出梦幻般的氛围。在这里，你不仅能感受到历史的厚重，还能体验到现代的活力。登塔远眺，整个西安城尽收眼底，视野开阔，景色壮观。绝对是西安必打卡的景点，推荐大家一定要来看看！",
            "今天游览了大雁塔，感觉太棒了！塔身高大宏伟，周围环境优美，特别是傍晚的音乐喷泉表演，简直是一场视觉盛宴。站在塔下，仿佛能听到历史的回音，感受到盛唐的繁华。大雁塔是西安的标志性建筑之一，也是世界文化遗产，每年吸引着无数国内外游客前来参观。在这里，你可以了解到玄奘法师西行取经的故事，感受到佛教文化的魅力。登塔远眺，整个西安城尽收眼底，视野开阔，景色壮观。这是一次难忘的旅行体验，推荐给所有来西安的朋友！"
        ));
        dayanPosts.put("生动有趣", dayanLively);
        
        // 大雁塔 - 专业详细风格
        Map<String, List<String>> dayanProfessional = new HashMap<>();
        dayanProfessional.put("短", Arrays.asList(
            "大雁塔，原名慈恩寺塔，是唐代高僧玄奘为保存从印度带回的佛经而建造的。塔高64.5米，共七层，采用方形楼阁式砖塔结构。作为世界文化遗产，大雁塔是西安的标志性建筑。"
        ));
        dayanProfessional.put("中", Arrays.asList(
            "大雁塔，原名慈恩寺塔，是唐代高僧玄奘为保存从印度带回的佛经而建造的。塔高64.5米，共七层，采用方形楼阁式砖塔结构。塔内保存有大量的佛教文物和历史资料，是研究唐代佛教文化的重要实物资料。登临塔顶，可以俯瞰整个西安城，视野开阔，景色壮观。",
            "大雁塔建于唐高宗永徽三年（公元652年），由玄奘法师亲自设计并监督建造。塔高64.5米，共七层，采用方形楼阁式砖塔结构，是唐代建筑的杰作。塔内设有楼梯，可登临塔顶，俯瞰西安城全景。大雁塔不仅是佛教圣地，也是研究唐代历史、文化和建筑的重要实物资料。"
        ));
        dayanProfessional.put("长", Arrays.asList(
            "大雁塔，原名慈恩寺塔，是唐代高僧玄奘为保存从印度带回的佛经而建造的。塔高64.5米，共七层，采用方形楼阁式砖塔结构。塔内保存有大量的佛教文物和历史资料，是研究唐代佛教文化的重要实物资料。登临塔顶，可以俯瞰整个西安城，视野开阔，景色壮观。作为世界文化遗产，大雁塔不仅是西安的标志性建筑，也是中国古代建筑艺术的杰出代表。它见证了西安的历史变迁，承载了无数的文化记忆，是中华民族文化的瑰宝。",
            "大雁塔建于唐高宗永徽三年（公元652年），由玄奘法师亲自设计并监督建造。塔高64.5米，共七层，采用方形楼阁式砖塔结构，是唐代建筑的杰作。塔内设有楼梯，可登临塔顶，俯瞰西安城全景。大雁塔不仅是佛教圣地，也是研究唐代历史、文化和建筑的重要实物资料，1961年被国务院列为第一批全国重点文物保护单位。作为世界文化遗产，大雁塔吸引了无数国内外游客前来参观，是西安最具代表性的景点之一。"
        ));
        dayanPosts.put("专业详细", dayanProfessional);
        
        // 大雁塔 - 情感丰富风格
        Map<String, List<String>> dayanEmotional = new HashMap<>();
        dayanEmotional.put("短", Arrays.asList(
            "站在大雁塔下，我仿佛穿越回了盛唐时期。那宏伟的塔身，精致的雕刻，都在诉说着千年前的故事。大雁塔，不仅是一座建筑，更是中华民族精神的象征。"
        ));
        dayanEmotional.put("中", Arrays.asList(
            "站在大雁塔下，我仿佛穿越回了盛唐时期。那宏伟的塔身，精致的雕刻，都在诉说着千年前的故事。玄奘法师历经千辛万苦取回真经的精神，让人敬佩不已。在这里，我感受到了历史的厚重与文化的魅力，也更加珍惜我们的传统文化。",
            "当我站在大雁塔前，心中涌起一股敬畏之情。这座历经千年风雨的古塔，见证了西安的历史变迁，承载了无数的文化记忆。玄奘法师西行取经的故事，更是让我感受到了信仰的力量和坚持的意义。"
        ));
        dayanEmotional.put("长", Arrays.asList(
            "站在大雁塔下，我仿佛穿越回了盛唐时期。那宏伟的塔身，精致的雕刻，都在诉说着千年前的故事。玄奘法师历经千辛万苦取回真经的精神，让人敬佩不已。在这里，我感受到了历史的厚重与文化的魅力，也更加珍惜我们的传统文化。大雁塔，不仅是一座建筑，更是中华民族精神的象征，是我们文化自信的重要来源。它见证了西安的历史变迁，承载了无数的文化记忆，是中华民族文化的瑰宝。",
            "当我站在大雁塔前，心中涌起一股敬畏之情。这座历经千年风雨的古塔，见证了西安的历史变迁，承载了无数的文化记忆。玄奘法师西行取经的故事，更是让我感受到了信仰的力量和坚持的意义。大雁塔，不仅仅是一座建筑，更是中华民族精神的象征，是我们文化自信的重要来源。在这里，我对西安的历史有了更深的理解，也更加珍惜我们的传统文化。"
        ));
        dayanPosts.put("情感丰富", dayanEmotional);
        
        // 大雁塔 - 幽默风趣风格
        Map<String, List<String>> dayanHumorous = new HashMap<>();
        dayanHumorous.put("短", Arrays.asList(
            "大雁塔真的是个宝藏景点！不仅可以登高望远，还能免费看音乐喷泉表演，简直赚到了！绝对是西安必打卡的景点！"
        ));
        dayanHumorous.put("中", Arrays.asList(
            "大雁塔真的是个宝藏景点！不仅可以登高望远，还能免费看音乐喷泉表演，简直赚到了！不过提醒大家，节假日人超多，建议早点去占个好位置。另外，塔周围的小吃也不错，逛累了可以尝尝当地的特色美食，绝对让你不虚此行！",
            "大雁塔一日游，收获满满！不仅看到了壮观的古塔，还欣赏了精彩的音乐喷泉表演。不过友情提醒，节假日人超级多，建议大家早点去，不然会挤到怀疑人生。另外，塔周围的小吃街也很推荐，肉夹馍、凉皮、酸梅汤都超级好吃，逛累了可以去补充能量！"
        ));
        dayanHumorous.put("长", Arrays.asList(
            "大雁塔真的是个宝藏景点！不仅可以登高望远，还能免费看音乐喷泉表演，简直赚到了！不过提醒大家，节假日人超多，建议早点去占个好位置。另外，塔周围的小吃也不错，逛累了可以尝尝当地的特色美食，绝对让你不虚此行！登塔远眺，整个西安城尽收眼底，感觉超级棒。傍晚的音乐喷泉表演更是亮点，灯光、音乐、水柱完美结合，营造出梦幻般的氛围。总之，大雁塔绝对是西安必打卡的景点，强烈推荐！",
            "大雁塔一日游，收获满满！不仅看到了壮观的古塔，还欣赏了精彩的音乐喷泉表演。不过友情提醒，节假日人超级多，建议大家早点去，不然会挤到怀疑人生。另外，塔周围的小吃街也很推荐，肉夹馍、凉皮、酸梅汤都超级好吃，逛累了可以去补充能量！登塔远眺，整个西安城尽收眼底，视野开阔，景色壮观。傍晚的音乐喷泉表演更是精彩绝伦，灯光和水柱随着音乐舞动，创造出美轮美奂的景象。在这里，我感受到了历史与现代的完美融合，这是一次难忘的旅行体验！"
        ));
        dayanPosts.put("幽默风趣", dayanHumorous);
        
        defaultPosts.put("大雁塔", dayanPosts);
        
        // 主题：兵马俑
        Map<String, Map<String, List<String>>> bingmayongPosts = new HashMap<>();
        
        // 兵马俑 - 生动有趣风格
        Map<String, List<String>> bingmayongLively = new HashMap<>();
        bingmayongLively.put("短", Arrays.asList(
            "兵马俑太震撼了！几千个形态各异的陶俑排列整齐，仿佛随时准备出征。真的是世界第八大奇迹！"
        ));
        bingmayongLively.put("中", Arrays.asList(
            "兵马俑太震撼了！几千个形态各异的陶俑排列整齐，仿佛随时准备出征。每个陶俑都有不同的表情和姿态，仿佛在诉说着秦朝的故事。站在坑边，我仿佛穿越回了两千多年前，感受到了秦始皇的威严与气势。",
            "今天参观了秦始皇兵马俑，简直被震撼到了！几千个陶俑排列整齐，每个都栩栩如生，仿佛随时准备出征。站在坑边，仿佛能感受到两千多年前秦军的威严与气势。这里的每一个细节都让人惊叹，从陶俑的表情、发型到服装，都制作得非常精细。"
        ));
        bingmayongLively.put("长", Arrays.asList(
            "兵马俑太震撼了！几千个形态各异的陶俑排列整齐，仿佛随时准备出征。每个陶俑都有不同的表情和姿态，仿佛在诉说着秦朝的故事。站在坑边，我仿佛穿越回了两千多年前，感受到了秦始皇的威严与气势。这里的每一个细节都让我惊叹，从陶俑的表情、发型到服装，都制作得非常精细。真的是世界第八大奇迹，值得每个人来看看！兵马俑是秦始皇陵的陪葬坑之一，1974年被当地农民发现，如今已成为世界文化遗产，吸引着来自世界各地的游客。",
            "今天参观了秦始皇兵马俑，简直被震撼到了！几千个陶俑排列整齐，每个都栩栩如生，仿佛随时准备出征。站在坑边，仿佛能感受到两千多年前秦军的威严与气势。这里的每一个细节都让人惊叹，从陶俑的表情、发型到服装，都制作得非常精细。真的是世界第八大奇迹，名不虚传！兵马俑是中国古代雕塑艺术的杰出代表，也是世界文化遗产。这些陶俑是按照真人真马的比例制作的，每个陶俑都有不同的面部表情和姿态，反映了秦代士兵的精神面貌。"
        ));
        bingmayongPosts.put("生动有趣", bingmayongLively);
        
        // 兵马俑 - 专业详细风格
        Map<String, List<String>> bingmayongProfessional = new HashMap<>();
        bingmayongProfessional.put("短", Arrays.asList(
            "兵马俑是秦始皇陵的陪葬坑之一，被誉为世界第八大奇迹。目前已发掘的三个坑中，一号坑最大，展示了以步兵为主的军阵。"
        ));
        bingmayongProfessional.put("中", Arrays.asList(
            "兵马俑是秦始皇陵的陪葬坑之一，被誉为世界第八大奇迹。目前已发掘的三个坑中，一号坑最大，展示了以步兵为主的军阵；二号坑是多兵种混合编制的军阵；三号坑则是指挥中心。陶俑的制作工艺精湛，每个俑的面部表情、发型、服装都各不相同，反映了当时的社会风貌和军事制度。",
            "兵马俑是秦始皇陵的重要组成部分，1974年被当地农民发现。目前已发掘的三个坑中，一号坑面积最大，约14260平方米，展示了以步兵为主的军阵；二号坑面积约6000平方米，是多兵种混合编制的军阵；三号坑面积约520平方米，是指挥中心。"
        ));
        bingmayongProfessional.put("长", Arrays.asList(
            "兵马俑是秦始皇陵的陪葬坑之一，被誉为世界第八大奇迹。目前已发掘的三个坑中，一号坑最大，展示了以步兵为主的军阵；二号坑是多兵种混合编制的军阵；三号坑则是指挥中心。陶俑的制作工艺精湛，每个俑的面部表情、发型、服装都各不相同，反映了当时的社会风貌和军事制度。作为中国古代雕塑艺术的杰出代表，兵马俑为研究秦代历史提供了重要的实物资料。1987年，兵马俑被联合国教科文组织列入世界文化遗产名录，成为中国古代文明的重要象征。",
            "兵马俑是秦始皇陵的重要组成部分，1974年被当地农民发现。目前已发掘的三个坑中，一号坑面积最大，约14260平方米，展示了以步兵为主的军阵；二号坑面积约6000平方米，是多兵种混合编制的军阵；三号坑面积约520平方米，是指挥中心。陶俑的制作工艺非常精湛，每个俑的面部表情、发型、服装都各不相同，反映了秦代的社会风貌和军事制度。兵马俑的发现，为研究秦代的历史、军事、艺术等提供了重要的实物资料，被誉为世界第八大奇迹。"
        ));
        bingmayongPosts.put("专业详细", bingmayongProfessional);
        
        // 兵马俑 - 情感丰富风格
        Map<String, List<String>> bingmayongEmotional = new HashMap<>();
        bingmayongEmotional.put("短", Arrays.asList(
            "当我站在兵马俑坑前，一种敬畏之情油然而生。这些陶俑不仅是艺术品，更是历史的见证者。"
        ));
        bingmayongEmotional.put("中", Arrays.asList(
            "当我站在兵马俑坑前，一种敬畏之情油然而生。这些陶俑不仅是艺术品，更是历史的见证者。它们默默地守护了秦始皇两千多年，如今重见天日，向我们展示了秦代的辉煌。每一个陶俑都有自己的故事，仿佛在诉说着那个遥远时代的繁华与沧桑。",
            "站在兵马俑坑前，我被眼前的景象深深震撼。这些陶俑已经在地下沉睡了两千多年，如今重见天日，向我们展示了秦代的辉煌。每一个陶俑都栩栩如生，仿佛在诉说着那个遥远时代的故事。"
        ));
        bingmayongEmotional.put("长", Arrays.asList(
            "当我站在兵马俑坑前，一种敬畏之情油然而生。这些陶俑不仅是艺术品，更是历史的见证者。它们默默地守护了秦始皇两千多年，如今重见天日，向我们展示了秦代的辉煌。每一个陶俑都有自己的故事，仿佛在诉说着那个遥远时代的繁华与沧桑。这种穿越时空的感觉，让我对历史有了更深的理解和感悟。兵马俑不仅是中国古代雕塑艺术的杰出代表，也是世界文化遗产，是中华民族文化的瑰宝。",
            "站在兵马俑坑前，我被眼前的景象深深震撼。这些陶俑已经在地下沉睡了两千多年，如今重见天日，向我们展示了秦代的辉煌。每一个陶俑都栩栩如生，仿佛在诉说着那个遥远时代的故事。这种穿越时空的感觉，让我对历史有了更深的理解，也更加珍惜我们的文化遗产。兵马俑是中国古代文明的重要象征，也是世界文化遗产，值得我们每一个人去欣赏和保护。"
        ));
        bingmayongPosts.put("情感丰富", bingmayongEmotional);
        
        // 兵马俑 - 幽默风趣风格
        Map<String, List<String>> bingmayongHumorous = new HashMap<>();
        bingmayongHumorous.put("短", Arrays.asList(
            "兵马俑真的太酷了！想象一下，两千多年前的工匠们花费了多少心血才制作出这么多栩栩如生的陶俑。"
        ));
        bingmayongHumorous.put("中", Arrays.asList(
            "兵马俑真的太酷了！想象一下，两千多年前的工匠们花费了多少心血才制作出这么多栩栩如生的陶俑。不过有个小秘密，据说每个陶俑的脸都是根据真实士兵的样貌制作的，所以你可能会在里面找到和自己长得像的兵马俑哦！",
            "兵马俑一日游，超级有趣！不仅看到了震撼的陶俑军阵，还了解了很多有趣的历史知识。导游告诉我们，每个陶俑的脸都是根据真实士兵的样貌制作的，所以你可能会在里面找到和自己长得像的兵马俑哦！"
        ));
        bingmayongHumorous.put("长", Arrays.asList(
            "兵马俑真的太酷了！想象一下，两千多年前的工匠们花费了多少心血才制作出这么多栩栩如生的陶俑。不过有个小秘密，据说每个陶俑的脸都是根据真实士兵的样貌制作的，所以你可能会在里面找到和自己长得像的兵马俑哦！赶紧去兵马俑坑寻找你的古代分身吧！另外，建议大家早点去，不然节假日人超级多，会挤到怀疑人生。不过即使人多，也值得一去，因为兵马俑真的太震撼了！",
            "兵马俑一日游，超级有趣！不仅看到了震撼的陶俑军阵，还了解了很多有趣的历史知识。导游告诉我们，每个陶俑的脸都是根据真实士兵的样貌制作的，所以你可能会在里面找到和自己长得像的兵马俑哦！赶紧去兵马俑坑寻找你的古代分身吧，这绝对是一次有趣的体验！另外，景区内有很多讲解服务，建议大家请个导游，这样可以更深入地了解兵马俑的历史和文化。"
        ));
        bingmayongPosts.put("幽默风趣", bingmayongHumorous);
        
        defaultPosts.put("兵马俑", bingmayongPosts);
        
        // 主题：回民街
        Map<String, Map<String, List<String>>> huiminjiePosts = new HashMap<>();
        
        // 回民街 - 生动有趣风格
        Map<String, List<String>> huiminjieLively = new HashMap<>();
        huiminjieLively.put("短", Arrays.asList(
            "回民街简直是美食天堂！肉夹馍、凉皮、羊肉泡馍、酸梅汤...每一样都让人回味无穷。绝对是西安必去的地方！"
        ));
        huiminjieLively.put("中", Arrays.asList(
            "回民街简直是美食天堂！肉夹馍、凉皮、羊肉泡馍、酸梅汤...每一样都让人回味无穷。推荐大家尝尝老米家的泡馍，味道正宗，分量足。在这里，你不仅能品尝到地道的西安美食，还能感受到浓郁的民族风情。",
            "回民街真的是美食天堂！这里汇聚了西安各种特色小吃，肉夹馍、凉皮、羊肉泡馍、酸梅汤...每一样都让人回味无穷。推荐大家尝尝老米家的泡馍，味道正宗，分量足。夜晚的回民街灯火通明，人来人往，充满了烟火气。"
        ));
        huiminjieLively.put("长", Arrays.asList(
            "回民街简直是美食天堂！肉夹馍、凉皮、羊肉泡馍、酸梅汤...每一样都让人回味无穷。推荐大家尝尝老米家的泡馍，味道正宗，分量足。在这里，你不仅能品尝到地道的西安美食，还能感受到浓郁的民族风情。夜晚的回民街灯火通明，人来人往，充满了烟火气，是体验西安夜生活的好去处！另外，回民街的历史悠久，最早可以追溯到唐代，是丝绸之路的重要节点。如今，它已成为西安的旅游名片之一，吸引着来自世界各地的游客。",
            "回民街真的是美食天堂！这里汇聚了西安各种特色小吃，肉夹馍、凉皮、羊肉泡馍、酸梅汤...每一样都让人回味无穷。推荐大家尝尝老米家的泡馍，味道正宗，分量足。夜晚的回民街灯火通明，人来人往，充满了烟火气，是体验西安夜生活的好去处。在这里，你不仅能品尝到地道的美食，还能感受到浓郁的民族风情。建议大家空腹去，不然会像我一样，看到好吃的却吃不下了。另外，节假日人超级多，建议早点去，不然会挤到怀疑人生！"
        ));
        huiminjiePosts.put("生动有趣", huiminjieLively);
        
        // 回民街 - 专业详细风格
        Map<String, List<String>> huiminjieProfessional = new HashMap<>();
        huiminjieProfessional.put("短", Arrays.asList(
            "回民街是西安著名的美食街区，位于鼓楼以北，是西安特色小吃的集中地。这里的小吃种类繁多，以清真食品为主。"
        ));
        huiminjieProfessional.put("中", Arrays.asList(
            "回民街是西安著名的美食街区，位于鼓楼以北，是西安特色小吃的集中地。这里的小吃种类繁多，以清真食品为主，如肉夹馍、凉皮、羊肉泡馍、酸梅汤等。回民街的历史悠久，最早可以追溯到唐代，是丝绸之路的重要节点。",
            "回民街位于西安市莲湖区，是西安最著名的美食街区之一。这里的历史可以追溯到唐代，当时是丝绸之路的重要节点，来自世界各地的商人在这里交易。如今，回民街汇聚了西安各种特色小吃，如肉夹馍、凉皮、羊肉泡馍、油泼面等。"
        ));
        huiminjieProfessional.put("长", Arrays.asList(
            "回民街是西安著名的美食街区，位于鼓楼以北，是西安特色小吃的集中地。这里的小吃种类繁多，以清真食品为主，如肉夹馍、凉皮、羊肉泡馍、酸梅汤等。回民街的历史悠久，最早可以追溯到唐代，是丝绸之路的重要节点。如今，它已成为西安的旅游名片之一，吸引着来自世界各地的游客。在这里，你可以感受到西安的饮食文化和民族风情的完美融合。每年，这里吸引着大量的游客前来品尝美食，感受浓郁的民族风情。",
            "回民街位于西安市莲湖区，是西安最著名的美食街区之一。这里的历史可以追溯到唐代，当时是丝绸之路的重要节点，来自世界各地的商人在这里交易。如今，回民街汇聚了西安各种特色小吃，如肉夹馍、凉皮、羊肉泡馍、油泼面等，是西安饮食文化的重要代表。回民街全长约500米，街道两旁店铺林立，各种小吃摊位鳞次栉比。这里的美食不仅味道正宗，而且价格实惠，是游客品尝西安美食的绝佳去处。"
        ));
        huiminjiePosts.put("专业详细", huiminjieProfessional);
        
        // 回民街 - 情感丰富风格
        Map<String, List<String>> huiminjieEmotional = new HashMap<>();
        huiminjieEmotional.put("短", Arrays.asList(
            "走在回民街的石板路上，闻着空气中弥漫的美食香气，我仿佛回到了童年。这里的每一家店铺都有着自己的故事。"
        ));
        huiminjieEmotional.put("中", Arrays.asList(
            "走在回民街的石板路上，闻着空气中弥漫的美食香气，我仿佛回到了童年。这里的每一家店铺都有着自己的故事，每一道美食都承载着西安人的情感。无论是本地人还是游客，都能在这里找到属于自己的美食记忆。",
            "漫步在回民街的石板路上，仿佛穿越回了古代的长安城。这里的每一个摊位都有着自己的故事，每一道美食都承载着历史的记忆。品尝着地道的西安小吃，听着商贩们的吆喝声，我感受到了西安的热情与活力。"
        ));
        huiminjieEmotional.put("长", Arrays.asList(
            "走在回民街的石板路上，闻着空气中弥漫的美食香气，我仿佛回到了童年。这里的每一家店铺都有着自己的故事，每一道美食都承载着西安人的情感。无论是本地人还是游客，都能在这里找到属于自己的美食记忆。回民街，不仅是一条美食街，更是西安文化的重要组成部分，是连接过去与现在的桥梁。在这里，我感受到了西安的热情与活力，也更加了解了这座城市的文化底蕴。",
            "漫步在回民街的石板路上，仿佛穿越回了古代的长安城。这里的每一个摊位都有着自己的故事，每一道美食都承载着历史的记忆。品尝着地道的西安小吃，听着商贩们的吆喝声，我感受到了西安的热情与活力。回民街不仅是一个美食街区，更是西安文化的缩影，让我对这座城市有了更深的了解和喜爱。在这里，我不仅品尝到了美味的食物，还感受到了浓郁的民族风情和历史气息。"
        ));
        huiminjiePosts.put("情感丰富", huiminjieEmotional);
        
        // 回民街 - 幽默风趣风格
        Map<String, List<String>> huiminjieHumorous = new HashMap<>();
        huiminjieHumorous.put("短", Arrays.asList(
            "回民街的美食真的是让人欲罢不能！我在这里吃了一整天，从早到晚都在不停的吃，结果撑得走不动路了。"
        ));
        huiminjieHumorous.put("中", Arrays.asList(
            "回民街的美食真的是让人欲罢不能！我在这里吃了一整天，从早到晚都在不停的吃，结果撑得走不动路了。不过真的值得，每一样都超级好吃！提醒大家，不要一次性点太多，不然会像我一样撑到扶墙出。",
            "回民街一日游，简直是吃货的天堂！这里的美食种类繁多，从肉夹馍、凉皮到羊肉泡馍、酸梅汤，每一样都让人垂涎欲滴。不过友情提醒，建议大家空腹去，不然会像我一样，看到好吃的却吃不下了。"
        ));
        huiminjieHumorous.put("长", Arrays.asList(
            "回民街的美食真的是让人欲罢不能！我在这里吃了一整天，从早到晚都在不停的吃，结果撑得走不动路了。不过真的值得，每一样都超级好吃！提醒大家，不要一次性点太多，不然会像我一样撑到扶墙出。另外，记得带点现金，有些小店可能不支持移动支付哦！节假日人超级多，建议早点去，不然会挤到怀疑人生。总之，回民街绝对是西安必去的地方，强烈推荐！",
            "回民街一日游，简直是吃货的天堂！这里的美食种类繁多，从肉夹馍、凉皮到羊肉泡馍、酸梅汤，每一样都让人垂涎欲滴。不过友情提醒，建议大家空腹去，不然会像我一样，看到好吃的却吃不下了。另外，节假日人超级多，建议早点去，不然会挤到怀疑人生。回民街的美食不仅味道正宗，而且价格实惠，是游客品尝西安美食的绝佳去处。建议大家多尝试几种小吃，感受西安的饮食文化。"
        ));
        huiminjiePosts.put("幽默风趣", huiminjieHumorous);
        
        defaultPosts.put("回民街", huiminjiePosts);
        
        // 主题：明城墙
        Map<String, Map<String, List<String>>> mingchengqiangPosts = new HashMap<>();
        
        // 明城墙 - 生动有趣风格
        Map<String, List<String>> mingchengqiangLively = new HashMap<>();
        mingchengqiangLively.put("短", Arrays.asList(
            "西安明城墙真的太壮观了！骑着自行车在城墙上环游，微风拂面，阳光正好，绝对是西安必去的景点！"
        ));
        mingchengqiangLively.put("中", Arrays.asList(
            "西安明城墙真的太壮观了！骑着自行车在城墙上环游，微风拂面，阳光正好，从城墙上俯瞰西安城，古老与现代交织的景象尽收眼底。骑行一圈大约需要2小时，途中可以随时停下来拍照，感受这座城市的历史底蕴。",
            "今天游览了西安明城墙，感觉超级棒！站在城墙上，仿佛能感受到古代士兵的守卫之情。骑着自行车绕城一周，吹着微风，欣赏着城市的风景，真的是一种享受。傍晚时分，城墙的灯光亮起，整个城墙变得更加美丽。"
        ));
        mingchengqiangLively.put("长", Arrays.asList(
            "西安明城墙真的太壮观了！骑着自行车在城墙上环游，微风拂面，阳光正好，从城墙上俯瞰西安城，古老与现代交织的景象尽收眼底。骑行一圈大约需要2小时，途中可以随时停下来拍照，感受这座城市的历史底蕴。傍晚时分，城墙上的灯光亮起，整个城墙变得更加美丽，是拍照的好时机！西安明城墙是中国现存最完整的古代城垣之一，始建于明太祖洪武三年（1370年），是在唐长安城的基础上修建的。城墙周长13.74公里，高12米，顶宽12-14米，底宽15-18米，设有敌台、垛口、城楼等防御设施。",
            "今天游览了西安明城墙，感觉超级棒！站在城墙上，仿佛能感受到古代士兵的守卫之情。骑着自行车绕城一周，吹着微风，欣赏着城市的风景，真的是一种享受。傍晚时分，城墙的灯光亮起，整个城墙变得更加美丽，是拍照打卡的好地方。在这里，我感受到了历史与现代的完美融合，绝对是西安必去的景点！西安明城墙是世界文化遗产，也是西安的标志性建筑之一，每年吸引着无数国内外游客前来参观。"
        ));
        mingchengqiangPosts.put("生动有趣", mingchengqiangLively);
        
        // 明城墙 - 专业详细风格
        Map<String, List<String>> mingchengqiangProfessional = new HashMap<>();
        mingchengqiangProfessional.put("短", Arrays.asList(
            "西安明城墙是中国现存最完整的古代城垣之一，始建于明太祖洪武三年（1370年），是在唐长安城的基础上修建的。"
        ));
        mingchengqiangProfessional.put("中", Arrays.asList(
            "西安明城墙是中国现存最完整的古代城垣之一，始建于明太祖洪武三年（1370年），是在唐长安城的基础上修建的。城墙周长13.74公里，高12米，顶宽12-14米，底宽15-18米，设有敌台、垛口、城楼等防御设施。城墙上还保存有大量的历史文物和碑刻，是研究明代军事防御体系的重要实物资料。",
            "西安明城墙建于明代洪武年间（1368-1398年），是中国现存最完整的古代城垣之一。城墙周长13.74公里，高12米，顶宽12-14米，底宽15-18米。城墙上设有98座敌楼、98座马面、54座箭楼，构成了完整的城市防御体系。"
        ));
        mingchengqiangProfessional.put("长", Arrays.asList(
            "西安明城墙是中国现存最完整的古代城垣之一，始建于明太祖洪武三年（1370年），是在唐长安城的基础上修建的。城墙周长13.74公里，高12米，顶宽12-14米，底宽15-18米，设有敌台、垛口、城楼等防御设施。城墙上还保存有大量的历史文物和碑刻，是研究明代军事防御体系的重要实物资料。作为西安的标志性建筑，明城墙不仅是历史的见证，也是现代城市的重要组成部分。1961年，明城墙被国务院列为第一批全国重点文物保护单位，1987年被联合国教科文组织列入世界文化遗产名录。",
            "西安明城墙建于明代洪武年间（1368-1398年），是中国现存最完整的古代城垣之一。城墙周长13.74公里，高12米，顶宽12-14米，底宽15-18米。城墙上设有98座敌楼、98座马面、54座箭楼，构成了完整的城市防御体系。作为世界文化遗产，西安明城墙不仅是西安的标志性建筑，也是研究中国古代城市防御体系的重要实物资料。如今，城墙上可以骑行、步行，俯瞰西安城景，是游客了解西安历史文化的重要场所。"
        ));
        mingchengqiangPosts.put("专业详细", mingchengqiangProfessional);
        
        // 明城墙 - 情感丰富风格
        Map<String, List<String>> mingchengqiangEmotional = new HashMap<>();
        mingchengqiangEmotional.put("短", Arrays.asList(
            "站在明城墙上，我仿佛穿越回了古代。那厚重的城墙，斑驳的砖石，都在诉说着西安的历史变迁。"
        ));
        mingchengqiangEmotional.put("中", Arrays.asList(
            "站在明城墙上，我仿佛穿越回了古代。那厚重的城墙，斑驳的砖石，都在诉说着西安的历史变迁。从城墙上望去，远处的大雁塔、钟楼等标志性建筑尽收眼底，让人感受到了西安的古今交融。在这里，我不仅看到了历史的痕迹，也感受到了现代西安的活力。",
            "当我站在西安明城墙上，心中涌起一股敬畏之情。这座历经六百多年风雨的城墙，见证了西安的历史变迁，承载了无数的文化记忆。想象着古代士兵在这里守卫城池，抵御外敌，我感受到了他们的勇敢与忠诚。"
        ));
        mingchengqiangEmotional.put("长", Arrays.asList(
            "站在明城墙上，我仿佛穿越回了古代。那厚重的城墙，斑驳的砖石，都在诉说着西安的历史变迁。从城墙上望去，远处的大雁塔、钟楼等标志性建筑尽收眼底，让人感受到了西安的古今交融。在这里，我不仅看到了历史的痕迹，也感受到了现代西安的活力。明城墙，是西安的脊梁，也是中华民族不屈不挠精神的象征。它见证了西安的历史变迁，承载了无数的文化记忆，是中华民族文化的瑰宝。",
            "当我站在西安明城墙上，心中涌起一股敬畏之情。这座历经六百多年风雨的城墙，见证了西安的历史变迁，承载了无数的文化记忆。想象着古代士兵在这里守卫城池，抵御外敌，我感受到了他们的勇敢与忠诚。在这里，我对西安的历史有了更深的理解，也更加珍惜我们的和平生活。西安明城墙，不仅是一座建筑，更是中华民族坚韧不拔精神的象征，是我们文化自信的重要来源。"
        ));
        mingchengqiangPosts.put("情感丰富", mingchengqiangEmotional);
        
        // 明城墙 - 幽默风趣风格
        Map<String, List<String>> mingchengqiangHumorous = new HashMap<>();
        mingchengqiangHumorous.put("短", Arrays.asList(
            "明城墙真的是个拍照打卡的好地方！骑着自行车在城墙上环游，不仅能锻炼身体，还能拍出美美的照片。"
        ));
        mingchengqiangHumorous.put("中", Arrays.asList(
            "明城墙真的是个拍照打卡的好地方！骑着自行车在城墙上环游，不仅能锻炼身体，还能拍出美美的照片。不过提醒大家，城墙上的风比较大，记得带件外套，不然会被吹得头疼。另外，城墙上的自行车是按小时收费的，建议大家合理安排时间，避免超时哦！",
            "西安明城墙一日游，超级有趣！租一辆自行车，绕城一周，吹着微风，欣赏着城市的美景，真的是一种享受。不过友情提醒，夏天去会有点热，建议早晚去，或者带把伞。另外，城墙上的风很大，拍照的时候要注意发型哦！"
        ));
        mingchengqiangHumorous.put("长", Arrays.asList(
            "明城墙真的是个拍照打卡的好地方！骑着自行车在城墙上环游，不仅能锻炼身体，还能拍出美美的照片。不过提醒大家，城墙上的风比较大，记得带件外套，不然会被吹得头疼。另外，城墙上的自行车是按小时收费的，建议大家合理安排时间，避免超时哦！傍晚时分，城墙的灯光亮起，整个城墙变得更加美丽，是拍照的好时机！总之，西安明城墙绝对是一个值得一去的地方，强烈推荐！",
            "西安明城墙一日游，超级有趣！租一辆自行车，绕城一周，吹着微风，欣赏着城市的美景，真的是一种享受。不过友情提醒，夏天去会有点热，建议早晚去，或者带把伞。另外，城墙上的风很大，拍照的时候要注意发型哦！城墙上还有很多休息的地方，累了可以坐下来休息一下，欣赏城市的美景。总之，西安明城墙绝对是一个值得一去的地方，强烈推荐！"
        ));
        mingchengqiangPosts.put("幽默风趣", mingchengqiangHumorous);
        
        defaultPosts.put("明城墙", mingchengqiangPosts);
        
        // 获取对应主题、风格和长度的默认内容
        if (defaultPosts.containsKey(topic) && defaultPosts.get(topic).containsKey(style) && defaultPosts.get(topic).get(style).containsKey(length)) {
            List<String> posts = defaultPosts.get(topic).get(style).get(length);
            // 随机返回一个内容，而不是固定的
            return posts.get(new Random().nextInt(posts.size()));
        }
        
        // 默认内容列表，根据长度返回不同内容
        Map<String, List<String>> defaultContents = new HashMap<>();
        defaultContents.put("短", Arrays.asList(
            "西安是一座历史悠久的城市，有着丰富的文化遗产和美食。欢迎来到西安，体验这座古城的风采！",
            "西安，古称长安，是中国历史上的十三朝古都。这里有世界第八大奇迹兵马俑、唐代建筑杰作大雁塔等著名景点。",
            "西安是一座充满历史底蕴和现代活力的城市。在这里，你可以参观历史景点，感受古代文明的魅力。"
        ));
        defaultContents.put("中", Arrays.asList(
            "西安是一座历史悠久的城市，有着丰富的文化遗产和美食。无论是参观兵马俑、大雁塔等历史景点，还是品尝肉夹馍、凉皮等特色美食，都能让你感受到西安的独特魅力。欢迎来到西安，体验这座古城的风采！",
            "西安，古称长安，是中国历史上的十三朝古都，有着悠久的历史和丰富的文化遗产。这里有世界第八大奇迹兵马俑、唐代建筑杰作大雁塔、中国现存最完整的古代城垣明城墙等著名景点。同时，西安的美食也非常有名，肉夹馍、凉皮、羊肉泡馍等特色小吃深受游客喜爱。",
            "西安是一座充满历史底蕴和现代活力的城市。在这里，你可以参观兵马俑、大雁塔等历史景点，感受古代文明的魅力；也可以品尝肉夹馍、凉皮等特色美食，体验当地的饮食文化；还可以游览明城墙、回民街等地方，感受西安的现代活力。"
        ));
        defaultContents.put("长", Arrays.asList(
            "西安是一座历史悠久的城市，有着丰富的文化遗产和美食。无论是参观兵马俑、大雁塔等历史景点，还是品尝肉夹馍、凉皮等特色美食，都能让你感受到西安的独特魅力。西安，古称长安，是中国历史上的十三朝古都，有着悠久的历史和丰富的文化遗产。这里有世界第八大奇迹兵马俑、唐代建筑杰作大雁塔、中国现存最完整的古代城垣明城墙等著名景点。同时，西安的美食也非常有名，肉夹馍、凉皮、羊肉泡馍等特色小吃深受游客喜爱。欢迎来到西安，体验这座古城的风采！",
            "西安，古称长安，是中国历史上的十三朝古都，有着悠久的历史和丰富的文化遗产。这里有世界第八大奇迹兵马俑、唐代建筑杰作大雁塔、中国现存最完整的古代城垣明城墙等著名景点。同时，西安的美食也非常有名，肉夹馍、凉皮、羊肉泡馍等特色小吃深受游客喜爱。西安是一座充满历史底蕴和现代活力的城市。在这里，你可以参观历史景点，感受古代文明的魅力；也可以品尝特色美食，体验当地的饮食文化；还可以游览明城墙、回民街等地方，感受西安的现代活力。欢迎来到西安，开启一段难忘的旅程！",
            "西安是一座充满历史底蕴和现代活力的城市。在这里，你可以参观兵马俑、大雁塔等历史景点，感受古代文明的魅力；也可以品尝肉夹馍、凉皮等特色美食，体验当地的饮食文化；还可以游览明城墙、回民街等地方，感受西安的现代活力。西安，古称长安，是中国历史上的十三朝古都，有着悠久的历史和丰富的文化遗产。作为世界文化遗产，西安吸引着来自世界各地的游客，是中国重要的旅游目的地之一。欢迎来到西安，开启一段难忘的旅程！"
        ));
        
        // 随机返回一个默认内容，根据长度选择
        if (defaultContents.containsKey(length)) {
            List<String> contents = defaultContents.get(length);
            return contents.get(new Random().nextInt(contents.size()));
        } else {
            // 如果长度参数无效，返回中等长度的内容
            List<String> contents = defaultContents.get("中");
            return contents.get(new Random().nextInt(contents.size()));
        }
    }

    // 优化现有贴文
    public String optimizePost(String content, String style) {
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            log.warn("ChatClient not available, using default optimization");
            return defaultOptimizePost(content, style);
        }

        try {
            String prompt = String.format("请优化以下旅游贴文，风格调整为%s，保持内容的核心信息不变，但使其更加生动有趣，更具吸引力。\n\n%s",
                    style, content);
            
            return client.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI post optimization failed: {}", e.getMessage(), e);
            return defaultOptimizePost(content, style);
        }
    }

    // 默认优化逻辑，当 AI 不可用时使用
    private String defaultOptimizePost(String content, String style) {
        // 提取原文的核心关键词和主题
        String coreContent = extractCoreContent(content);
        
        // 根据不同风格生成全新的内容
        switch (style) {
            case "生动有趣":
                return generateLivelyPost(coreContent);
            case "专业详细":
                return generateProfessionalPost(coreContent);
            case "情感丰富":
                return generateEmotionalPost(coreContent);
            case "幽默风趣":
                return generateHumorousPost(coreContent);
            default:
                return generateLivelyPost(coreContent);
        }
    }
    
    // 提取核心内容
    private String extractCoreContent(String content) {
        // 移除所有空白字符
        content = content.trim();
        // 如果内容太长，截取前200个字符
        if (content.length() > 200) {
            content = content.substring(0, 200);
        }
        return content;
    }
    
    // 生动有趣风格 - 完全重新组织内容，使用感叹句和描述性语言
    private String generateLivelyPost(String coreContent) {
        List<String> openers = Arrays.asList(
            "各位小伙伴们，听好了！",
            "哇塞！发现了一个超棒的地方！",
            "必须跟你们分享这个神奇的地方！",
            "天呐！这里也太赞了吧！",
            "我的天！这个地方绝绝子！"
        );
        
        List<String> descriptions = Arrays.asList(
            "一走进这里，就被眼前的景象彻底震撼到了！",
            "刚踏入这片土地，我就被深深吸引住了！",
            "这里的氛围真的超级棒，让人忍不住想尖叫！",
            "讲真，这里是我去过最有趣的地方之一！",
            "刚到这里的那一刻，我就知道来对地方了！"
        );
        
        List<String> experiences = Arrays.asList(
            "每一处角落都藏着惊喜，等待着我们去发掘！",
            "走在路上，随处都是美景，随便一拍都是大片！",
            "这里的每一刻都让人兴奋不已，根本停不下来！",
            "体验感拉满！感觉自己像是穿越到了另一个世界！",
            "真的是太有意思了！每一步都有新发现！"
        );
        
        List<String> endings = Arrays.asList(
            "强烈推荐给大家！相信我，你绝对不会后悔的！",
            "这个地方必须打卡！赶紧约上小伙伴一起来吧！",
            "相信我，来这里绝对是你最正确的决定！",
            "别犹豫了！这么好的地方，不来简直亏大了！",
            "快来体验吧！我敢保证你会爱上这里的！"
        );
        
        Random random = new Random();
        
        return openers.get(random.nextInt(openers.size())) + "\n\n" +
               descriptions.get(random.nextInt(descriptions.size())) + " " + coreContent + "。\n\n" +
               experiences.get(random.nextInt(experiences.size())) + "\n\n" +
               endings.get(random.nextInt(endings.size()));
    }
    
    // 专业详细风格 - 使用正式语言，提供详细信息
    private String generateProfessionalPost(String coreContent) {
        List<String> openers = Arrays.asList(
            "从专业角度分析，",
            "根据相关资料记载，",
            "值得注意的是，",
            "深入了解后发现，",
            "从历史文化的角度来看，"
        );
        
        List<String> introductions = Arrays.asList(
            "该地区具有深厚的历史文化底蕴，",
            "经过实地考察和研究，",
            "在详细调查过程中发现，",
            "基于现有资料分析，",
            "通过系统性的研究整理，"
        );
        
        List<String> analyses = Arrays.asList(
            "该地的历史价值和文化意义不容忽视，",
            "其独特的人文景观和历史遗迹具有重要的研究价值，",
            "该地区的文化特色体现了深厚的历史积淀，",
            "通过对其历史脉络的梳理，可以更好地理解当地文化，",
            "其文化内涵丰富，值得深入探讨和研究，"
        );
        
        List<String> endings = Arrays.asList(
            "对于了解中国古代文明具有重要的参考价值。",
            "是研究当地历史文化的重要实物资料。",
            "为了解该地区的历史文化提供了重要依据。",
            "对于传承和保护文化遗产具有重要意义。",
            "是研究中国古代社会发展的珍贵资料。"
        );
        
        Random random = new Random();
        
        return openers.get(random.nextInt(openers.size())) + "\n\n" +
               introductions.get(random.nextInt(introductions.size())) + " " + coreContent + "。\n\n" +
               analyses.get(random.nextInt(analyses.size())) + "\n\n" +
               endings.get(random.nextInt(endings.size()));
    }
    
    // 情感丰富风格 - 使用感性的语言，表达内心感受
    private String generateEmotionalPost(String coreContent) {
        List<String> openers = Arrays.asList(
            "每当我想起这个地方，",
            "闭上眼睛，那份感动仍然萦绕在心头，",
            "站在这片土地上，我的心中涌起无尽的感慨，",
            "这段记忆，一直深深烙印在我的心底，",
            "回想起在那里度过的每一刻，我仍然心潮澎湃，"
        );
        
        List<String> feelings = Arrays.asList(
            "一种难以言喻的情感在心中蔓延，",
            "那种心灵的触动，让人久久不能忘怀，",
            "每一处风景都深深触动着我的内心，",
            "那份感动，穿越时空，至今仍在心中回荡，",
            "这种深刻的体验，让我对这片土地产生了深深的眷恋，"
        );
        
        List<String> reflections = Arrays.asList(
            "在这里，我感受到了历史的厚重与文化的魅力，",
            "漫步其中，仿佛在与历史进行一场跨越时空的对话，",
            "每一块砖瓦都在诉说着古老的故事，让人沉醉其中，",
            "在这里，我找到了内心的宁静与感动，",
            "这片土地承载着太多太多的记忆，让人感慨万千，"
        );
        
        List<String> endings = Arrays.asList(
            "如果你来到这里，相信你也会被这份美好所打动。",
            "愿每一个人都能在这里找到属于自己的那份感动。",
            "这份美好，值得我们用心去感受和珍藏。",
            "期待着下一次的重逢，继续书写这份美好的记忆。",
            "愿这份美好永远留在心间，成为最珍贵的回忆。"
        );
        
        Random random = new Random();
        
        return openers.get(random.nextInt(openers.size())) + "\n\n" +
               feelings.get(random.nextInt(feelings.size())) + " " + coreContent + "。\n\n" +
               reflections.get(random.nextInt(reflections.size())) + "\n\n" +
               endings.get(random.nextInt(endings.size()));
    }
    
    // 幽默风趣风格 - 使用轻松活泼的语言和网络流行语
    private String generateHumorousPost(String coreContent) {
        List<String> openers = Arrays.asList(
            "哎呀妈呀！发现了一个超级有意思的地方！",
            "家人们，谁懂啊！这个地方真的绝绝子！",
            "救命！这个地方也太好玩了吧！",
            "笑不活了！这里简直是个宝藏打卡地！",
            "OMG！这个地方必须安利给所有人！"
        );
        
        List<String> descriptions = Arrays.asList(
            "刚到这里我就惊呆了，这也太有意思了吧！",
            "讲真，这个地方真的刷新了我的认知！",
            "我一进门就被惊艳到了，简直太酷了！",
            "这地方也太哇塞了吧！完全超出预期！",
            "我宣布，这里是我今年去过最棒的地方！"
        );
        
        List<String> experiences = Arrays.asList(
            "逛了一圈下来，我整个人都升华了！",
            "太好玩了！根本停不下来，腿都走断了还想继续！",
            "这里的每一样东西都让我大开眼界！",
            "体验感直接拉满！我要给这个地方打满分！",
            "太上头了！来了一次就想来第二次！"
        );
        
        List<String> endings = Arrays.asList(
            "快来一起嗨！保证让你玩得开心到飞起！",
            "这么宝藏的地方我不允许你们不知道！冲就完事了！",
            "赶紧约上你的小伙伴，一起来打卡吧！保证不虚此行！",
            "相信我，来这里绝对会让你欲罢不能！",
            "别犹豫了！这么好的地方，不来简直亏大了！冲鸭！"
        );
        
        Random random = new Random();
        
        return openers.get(random.nextInt(openers.size())) + "\n\n" +
               descriptions.get(random.nextInt(descriptions.size())) + " " + coreContent + "。\n\n" +
               experiences.get(random.nextInt(experiences.size())) + "\n\n" +
               endings.get(random.nextInt(endings.size()));
    }

    // 智能问答
    public String chat(String message, List<Map<String, String>> history) {
        log.info("Received chat message: {}", message);
        log.info("Received chat history size: {}", history != null ? history.size() : 0);
        
        ChatClient client = chatClient.getIfAvailable();
        if (client == null) {
            log.warn("ChatClient not available, using default response");
            return defaultChat(message);
        }

        try {
            log.info("Using ChatClient for response");
            
            // 构建包含历史对话的提示
            StringBuilder promptBuilder = new StringBuilder();
            promptBuilder.append("你是西安旅游智能助手，需要根据用户的问题提供专业、详细、高质量的回答，与以下示例一样详细和结构化。\n");
            promptBuilder.append("\n");
            promptBuilder.append("【回答格式要求 - 非常重要，必须严格遵守】\n");
            promptBuilder.append("1. 必须使用多级标题结构：大标题使用\"#\"，二级标题使用\"##\"，三级标题使用\"###\"\n");
            promptBuilder.append("2. 必须使用有序列表：使用\"1. 2. 3.\"或\"① ② ③\"进行编号\n");
            promptBuilder.append("3. 必须使用项目符号：使用\"-\"或\"*\"列出要点\n");
            promptBuilder.append("4. 必须使用表格：在适当的地方使用表格展示信息（如景点对比、费用参考等）\n");
            promptBuilder.append("5. 必须分段清晰：每个部分之间要有空行，便于阅读\n");
            promptBuilder.append("\n");
            promptBuilder.append("【内容质量要求 - 必须达到以下标准】\n");
            promptBuilder.append("1. 回答要非常详细具体，包含丰富的实用信息，如具体的历史背景、制作工艺、推荐店铺、食用方法等\n");
            promptBuilder.append("2. 回答要全面，涵盖用户问题的各个方面，提供深度的信息和建议\n");
            promptBuilder.append("3. 回答要生动有趣，使用富有感染力的语言，让用户感受到西安的魅力\n");
            promptBuilder.append("4. 回答要有历史文化底蕴，体现西安作为十三朝古都的特色\n");
            promptBuilder.append("5. 回答要包含实用的小贴士和建议，帮助用户更好地体验西安\n");
            promptBuilder.append("\n");
            promptBuilder.append("【高质量示例 - 请严格按照此格式和质量生成回答】\n");
            promptBuilder.append("用户问：西安的特色美食有哪些？\n");
            promptBuilder.append("回答：\n");
            promptBuilder.append("# 西安特色美食：一口吃下三千年的长安味道 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" 西安的美食，藏着三千年的历史密码。从秦朝的腊汁肉、唐代的烧尾宴，到如今街头巷尾的烟火气，这座十三朝古都的每一道小吃，都是一段可以咀嚼的历史。以下为您梳理西安必吃的地道风味： \n");
            promptBuilder.append("\n");
            promptBuilder.append("## 🥙 一、硬核主食：碳水之都的王者 \n");
            promptBuilder.append("\n");
            promptBuilder.append("### 1. 肉夹馍——馍脆肉香的\"中国汉堡\" \n");
            promptBuilder.append("\n");
            promptBuilder.append(" 被誉为\"东方的汉堡\"，历史可追溯至战国时期的\"寒肉\"。腊汁肉需用二十多种香料，在老卤中文火慢炖五个小时以上，肥而不腻、瘦而不柴；白吉馍讲究\"铁圈虎背菊花心\"，现烤出炉外酥里软。咬一口，肉汁浸润馍心，满口咸香。 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" - **推荐去处**：樊记腊汁肉夹馍（竹笆市总店）、袁记肉夹馍（非遗老字号） \n");
            promptBuilder.append(" - **点单秘籍**：正宗只夹肉，别加青椒香菜！配一碗小馄饨或粉丝汤，是地道吃法 \n");
            promptBuilder.append("\n");
            promptBuilder.append("### 2. 牛羊肉泡馍——\"天下第一碗\" \n");
            promptBuilder.append("\n");
            promptBuilder.append(" 从西周\"羊羹\"演变而来，传说赵匡胤落魄时曾受一碗热汤泡馍之恩，登基后封其为\"天下第一碗\"。吃泡馍讲究\"自己掰馍\"——将饦饦馍掰成黄豆大小，交给师傅用羊骨老汤现煮。成品汤浓肉烂，馍粒吸饱汤汁却依然筋道。 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" - **推荐去处**：同盛祥（国家级非遗）、老孙家 \n");
            promptBuilder.append(" - **老饕秘籍**：掰馍半小时，享受十分钟。配糖蒜和辣酱，吃完喝碗高汤，这叫\"原汤化原食\" \n");
            promptBuilder.append("\n");
            promptBuilder.append("### 3. Biangbiang面——裤带面的泼辣人生 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" 因摔打面团时发出\"biang biang\"声得名，面条宽如裤带，是\"陕西十大怪\"之一。手工扯出的面条煮熟捞进大老碗，铺上肉臊子、西红柿鸡蛋，最关键的是那一勺滚烫的菜籽油——\"滋啦\"一声泼在秦椒面上，香气瞬间炸开。 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" - **推荐去处**：尚寨油泼面（市级非遗）、钟楼小区\"正宗裤带面\" \n");
            promptBuilder.append(" - **知识点**：\"biang\"字57画，口诀\"一点飞上天，黄河两道弯\"本地人都背过 \n");
            promptBuilder.append("\n");
            promptBuilder.append("## 🍢 二、早餐江湖：唤醒古都的晨间烟火 \n");
            promptBuilder.append("\n");
            promptBuilder.append("### 1. 肉丸糊辣汤——西安早餐界的头牌 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" 源自北宋的辛辣肉粥，民国时河南难民带入西安，回民街师傅改良为牛肉丸+牛骨汤+厚芡的本地版本。汤底用花椒、小茴香熬出\"麻\"劲，牛肉丸弹牙，土豆、胡萝卜、豆角炖得软烂。浇一勺油泼辣子，配半个饦饦馍掰进去泡着吃，大冬天额头冒汗，浑身通透。 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" - **推荐去处**：老刘家伊味香肉丸胡辣汤（大皮院） \n");
            promptBuilder.append(" - **隐藏吃法**：先喝一口原汤感受麻味，再把馍掰进去，吸饱汤汁后食用 \n");
            promptBuilder.append("\n");
            promptBuilder.append("## 📍 四、美食地图指南 \n");
            promptBuilder.append("\n");
            promptBuilder.append("| 美食聚集区 | 特色 | 推荐时段 | 必吃代表 | \n");
            promptBuilder.append("| :--- | :--- | :--- | :--- | \n");
            promptBuilder.append("| **回民街（北院门-大皮院）** | 清真小吃最集中，游客必到 | 全天，晚饭后最热闹 | 牛羊肉泡馍、灌汤包、柿子饼 | \n");
            promptBuilder.append("| **洒金桥** | 本地人私藏早餐圣地 | 早7:00-9:00 | 肉丸糊辣汤、甑糕、腊牛肉 | \n");
            promptBuilder.append("| **永兴坊** | 仿古街区，陕西各地小吃集锦 | 傍晚，夜景佳 | 三原老黄家、子长煎饼、摔碗酒 | \n");
            promptBuilder.append("\n");
            promptBuilder.append("## 💡 美食小贴士 \n");
            promptBuilder.append("\n");
            promptBuilder.append(" - **辣度选择**：西安的\"微辣\"对外地人可能已经是中辣，不能吃辣请提前说\"不放辣\" \n");
            promptBuilder.append(" - **排队文化**：网红店排队30分钟以上很正常，但很多真正好吃的店藏在巷子里 \n");
            promptBuilder.append(" - **饮料搭档**：冰峰汽水是西安人的\"快乐水\"，玻璃瓶装最有感觉 \n");
            promptBuilder.append("\n");
            
            // 添加历史对话
            if (history != null && !history.isEmpty()) {
                promptBuilder.append("【历史对话】\n");
                for (Map<String, String> item : history) {
                    String role = item.get("role");
                    String content = item.get("content");
                    if (role != null && content != null) {
                        promptBuilder.append(role.equals("user") ? "用户问：" : "助手答：");
                        promptBuilder.append(content);
                        promptBuilder.append("\n");
                    }
                }
                promptBuilder.append("\n");
            }
            
            // 添加当前问题
            promptBuilder.append("【当前问题】\n");
            promptBuilder.append("用户问：" + message);
            
            String prompt = promptBuilder.toString();
            
            log.info("Sending prompt to AI: {}", prompt.substring(0, Math.min(100, prompt.length())) + "...");
            String response = client.prompt()
                    .user(prompt)
                    .call()
                    .content();
            log.info("Received AI response: {}", response.substring(0, Math.min(100, response.length())) + "...");
            return response;
        } catch (Exception e) {
            log.error("AI chat failed: {}", e.getMessage(), e);
            // 检查是否是HTTP 404错误
            if (e.getMessage().contains("404")) {
                log.error("HTTP 404 error detected. This is likely due to an incorrect API endpoint or model name.");
                log.error("Please check the OpenAI configuration in application.yml");
            }
            // 检查是否是API密钥错误
            if (e.getMessage().contains("API key")) {
                log.error("API key error detected. Please check the API key in application.yml");
            }
            return defaultChat(message);
        }
    }
    
    // 智能问答（兼容旧接口）
    public String chat(String message) {
        return chat(message, null);
    }

    // 默认聊天逻辑，当 AI 不可用时使用
    private String defaultChat(String message) {
        // 转换为小写，不使用语言环境，直接使用字符串的 toLowerCase() 方法
        String lowerMessage = message.toLowerCase();
        
        // 美食相关
        if (lowerMessage.contains("美食") || lowerMessage.contains("吃") || lowerMessage.contains("特色") || lowerMessage.contains("小吃")) {
            if (lowerMessage.contains("推荐") || lowerMessage.contains("哪里")) {
                List<String> answers = Arrays.asList(
                    "西安的美食种类繁多，推荐您去以下几个地方品尝：\n1. 回民街：西安最著名的美食街，有贾三灌汤包（皮薄馅大，汤汁浓郁）、老孙家羊肉泡馍（肉质酥烂，汤鲜味美）、老米家大雨泡馍（当地人最爱的选择）、红柳烤肉（用红柳枝串烤，肉质鲜嫩）。\n2. 永兴坊：体验陕西各地美食的好地方，有摔碗酒（喝完酒摔碗，体验陕北民俗）、子长煎饼（薄如蝉翼，卷上各种配菜）、陕北羊肉面（汤头浓郁，羊肉酥烂）。\n3. 洒金桥：当地人喜欢去的美食街，价格实惠，味道正宗，有马二酸汤水饺（酸辣可口，皮薄馅大）、刘老虎肉丸胡辣汤（肉丸Q弹，汤味浓郁）、老金家蛋菜夹馍（层次丰富，味道醇厚）。\n4. 大皮院：有很多百年老店，如贾三灌汤包、老孙家羊肉泡馍等，是品尝正宗西安美食的好去处。",
                    "西安的美食分布在各个街区，以下是几个推荐的美食聚集地：\n1. 回民街：西安最有名的美食街，集中了各种特色小吃，如肉夹馍、羊肉泡馍、酸梅汤、红柳烤肉等，是游客必去的地方。\n2. 永兴坊：一个体验陕西各地美食的主题街区，不仅有西安本地美食，还有陕北、陕南的特色小吃，如摔碗酒、子长煎饼、陕北羊肉面等。\n3. 洒金桥：当地人喜欢去的美食街，价格实惠，味道正宗，如马二酸汤水饺、刘老虎肉丸胡辣汤、老金家蛋菜夹馍等，都是当地人的最爱。\n4. 大皮院、西羊市：这些地方也有很多地道的西安美食，如贾三灌汤包、老孙家羊肉泡馍等，值得一去。",
                    "如果您想品尝正宗的西安美食，推荐您去以下几个地方：\n1. 回民街：推荐贾三灌汤包（汤汁鲜美，皮软馅嫩）、老孙家羊肉泡馍（传统名吃，味道醇厚）、老米家大雨泡馍（当地人推荐）、酸梅汤（酸甜可口，解腻佳品）。\n2. 永兴坊：推荐摔碗酒（体验陕北民俗）、子长煎饼（薄而柔韧，卷上配菜）、陕北羊肉面（汤浓肉香）、柞水洋芋糍粑（软糯香甜）。\n3. 洒金桥：推荐马二酸汤水饺（酸辣开胃）、刘老虎肉丸胡辣汤（早餐必备）、老金家蛋菜夹馍（层次丰富）、李唯一肉丸胡辣汤（味道正宗）。\n4. 大皮院：推荐贾三灌汤包、老孙家羊肉泡馍、老刘家泡馍等，都是百年老店，味道正宗。"
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else if (lowerMessage.contains("肉夹馍") || lowerMessage.contains("凉皮") || lowerMessage.contains("泡馍")) {
                List<String> answers = Arrays.asList(
                    "西安的肉夹馍、凉皮、羊肉泡馍是三大特色美食，详细介绍如下：\n1. 肉夹馍：西安的标志性美食，主要有两种类型。腊汁肉夹馍：馍是圆形的，外酥里嫩，肉是用腊汁煮制的，肥而不腻，瘦而不柴，香气四溢。潼关肉夹馍：馍是酥脆的，层次分明，肉是用卤汁煮制的，口感更加丰富。\n2. 凉皮：西安的凉皮种类很多，主要有秦镇米皮（用大米制作，口感软糯，配以辣椒、蒜泥、醋等调料）、汉中热米皮（用大米制作，现蒸现卖，口感更加软糯）、麻酱凉皮（以麻酱为主要调料，口感浓郁）。夏天吃凉皮非常清爽解暑。\n3. 羊肉泡馍：西安的传统名吃，需要自己掰馍，然后用羊肉汤煮。馍掰得越碎，味道越好。羊肉汤是用羊骨、羊肉慢炖而成，汤鲜味美，肉质酥烂，是西安人最爱的美食之一。",
                    "肉夹馍、凉皮、羊肉泡馍是西安的三大特色美食，各具特色：\n1. 肉夹馍：被称为\"中国汉堡\"，馍香肉酥，肥而不腻。主要有腊汁肉夹馍和潼关肉夹馍两种。腊汁肉夹馍的馍是圆形的，潼关肉夹馍的馍是酥脆的，层次分明。\n2. 凉皮：西安的凉皮种类繁多，有秦镇米皮、汉中热米皮、麻酱凉皮、岐山擀面皮等。秦镇米皮软糯筋道，汉中热米皮更加柔软，麻酱凉皮香气浓郁，岐山擀面皮口感筋道。\n3. 羊肉泡馍：西安的传统名吃，历史悠久。制作过程包括掰馍、煮馍两个步骤，馍掰得越碎，味道越好。羊肉汤是用羊骨、羊肉慢炖而成，汤鲜味美，肉质酥烂，营养丰富。",
                    "西安的肉夹馍、凉皮、羊肉泡馍是最具代表性的美食：\n1. 肉夹馍：西安的标志性美食，馍香肉酥，肥而不腻。腊汁肉夹馍是最经典的，馍是圆形的，外酥里嫩，肉是用腊汁煮制的，香气四溢。潼关肉夹馍的馍是酥脆的，层次分明，口感更加丰富。\n2. 凉皮：西安的凉皮种类很多，夏天吃非常清爽。秦镇米皮是最有名的，用大米制作，口感软糯，配以辣椒、蒜泥、醋等调料。汉中热米皮现蒸现卖，口感更加软糯。麻酱凉皮以麻酱为主要调料，口感浓郁。\n3. 羊肉泡馍：西安的传统名吃，需要自己掰馍，然后用羊肉汤煮。馍掰得越碎，味道越好。羊肉汤是用羊骨、羊肉慢炖而成，汤鲜味美，肉质酥烂，是西安人最爱的美食之一。"
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else {
                List<String> answers = Arrays.asList(
                    "西安的特色美食种类繁多，以下是一些最具代表性的：\n1. 肉夹馍：西安的标志性美食，馍香肉酥，肥而不腻。主要有腊汁肉夹馍和潼关肉夹馍两种。\n2. 凉皮：西安的凉皮种类很多，有秦镇米皮、汉中热米皮、麻酱凉皮等，夏天吃非常清爽。\n3. 羊肉泡馍：西安的传统名吃，需要自己掰馍，然后用羊肉汤煮，汤鲜味美，肉质酥烂。\n4. 油泼面：西安的特色面食，面条筋道，浇上热油，香气四溢。\n5. 葫芦头：西安的传统名吃，以猪大肠为主料，汤鲜味美。\n6. 柿子糊塌：西安的传统小吃，外酥里嫩，甜而不腻。\n7. 酸梅汤：西安的传统饮品，酸甜可口，解腻佳品。\n8. Biangbiang面：西安的特色面食，面条宽而厚，口感筋道。\n9. 臊子面：陕西的传统面食，汤鲜味美，配菜丰富。\n10. 肉丸胡辣汤：西安的传统早餐，肉丸Q弹，汤味浓郁。\n推荐您去回民街、洒金桥、永兴坊等地方品尝这些美食，那里有很多地道的西安小吃。",
                    "西安是一个美食之城，有着丰富的特色小吃，以下是一些最具代表性的：\n1. 肉夹馍：西安的标志性美食，被称为\"中国汉堡\"，馍香肉酥，肥而不腻。\n2. 凉皮：西安的凉皮种类繁多，有秦镇米皮、汉中热米皮、麻酱凉皮、岐山擀面皮等，各有特色。\n3. 羊肉泡馍：西安的传统名吃，历史悠久，汤鲜味美，肉质酥烂。\n4. 油泼面：西安的特色面食，面条筋道，浇上热油，香气四溢。\n5. Biangbiang面：西安的特色面食，面条宽而厚，口感筋道，配以各种调料。\n6. 葫芦头：西安的传统名吃，以猪大肠为主料，汤鲜味美。\n7. 柿子糊塌：西安的传统小吃，外酥里嫩，甜而不腻。\n8. 酸梅汤：西安的传统饮品，酸甜可口，解腻佳品。\n9. 肉丸胡辣汤：西安的传统早餐，肉丸Q弹，汤味浓郁。\n10. 臊子面：陕西的传统面食，汤鲜味美，配菜丰富。\n这些美食在西安的各个街区都能找到，推荐您去回民街、洒金桥、永兴坊等地方品尝。",
                    "西安的美食种类繁多，以下是一些最具代表性的特色美食：\n1. 肉夹馍：西安的标志性美食，馍香肉酥，肥而不腻。主要有腊汁肉夹馍和潼关肉夹馍两种，腊汁肉夹馍的馍是圆形的，潼关肉夹馍的馍是酥脆的。\n2. 凉皮：西安的凉皮种类很多，有秦镇米皮、汉中热米皮、麻酱凉皮等，夏天吃非常清爽解暑。\n3. 羊肉泡馍：西安的传统名吃，需要自己掰馍，然后用羊肉汤煮，汤鲜味美，肉质酥烂。\n4. 油泼面：西安的特色面食，面条筋道，浇上热油，撒上辣椒面和葱花，香气四溢。\n5. Biangbiang面：西安的特色面食，面条宽而厚，口感筋道，配以各种调料，味道浓郁。\n6. 葫芦头：西安的传统名吃，以猪大肠为主料，汤鲜味美，营养丰富。\n7. 柿子糊塌：西安的传统小吃，外酥里嫩，甜而不腻，是西安人喜爱的甜点。\n8. 酸梅汤：西安的传统饮品，酸甜可口，解腻佳品，是吃火锅、烤肉时的最佳搭配。\n9. 肉丸胡辣汤：西安的传统早餐，肉丸Q弹，汤味浓郁，配以饼食用。\n10. 臊子面：陕西的传统面食，汤鲜味美，配菜丰富，是陕西人喜爱的面食之一。\n推荐您去回民街、洒金桥、永兴坊等地方品尝这些美食，那里有很多地道的西安小吃。"
                );
                return answers.get(new Random().nextInt(answers.size()));
            }
        }
        
        // 景点相关
        if (lowerMessage.contains("景点") || lowerMessage.contains("必去") || lowerMessage.contains("旅游") || lowerMessage.contains("玩")) {
            if (lowerMessage.contains("兵马俑") || lowerMessage.contains("始皇陵")) {
                List<String> answers = Arrays.asList(
                    "兵马俑是世界第八大奇迹，位于西安市临潼区，是秦始皇陵的陪葬坑之一。详细介绍如下：\n1. 历史背景：兵马俑是秦始皇为了在死后继续统治天下而建造的，建于公元前246年至公元前208年。\n2. 规模：目前已发掘的三个坑中，一号坑最大，面积约14260平方米，展示了以步兵为主的军阵，有6000多个陶俑；二号坑是多兵种混合编制的军阵，包括步兵、骑兵、战车等；三号坑则是指挥中心，规模较小。\n3. 特色：这些陶俑是按照真人真马的比例制作的，每个陶俑都有不同的面部表情和姿态，反映了秦代士兵的精神面貌。陶俑的制作工艺精湛，是中国古代雕塑艺术的杰作。\n4. 游览建议：建议您预留3-4小时的游览时间，参观完兵马俑后还可以去秦始皇陵和华清宫，感受秦代的历史文化。",
                    "兵马俑位于西安市临潼区，是秦始皇陵的陪葬坑之一，被誉为世界第八大奇迹。详细介绍如下：\n1. 历史意义：兵马俑的发现被誉为20世纪考古史上的重大发现，为研究秦代的军事、政治、经济、文化等提供了重要的实物资料。\n2. 坑洞分布：目前已发掘的三个坑中，一号坑最大，展示了以步兵为主的军阵；二号坑是多兵种混合编制的军阵，包括步兵、骑兵、战车等；三号坑则是指挥中心。\n3. 艺术价值：每个陶俑都有不同的面部表情和姿态，反映了秦代士兵的精神面貌。陶俑的制作工艺精湛，衣饰、发型、表情等细节都非常逼真。\n4. 游览建议：建议您预留3-4小时的游览时间，参观完兵马俑后还可以去秦始皇陵和华清宫，感受秦代的历史文化。",
                    "兵马俑是西安最著名的景点之一，位于西安市临潼区，是秦始皇陵的陪葬坑之一。详细介绍如下：\n1. 发现过程：兵马俑于1974年被当地农民在打井时发现，随后进行了大规模的考古发掘。\n2. 坑洞情况：目前已发掘的三个坑中，一号坑最大，面积约14260平方米，有6000多个陶俑；二号坑是多兵种混合编制的军阵；三号坑则是指挥中心。\n3. 陶俑特点：这些陶俑是按照真人真马的比例制作的，每个陶俑都有不同的面部表情和姿态，反映了秦代士兵的精神面貌。陶俑的制作工艺精湛，是中国古代雕塑艺术的杰作。\n4. 游览建议：建议您预留3-4小时的游览时间，参观完兵马俑后还可以去秦始皇陵和华清宫，体验秦代的历史文化。"
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else if (lowerMessage.contains("大雁塔") || lowerMessage.contains("慈恩寺")) {
                List<String> answers = Arrays.asList(
                    "大雁塔位于西安市雁塔区，是唐代高僧玄奘为保存从印度带回的佛经而建造的。详细介绍如下：\n1. 历史背景：大雁塔建于唐永徽三年（公元652年），由唐代高僧玄奘主持修建，用于存放他从印度带回的佛经和佛像。\n2. 建筑特点：大雁塔高64米，共七层，是唐代建筑的杰作。塔身为方形锥体，由青砖砌成，结构坚固，造型简洁大方。\n3. 文化价值：塔内保存有玄奘带回的佛经和佛像，塔前的大慈恩寺是唐代长安城内最大的寺院之一。大雁塔是佛教文化在中国传播的重要见证。\n4. 游览建议：建议您晚上去，还可以欣赏到北广场的音乐喷泉表演，灯光、音乐、水柱交织在一起，非常壮观。",
                    "大雁塔位于西安市雁塔区，是唐代高僧玄奘为保存从印度带回的佛经而建造的。详细介绍如下：\n1. 建造历史：大雁塔建于唐永徽三年（公元652年），由唐代高僧玄奘主持修建，最初为五层，后经多次修缮，现为七层。\n2. 建筑特色：大雁塔高64米，为方形锥体，由青砖砌成，结构坚固，造型简洁大方。塔内有楼梯，可以登塔远眺。\n3. 文化意义：塔内保存有玄奘带回的佛经和佛像，是佛教文化在中国传播的重要见证。大慈恩寺是唐代长安城内最大的寺院之一，也是唐代佛教的重要中心。\n4. 游览建议：建议您晚上去，还可以欣赏到北广场的音乐喷泉表演，非常壮观。此外，周边还有陕西历史博物馆、大唐芙蓉园等景点，可以一起游览。",
                    "大雁塔是西安的标志性建筑之一，位于西安市雁塔区，是唐代高僧玄奘为保存从印度带回的佛经而建造的。详细介绍如下：\n1. 历史沿革：大雁塔建于唐永徽三年（公元652年），由唐代高僧玄奘主持修建，用于存放他从印度带回的佛经和佛像。后经多次修缮，现为七层。\n2. 建筑风格：大雁塔高64米，为方形锥体，由青砖砌成，结构坚固，造型简洁大方，是唐代建筑的杰作。\n3. 文化内涵：塔内保存有玄奘带回的佛经和佛像，塔前的大慈恩寺是唐代长安城内最大的寺院之一。大雁塔是佛教文化在中国传播的重要见证，也是唐代中外文化交流的象征。\n4. 游览建议：建议您晚上去，还可以欣赏到北广场的音乐喷泉表演，灯光、音乐、水柱交织在一起，非常壮观。"
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else if (lowerMessage.contains("明城墙") || lowerMessage.contains("城墙")) {
                List<String> answers = Arrays.asList(
                    "西安明城墙是中国现存最完整的古代城垣之一，建于明代洪武年间，周长13.74公里。详细介绍如下：\n1. 历史背景：西安明城墙建于明代洪武年间（1368-1398年），是在唐代长安城的基础上修建的，是中国现存最完整的古代城垣之一。\n2. 建筑特点：城墙高12米，顶宽12-14米，底宽15-18米，有城门18座，敌台98座，角楼4座。城墙的建筑工艺精湛，结构坚固。\n3. 游览方式：城墙上可以骑行、步行，俯瞰西安城景。骑行是最受欢迎的游览方式，大约需要1-2小时。\n4. 游览建议：建议您在傍晚时分去，既可以避免中午的高温，又可以欣赏到日落时分的美景。城墙上有多个入口，其中南门（永宁门）是最主要的入口，也是保存最完好的城门。",
                    "西安明城墙是中国现存最完整的古代城垣之一，建于明代洪武年间，周长13.74公里。详细介绍如下：\n1. 历史价值：西安明城墙是中国现存最完整的古代城垣之一，是明代军事防御体系的重要组成部分，也是西安历史文化的重要象征。\n2. 建筑规模：城墙高12米，顶宽12-14米，底宽15-18米，周长13.74公里，有城门18座，敌台98座，角楼4座。\n3. 游览体验：城墙上可以骑行、步行，俯瞰西安城景。骑行是最受欢迎的游览方式，大约需要1-2小时。城墙上还可以欣赏到西安的城市风光和历史建筑。\n4. 游览建议：建议您在傍晚时分去，既可以避免中午的高温，又可以欣赏到日落时分的美景。城墙上有多个入口，其中南门（永宁门）是最主要的入口，也是保存最完好的城门。",
                    "西安明城墙是西安的标志性建筑之一，是中国现存最完整的古代城垣之一，建于明代洪武年间，周长13.74公里。详细介绍如下：\n1. 历史沿革：西安明城墙建于明代洪武年间（1368-1398年），是在唐代长安城的基础上修建的，后经多次修缮，保存至今。\n2. 建筑特色：城墙高12米，顶宽12-14米，底宽15-18米，有城门18座，敌台98座，角楼4座。城墙的建筑工艺精湛，结构坚固，是中国古代城垣建筑的杰作。\n3. 游览方式：城墙上可以骑行、步行，俯瞰西安城景。骑行是最受欢迎的游览方式，大约需要1-2小时。\n4. 游览建议：建议您在傍晚时分去，既可以避免中午的高温，又可以欣赏到日落时分的美景。城墙上有多个入口，其中南门（永宁门）是最主要的入口，也是保存最完好的城门。"
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else {
                List<String> answers = Arrays.asList(
                    "# 西安景点深度探索：千年古都的魅力之旅\n\n西安，这座承载着中华民族五千年文明的古都，从西周的丰镐二京到秦汉的咸阳长安，再到隋唐的盛世帝都，每一步都镌刻着历史的印记。作为丝绸之路的起点，这里曾经是世界上最繁华的国际化大都市，如今依然散发着独特的魅力。\n\n## 📜 一、历史遗迹：穿越时空的见证\n\n### 1. 秦始皇帝陵博物院（兵马俑）\n被誉为\"世界第八大奇迹\"，是中国古代雕塑艺术的巅峰之作。三个兵马俑坑中，一号坑展示了由6000多个真人大小陶俑组成的庞大军阵，每个陶俑都有独特的面部表情和姿态，仿佛随时准备出征。\n- **参观建议**：预留3-4小时，建议请专业讲解员，了解陶俑的制作工艺和历史背景。\n- **票价信息**：120元/人，包含兵马俑和秦始皇陵。\n- **交通指南**：从西安市区乘坐游5路公交或地铁9号线转公交可达。\n\n### 2. 西安明城墙\n中国现存规模最大、保存最完整的古代城垣，始建于明代洪武年间，是在唐长安城的基础上修建的。城墙周长13.74公里，高12米，顶宽12-14米，有城门18座，敌台98座。\n- **特色体验**：骑行城墙是最佳游览方式，约2小时可绕城一周，沿途可欣赏西安古城风貌。\n- **最佳时间**：傍晚时分登城，可同时欣赏日落和夜景。\n- **票价信息**：54元/人。\n\n### 3. 华清宫\n位于骊山北麓，是唐代皇家温泉行宫，因唐玄宗与杨贵妃的爱情故事而闻名，也是西安事变的发生地。宫内保存着唐代温泉池遗址，如莲花汤、海棠汤等。\n- **特别推荐**：观看大型实景历史舞剧《长恨歌》，以骊山为背景，重现唐玄宗与杨贵妃的爱情悲剧。\n- **票价信息**：120元/人，《长恨歌》演出票另购。\n\n## � 二、盛唐气象：梦回长安\n\n### 1. 大雁塔与大慈恩寺\n大雁塔由唐代高僧玄奘主持修建，用于存放他从印度带回的佛经。塔高64米，共七层，是唐代建筑的杰作。大慈恩寺是唐代长安城内最大的寺院之一。\n- **周边景点**：大雁塔北广场有亚洲最大的音乐喷泉，每晚定时表演。\n- **大唐不夜城**：紧邻大雁塔的文化街区，夜晚灯光璀璨，有各种唐文化主题表演。\n- **票价信息**：大慈恩寺40元/人，登塔30元/人。\n\n### 2. 大明宫国家遗址公园\n盛唐时期的皇宫，被誉为\"千宫之宫\"，是当时世界上最大的宫殿建筑群。虽然地面建筑已不复存在，但遗址公园通过复原展示，重现了大明宫的宏伟规模。\n- **必看景点**：含元殿遗址、丹凤门、大明宫博物馆。\n- **票价信息**：60元/人。\n\n### 3. 大唐芙蓉园\n以唐代皇家园林为蓝本建造的主题公园，展示了盛唐时期的文化和艺术。园内有紫云楼、仕女馆、唐诗峡等景点，每晚有大型水幕电影表演。\n- **最佳时间**：傍晚入园，可欣赏灯光秀和水幕电影。\n- **票价信息**：120元/人。\n\n## 🎭 三、文化艺术：传承与创新\n\n### 1. 陕西历史博物馆\n被誉为\"古都明珠，华夏宝库\"，馆藏文物170余万件，上起远古，下至近代，尤以商周青铜器、唐代壁画和金银器最为著名。\n- **参观提示**：免费开放，需提前3天在官网预约，周一闭馆。\n- **推荐展览**：何家村珍宝展、唐代壁画展。\n\n### 2. 西安碑林博物馆\n收藏了从汉代到清代的碑石、墓志4000余件，是书法艺术的宝库。其中包括颜真卿、柳公权、欧阳询等书法大家的真迹。\n- **参观建议**：请讲解员讲解碑刻的历史背景和书法艺术价值。\n- **票价信息**：65元/人。\n\n### 3. 书院门文化街\n从碑林到南门的仿古街道，集中了许多文房四宝、书画艺术品店铺，是感受西安文化氛围的好去处。\n- **特色体验**：购买名人字画、拓片，或在街边茶社品茗。\n\n## 🍜 四、美食与市井\n\n### 1. 回民街\n西安最著名的美食街区，聚集了各种清真小吃，如肉夹馍、羊肉泡馍、贾三灌汤包、红柳烤肉等。\n- **推荐店铺**：老米家大雨泡馍、贾三灌汤包、刘纪孝腊牛肉。\n- **游览建议**：建议在下午或晚上前往，感受热闹的市井氛围。\n\n### 2. 永兴坊\n唐代名臣魏征的府邸旧址，现为陕西非遗美食街区，汇集了陕西各地的特色小吃。\n- **特色体验**：摔碗酒、子长煎饼、陕北羊肉面。\n\n## 🚗 五、实用旅游攻略\n\n### 交通指南\n- **地铁**：西安地铁网络发达，覆盖主要景点，是最便捷的交通方式。\n- **公交**：有多条旅游专线，如游5路（兵马俑线）、游6路（华山线）等。\n- **出租车**：起步价8元，超过3公里后每公里1.5元。\n\n### 最佳旅游季节\n- **春季（3-5月）**：气候宜人，适合游览古迹。\n- **秋季（9-11月）**：天气凉爽，是最佳旅游季节。\n- **冬季（12-2月）**：较冷，但可体验西安的年俗文化。\n\n### 行程推荐\n- **一日游**：兵马俑 → 华清宫 → 大雁塔 → 大唐不夜城\n- **三日游**：\n  - 第一天：西安城墙 → 钟楼鼓楼 → 回民街\n  - 第二天：兵马俑 → 华清宫\n  - 第三天：陕西历史博物馆 → 大雁塔 → 大唐芙蓉园\n\n西安，这座千年古都，既有厚重的历史文化，又有现代的都市活力。无论是探寻历史遗迹，还是体验民俗文化，都能让您感受到中华文明的博大精深。"
                );
                return answers.get(new Random().nextInt(answers.size()));
            }

        }
        
        // 交通相关
        if (lowerMessage.contains("交通") || lowerMessage.contains("怎么去") || lowerMessage.contains("公交") || lowerMessage.contains("地铁")) {
            if (lowerMessage.contains("机场") || lowerMessage.contains("咸阳")) {
                List<String> answers = Arrays.asList(
                    "西安咸阳国际机场距离市区约25公里，是西北地区最大的机场。以下是从机场到市区的交通方式：\n1. 机场大巴：有多个线路，分别到达市区的不同地点，如钟楼、西安北站、西安站等。票价约25元，用时约1小时。\n2. 地铁：乘坐地铁14号线，连接机场和市区，票价约10元，用时约40分钟。地铁14号线可以换乘其他线路到达市区各个地方。\n3. 出租车：从机场打车到市区，用时约30分钟，费用约80-100元。\n4. 网约车：可以使用滴滴等网约车平台，价格与出租车相近。\n建议您根据自己的时间和预算选择合适的交通方式。如果赶时间，推荐乘坐地铁或出租车；如果想省钱，推荐乘坐机场大巴。",
                    "西安咸阳国际机场距离市区约25公里，交通便利。以下是从机场到市区的交通方式：\n1. 机场大巴：有多个线路，分别到达市区的不同地点，如钟楼、西安北站、西安站等。票价约25元，用时约1小时。机场大巴的班次较多，是比较方便的选择。\n2. 地铁：乘坐地铁14号线，连接机场和市区，票价约10元，用时约40分钟。地铁14号线可以换乘2号线、3号线等到达市区各个地方，是最快捷的交通方式。\n3. 出租车：从机场打车到市区，用时约30分钟，费用约80-100元。出租车的优势是直接送到目的地，适合行李较多的游客。\n4. 网约车：可以使用滴滴等网约车平台，价格与出租车相近，需要提前预约。\n建议您根据自己的时间和预算选择合适的交通方式。",
                    "西安咸阳国际机场是西北地区最大的机场，距离市区约25公里。以下是从机场到市区的交通方式：\n1. 机场大巴：有多个线路，分别到达市区的不同地点，如钟楼、西安北站、西安站等。票价约25元，用时约1小时。机场大巴的班次较多，是比较方便的选择。\n2. 地铁：乘坐地铁14号线，连接机场和市区，票价约10元，用时约40分钟。地铁14号线可以换乘2号线、3号线等到达市区各个地方，是最快捷的交通方式。\n3. 出租车：从机场打车到市区，用时约30分钟，费用约80-100元。出租车的优势是直接送到目的地，适合行李较多的游客。\n4. 网约车：可以使用滴滴等网约车平台，价格与出租车相近，需要提前预约。\n建议您根据自己的时间和预算选择合适的交通方式。如果赶时间，推荐乘坐地铁或出租车；如果想省钱，推荐乘坐机场大巴。" 
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else if (lowerMessage.contains("火车站") || lowerMessage.contains("高铁站")) {
                List<String> answers = Arrays.asList(
                    "西安有两个主要的火车站：西安站和西安北站。详细介绍如下：\n1. 西安站：位于市区中心，是老火车站，主要停靠普速列车。交通便利，周边有地铁1号线、4号线和多条公交线路。\n2. 西安北站：位于市区北部，是高铁站，主要停靠高铁和动车。交通便利，有地铁2号线、4号线和多条公交线路。\n3. 其他火车站：西安还有西安南站和阿房宫站等火车站，主要停靠部分普速列车。\n4. 火车站之间的交通：西安站和西安北站之间有地铁2号线连接，用时约20分钟。\n建议您根据自己的出行需求选择合适的火车站。如果乘坐高铁或动车，通常会在西安北站下车；如果乘坐普速列车，通常会在西安站下车。",
                    "西安的火车站主要有两个：西安站和西安北站。详细介绍如下：\n1. 西安站：位于市区中心，是老火车站，主要停靠普速列车。交通便利，周边有地铁1号线、4号线和多条公交线路，距离回民街、明城墙等景点较近。\n2. 西安北站：位于市区北部，是高铁站，主要停靠高铁和动车。交通便利，有地铁2号线、4号线和多条公交线路。\n3. 其他火车站：西安还有西安南站和阿房宫站等火车站，主要停靠部分普速列车。\n4. 火车站之间的交通：西安站和西安北站之间有地铁2号线连接，用时约20分钟。\n建议您根据自己的出行需求选择合适的火车站。如果乘坐高铁或动车，通常会在西安北站下车；如果乘坐普速列车，通常会在西安站下车。",
                    "西安有两个主要的火车站：西安站和西安北站。详细介绍如下：\n1. 西安站：位于市区中心，是老火车站，主要停靠普速列车。交通便利，周边有地铁1号线、4号线和多条公交线路，距离回民街、明城墙等景点较近。\n2. 西安北站：位于市区北部，是高铁站，主要停靠高铁和动车。交通便利，有地铁2号线、4号线和多条公交线路。\n3. 其他火车站：西安还有西安南站和阿房宫站等火车站，主要停靠部分普速列车。\n4. 火车站之间的交通：西安站和西安北站之间有地铁2号线连接，用时约20分钟。\n建议您根据自己的出行需求选择合适的火车站。如果乘坐高铁或动车，通常会在西安北站下车；如果乘坐普速列车，通常会在西安站下车。" 
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else {
                List<String> answers = Arrays.asList(
                    "西安的交通非常便利，有多种交通方式可供选择：\n1. 地铁：目前有1-6号线，覆盖了主要景点和商业区，是最快捷的交通方式。地铁票价起步2元，根据距离递增。\n2. 公交：公交网络发达，可以到达城市的各个角落，票价1元，部分空调车2元。\n3. 出租车：起步价8元，超过3公里后每公里1.5元，方便灵活。\n4. 共享单车和共享电动车：方便短途出行，需要下载相应的APP。\n5. 西安交通卡：可以在地铁和公交上使用，享受一定的折扣，建议购买一张，使用起来更加方便。\n建议您根据自己的出行需求选择合适的交通方式。如果去主要景点，推荐乘坐地铁；如果去一些小街小巷，推荐乘坐公交或共享单车。",
                    "西安的交通系统非常完善，有多种交通方式可供选择：\n1. 地铁：目前有1-6号线，覆盖了主要景点和商业区，是最快捷的交通方式。地铁票价起步2元，根据距离递增。\n2. 公交：公交网络发达，可以到达城市的各个角落，票价1元，部分空调车2元。\n3. 出租车：起步价8元，超过3公里后每公里1.5元，方便灵活。\n4. 共享单车和共享电动车：方便短途出行，需要下载相应的APP。\n5. 西安交通卡：可以在地铁和公交上使用，享受一定的折扣，建议购买一张，使用起来更加方便。\n建议您根据自己的出行需求选择合适的交通方式。如果去主要景点，推荐乘坐地铁；如果去一些小街小巷，推荐乘坐公交或共享单车。",
                    "西安的交通非常便利，有多种交通方式可供选择：\n1. 地铁：目前有1-6号线，覆盖了主要景点和商业区，是最快捷的交通方式。地铁票价起步2元，根据距离递增。\n2. 公交：公交网络发达，可以到达城市的各个角落，票价1元，部分空调车2元。\n3. 出租车：起步价8元，超过3公里后每公里1.5元，方便灵活。\n4. 共享单车和共享电动车：方便短途出行，需要下载相应的APP。\n5. 西安交通卡：可以在地铁和公交上使用，享受一定的折扣，建议购买一张，使用起来更加方便。\n建议您根据自己的出行需求选择合适的交通方式。如果去主要景点，推荐乘坐地铁；如果去一些小街小巷，推荐乘坐公交或共享单车。" 
                );
                return answers.get(new Random().nextInt(answers.size()));
            }
        }
        
        // 住宿相关
        if (lowerMessage.contains("住宿") || lowerMessage.contains("酒店") || lowerMessage.contains("住") || lowerMessage.contains("旅馆")) {
            if (lowerMessage.contains("钟楼") || lowerMessage.contains("鼓楼")) {
                List<String> answers = Arrays.asList(
                    "钟楼、鼓楼附近是西安的市中心，地理位置非常优越。详细介绍如下：\n1. 位置优势：位于西安市中心，距离回民街、明城墙、陕西历史博物馆等景点都很近，步行即可到达。\n2. 交通便利：周边有地铁2号线、6号线和多条公交线路，出行非常方便。\n3. 酒店选择：这里有各种档次的酒店，从豪华酒店到经济型旅馆应有尽有。豪华酒店如西安君悦酒店、西安威斯汀酒店；中档酒店如西安钟楼饭店、西安皇城豪门酒店；经济型旅馆如如家、汉庭等。\n4. 周边设施：周边有很多商场、餐厅、咖啡店等，生活便利。\n5. 推荐理由：如果您想方便游览市区的景点，建议选择这里的住宿，交通便利，距离主要景点近。",
                    "钟楼、鼓楼附近是西安的黄金地段，地理位置非常优越。详细介绍如下：\n1. 位置优势：位于西安市中心，距离回民街、明城墙、陕西历史博物馆等景点都很近，步行即可到达。\n2. 交通便利：周边有地铁2号线、6号线和多条公交线路，出行非常方便。\n3. 酒店选择：这里有各种档次的酒店，从豪华酒店到经济型旅馆应有尽有。豪华酒店如西安君悦酒店、西安威斯汀酒店；中档酒店如西安钟楼饭店、西安皇城豪门酒店；经济型旅馆如如家、汉庭等。\n4. 周边设施：周边有很多商场、餐厅、咖啡店等，生活便利。\n5. 推荐理由：如果您想方便游览市区的景点，建议选择这里的住宿，交通便利，距离主要景点近。",
                    "钟楼、鼓楼附近是西安的市中心，地理位置非常优越。详细介绍如下：\n1. 位置优势：位于西安市中心，距离回民街、明城墙、陕西历史博物馆等景点都很近，步行即可到达。\n2. 交通便利：周边有地铁2号线、6号线和多条公交线路，出行非常方便。\n3. 酒店选择：这里有各种档次的酒店，从豪华酒店到经济型旅馆应有尽有。豪华酒店如西安君悦酒店、西安威斯汀酒店；中档酒店如西安钟楼饭店、西安皇城豪门酒店；经济型旅馆如如家、汉庭等。\n4. 周边设施：周边有很多商场、餐厅、咖啡店等，生活便利。\n5. 推荐理由：如果您想方便游览市区的景点，建议选择这里的住宿，交通便利，距离主要景点近。" 
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else if (lowerMessage.contains("大雁塔") || lowerMessage.contains("曲江")) {
                List<String> answers = Arrays.asList(
                    "大雁塔、曲江新区位于西安市南部，是西安的文化旅游区。详细介绍如下：\n1. 位置优势：距离大雁塔、大唐芙蓉园、曲江池等景点很近，环境优美。\n2. 交通便利：周边有地铁4号线和多条公交线路，出行方便。\n3. 酒店选择：这里有很多高档酒店和民宿，如西安W酒店、西安曲江惠宾苑宾馆、西安曲江宾馆等，适合休闲度假。\n4. 周边设施：周边有曲江池遗址公园、大唐不夜城等景点，还有很多餐厅、咖啡店等。\n5. 推荐理由：如果您喜欢宁静的环境，建议选择这里的住宿，环境优美，适合休闲度假。",
                    "大雁塔、曲江新区位于西安市南部，是西安的文化旅游区。详细介绍如下：\n1. 位置优势：距离大雁塔、大唐芙蓉园、曲江池等景点很近，环境优美。\n2. 交通便利：周边有地铁4号线和多条公交线路，出行方便。\n3. 酒店选择：这里有很多高档酒店和民宿，如西安W酒店、西安曲江惠宾苑宾馆、西安曲江宾馆等，适合休闲度假。\n4. 周边设施：周边有曲江池遗址公园、大唐不夜城等景点，还有很多餐厅、咖啡店等。\n5. 推荐理由：如果您喜欢宁静的环境，建议选择这里的住宿，环境优美，适合休闲度假。",
                    "大雁塔、曲江新区位于西安市南部，是西安的文化旅游区。详细介绍如下：\n1. 位置优势：距离大雁塔、大唐芙蓉园、曲江池等景点很近，环境优美。\n2. 交通便利：周边有地铁4号线和多条公交线路，出行方便。\n3. 酒店选择：这里有很多高档酒店和民宿，如西安W酒店、西安曲江惠宾苑宾馆、西安曲江宾馆等，适合休闲度假。\n4. 周边设施：周边有曲江池遗址公园、大唐不夜城等景点，还有很多餐厅、咖啡店等。\n5. 推荐理由：如果您喜欢宁静的环境，建议选择这里的住宿，环境优美，适合休闲度假。" 
                );
                return answers.get(new Random().nextInt(answers.size()));
            } else {
                List<String> answers = Arrays.asList(
                    "西安的住宿选择非常多，从豪华酒店到经济型旅馆应有尽有。以下是几个主要的住宿区域：\n1. 钟楼、鼓楼附近：位于市中心，交通便利，距离回民街、明城墙等景点很近，适合游览市区的游客。\n2. 大雁塔、曲江新区：环境优美，距离大雁塔、大唐芙蓉园等景点很近，适合休闲度假的游客。\n3. 西安北站附近：距离高铁站很近，适合乘坐高铁的游客。\n4. 咸阳国际机场附近：距离机场很近，适合早班或晚班航班的游客。\n5. 特色民宿：西安还有很多特色民宿，如古城墙附近的民宿，可以体验西安的历史文化。\n建议您根据自己的需求选择合适的住宿地点。如果想方便游览市区的景点，建议住在钟楼、鼓楼附近；如果喜欢宁静的环境，建议住在大雁塔、曲江新区。",
                    "西安的住宿选择非常丰富，有各种档次的酒店和民宿。以下是几个主要的住宿区域：\n1. 钟楼、鼓楼附近：位于市中心，交通便利，距离回民街、明城墙等景点很近，适合游览市区的游客。这里有各种档次的酒店，从豪华酒店到经济型旅馆应有尽有。\n2. 大雁塔、曲江新区：环境优美，距离大雁塔、大唐芙蓉园等景点很近，适合休闲度假的游客。这里有很多高档酒店和民宿。\n3. 西安北站附近：距离高铁站很近，适合乘坐高铁的游客。这里有一些酒店和民宿，交通便利。\n4. 咸阳国际机场附近：距离机场很近，适合早班或晚班航班的游客。这里有一些酒店，方便赶飞机。\n5. 特色民宿：西安还有很多特色民宿，如古城墙附近的民宿，可以体验西安的历史文化。\n建议您根据自己的需求选择合适的住宿地点。",
                    "西安的住宿选择非常多，从豪华酒店到经济型旅馆应有尽有。以下是几个主要的住宿区域：\n1. 钟楼、鼓楼附近：位于市中心，交通便利，距离回民街、明城墙等景点很近，适合游览市区的游客。这里有各种档次的酒店，从豪华酒店到经济型旅馆应有尽有。\n2. 大雁塔、曲江新区：环境优美，距离大雁塔、大唐芙蓉园等景点很近，适合休闲度假的游客。这里有很多高档酒店和民宿。\n3. 西安北站附近：距离高铁站很近，适合乘坐高铁的游客。这里有一些酒店和民宿，交通便利。\n4. 咸阳国际机场附近：距离机场很近，适合早班或晚班航班的游客。这里有一些酒店，方便赶飞机。\n5. 特色民宿：西安还有很多特色民宿，如古城墙附近的民宿，可以体验西安的历史文化。\n建议您根据自己的需求选择合适的住宿地点。如果想方便游览市区的景点，建议住在钟楼、鼓楼附近；如果喜欢宁静的环境，建议住在大雁塔、曲江新区。" 
                );
                return answers.get(new Random().nextInt(answers.size()));
            }
        }
        
        // 最佳旅游时间
        if (lowerMessage.contains("什么时候") || lowerMessage.contains("最佳") || lowerMessage.contains("时间") || lowerMessage.contains("季节")) {
            List<String> answers = Arrays.asList(
                "西安的最佳旅游时间是春季（3-5月）和秋季（9-11月）。春季气温适宜，百花盛开，适合户外活动；秋季气候凉爽，雨水较少，是游览古迹的好时节。夏季（6-8月）气温较高，建议避开中午时分；冬季（12-2月）较冷，但可以欣赏到雪景。",
                "西安的最佳旅游时间是春季（3-5月）和秋季（9-11月）。春季气温适宜，百花盛开，适合户外活动，如赏花、踏青等；秋季气候凉爽，雨水较少，是游览古迹的好时节，如兵马俑、大雁塔等。夏季（6-8月）气温较高，建议避开中午时分，选择早晚游览；冬季（12-2月）较冷，但可以欣赏到雪景，体验不一样的西安。",
                "西安的最佳旅游时间是春季（3-5月）和秋季（9-11月）。春季气温适宜，百花盛开，适合户外活动，如大唐芙蓉园的牡丹节、青龙寺的樱花节等；秋季气候凉爽，雨水较少，是游览古迹的好时节，如兵马俑、大雁塔等。夏季（6-8月）气温较高，建议避开中午时分，选择早晚游览；冬季（12-2月）较冷，但可以欣赏到雪景，体验不一样的西安。"
            );
            return answers.get(new Random().nextInt(answers.size()));
        }
        
        // 历史文化相关
        if (lowerMessage.contains("历史") || lowerMessage.contains("文化") || lowerMessage.contains("朝代") || lowerMessage.contains("古都")) {
            List<String> answers = Arrays.asList(
                "西安是中国历史上的十三朝古都，有着悠久的历史和丰富的文化遗产。从西周时期开始，先后有秦、汉、隋、唐等朝代在此建都。西安保存了大量的历史文物和古迹，如兵马俑、大雁塔、明城墙、华清宫等，是了解中国古代历史文化的重要窗口。",
                "西安，古称长安，是中国历史上的十三朝古都，有着悠久的历史和丰富的文化遗产。从西周时期开始，先后有秦、汉、隋、唐等朝代在此建都，是中国古代政治、经济、文化的中心。西安保存了大量的历史文物和古迹，如兵马俑、大雁塔、明城墙、华清宫等，是了解中国古代历史文化的重要窗口。",
                "西安是中国历史上的重要古都，先后有西周、秦、西汉、新莽、东汉、西晋、前赵、前秦、后秦、西魏、北周、隋、唐等十三个朝代在此建都，有着悠久的历史和丰富的文化遗产。西安保存了大量的历史文物和古迹，如兵马俑、大雁塔、明城墙、华清宫等，是了解中国古代历史文化的重要窗口。"
            );
            return answers.get(new Random().nextInt(answers.size()));
        }
        
        // 购物相关
        if (lowerMessage.contains("购物") || lowerMessage.contains("买") || lowerMessage.contains("特产") || lowerMessage.contains("礼物")) {
            List<String> answers = Arrays.asList(
                "西安的特产有：兵马俑复制品、剪纸、皮影、蓝田玉、水晶饼、腊牛肉等。推荐您去回民街、永兴坊、大唐西市等地方购买这些特产。此外，西安的购物中心也很多，如开元商城、世纪金花、赛格国际购物中心等，可以满足您的购物需求。",
                "西安的特产丰富多样，主要包括：兵马俑复制品、剪纸、皮影、蓝田玉、水晶饼、腊牛肉、柿子饼、茯茶等。推荐您去回民街、永兴坊、大唐西市等地方购买这些特产，这些地方的特产种类齐全，价格实惠。此外，西安的购物中心也很多，如开元商城、世纪金花、赛格国际购物中心等，可以满足您的购物需求。",
                "西安的特产有很多，适合作为礼物带回家，主要包括：兵马俑复制品、剪纸、皮影、蓝田玉、水晶饼、腊牛肉、柿子饼、茯茶等。推荐您去回民街、永兴坊、大唐西市等地方购买这些特产，这些地方的特产种类齐全，价格实惠。此外，西安的购物中心也很多，如开元商城、世纪金花、赛格国际购物中心等，可以满足您的购物需求。"
            );
            return answers.get(new Random().nextInt(answers.size()));
        }
        
        // 娱乐相关
        if (lowerMessage.contains("娱乐") || lowerMessage.contains("玩") || lowerMessage.contains("夜生活") || lowerMessage.contains("酒吧")) {
            List<String> answers = Arrays.asList(
                "西安的夜生活丰富多彩，有很多酒吧、KTV、夜市等。推荐您去回民街、大唐不夜城、德福巷等地方体验西安的夜生活。大唐不夜城是一个集购物、餐饮、娱乐为一体的文化商业街区，晚上灯光璀璨，非常热闹。德福巷是西安的酒吧街，有很多风格各异的酒吧，适合朋友聚会。",
                "西安的夜生活丰富多彩，有很多娱乐场所。推荐您去大唐不夜城，这是一个集购物、餐饮、娱乐为一体的文化商业街区，晚上灯光璀璨，非常热闹，有很多表演和活动；德福巷是西安的酒吧街，有很多风格各异的酒吧，适合朋友聚会；回民街的夜市也很热闹，有很多小吃和特色商品；此外，西安还有很多KTV、电影院等娱乐场所。",
                "西安的夜生活非常丰富，有很多地方可以去：大唐不夜城是一个集购物、餐饮、娱乐为一体的文化商业街区，晚上灯光璀璨，非常热闹，有很多表演和活动；德福巷是西安的酒吧街，有很多风格各异的酒吧，适合朋友聚会；回民街的夜市也很热闹，有很多小吃和特色商品；此外，西安还有很多KTV、电影院、密室逃脱等娱乐场所，可以满足不同的娱乐需求。"
            );
            return answers.get(new Random().nextInt(answers.size()));
        }
        
        // 其他问题
        if (lowerMessage.contains("你好") || lowerMessage.contains("您好") || lowerMessage.contains("hi") || lowerMessage.contains("hello")) {
            List<String> answers = Arrays.asList(
                "您好！我是西安旅游智能助手，很高兴为您服务。关于西安的旅游信息，您可以咨询景点、美食、交通等方面的问题，我会尽力为您提供帮助。",
                "你好！我是西安旅游智能助手，很高兴为您服务。您可以咨询关于西安的景点、美食、交通、住宿等方面的问题，我会尽力为您提供详细的信息和建议。",
                "您好！欢迎使用西安旅游智能助手。我可以为您提供关于西安的景点、美食、交通、住宿等方面的信息和建议，帮助您规划完美的西安之旅。"
            );
            return answers.get(new Random().nextInt(answers.size()));
        } else if (lowerMessage.contains("谢谢") || lowerMessage.contains("感谢")) {
            List<String> answers = Arrays.asList(
                "不客气！如果您还有其他问题，随时告诉我，我会尽力为您解答。祝您在西安旅途愉快！",
                "不用谢！如果您还有其他问题，随时告诉我，我会尽力为您解答。祝您在西安旅途愉快，收获满满！",
                "不客气！很高兴能够帮助您。如果您还有其他问题，随时告诉我，我会尽力为您解答。祝您在西安旅途愉快，留下美好的回忆！"
            );
            return answers.get(new Random().nextInt(answers.size()));
        }
        
        // 默认回答
        List<String> answers = Arrays.asList(
            "您好！我是西安旅游智能助手，很高兴为您服务。关于西安的旅游信息，您可以咨询景点、美食、交通等方面的问题，我会尽力为您提供帮助。如果您有具体的问题，请告诉我更多细节，我会给您更详细的回答。",
            "你好！我是西安旅游智能助手，很高兴为您服务。您可以咨询关于西安的景点、美食、交通、住宿等方面的问题，我会尽力为您提供详细的信息和建议。如果您有具体的问题，请告诉我更多细节，我会给您更详细的回答。",
            "您好！欢迎使用西安旅游智能助手。我可以为您提供关于西安的景点、美食、交通、住宿等方面的信息和建议，帮助您规划完美的西安之旅。如果您有具体的问题，请告诉我更多细节，我会给您更详细的回答。"
        );
        return answers.get(new Random().nextInt(answers.size()));
    }
}
