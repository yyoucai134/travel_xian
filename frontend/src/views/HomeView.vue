<!-- HomeView.vue - 带背景轮播图 -->
<template>
  <div class="home-container">
    <!-- 欢迎横幅（带背景轮播） -->
    <section class="hero-section">
      <!-- 轮播背景层 -->
      <div class="hero-carousel">
        <div
            v-for="(img, index) in carouselImages"
            :key="index"
            class="carousel-slide"
            :class="{ active: currentIndex === index }"
            :style="{ backgroundImage: `url(${img})` }"
        />
        <div class="carousel-overlay"></div>
      </div>

      <div class="hero-content">
        <h1 class="hero-title">古都 · 智旅</h1>
        <p class="hero-subtitle">千年古都，智慧启程</p>
        <p class="hero-desc">一站式文旅服务，让您的西安之旅更从容、更精彩</p>
      </div>

      <!-- 轮播指示器 -->
      <div class="carousel-indicators">
        <span
            v-for="(img, index) in carouselImages"
            :key="index"
            class="indicator-dot"
            :class="{ active: currentIndex === index }"
            @click="currentIndex = index"
        ></span>
      </div>

      <div class="hero-stats">
        <div class="stat-item">
          <span class="stat-number">50+</span>
          <span class="stat-label">精选景点</span>
        </div>
        <div class="stat-item">
          <span class="stat-number">24h</span>
          <span class="stat-label">智能客服</span>
        </div>
      </div>
    </section>

    <!-- 服务模块 -->
    <section class="services-section">
      <div class="section-header">
        <h2>服务矩阵</h2>
        <p>全方位覆盖您的旅行需求</p>
      </div>
      <div class="services-grid">
        <RouterLink to="/attractions" class="service-card" style="--bg: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
          <div class="card-icon">🏞️</div>
          <h3>景区信息</h3>
          <p>景点排行、门票预约、实时人流</p>
          <span class="card-arrow">→</span>
        </RouterLink>
        <RouterLink to="/hot-attractions" class="service-card" style="--bg: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
          <div class="card-icon">🌟</div>
          <h3>热门推荐</h3>
          <p>必游榜单、精彩介绍、游玩攻略</p>
          <span class="card-arrow">→</span>
        </RouterLink>
        <RouterLink to="/smart-itinerary" class="service-card" style="--bg: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
          <div class="card-icon">🤖</div>
          <h3>游玩助手</h3>
          <p>智能行程、美食识别、天气服务</p>
          <span class="card-arrow">→</span>
        </RouterLink>
        <RouterLink to="/feedback" class="service-card" style="--bg: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
          <div class="card-icon">💬</div>
          <h3>用户反馈</h3>
          <p>客服热线、意见反馈、投诉建议</p>
          <span class="card-arrow">→</span>
        </RouterLink>
        <RouterLink to="/community" class="service-card" style="--bg: linear-gradient(135deg, #fa709a 0%, #fee140 100%);">
          <div class="card-icon">👥</div>
          <h3>游客社区</h3>
          <p>发帖互动、点赞评论、分享旅程</p>
          <span class="card-arrow">→</span>
        </RouterLink>
        <RouterLink to="/profile" class="service-card" style="--bg: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);">
          <div class="card-icon">🧑‍💼</div>
          <h3>个人中心</h3>
          <p>订单管理、收藏线路、我的帖子</p>
          <span class="card-arrow">→</span>
        </RouterLink>
      </div>
    </section>

    <!-- 使用引导 -->
    <section class="guide-section">
      <div class="guide-content">
        <h2>开始您的长安之旅</h2>
        <p>简单三步，畅游西安</p>
        <div class="steps">
          <div class="step">
            <span class="step-number">01</span>
            <span class="step-text">选择服务</span>
          </div>
          <div class="step-line"></div>
          <div class="step">
            <span class="step-number">02</span>
            <span class="step-text">智能规划</span>
          </div>
          <div class="step-line"></div>
          <div class="step">
            <span class="step-number">03</span>
            <span class="step-text">畅享旅程</span>
          </div>
        </div>
        <RouterLink to="/smart-itinerary" class="guide-btn">开始规划 →</RouterLink>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { RouterLink } from 'vue-router';

// 6张西安主题背景图片
const carouselImages = [
  'https://seopic.699pic.com/photo/50094/9350.jpg_wh1200.jpg',
  'https://img1.qunarzz.com/travel/d6/1506/4a/9f094c9c2830aa.jpg_r_640x421x70_75f20c8f.jpg',
  'https://imgs.699pic.com/images/600/910/119.jpg!detail.v1',
  'https://so1.360tres.com/t016ef4fd7dcf7c417b.jpg',
  'https://img1.qunarzz.com/travel/d2/1609/e1/ee72d9dc79199ab5.jpg_r_640x426x70_31a32291.jpg',
  'https://bpic.588ku.com/back_origin_min_pic/23/08/18/f9c0c9355d5167d9241dd941cbfe27bc.jpg!/fw/750/quality/99/unsharp/true/compress/true'
];

const currentIndex = ref(0);
let intervalId: number;

// 自动轮播
const startCarousel = () => {
  intervalId = window.setInterval(() => {
    currentIndex.value = (currentIndex.value + 1) % carouselImages.length;
  }, 5000); // 5秒切换一张
};

// 预加载图片
const preloadImages = () => {
  carouselImages.forEach((src) => {
    const img = new Image();
    img.src = src;
  });
};

onMounted(() => {
  preloadImages();
  startCarousel();
});

