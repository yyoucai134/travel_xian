<script setup lang="ts">
import { RouterLink, useRoute } from 'vue-router';
import { ref, onMounted } from 'vue';

const route = useRoute();
const currentSlide = ref(0);
const slides = [
  {
    id: 1,
    title: "大雁塔",
    description: "西安标志性建筑，玄奘取经归来翻译佛经的地方",
    image: "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Giant Wild Goose Pagoda in Xi'an, China, ancient Buddhist temple, traditional Chinese architecture, golden hour, beautiful scenery&image_size=landscape_16_9"
  },
  {
    id: 2,
    title: "兵马俑",
    description: "世界第八大奇迹，秦始皇陵兵马俑",
    image: "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Terracotta Warriors in Xi'an, China, ancient army statues, historical site, museum, impressive&image_size=landscape_16_9"
  },
  {
    id: 3,
    title: "陕西历史博物馆",
    description: "收藏了大量陕西地区的历史文物",
    image: "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Shaanxi History Museum in Xi'an, China, modern architecture, cultural relics, exhibits, educational&image_size=landscape_16_9"
  },
  {
    id: 4,
    title: "西安城墙",
    description: "中国现存最完整的古代城垣之一",
    image: "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xi'an City Wall, ancient Chinese fortification, cityscape, traditional architecture, sunset view&image_size=landscape_16_9"
  }
];

// 自动轮播
let slideInterval: number;

onMounted(() => {
  startSlideShow();
});

const startSlideShow = () => {
  slideInterval = window.setInterval(() => {
    currentSlide.value = (currentSlide.value + 1) % slides.length;
  }, 5000);
};

const stopSlideShow = () => {
  clearInterval(slideInterval);
};

const goToSlide = (index: number) => {
  currentSlide.value = index;
  stopSlideShow();
  startSlideShow();
};
</script>

<template>
  <div class="home-container">
    <!-- 轮播图 -->
    <section class="carousel">
      <div class="carousel-container" @mouseenter="stopSlideShow" @mouseleave="startSlideShow">
        <div class="carousel-slides">
          <div 
            v-for="(slide, index) in slides" 
            :key="slide.id"
            class="carousel-slide"
            :class="{ 'active': currentSlide === index }"
          >
            <img :src="slide.image" :alt="slide.title" class="carousel-image" />
            <div class="carousel-content">
              <h2 class="carousel-title">{{ slide.title }}</h2>
              <p class="carousel-description">{{ slide.description }}</p>
            </div>
          </div>
        </div>
        <!-- 轮播指示器 -->
        <div class="carousel-indicators">
          <button 
            v-for="(slide, index) in slides" 
            :key="slide.id"
            class="indicator"
            :class="{ 'active': currentSlide === index }"
            @click="goToSlide(index)"
          ></button>
        </div>
        <!-- 左右箭头 -->
        <button class="carousel-arrow left" @click="goToSlide((currentSlide - 1 + slides.length) % slides.length)">
          &lt;
        </button>
        <button class="carousel-arrow right" @click="goToSlide((currentSlide + 1) % slides.length)">
          &gt;
        </button>
      </div>
    </section>
    
    <!-- 服务模块 -->
    <section class="card">
      <h2>主要服务模块</h2>
      <div class="module-grid-irregular">
        <RouterLink to="/attractions" class="module-entry scenic" tabindex="0">
          <span class="module-icon">🏞️</span>
          <span class="module-title">景区信息</span>
          <span class="module-desc">浏览景点排行、详细信息、门票与预约及实时人流</span>
        </RouterLink>
        <RouterLink to="/attractions" class="module-entry hot" tabindex="0">
          <span class="module-icon">🌟</span>
          <span class="module-title">热门景区推荐</span>
          <span class="module-desc">了解西安必游热门景区推荐和精彩介绍</span>
        </RouterLink>
        <RouterLink to="/smart-itinerary" class="module-entry assistant" tabindex="0">
          <span class="module-icon">🤖</span>
          <span class="module-title">游玩助手服务</span>
          <span class="module-desc">智能行程、美食识别、天气及周边服务助手</span>
        </RouterLink>
        <RouterLink to="/feedback" class="module-entry feedback" tabindex="0">
          <span class="module-icon">💬</span>
          <span class="module-title">用户反馈</span>
          <span class="module-desc">联系客服、提交建议或吐槽，畅所欲言</span>
        </RouterLink>
        <RouterLink to="/community" class="module-entry community" tabindex="0">
          <span class="module-icon">👥</span>
          <span class="module-title">游客社区</span>
          <span class="module-desc">发帖、点赞、评论，生成精彩内容交流</span>
        </RouterLink>
        <RouterLink to="/attractions" class="module-entry profile" tabindex="0">
          <span class="module-icon">🧑‍💼</span>
          <span class="module-title">个人中心</span>
          <span class="module-desc">管理订单、我的线路、帖子及个人收藏</span>
        </RouterLink>
      </div>
      <div class="note">各服务模块大小不一，越重要占比越大</div>
    </section>
    
    <!-- 特色推荐 -->
    <section class="features">
      <h2>西安特色</h2>
      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon">🍜</div>
          <h3>特色美食</h3>
          <p>品尝西安正宗的肉夹馍、凉皮、羊肉泡馍等特色美食</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🎭</div>
          <h3>文化表演</h3>
          <p>欣赏秦腔、皮影戏等传统文艺表演，感受陕西文化魅力</p>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🛍️</div>
          <h3>特色购物</h3>
          <p>购买兵马俑复制品、蓝田玉、凤翔泥塑等特色纪念品</p>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
}

