<!-- App.vue - 添加悬浮AI客服按钮（跳转版） -->
<script setup lang="ts">
import { RouterLink, RouterView, useRoute } from "vue-router";
import { ref, onMounted, onUnmounted } from "vue";

const route = useRoute();
const isMenuOpen = ref(false);
const activeDropdown = ref<string | null>(null);
const isScrolled = ref(false);

// 导航菜单数据
const navItems = [
  { path: "/", name: "首页", icon: "🏠" },
  {
    name: "用户中心",
    icon: "👤",
    children: [
      { path: "/profile", name: "个人主页", desc: "管理行程与收藏" },
      { path: "/login", name: "登录", desc: "已有账号" },
      { path: "/register", name: "注册", desc: "加入古都智旅" }
    ]
  },
  {
    name: "景区信息",
    icon: "🏞️",
    children: [
      { path: "/attractions", name: "景点大全", desc: "西安必游清单" },
      { path: "/hot-attractions", name: "热门景区排行", desc: "实时热度榜单" },
      { path: "/crowd-status", name: "人流状态", desc: "实时客流查询" }
    ]
  },
  {
    name: "游玩助手",
    icon: "🤖",
    children: [
      { path: "/smart-itinerary", name: "智能行程", desc: "AI定制路线" },
      { path: "/weather", name: "天气", desc: "实时天气预警" },
      { path: "/nearby-facilities", name: "附近设施", desc: "一键查找" },
      { path: "/museum-reservation", name: "文博预约", desc: "热门场馆预约" }
    ]
  },
  {
    name: "用户反馈",
    icon: "💬",
    children: [
      { path: "/hotline", name: "客服热线", desc: "24h人工服务" },
      { path: "/feedback", name: "反馈表单", desc: "帮助我们改进" }
    ]
  },
  {
    name: "游客社区",
    icon: "👥",
    children: [
      { path: "/community", name: "社区互动", desc: "分享旅途故事" },
      { path: "/ai-demo", name: "AI智能对话", desc: "智能旅行顾问" }
    ]
  }
];

const toggleMenu = () => {
  isMenuOpen.value = !isMenuOpen.value;
};

const toggleDropdown = (name: string) => {
  activeDropdown.value = activeDropdown.value === name ? null : name;
};

const closeDropdown = () => {
  activeDropdown.value = null;
};

const handleScroll = () => {
  isScrolled.value = window.scrollY > 50;
};

// 跳转到AI客服页面
const goToAiChat = () => {
  // 使用 window.location 跳转，确保路由正常工作
  window.location.href = '/ai-demo';
};

onMounted(() => {
  window.addEventListener('scroll', handleScroll);
  document.addEventListener('click', closeDropdown);
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
  document.removeEventListener('click', closeDropdown);
});
</script>