onUnmounted(() => {
  if (intervalId) clearInterval(intervalId);
});
</script>

<style scoped>
.home-container {
  max-width: 100%;
  margin: 0 auto;
}

/* 欢迎横幅 - 轮播版本 */
.hero-section {
  position: relative;
  overflow: hidden;
  background: transparent;
  border-radius: 32px;
  padding: 3rem 2rem;
  margin-bottom: 3rem;
  text-align: center;
  color: white;
  min-height: 400px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

/* 轮播背景层 */
.hero-carousel {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.carousel-slide {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center 30%;
  background-repeat: no-repeat;
  opacity: 0;
  transition: opacity 1s ease-in-out;
}

.carousel-slide.active {
  opacity: 1;
}

/* 半透明遮罩 - 保证文字可读性 */
.carousel-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(44, 36, 22, 0.7) 0%, rgba(74, 58, 40, 0.6) 100%);
  z-index: 1;
}

/* 轮播指示器 */
.carousel-indicators {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: center;
  gap: 0.6rem;
  margin-top: 1rem;
  margin-bottom: 1rem;
}

.indicator-dot {
  width: 8px;
  height: 8px;
  background: rgba(255, 255, 255, 0.4);
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s ease;
}

.indicator-dot:hover {
  background: rgba(255, 255, 255, 0.7);
  transform: scale(1.2);
}

.indicator-dot.active {
  width: 24px;
  background: #d9b382;
  border-radius: 4px;
}

/* 内容区域 - 提高层级 */
.hero-content {
  position: relative;
  z-index: 2;
}

.hero-stats {
  position: relative;
  z-index: 2;
}

.hero-title {
  font-size: 3.5rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  margin-bottom: 0.5rem;
  background: linear-gradient(135deg, #fff 0%, #d9b382 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hero-subtitle {
  font-size: 1.2rem;
  opacity: 0.9;
  margin-bottom: 0.75rem;
}

.hero-desc {
  font-size: 0.95rem;
  opacity: 0.75;
  max-width: 500px;
  margin: 0 auto;
}

.hero-stats {
  display: flex;
  justify-content: center;
  gap: 3rem;
  margin-top: 2rem;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 1.8rem;
  font-weight: 700;
  color: #d9b382;
}

.stat-label {
  font-size: 0.8rem;
  opacity: 0.7;
}

/* 服务模块 */
.services-section {
  margin-bottom: 4rem;
}

.section-header {
  text-align: center;
  margin-bottom: 2.5rem;
}

.section-header h2 {
  font-size: 1.8rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
}

.section-header p {
  color: #888;
  font-size: 0.95rem;
}

.services-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}

.service-card {
  background: white;
  border-radius: 24px;
  padding: 1.8rem;
  text-decoration: none;
  transition: all 0.3s ease;
  border: 1px solid #f0ebe4;
  position: relative;
  overflow: hidden;
  display: block;
}

.service-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--bg);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.service-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 20px 30px -12px rgba(0, 0, 0, 0.1);
  border-color: transparent;
}

.service-card:hover::before {
  opacity: 1;
}

.card-icon {
  font-size: 2.5rem;
  margin-bottom: 1rem;
}

.service-card h3 {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
}

.service-card p {
  font-size: 0.85rem;
  color: #888;
  line-height: 1.5;
  margin-bottom: 1rem;
}

.card-arrow {
  display: inline-block;
  font-size: 1rem;
  color: #b45f2b;
  transition: transform 0.2s ease;
}

.service-card:hover .card-arrow {
  transform: translateX(4px);
}

/* 使用引导 */
.guide-section {
  background: linear-gradient(135deg, #faf8f5 0%, #f5f0ea 100%);
  border-radius: 32px;
  padding: 2.5rem;
  text-align: center;
}

.guide-content h2 {
  font-size: 1.6rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
}

.guide-content > p {
  color: #888;
  margin-bottom: 2rem;
}

.steps {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  margin-bottom: 2rem;
  flex-wrap: wrap;
}

.step {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  background: white;
  padding: 0.6rem 1.2rem;
  border-radius: 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.step-number {
  font-weight: 700;
  color: #b45f2b;
  font-size: 1.1rem;
}

.step-text {
  font-size: 0.9rem;
  color: #4a4a4a;
}

.step-line {
  width: 40px;
  height: 1px;
  background: #ddd;
}

.guide-btn {
  display: inline-block;
  background: #b45f2b;
  color: white;
  text-decoration: none;
  padding: 0.8rem 2rem;
  border-radius: 40px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.guide-btn:hover {
  background: #9a4e22;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(180, 95, 43, 0.2);
}

/* 响应式 */
@media (max-width: 900px) {
  .hero-title {
    font-size: 2.5rem;
  }

  .hero-stats {
    gap: 1.5rem;
  }

  .hero-section {
    min-height: 350px;
    padding: 2rem 1.5rem;
  }
}

@media (max-width: 600px) {
  .services-grid {
    grid-template-columns: 1fr;
  }

  .steps {
    flex-direction: column;
  }

  .step-line {
    width: 1px;
    height: 20px;
  }

  .hero-stats {
    flex-direction: column;
    gap: 0.8rem;
  }

  .hero-section {
    min-height: 300px;
    padding: 1.5rem 1rem;
  }

  .hero-title {
    font-size: 2rem;
  }

  .hero-subtitle {
    font-size: 1rem;
  }

  .indicator-dot {
    width: 6px;
    height: 6px;
  }

  .indicator-dot.active {
    width: 20px;
  }
}
</style>