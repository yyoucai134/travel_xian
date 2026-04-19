<template>
  <div class="home-container">
    <!-- 欢迎横幅 -->
    <section class="welcome-banner">
      <div class="banner-content">
        <h1>古都智旅</h1>
        <p>AI赋能的智慧旅游服务平台</p>
        <div class="weather-info" v-if="weatherData">
          <span class="weather-icon">{{ weatherIcon }}</span>
          <span class="weather-text">{{ weatherData.city }}: {{ weatherData.temperature }}°C {{ weatherData.description }}</span>
        </div>
      </div>
    </section>

    <!-- 功能模块 -->
    <section class="card">
      <h2>核心服务</h2>
      <div class="module-grid-irregular">
        <RouterLink to="/attractions" class="module-entry scenic" tabindex="0">
          <span class="module-icon">🏞️</span>
          <span class="module-title">景区信息</span>
          <span class="module-desc">查询景点详情、门票价格、开放时间，了解实时人流状态</span>
          <div class="feature-badge">热门</div>
        </RouterLink>
        <RouterLink to="/hot-attractions" class="module-entry hot" tabindex="0">
          <span class="module-icon">🌟</span>
          <span class="module-title">热门景区推荐</span>
          <span class="module-desc">探索西安必游景点，查看热度排行榜和游客评价</span>
          <div class="feature-badge">精选</div>
        </RouterLink>
        <RouterLink to="/smart-itinerary" class="module-entry assistant" tabindex="0">
          <span class="module-icon">🤖</span>
          <span class="module-title">智能行程规划</span>
          <span class="module-desc">根据预算、天数、偏好，AI生成个性化旅游行程</span>
          <div class="feature-badge">AI</div>
        </RouterLink>
        <RouterLink to="/nearby-facilities" class="module-entry facility" tabindex="0">
          <span class="module-icon">�</span>
          <span class="module-title">周边设施查询</span>
          <span class="module-desc">快速找到附近卫生间、停车场、医院等便民设施</span>
          <div class="feature-badge">实用</div>
        </RouterLink>
        <RouterLink to="/community" class="module-entry community" tabindex="0">
          <span class="module-icon">👥</span>
          <span class="module-title">游客社区</span>
          <span class="module-desc">分享旅游经历，AI辅助生成优质内容，与其他游客互动</span>
          <div class="feature-badge">互动</div>
        </RouterLink>
        <RouterLink to="/profile" class="module-entry profile" tabindex="0">
          <span class="module-icon">🧑‍💼</span>
          <span class="module-title">个人中心</span>
          <span class="module-desc">管理我的订单、保存的线路、发布的帖子和收藏</span>
          <div class="feature-badge">我的</div>
        </RouterLink>
        <RouterLink to="/weather" class="module-entry weather" tabindex="0">
          <span class="module-icon">🌤️</span>
          <span class="module-title">天气查询</span>
          <span class="module-desc">获取实时天气和未来预报，合理安排出行计划</span>
          <div class="feature-badge">实时</div>
        </RouterLink>
        <RouterLink to="/feedback" class="module-entry feedback" tabindex="0">
          <span class="module-icon">💬</span>
          <span class="module-title">用户反馈</span>
          <span class="module-desc">提交建议或问题，联系客服，我们倾听您的声音</span>
          <div class="feature-badge">支持</div>
        </RouterLink>
      </div>
    </section>

    <!-- 热门景点预览 -->
    <section class="card">
      <h2>热门景点预览</h2>
      <div class="hot-spots-preview">
        <div class="spot-card" v-for="spot in hotSpots" :key="spot.id">
          <div class="spot-image">
            <img :src="spot.image" :alt="spot.name" />
          </div>
          <div class="spot-info">
            <h3>{{ spot.name }}</h3>
            <p>{{ spot.description }}</p>
            <div class="spot-meta">
              <span class="crowd-level" :class="spot.crowdLevel">
                {{ spot.crowdLevelText }}
              </span>
              <span class="rating">{{ spot.rating }} ⭐</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { RouterLink } from 'vue-router';

// 天气数据
const weatherData = ref({
  city: '西安',
  temperature: 22,
  description: '晴'
});

// 天气图标映射
const weatherIcon = ref('☀️');

// 热门景点数据
const hotSpots = ref([
  {
    id: 1,
    name: '兵马俑',
    description: '世界八大奇迹之一，秦始皇陵的陪葬坑',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Terracotta%20Army%20in%20Xian%2C%20China%2C%20ancient%20clay%20soldiers%2C%20historical%20site%2C%20tourist%20attraction&image_size=landscape_4_3',
    crowdLevel: 'medium',
    crowdLevelText: '人流适中',
    rating: 4.8
  },
  {
    id: 2,
    name: '大雁塔',
    description: '唐代建筑，存放玄奘法师从天竺带回的佛经',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Giant%20Wild%20Goose%20Pagoda%20in%20Xian%2C%20China%2C%20ancient%20Buddhist%20tower%2C%20historical%20landmark&image_size=landscape_4_3',
    crowdLevel: 'high',
    crowdLevelText: '人流较多',
    rating: 4.7
  },
  {
    id: 3,
    name: '城墙',
    description: '中国现存最完整的古代城垣之一',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xian%20City%20Wall%2C%20ancient%20fortification%2C%20traditional%20Chinese%20architecture%2C%20tourist%20spot&image_size=landscape_4_3',
    crowdLevel: 'low',
    crowdLevelText: '人流较少',
    rating: 4.6
  }
]);