<template>
  <div class="layout">
    <!-- 动态背景元素 -->
    <div class="bg-gradient"></div>

    <!-- 粒子背景 -->
    <div class="bg-particles">
      <div class="particle particle-1"></div>
      <div class="particle particle-2"></div>
      <div class="particle particle-3"></div>
      <div class="particle particle-4"></div>
      <div class="particle particle-5"></div>
      <div class="particle particle-6"></div>
      <div class="particle particle-7"></div>
      <div class="particle particle-8"></div>
      <div class="particle particle-9"></div>
      <div class="particle particle-10"></div>
      <div class="particle particle-11"></div>
      <div class="particle particle-12"></div>
      <div class="particle particle-13"></div>
      <div class="particle particle-14"></div>
      <div class="particle particle-15"></div>
    </div>

    <!-- 增强版漂浮元素 -->
    <div class="bg-floating">
      <div class="floating floating-1">🏯</div>
      <div class="floating floating-2">🏛️</div>
      <div class="floating floating-3">🌸</div>
      <div class="floating floating-4">🍂</div>
      <div class="floating floating-5">🐉</div>
      <div class="floating floating-6">🏮</div>
      <div class="floating floating-7">🎋</div>
      <div class="floating floating-8">⛩️</div>
      <div class="floating floating-9">☁️</div>
      <div class="floating floating-10">⭐</div>
      <div class="floating floating-11">🌙</div>
      <div class="floating floating-12">🍵</div>
      <div class="floating floating-13">📜</div>
      <div class="floating floating-14">🎐</div>
      <div class="floating floating-15">🦢</div>
      <div class="floating floating-16">🍁</div>
    </div>

    <!-- 山水墨韵层 -->
    <div class="bg-mountain"></div>
    <div class="bg-mist"></div>
    <div class="bg-cloud-moving"></div>

    <!-- 纹理图案背景 -->
    <div class="bg-pattern"></div>

    <!-- 西安元素水墨剪影层 -->
    <div class="bg-xian-elements"></div>

    <!-- 柔和光晕 -->
    <div class="bg-aura"></div>

    <!-- 钟楼背景图层 -->
    <div class="bg-clock-tower"></div>

    <!-- 顶部导航栏 -->
    <header class="header" :class="{ 'scrolled': isScrolled }">
      <div class="header-container">
        <h1 class="logo">
          <RouterLink to="/">
            <span class="logo-icon">🏯</span>
            <span>古都智旅</span>
          </RouterLink>
        </h1>

        <nav class="desktop-nav">
          <template v-for="(item, index) in navItems" :key="index">
            <RouterLink
                v-if="item.path"
                :to="item.path"
                class="nav-link"
                active-class="active"
            >
              <span class="nav-icon">{{ item.icon }}</span>
              <span>{{ item.name }}</span>
            </RouterLink>

            <div v-else class="nav-dropdown" @click.stop>
              <button
                  class="nav-dropdown-toggle"
                  @click="toggleDropdown(item.name)"
              >
                <span class="nav-icon">{{ item.icon }}</span>
                <span>{{ item.name }}</span>
                <span class="dropdown-arrow" :class="{ 'rotate': activeDropdown === item.name }"></span>
              </button>
              <div
                  class="nav-dropdown-menu"
                  :class="{ 'open': activeDropdown === item.name }"
              >
                <RouterLink
                    v-for="(child, childIndex) in item.children"
                    :key="childIndex"
                    :to="child.path"
                    class="nav-dropdown-item"
                    active-class="active"
                    @click="closeDropdown"
                >
                  <div class="dropdown-item-content">
                    <span class="item-name">{{ child.name }}</span>
                    <span class="item-desc">{{ child.desc }}</span>
                  </div>
                </RouterLink>
              </div>
            </div>
          </template>
        </nav>

        <button class="menu-toggle" @click="toggleMenu">
          <span class="menu-icon"></span>
        </button>
      </div>

      <nav class="mobile-nav" :class="{ 'open': isMenuOpen }">
        <div class="mobile-nav-header">
          <span class="mobile-logo">古都智旅</span>
          <button class="mobile-close" @click="toggleMenu">✕</button>
        </div>
        <div class="mobile-nav-items">
          <template v-for="(item, index) in navItems" :key="index">
            <RouterLink
                v-if="item.path"
                :to="item.path"
                class="mobile-nav-link"
                active-class="active"
                @click="isMenuOpen = false"
            >
              <span class="nav-icon">{{ item.icon }}</span>
              <span>{{ item.name }}</span>
            </RouterLink>

            <div v-else class="mobile-nav-dropdown">
              <button
                  class="mobile-nav-dropdown-toggle"
                  @click="toggleDropdown(item.name)"
              >
                <span class="nav-icon">{{ item.icon }}</span>
                <span>{{ item.name }}</span>
                <span class="dropdown-arrow" :class="{ 'rotate': activeDropdown === item.name }"></span>
              </button>
              <div
                  class="mobile-nav-dropdown-menu"
                  :class="{ 'open': activeDropdown === item.name }"
              >
                <RouterLink
                    v-for="(child, childIndex) in item.children"
                    :key="childIndex"
                    :to="child.path"
                    class="mobile-nav-dropdown-item"
                    active-class="active"
                    @click="isMenuOpen = false; closeDropdown"
                >
                  {{ child.name }}
                  <span class="item-desc-mobile">{{ child.desc }}</span>
                </RouterLink>
              </div>
            </div>
          </template>
        </div>
      </nav>
    </header>

    <!-- 面包屑导航 -->
    <div class="breadcrumb" v-if="route.path !== '/'">
      <div class="breadcrumb-container">
        <RouterLink to="/" class="breadcrumb-item">首页</RouterLink>
        <span class="breadcrumb-separator">/</span>
        <span class="breadcrumb-item current">{{ route.meta.title || '当前页面' }}</span>
      </div>
    </div>

    <!-- 主内容区 -->
    <main class="main">
      <RouterView v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </RouterView>
    </main>

    <!-- 底部信息栏 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-section">
          <h3>古都智旅</h3>
          <p>盛唐气象，千年古都。一站式西安文旅服务平台，让您的旅程更从容。</p>
          <div class="social-links">
            <a href="#" class="social-link">📱</a>
            <a href="#" class="social-link">💬</a>
            <a href="#" class="social-link">📧</a>
          </div>
        </div>
        <div class="footer-section">
          <h3>快速链接</h3>
          <ul>
            <li><RouterLink to="/attractions">景点大全</RouterLink></li>
            <li><RouterLink to="/crowd-status">人流状态</RouterLink></li>
            <li><RouterLink to="/hot-attractions">热门排行</RouterLink></li>
            <li><RouterLink to="/smart-itinerary">智能行程</RouterLink></li>
            <li><RouterLink to="/community">游客社区</RouterLink></li>
          </ul>
        </div>
        <div class="footer-section">
          <h3>游客服务</h3>
          <ul>
            <li><a href="#">客服中心</a></li>
            <li><a href="#">投诉建议</a></li>
            <li><a href="#">服务条款</a></li>
            <li><a href="#">关于我们</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h3>联系方式</h3>
          <p>📞 400-123-4567</p>
          <p>✉️ service@guduzhilv.com</p>
          <p>📍 西安市雁塔区文旅大厦</p>
        </div>
      </div>
      <div class="footer-bottom">
        <p>&copy; 2026 古都智旅文旅平台 | 用心服务，让旅行更美好</p>
      </div>
    </footer>

    <!-- 悬浮AI客服按钮 -->
    <div class="floating-ai-btn" @click="goToAiChat">
      <div class="ai-btn-content">
        <span class="ai-btn-icon">🤖</span>
        <div class="ai-btn-text">
          <span class="ai-btn-title">AI智能客服</span>
          <span class="ai-btn-status">● 在线</span>
        </div>
      </div>
      <div class="ai-btn-pulse"></div>
    </div>
  </div>