/* 轮播图样式 */
.carousel {
  margin-bottom: 2rem;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  position: relative;
  animation: fadeInUp 0.8s ease;
}

.carousel-container {
  position: relative;
  height: 400px;
  overflow: hidden;
}

.carousel-slides {
  display: flex;
  height: 100%;
  transition: transform 0.5s ease;
}

.carousel-slide {
  flex: 0 0 100%;
  position: relative;
  height: 100%;
  opacity: 0;
  transition: opacity 0.5s ease;
}

.carousel-slide.active {
  opacity: 1;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  color: white;
  padding: 2rem;
  text-align: left;
}

.carousel-title {
  font-size: 2rem;
  margin-bottom: 0.5rem;
  font-weight: bold;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.carousel-description {
  font-size: 1.1rem;
  max-width: 800px;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.carousel-indicators {
  position: absolute;
  bottom: 1rem;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 0.5rem;
  z-index: 10;
}

.indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.indicator.active {
  background: #c9a227;
  width: 30px;
  border-radius: 6px;
}

.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  border: none;
  color: white;
  font-size: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
}

.carousel-arrow:hover {
  background: rgba(201, 162, 39, 0.8);
  transform: translateY(-50%) scale(1.1);
}

.carousel-arrow.left {
  left: 1rem;
}

.carousel-arrow.right {
  right: 1rem;
}

/* 服务模块样式 */
.card {
  background: #fffdf9;
  border: 1px solid #e5ddd0;
  border-radius: 16px;
  padding: 2rem 2.2rem;
  margin-bottom: 2rem;
  box-shadow: 0 8px 24px rgba(44, 36, 22, 0.07);
  text-align: center;
  animation: fadeInUp 0.8s ease 0.2s both;
}

.card h2 {
  margin: 0 0 1.5rem;
  font-size: 1.5rem;
  color: #8b4513;
  border-bottom: 3px solid #c9a227;
  padding-bottom: 0.75rem;
  display: inline-block;
  letter-spacing: 0.07em;
  font-weight: 700;
  position: relative;
}

.card h2::after {
  content: '';
  position: absolute;
  bottom: -3px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 3px;
  background: #c9a227;
  border-radius: 3px;
}

/* 首页模块入口 - 不等比例布局 grid */
.module-grid-irregular {
  display: grid;
  grid-template-areas: 
    "scenic scenic hot assistant"
    "scenic scenic profile feedback"
    "community community profile feedback";
  grid-template-columns: 2.1fr 2.1fr 1.3fr 1.2fr;
  grid-template-rows: minmax(120px, 1.1fr) minmax(95px, 0.93fr) minmax(85px, 0.8fr);
  gap: 1.25rem 1.5rem;
  margin: 2rem 0 1rem;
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
  min-width: 0;
  min-height: 0;
  padding: 1.5rem 1.1rem 1.1rem;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1), box-shadow 0.3s, border-color 0.3s;
  animation: fadeInUp 0.6s ease forwards;
}

.module-entry::before {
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
}

.module-entry:hover,
.module-entry:focus {
  transform: translateY(-8px) scale(1.03);
  box-shadow: 0 12px 40px 0 rgba(139, 69, 19, 0.2);
  border-color: #c9a227;
  z-index: 2;
}

/* 按重要性调节模块大小、风格和字体 */
.module-entry.scenic {
  grid-area: scenic;
  min-height: 230px;
  font-size: 1.1rem;
  padding-top: 2.3rem;
  padding-bottom: 2.3rem;
  animation-delay: 0.1s;
}

.module-entry.hot {
  grid-area: hot;
  min-height: 130px;
  font-size: 1rem;
  animation-delay: 0.2s;
}

.module-entry.assistant {
  grid-area: assistant;
  min-height: 130px;
  font-size: 0.98rem;
  animation-delay: 0.3s;
}

.module-entry.profile {
  grid-area: profile;
  min-height: 100px;
  font-size: 0.96rem;
  animation-delay: 0.4s;
}