// 页面加载时的动画效果
onMounted(() => {
  // 添加页面加载动画
  const modules = document.querySelectorAll('.module-entry');
  modules.forEach((module, index) => {
    setTimeout(() => {
      module.classList.add('animate-in');
    }, index * 100);
  });
  
  // 添加热门景点卡片动画
  const spotCards = document.querySelectorAll('.spot-card');
  spotCards.forEach((card, index) => {
    setTimeout(() => {
      card.classList.add('animate-in');
    }, 500 + index * 150);
  });
});
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #f9e6ca 0%, #faecd4 100%);
  border-radius: 20px;
  padding: 40px;
  margin-bottom: 30px;
  text-align: center;
  box-shadow: 0 10px 30px rgba(139, 69, 19, 0.15);
  animation: bannerFadeIn 1s ease-out;
}

@keyframes bannerFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.banner-content h1 {
  font-size: 2.5rem;
  color: #8b4513;
  margin-bottom: 10px;
  font-weight: 700;
  letter-spacing: 0.1em;
}

.banner-content p {
  font-size: 1.2rem;
  color: #6b6358;
  margin-bottom: 20px;
}

.weather-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 1.1rem;
  color: #8b4513;
  background: rgba(255, 255, 255, 0.7);
  padding: 10px 20px;
  border-radius: 30px;
  display: inline-block;
}

.weather-icon {
  font-size: 1.5rem;
}

.card {
  background: #fffdf9;
  border: 1px solid #e5ddd0;
  border-radius: 16px;
  padding: 2rem 2.2rem 2.5rem 2.2rem;
  margin-bottom: 2rem;
  box-shadow: 0 8px 24px rgba(44, 36, 22, 0.07);
  text-align: center;
  animation: cardFadeIn 0.8s ease-out;
}

@keyframes cardFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card h2 {
  margin: 0 0 1.25rem;
  font-size: 1.35rem;
  color: #8b4513;
  border-bottom: 2.5px solid #c9a227;
  padding-bottom: 0.5rem;
  display: inline-block;
  letter-spacing: 0.07em;
  font-weight: 700;
}

/* 首页模块入口 - 不等比例布局 grid */
.module-grid-irregular {
  display: grid;
  grid-template-areas: 
    "scenic scenic hot assistant"
    "scenic scenic facility weather"
    "community profile feedback feedback";
  grid-template-columns: 2fr 2fr 1.5fr 1.5fr;
  grid-template-rows: minmax(140px, 1.2fr) minmax(140px, 1.2fr) minmax(120px, 1fr);
  gap: 1.5rem;
  margin: 2rem 0 1rem 0;
}