</template>

<style scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.layout {
  min-height: 100vh;
  color: #3a3228;
  font-family: 'Inter', system-ui, -apple-system, 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow-x: hidden;
}

/* ========== 背景层次系统 ========== */

/* 层次1: 暖米色渐变基底 */
.bg-base {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5ede4 0%, #ede4d8 50%, #e8dfd2 100%);
  z-index: -5;
}

/* 层次2: 西安元素水墨剪影 */
.bg-xian-elements {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -4;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1200 800'%3E%3C!-- 大雁塔 --%3E%3Cpath fill='none' stroke='%23d9b382' stroke-width='2.5' opacity='0.25' d='M520,480 L540,380 L560,480 Z M540,380 L550,320 L560,380'/%3E%3Crect x='530' y='480' width='20' height='30' fill='none' stroke='%23d9b382' stroke-width='2' opacity='0.2'/%3E%3Cpath d='M550,320 L545,300 L555,300 Z' fill='none' stroke='%23d9b382' stroke-width='2' opacity='0.25'/%3E%3Cline x1='530' y1='400' x2='570' y2='400' stroke='%23d9b382' stroke-width='1.5' opacity='0.2'/%3E%3Cline x1='528' y1='430' x2='572' y2='430' stroke='%23d9b382' stroke-width='1.5' opacity='0.2'/%3E%3Cline x1='526' y1='460' x2='574' y2='460' stroke='%23d9b382' stroke-width='1.5' opacity='0.2'/%3E%3C!-- 城墙轮廓 --%3E%3Cpath d='M100,550 Q200,540 300,555 Q400,565 500,550 Q600,540 700,555 Q800,565 900,550 Q1000,540 1100,555' fill='none' stroke='%23d9b382' stroke-width='2.5' opacity='0.2'/%3E%3C!-- 钟楼 --%3E%3Cpath d='M850,280 L860,250 L840,250 Z' fill='none' stroke='%23d9b382' stroke-width='2' opacity='0.25'/%3E%3Crect x='840' y='280' width='20' height='25' fill='none' stroke='%23d9b382' stroke-width='1.5' opacity='0.2'/%3E%3Cpath d='M850,250 L850,230' stroke='%23d9b382' stroke-width='2' opacity='0.25'/%3E%3Ccircle cx='850' cy='228' r='5' fill='none' stroke='%23d9b382' stroke-width='1.5' opacity='0.25'/%3E%3C!-- 祥云纹 --%3E%3Cpath d='M100,200 Q120,180 140,200 Q160,185 180,200 Q200,190 220,205' fill='none' stroke='%23d9b382' stroke-width='2' opacity='0.18' stroke-linecap='round'/%3E%3Cpath d='M680,150 Q700,130 720,150 Q740,135 760,150' fill='none' stroke='%23d9b382' stroke-width='2' opacity='0.18' stroke-linecap='round'/%3E%3C!-- 书法 '长安' --%3E%3Cpath d='M700,600 L720,590 L715,610 L735,595' fill='none' stroke='%23d9b382' stroke-width='2.5' opacity='0.2' stroke-linecap='round'/%3E%3Cpath d='M750,620 L765,610 L770,630 L785,615' fill='none' stroke='%23d9b382' stroke-width='2.5' opacity='0.2' stroke-linecap='round'/%3E%3C!-- 山峦 --%3E%3Cpath d='M0,720 Q100,680 200,710 Q300,690 400,720 Q500,700 600,715 Q700,685 800,710 Q900,690 1000,720 Q1100,700 1200,715' fill='none' stroke='%23d9b382' stroke-width='2' opacity='0.15'/%3E%3C/svg%3E");
  background-repeat: repeat;
  background-size: 400px 300px;
  background-position: center;
}