.module-entry.feedback {
  grid-area: feedback;
  min-height: 90px;
  font-size: 0.95rem;
  animation-delay: 0.5s;
}

.module-entry.community {
  grid-area: community;
  min-height: 100px;
  font-size: 0.97rem;
  animation-delay: 0.6s;
}

.module-icon {
  font-size: 2.8rem;
  margin-bottom: 1.1rem;
  color: #8b4513;
  filter: drop-shadow(0 4px 10px rgba(201, 162, 39, 0.2));
  z-index: 2;
  pointer-events: none;
  user-select: none;
  transition: transform 0.3s ease;
}

.module-entry:hover .module-icon {
  transform: scale(1.1) rotate(5deg);
}

.module-title {
  font-size: 1.2rem;
  color: #2c2416;
  font-weight: bold;
  letter-spacing: 0.01em;
  margin-bottom: 0.5rem;
  z-index: 2;
  position: relative;
  pointer-events: none;
  user-select: none;
  text-shadow: 0 1px 2px rgba(255, 255, 255, 0.5);
  transition: color 0.3s ease;
}

.module-entry:hover .module-title {
  color: #8b4513;
}

.module-desc {
  font-size: 0.97rem;
  color: #6b6358;
  z-index: 2;
  position: relative;
  pointer-events: none;
  user-select: none;
  margin: 0 auto;
  line-height: 1.5;
  text-align: center;
  transition: color 0.3s ease;
}

.module-entry:hover .module-desc {
  color: #5a4d41;
}

.note {
  font-size: 0.92rem;
  color: #6b6358;
  margin-top: 1.4rem;
  opacity: 0.88;
  font-style: italic;
}

/* 特色推荐样式 */
.features {
  margin-bottom: 2rem;
  animation: fadeInUp 0.8s ease 0.4s both;
}

.features h2 {
  text-align: center;
  font-size: 1.5rem;
  color: #8b4513;
  margin-bottom: 1.5rem;
  position: relative;
  display: inline-block;
  left: 50%;
  transform: translateX(-50%);
}

.features h2::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 0;
  right: 0;
  height: 3px;
  background: #c9a227;
  border-radius: 3px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.feature-card {
  background: #fffdf9;
  border: 1px solid #e5ddd0;
  border-radius: 12px;
  padding: 1.5rem;
  text-align: center;
  box-shadow: 0 4px 16px rgba(44, 36, 22, 0.07);
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(44, 36, 22, 0.15);
  border-color: #c9a227;
}

.feature-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  transition: transform 0.3s ease;
}

.feature-card:hover .feature-icon {
  transform: scale(1.1) rotate(5deg);
}

.feature-card h3 {
  color: #8b4513;
  margin-bottom: 0.75rem;
  font-size: 1.1rem;
}

.feature-card p {
  color: #6b6358;
  line-height: 1.5;
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 992px) {
  .carousel-container {
    height: 350px;
  }
  
  .carousel-title {
    font-size: 1.8rem;
  }
  
  .carousel-description {
    font-size: 1rem;
  }
  
  .module-grid-irregular {
    grid-template-areas:
      "scenic scenic"
      "hot assistant"
      "community profile"
      "feedback feedback";
    grid-template-columns: 1.7fr 1.6fr;
    grid-template-rows: minmax(120px, 1.1fr) minmax(95px, 0.9fr) minmax(85px, 0.8fr) minmax(60px, 0.7fr);
    gap: 1.15rem 1.1rem;
  }
  
  .module-entry,
  .module-entry.scenic {
    min-height: 88px;
    padding: 1.1rem 0.5rem 1.2rem;
  }
  
  .features-grid {
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  }
}

@media (max-width: 768px) {
  .carousel-container {
    height: 300px;
  }
  
  .carousel-title {
    font-size: 1.5rem;
  }
  
  .carousel-description {
    font-size: 0.9rem;
  }
  
  .card {
    padding: 1.5rem 1rem;
  }
  
  .card h2 {
    font-size: 1.3rem;
  }
  
  .features h2 {
    font-size: 1.3rem;
  }
}

@media (max-width: 600px) {
  .carousel-container {
    height: 250px;
  }
  
  .carousel-content {
    padding: 1.5rem;
  }
  
  .carousel-title {
    font-size: 1.3rem;
  }
  
  .carousel-description {
    font-size: 0.8rem;
  }
  
  .module-grid-irregular {
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }
  
  .module-entry {
    min-width: unset;
  }
  
  .module-title {
    font-size: 1.08rem;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .carousel-container {
    height: 200px;
  }
  
  .carousel-content {
    padding: 1rem;
  }
  
  .carousel-title {
    font-size: 1.1rem;
  }
  
  .carousel-description {
    font-size: 0.7rem;
  }
  
  .card {
    padding: 1rem 0.5rem;
  }
  
  .card h2 {
    font-size: 1.1rem;
  }
}
</style>