/* 各模块占格子大小 */
.module-entry {
  background: linear-gradient(120deg, #f9e6ca 87%, #faecd4 100%);
  border: 1.5px solid #e5ddd0;
  border-radius: 18px;
  box-shadow: 0 4px 16px 0 rgba(139, 69, 19, 0.11);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-decoration: none;
  cursor: pointer;
  outline: none;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  transform-style: preserve-3d;
  transform: perspective(1000px) rotateX(0deg) rotateY(0deg);
  opacity: 0;
  transform: translateY(20px);
  min-width: 0;
  min-height: 0;
  padding: 1.5rem 1.1rem;
  transition: transform 0.3s cubic-bezier(0.4,0,0.2,1), box-shadow 0.3s, border-color 0.3s;
}

.module-entry.animate-in {
  opacity: 1;
  transform: translateY(0);
  transition: opacity 0.5s ease, transform 0.5s ease;
}

.module-entry:hover {
  transform: perspective(1000px) rotateX(5deg) rotateY(5deg) translateY(-10px);
  box-shadow: 0 12px 24px 0 rgba(139, 69, 19, 0.2);
  border-color: #c9a227;
  z-index: 2;
}

.module-entry:active {
  transform: perspective(1000px) rotateX(0deg) rotateY(0deg) translateY(-5px);
  box-shadow: 0 6px 12px 0 rgba(139, 69, 19, 0.15);
}

.module-entry:before {
  content: "";
  position: absolute;
  top: -55px;
  right: -65px;
  width: 110px;
  height: 110px;
  background: rgba(201, 162, 39, 0.08);
  border-radius: 50%;
  z-index: 0;
  pointer-events: none;
  transition: all 0.3s ease;
}

.module-entry:hover:before {
  transform: scale(1.2);
  background: rgba(201, 162, 39, 0.15);
}

/* 按重要性调节模块大小、风格和字体 */
.module-entry.scenic {
  grid-area: scenic;
  min-height: 250px;
  font-size: 1.1rem;
  padding-top: 2.3rem;
  padding-bottom: 2.3rem;
}

.module-entry.hot {
  grid-area: hot;
  min-height: 140px;
  font-size: 1rem;
}

.module-entry.assistant {
  grid-area: assistant;
  min-height: 140px;
  font-size: 0.98rem;
}

.module-entry.facility {
  grid-area: facility;
  min-height: 140px;
  font-size: 0.98rem;
}

.module-entry.weather {
  grid-area: weather;
  min-height: 140px;
  font-size: 0.98rem;
}

.module-entry.profile {
  grid-area: profile;
  min-height: 120px;
  font-size: 0.96rem;
}

.module-entry.feedback {
  grid-area: feedback;
  min-height: 120px;
  font-size: 0.95rem;
}

.module-entry.community {
  grid-area: community;
  min-height: 120px;
  font-size: 0.97rem;
}

.module-icon {
  font-size: 2.8rem;
  margin-bottom: 1rem;
  color: #8b4513;
  filter: drop-shadow(0 4px 10px #c9a22718);
  z-index: 2;
  pointer-events: none;
  user-select: none;
  transition: transform 0.3s ease;
}

.module-entry:hover .module-icon {
  transform: scale(1.1);
  filter: drop-shadow(0 6px 15px #c9a22730);
}

.module-title {
  font-size: 1.15rem;
  color: #2c2416;
  font-weight: bold;
  letter-spacing: 0.01em;
  margin-bottom: 0.5rem;
  z-index: 2;
  position: relative;
  pointer-events: none;
  user-select: none;
  text-shadow: 0 1px 2px #fff4;
  transition: color 0.3s ease;
}

.module-entry:hover .module-title {
  color: #8b4513;
}

.module-desc {
  font-size: 0.9rem;
  color: #6b6358;
  z-index: 2;
  position: relative;
  pointer-events: none;
  user-select: none;
  margin: 0 auto;
  line-height: 1.4;
  text-align: center;
  flex: 1;
  display: flex;
  align-items: center;
  transition: color 0.3s ease;
}

.module-entry:hover .module-desc {
  color: #5a5248;
}

.feature-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: #c9a227;
  color: white;
  font-size: 0.7rem;
  padding: 4px 8px;
  border-radius: 12px;
  font-weight: bold;
  z-index: 3;
  transition: all 0.3s ease;
}

.module-entry:hover .feature-badge {
  transform: scale(1.1);
  background: #8b4513;
}

/* 热门景点预览 */
.hot-spots-preview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.spot-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  opacity: 0;
  transform: translateY(20px);
  display: flex;
  flex-direction: column;
  height: 100%;
}

.spot-card.animate-in {
  opacity: 1;
  transform: translateY(0);
  transition: opacity 0.5s ease, transform 0.5s ease;
}

.spot-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.spot-image {
  height: 200px;
  overflow: hidden;
}

.spot-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.spot-card:hover .spot-image img {
  transform: scale(1.05);
}

.spot-info {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.spot-info h3 {
  margin: 0 0 10px 0;
  color: #8b4513;
  font-size: 1.1rem;
}

.spot-info p {
  margin: 0 0 15px 0;
  color: #6b6358;
  font-size: 0.9rem;
  line-height: 1.4;
  flex: 1;
}

.spot-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.crowd-level {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: bold;
}

.crowd-level.low {
  background: #d4edda;
  color: #155724;
}

.crowd-level.medium {
  background: #fff3cd;
  color: #856404;
}

.crowd-level.high {
  background: #f8d7da;
  color: #721c24;
}

.rating {
  color: #c9a227;
  font-weight: bold;
  font-size: 0.9rem;
}

@media (max-width: 1024px) {
  .module-grid-irregular {
    grid-template-areas:
      "scenic scenic"
      "hot assistant"
      "facility weather"
      "community profile"
      "feedback feedback";
    grid-template-columns: 1fr 1fr;
    grid-template-rows: auto;
    gap: 1.2rem;
  }
  
  .module-entry, .module-entry.scenic {
    min-height: 120px;
    padding: 1.2rem 0.8rem;
  }
  
  .hot-spots-preview {
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  }
}

@media (max-width: 600px) {
  .home-container {
    padding: 10px;
  }
  
  .welcome-banner {
    padding: 30px 20px;
  }
  
  .banner-content h1 {
    font-size: 2rem;
  }
  
  .module-grid-irregular {
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }
  
  .module-entry {
    min-height: 100px;
    padding: 1rem 0.6rem;
  }
  
  .module-icon {
    font-size: 2.2rem;
  }
  
  .module-title {
    font-size: 1rem;
  }
  
  .module-desc {
    font-size: 0.8rem;
  }
  
  .hot-spots-preview {
    grid-template-columns: 1fr;
  }
  
  .card {
    padding: 1.5rem 1.2rem;
  }
}
</style>