/* 钟楼背景图层 */
.bg-clock-tower {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -3;
  background-image: url('https://bpic.588ku.com/back_origin_min_pic/23/08/18/f9c0c9355d5167d9241dd941cbfe27bc.jpg!/fw/750/quality/99/unsharp/true/compress/true');
  background-size: cover;
  background-position: center;
  opacity: 0.12;
  filter: blur(1px);
}

/* 飘动云雾层 */
.bg-mist {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 40%;
  background: linear-gradient(to top, rgba(217, 179, 130, 0.15) 0%, transparent 80%);
  pointer-events: none;
  z-index: -2;
}

.bg-cloud-moving {
  position: fixed;
  bottom: 0;
  left: 0;
  width: 200%;
  height: 30%;
  background: radial-gradient(ellipse at 30% 50%, rgba(255, 255, 255, 0.2) 0%, transparent 70%);
  border-radius: 50%;
  pointer-events: none;
  z-index: -2;
  animation: driftCloud 25s infinite ease-in-out;
}

@keyframes driftCloud {
  0%, 100% { transform: translateX(-20%) translateY(0); opacity: 0.4; }
  50% { transform: translateX(-10%) translateY(-5%); opacity: 0.6; }
}

/* 纹理图案背景 */
.bg-pattern {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
  background-image:
      linear-gradient(rgba(180, 95, 43, 0.06) 1px, transparent 1px),
      linear-gradient(90deg, rgba(180, 95, 43, 0.06) 1px, transparent 1px);
  background-size: 35px 35px;
}

/* 柔和光晕 */
.bg-aura {
  position: fixed;
  top: -20%;
  left: -20%;
  width: 140%;
  height: 140%;
  background: radial-gradient(ellipse at 30% 40%, rgba(217, 179, 130, 0.15) 0%, rgba(217, 179, 130, 0) 60%);
  pointer-events: none;
  z-index: -1;
  animation: auraMove 20s infinite alternate;
}

@keyframes auraMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(3%, 2%); }
}

/* 动态粒子背景 */
.bg-particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
  overflow: hidden;
}

.particle {
  position: absolute;
  background: rgba(217, 179, 130, 0.2);
  border-radius: 50%;
  animation: float 20s infinite ease-in-out;
}

.particle-1 { width: 100px; height: 100px; top: 8%; left: 3%; animation-duration: 28s; }
.particle-2 { width: 150px; height: 150px; top: 55%; right: 5%; animation-duration: 32s; background: rgba(180, 95, 43, 0.12); }
.particle-3 { width: 60px; height: 60px; top: 25%; left: 12%; animation-duration: 20s; }
.particle-4 { width: 120px; height: 120px; bottom: 15%; left: 15%; animation-duration: 25s; background: rgba(180, 95, 43, 0.1); }
.particle-5 { width: 70px; height: 70px; top: 65%; right: 18%; animation-duration: 30s; }
.particle-6 { width: 50px; height: 50px; top: 15%; right: 25%; animation-duration: 18s; }
.particle-7 { width: 110px; height: 110px; bottom: 35%; right: 35%; animation-duration: 22s; background: rgba(180, 95, 43, 0.12); }
.particle-8 { width: 40px; height: 40px; top: 75%; left: 55%; animation-duration: 14s; }
.particle-9 { width: 85px; height: 85px; top: 45%; left: 45%; animation-duration: 26s; }
.particle-10 { width: 55px; height: 55px; bottom: 55%; left: 50%; animation-duration: 19s; }
.particle-11 { width: 130px; height: 130px; top: 85%; left: 80%; animation-duration: 35s; background: rgba(180, 95, 43, 0.08); }
.particle-12 { width: 45px; height: 45px; top: 10%; left: 70%; animation-duration: 16s; }
.particle-13 { width: 35px; height: 35px; bottom: 70%; left: 85%; animation-duration: 12s; }
.particle-14 { width: 75px; height: 75px; top: 40%; left: 75%; animation-duration: 24s; }
.particle-15 { width: 25px; height: 25px; bottom: 10%; right: 60%; animation-duration: 10s; }

@keyframes float {
  0%, 100% { transform: translateY(0px) translateX(0px) rotate(0deg); opacity: 0.2; }
  25% { transform: translateY(-30px) translateX(20px) rotate(90deg); opacity: 0.4; }
  50% { transform: translateY(20px) translateX(-15px) rotate(180deg); opacity: 0.15; }
  75% { transform: translateY(-15px) translateX(-20px) rotate(270deg); opacity: 0.35; }
}

/* 增强版漂浮元素 */
.bg-floating {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
}

.floating {
  position: absolute;
  font-size: 2rem;
  opacity: 0.25;
  animation: floatAround 30s infinite ease-in-out;
  filter: drop-shadow(0 0 4px rgba(217, 179, 130, 0.3));
}

.floating-1 { top: 8%; left: 5%; animation-duration: 35s; font-size: 2.5rem; }
.floating-2 { top: 20%; right: 8%; animation-duration: 28s; animation-delay: 2s; }
.floating-3 { bottom: 15%; left: 10%; animation-duration: 40s; animation-delay: 4s; }
.floating-4 { bottom: 25%; right: 12%; animation-duration: 32s; animation-delay: 1s; }
.floating-5 { top: 45%; left: 3%; animation-duration: 38s; animation-delay: 6s; font-size: 2.8rem; }
.floating-6 { top: 60%; right: 5%; animation-duration: 25s; animation-delay: 3s; }
.floating-7 { bottom: 45%; left: 20%; animation-duration: 45s; animation-delay: 8s; font-size: 1.8rem; }
.floating-8 { top: 30%; left: 25%; animation-duration: 30s; animation-delay: 5s; }
.floating-9 { top: 75%; right: 20%; animation-duration: 36s; animation-delay: 7s; font-size: 1.8rem; }
.floating-10 { bottom: 60%; left: 35%; animation-duration: 42s; animation-delay: 9s; }
.floating-11 { top: 15%; right: 25%; animation-duration: 33s; animation-delay: 2.5s; font-size: 1.8rem; }
.floating-12 { bottom: 8%; right: 35%; animation-duration: 38s; animation-delay: 5.5s; }
.floating-13 { top: 50%; left: 60%; animation-duration: 28s; animation-delay: 1.5s; }
.floating-14 { bottom: 35%; right: 50%; animation-duration: 35s; animation-delay: 4.5s; font-size: 1.8rem; }
.floating-15 { top: 85%; left: 45%; animation-duration: 40s; animation-delay: 6.5s; }
.floating-16 { top: 10%; left: 80%; animation-duration: 30s; animation-delay: 3.5s; font-size: 1.8rem; }

@keyframes floatAround {
  0%, 100% { transform: translate(0, 0) rotate(0deg); opacity: 0.2; }
  25% { transform: translate(20px, -30px) rotate(15deg); opacity: 0.35; }
  50% { transform: translate(-15px, -50px) rotate(30deg); opacity: 0.15; }
  75% { transform: translate(25px, -20px) rotate(10deg); opacity: 0.3; }
}

/* ========== 导航栏样式 ========== */
.header {
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  color: #3a3228;
  box-shadow: 0 1px 0 rgba(180, 95, 43, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  transition: all 0.3s ease;
  border-bottom: 1px solid rgba(180, 95, 43, 0.12);
}

.header.scrolled {
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  border-bottom-color: transparent;
}

.header-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0.8rem 2rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  z-index: 2;
}

.logo {
  margin: 0;
  font-size: 1.6rem;
  font-weight: 600;
  letter-spacing: -0.01em;
}

.logo a {
  color: #b45f2b;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  transition: opacity 0.3s ease;
}

.logo a:hover { opacity: 0.85; }
.logo-icon { font-size: 1.8rem; }

.desktop-nav { display: flex; gap: 0.25rem; }

.nav-link {
  color: #5a4a3a;
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 40px;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.nav-link .nav-icon { font-size: 1rem; opacity: 0.7; }
.nav-link:hover { background: rgba(217, 179, 130, 0.2); color: #b45f2b; }
.nav-link:hover .nav-icon { opacity: 1; }
.nav-link.active { background: #b45f2b; color: white; }
.nav-link.active .nav-icon { opacity: 1; }

.nav-dropdown { position: relative; }

.nav-dropdown-toggle {
  background: none;
  border: none;
  color: #5a4a3a;
  padding: 0.5rem 1rem;
  border-radius: 40px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.nav-dropdown-toggle .nav-icon { font-size: 1rem; opacity: 0.7; }
.nav-dropdown-toggle:hover { background: rgba(217, 179, 130, 0.2); color: #b45f2b; }
.nav-dropdown-toggle:hover .nav-icon { opacity: 1; }

.dropdown-arrow {
  display: inline-block;
  width: 0;
  height: 0;
  border-left: 4px solid transparent;
  border-right: 4px solid transparent;
  border-top: 5px solid #5a4a3a;
  transition: transform 0.2s ease;
  margin-left: 0.25rem;
}

.dropdown-arrow.rotate { transform: rotate(180deg); }

.nav-dropdown-menu {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  background: white;
  border-radius: 20px;
  box-shadow: 0 15px 35px -10px rgba(0, 0, 0, 0.1);
  padding: 0.5rem;
  min-width: 200px;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-8px);
  transition: all 0.2s ease;
  z-index: 100;
  border: 1px solid #f0ebe4;
}

.nav-dropdown-menu.open { opacity: 1; visibility: visible; transform: translateY(0); }

.nav-dropdown-item {
  display: block;
  color: #4a4a4a;
  text-decoration: none;
  padding: 0.6rem 1rem;
  border-radius: 14px;
  font-size: 0.85rem;
  transition: all 0.2s ease;
}

.nav-dropdown-item:hover { background: #faf8f5; }

.dropdown-item-content { display: flex; flex-direction: column; }
.item-name { font-weight: 500; color: #2c2416; }
.item-desc { font-size: 0.7rem; color: #999; margin-top: 2px; }

.nav-dropdown-item.active { background: #f5f0ea; }
.nav-dropdown-item.active .item-name { color: #b45f2b; }

/* 移动端样式 */
.menu-toggle { display: none; background: none; border: none; cursor: pointer; padding: 0.5rem; z-index: 101; }
.menu-icon { display: block; width: 24px; height: 2px; background: #5a4a3a; position: relative; border-radius: 2px; }
.menu-icon::before, .menu-icon::after { content: ''; position: absolute; width: 24px; height: 2px; background: #5a4a3a; border-radius: 2px; transition: transform 0.3s ease; }
.menu-icon::before { top: -8px; }
.menu-icon::after { top: 8px; }

.mobile-nav {
  position: fixed;
  top: 0;
  right: -100%;
  width: 85%;
  max-width: 400px;
  height: 100vh;
  background: white;
  box-shadow: -5px 0 30px rgba(0, 0, 0, 0.1);
  transition: right 0.3s cubic-bezier(0.2, 0.9, 0.4, 1.1);
  z-index: 200;
  display: flex;
  flex-direction: column;
}

.mobile-nav.open { right: 0; }
.mobile-nav-header { display: flex; justify-content: space-between; align-items: center; padding: 1.5rem; border-bottom: 1px solid #f0ebe4; }
.mobile-logo { font-size: 1.4rem; font-weight: 600; color: #b45f2b; }
.mobile-close { background: none; border: none; font-size: 1.5rem; cursor: pointer; color: #4a4a4a; }

.mobile-nav-items { flex: 1; overflow-y: auto; padding: 0.5rem 0; }

.mobile-nav-link {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  color: #4a4a4a;
  text-decoration: none;
  padding: 0.8rem 1.5rem;
  font-size: 1rem;
  font-weight: 500;
  transition: background 0.2s ease;
}

.mobile-nav-link .nav-icon { font-size: 1.2rem; opacity: 0.7; }
.mobile-nav-link.active { background: #faf8f5; color: #b45f2b; border-left: 3px solid #b45f2b; }
.mobile-nav-link.active .nav-icon { opacity: 1; }

.mobile-nav-dropdown-toggle {
  background: none;
  border: none;
  color: #4a4a4a;
  padding: 0.8rem 1.5rem;
  width: 100%;
  text-align: left;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
}

.mobile-nav-dropdown-toggle .nav-icon { font-size: 1.2rem; opacity: 0.7; margin-right: 0.75rem; }
.mobile-nav-dropdown-menu { padding-left: 2.5rem; display: none; background: #faf8f5; }
.mobile-nav-dropdown-menu.open { display: block; }

.mobile-nav-dropdown-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #666;
  text-decoration: none;
  padding: 0.6rem 1.5rem 0.6rem 0;
  font-size: 0.9rem;
  border-bottom: 1px solid #f0ebe4;
}

.item-desc-mobile { font-size: 0.7rem; color: #aaa; }
.mobile-nav-dropdown-item.active { color: #b45f2b; font-weight: 500; }

/* 面包屑 */
.breadcrumb { background: transparent; padding: 0.8rem 0; position: relative; z-index: 1; }
.breadcrumb-container { max-width: 1280px; margin: 0 auto; padding: 0 2rem; display: flex; align-items: center; gap: 0.5rem; font-size: 0.85rem; color: #888; }
.breadcrumb-item { color: #888; text-decoration: none; transition: color 0.2s ease; }
.breadcrumb-item:hover { color: #b45f2b; }
.breadcrumb-item.current { color: #4a4a4a; font-weight: 500; }
.breadcrumb-separator { color: #ccc; margin: 0 0.25rem; }

/* 主内容区 */
.main {
  flex: 1;
  max-width: 1280px;
  margin: 0 auto;
  padding: 2rem 2rem 3rem;
  width: 100%;
  position: relative;
  z-index: 1;
}

/* 页面过渡动画 */
.fade-enter-active, .fade-leave-active { transition: opacity 0.3s ease, transform 0.3s ease; }
.fade-enter-from { opacity: 0; transform: translateY(10px); }
.fade-leave-to { opacity: 0; transform: translateY(-10px); }

/* 底部样式 */
.footer {
  background: rgba(44, 36, 22, 0.9);
  backdrop-filter: blur(8px);
  color: #e6dfd3;
  padding: 3rem 0 1.5rem;
  margin-top: 2rem;
  position: relative;
  z-index: 1;
  border-top: 1px solid rgba(217, 179, 130, 0.2);
}

.footer-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 2rem;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 2.5rem;
}

.footer-section h3 { color: #d9b382; margin-bottom: 1rem; font-size: 1rem; font-weight: 600; letter-spacing: 0.05em; }
.footer-section p, .footer-section li { font-size: 0.85rem; line-height: 1.6; color: #ccc3b5; }
.footer-section ul { list-style: none; padding: 0; }
.footer-section ul li { margin-bottom: 0.5rem; }
.footer-section ul li a { color: #ccc3b5; text-decoration: none; transition: color 0.2s ease; }
.footer-section ul li a:hover { color: #d9b382; padding-left: 0.25rem; }

.social-links { display: flex; gap: 1rem; margin-top: 1rem; }
.social-link {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: rgba(217, 179, 130, 0.15);
  border-radius: 50%;
  text-decoration: none;
  color: #ccc3b5;
  transition: all 0.2s ease;
}

.social-link:hover { background: #d9b382; color: #2c2416; }

.footer-bottom {
  text-align: center;
  margin-top: 2.5rem;
  padding-top: 1.5rem;
  border-top: 1px solid rgba(217, 179, 130, 0.15);
  font-size: 0.8rem;
  color: #999184;
}

/* ========== 悬浮AI客服按钮 ========== */
.floating-ai-btn {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1000;
  cursor: pointer;
  animation: btnFloat 2s ease-in-out infinite;
}

.ai-btn-content {
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, #b45f2b 0%, #d9b382 100%);
  padding: 12px 20px;
  border-radius: 60px;
  box-shadow: 0 8px 20px rgba(180, 95, 43, 0.4);
  transition: all 0.3s ease;
  position: relative;
  z-index: 2;
}

.floating-ai-btn:hover .ai-btn-content {
  transform: scale(1.05);
  box-shadow: 0 12px 28px rgba(180, 95, 43, 0.5);
}

.ai-btn-icon {
  font-size: 28px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}

.ai-btn-text {
  display: flex;
  flex-direction: column;
}

.ai-btn-title {
  font-size: 14px;
  font-weight: 600;
  color: white;
  letter-spacing: 1px;
}

.ai-btn-status {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  gap: 4px;
}

.ai-btn-status::before {
  content: '';
  width: 6px;
  height: 6px;
  background: #4caf50;
  border-radius: 50%;
  display: inline-block;
  animation: pulse 1.5s infinite;
}

/* 脉冲动画 */
.ai-btn-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 100%;
  height: 100%;
  background: rgba(217, 179, 130, 0.4);
  border-radius: 60px;
  transform: translate(-50%, -50%);
  z-index: 1;
  animation: btnPulse 2s infinite;
}

@keyframes btnPulse {
  0% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 0.6;
  }
  100% {
    transform: translate(-50%, -50%) scale(1.3);
    opacity: 0;
  }
}

@keyframes btnFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

/* 响应式 - 移动端调整按钮大小 */
@media (max-width: 768px) {
  .floating-ai-btn {
    bottom: 20px;
    right: 20px;
  }

  .ai-btn-content {
    padding: 8px 16px;
  }

  .ai-btn-icon {
    font-size: 22px;
  }

  .ai-btn-title {
    font-size: 12px;
  }

  .ai-btn-status {
    font-size: 9px;
  }
}

@media (max-width: 480px) {
  .ai-btn-text {
    display: none;
  }

  .ai-btn-content {
    padding: 12px;
  }

  .ai-btn-icon {
    font-size: 24px;
  }
}
</style>