<script setup lang="ts">
import { RouterLink, RouterView, useRoute } from "vue-router";
import { ref, onMounted, onUnmounted } from "vue";

const route = useRoute();
const isMenuOpen = ref(false);
const activeDropdown = ref<string | null>(null);
const isScrolled = ref(false);

// 导航菜单数据 - 分类管理
const navItems = [
  { path: "/", name: "首页" },
  {
    name: "景区信息",
    children: [
      { path: "/attractions", name: "景点大全" },
      { path: "/crowd-status", name: "人流状态" }
    ]
  },
  {
    name: "热门景区推荐",
    children: [
      { path: "/hot-attractions", name: "热门景区排行" }
    ]
  },
  {
    name: "游玩助手",
    children: [
      { path: "/smart-itinerary", name: "智能行程" },
      { path: "/ai-food-recognition", name: "AI美食识别" },
      { path: "/weather", name: "天气" },
      { path: "/nearby-facilities", name: "附近设施" },
      { path: "/museum-reservation", name: "文博预约" }
    ]
  },
  {
    name: "用户反馈",
    children: [
      { path: "/hotline", name: "客服热线" },
      { path: "/feedback", name: "反馈表单" }
    ]
  },
  {
    name: "游客社区",
    children: [
      { path: "/community", name: "社区互动" },
      { path: "/ai-demo", name: "AI智能对话" }
    ]
  },
  {
    name: "个人中心",
    children: [
      { path: "/attractions", name: "门票订单" },
      { path: "/attractions", name: "我的线路" },
      { path: "/attractions", name: "我的帖子" },
      { path: "/attractions", name: "我的收藏" }
    ]
  }
];

// 切换菜单
const toggleMenu = () => {
  isMenuOpen.value = !isMenuOpen.value;
};

// 切换下拉菜单
const toggleDropdown = (name: string) => {
  activeDropdown.value = activeDropdown.value === name ? null : name;
};

// 关闭下拉菜单
const closeDropdown = () => {
  activeDropdown.value = null;
};

// 滚动监听
const handleScroll = () => {
  isScrolled.value = window.scrollY > 50;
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
    <!-- 顶部导航栏 -->
    <header class="header" :class="{ 'scrolled': isScrolled }">
      <div class="header-container">
        <h1 class="logo">
          <RouterLink to="/">
            <span class="logo-icon">🎎</span>
            西安文旅
          </RouterLink>
        </h1>

        <!-- 桌面导航 -->
        <nav class="desktop-nav">
          <template v-for="(item, index) in navItems" :key="index">
            <!-- 普通链接 -->
            <RouterLink
                v-if="item.path"
                :to="item.path"
                class="nav-link"
                active-class="active"
            >
              {{ item.name }}
            </RouterLink>

            <!-- 下拉菜单 -->
            <div v-else class="nav-dropdown" @click.stop>
              <button
                  class="nav-dropdown-toggle"
                  @click="toggleDropdown(item.name)"
              >
                {{ item.name }}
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
                  {{ child.name }}
                </RouterLink>
              </div>
            </div>
          </template>
        </nav>

        <!-- 移动端菜单按钮 -->
        <button class="menu-toggle" @click="toggleMenu">
          <span class="menu-icon"></span>
        </button>
      </div>

      <!-- 移动端导航菜单 -->
      <nav class="mobile-nav" :class="{ 'open': isMenuOpen }">
        <template v-for="(item, index) in navItems" :key="index">
          <!-- 普通链接 -->
          <RouterLink
              v-if="item.path"
              :to="item.path"
              class="mobile-nav-link"
              active-class="active"
              @click="isMenuOpen = false"
          >
            {{ item.name }}
          </RouterLink>

          <!-- 移动端下拉菜单 -->
          <div v-else class="mobile-nav-dropdown">
            <button
                class="mobile-nav-dropdown-toggle"
                @click="toggleDropdown(item.name)"
            >
              {{ item.name }}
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
              </RouterLink>
            </div>
          </div>
        </template>
      </nav>
    </header>

    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <div class="breadcrumb-container">
        <RouterLink to="/" class="breadcrumb-item">首页</RouterLink>
        <span class="breadcrumb-separator">❯</span>
        <span class="breadcrumb-item current">{{ route.name || '当前页面' }}</span>
      </div>
    </div>

    <!-- 主内容区 -->
    <main class="main">
      <RouterView />
    </main>

    <!-- 底部信息栏 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-section">
          <h3>关于我们</h3>
          <p>西安文旅平台致力于为游客提供全方位的旅游服务，让您的西安之旅更加便捷、愉快。</p>
        </div>
        <div class="footer-section">
          <h3>联系方式</h3>
          <p>客服热线：400-123-4567</p>
          <p>邮箱：service@xian-travel.com</p>
        </div>
        <div class="footer-section">
          <h3>快速链接</h3>
          <ul>
            <li><RouterLink to="/attractions">景点大全</RouterLink></li>
            <li><RouterLink to="/hot-attractions">热门景区排行</RouterLink></li>
            <li><RouterLink to="/smart-itinerary">智能行程</RouterLink></li>
            <li><RouterLink to="/community">游客社区</RouterLink></li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <p>&copy; 2026 西安文旅平台. 保留所有权利.</p>
      </div>
    </footer>
  </div>
</template>

<style scoped>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 古风样式 */
.layout {
  min-height: 100vh;
  background: linear-gradient(135deg, #f7f3ed 0%, #f9f5ee 100%);
  color: #2c2416;
  font-family: "Microsoft YaHei", "SimSun", "STSong", serif;
  display: flex;
  flex-direction: column;
  /* 古典纹理 - 宣纸效果 */
  background-image: 
    linear-gradient(rgba(168, 28, 0, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(168, 28, 0, 0.03) 1px, transparent 1px);
  background-size: 20px 20px;
  background-position: center center;
}

.header {
  background: linear-gradient(135deg, #a81c00 0%, #c44536 50%, #a81c00 100%); /* 朱砂红 */
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  position: sticky;
  top: 0;
  z-index: 100;
  transition: all 0.3s ease;
  /* 古典窗棂纹理 */
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
  background-size: 20px 20px;
  background-position: center center;
  border-bottom: 3px solid #c9a227;
}

.header-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 1rem 1.5rem;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  margin: 0;
  font-size: 1.8rem;
  font-weight: bold;
  letter-spacing: 0.2em;
  font-family: "STZhongsong", "SimSun", serif;
}

.logo a {
  color: #fff;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  transition: transform 0.3s ease;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
  font-weight: bold;
}

.logo a:hover {
  transform: scale(1.05);
}

.logo-icon {
  font-size: 1.5rem;
}

.desktop-nav {
  display: flex;
  gap: 1rem;
}

.nav-link {
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 500;
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.nav-link.active {
  background: rgba(201, 162, 39, 0.8);
  color: #3d2914;
  font-weight: 600;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.nav-dropdown {
  position: relative;
}

.nav-dropdown-toggle {
  background: none;
  border: none;
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 500;
}

.nav-dropdown-toggle:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.dropdown-arrow {
  display: inline-block;
  width: 0;
  height: 0;
  border-left: 5px solid transparent;
  border-right: 5px solid transparent;
  border-top: 5px solid #f8f4e8; /* 更温暖的白色，提高对比度 */
  transition: transform 0.3s ease;
}

.dropdown-arrow.rotate {
  transform: rotate(180deg);
}

.nav-dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  background: #3d2914;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  padding: 0.5rem 0;
  min-width: 160px;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s ease;
  z-index: 100;
  border: 1px solid #c9a227;
}

.nav-dropdown-menu.open {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

.nav-dropdown-item {
  display: block;
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  text-decoration: none;
  padding: 0.5rem 1.5rem;
  transition: all 0.3s ease;
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 500;
}

.nav-dropdown-item:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  padding-left: 2rem;
  background-image: linear-gradient(90deg, rgba(201, 162, 39, 0.2) 0%, transparent 100%);
}

.nav-dropdown-item.active {
  background: rgba(201, 162, 39, 0.8);
  color: #3d2914;
  font-weight: 600;
}

.menu-toggle {
  display: none;
  background: none;
  border: none;
  cursor: pointer;
  padding: 0.5rem;
}

.menu-icon {
  display: block;
  width: 24px;
  height: 2px;
  background: #f8f4e8; /* 更温暖的白色，提高对比度 */
  position: relative;
}

.menu-icon::before,
.menu-icon::after {
  content: '';
  position: absolute;
  width: 24px;
  height: 2px;
  background: #f8f4e8; /* 更温暖的白色，提高对比度 */
}

.menu-icon::before {
  top: -8px;
}

.menu-icon::after {
  top: 8px;
}

.mobile-nav {
  position: fixed;
  top: 0;
  right: -100%;
  width: 80%;
  height: 100vh;
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 100%);
  box-shadow: -4px 0 12px rgba(0, 0, 0, 0.2);
  transition: right 0.3s ease;
  z-index: 100;
  padding: 80px 20px 20px;
  border-left: 3px solid #c9a227;
}

.mobile-nav.open {
  right: 0;
}

.mobile-nav-link {
  display: block;
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  text-decoration: none;
  padding: 1rem;
  border-bottom: 1px solid rgba(201, 162, 39, 0.3);
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 500;
}

.mobile-nav-dropdown-toggle {
  background: none;
  border: none;
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  padding: 1rem;
  width: 100%;
  text-align: left;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid rgba(201, 162, 39, 0.3);
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 500;
}

.mobile-nav-dropdown-toggle .dropdown-arrow {
  border-top-color: #f8f4e8; /* 更温暖的白色，提高对比度 */
}

.mobile-nav-dropdown-menu {
  padding-left: 1rem;
  display: none;
}

.mobile-nav-dropdown-menu.open {
  display: block;
}

.mobile-nav-dropdown-item {
  display: block;
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  text-decoration: none;
  padding: 0.75rem 1rem;
  border-bottom: 1px solid rgba(201, 162, 39, 0.3);
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 500;
}

.breadcrumb {
  background: #fff;
  border-bottom: 1px solid #e5ddd0;
  padding: 0.5rem 0;
  background-image: linear-gradient(90deg, rgba(168, 28, 0, 0.05) 0%, transparent 100%);
}

.breadcrumb-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
  font-family: "Microsoft YaHei", "SimSun", serif;
}

.breadcrumb-item {
  color: #8b4513; /* 更深的棕色，提高对比度 */
  text-decoration: none;
  transition: color 0.3s ease;
}

.breadcrumb-item:hover {
  color: #a81c00;
}

.breadcrumb-item.current {
  color: #a81c00;
  font-weight: 500;
}

.breadcrumb-separator {
  color: #c9a227;
  font-weight: bold;
}

.main {
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem 1.5rem;
  animation: fadeIn 0.5s ease;
}

.footer {
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 100%);
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  padding: 2rem 0 1rem;
  margin-top: 2rem;
  /* 古典纹理 */
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
  background-size: 20px 20px;
  background-position: center center;
  border-top: 3px solid #c9a227;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1.5rem;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 2rem;
}

.footer-section h3 {
  color: #c9a227;
  margin-bottom: 1rem;
  font-size: 1.1rem;
  font-family: "STZhongsong", "SimSun", serif;
  border-bottom: 2px solid rgba(201, 162, 39, 0.3);
  padding-bottom: 0.5rem;
  display: inline-block;
  font-weight: bold;
}

.footer-section ul {
  list-style: none;
  padding: 0;
}

.footer-section ul li {
  margin-bottom: 0.5rem;
}

.footer-section ul li a {
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  text-decoration: none;
  transition: color 0.3s ease;
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 500;
}

.footer-section ul li a:hover {
  color: #c9a227;
  padding-left: 0.5rem;
}

.footer-section p {
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  font-family: "Microsoft YaHei", "SimSun", serif;
  font-weight: 400;
  line-height: 1.5;
}

.footer-bottom {
  text-align: center;
  margin-top: 2rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(201, 162, 39, 0.3);
  font-size: 0.9rem;
  font-family: "Microsoft YaHei", "SimSun", serif;
  color: #f8f4e8; /* 更温暖的白色，提高对比度 */
  font-weight: 400;
}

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

@media (max-width: 768px) {
  .desktop-nav {
    display: none;
  }

  .menu-toggle {
    display: block;
  }

  .header-container {
    padding: 0.75rem 1rem;
  }

  .main {
    padding: 1rem;
  }

  .logo {
    font-size: 1.5rem;
  }
}

@media (max-width: 480px) {
  .logo {
    font-size: 1.2rem;
  }
  
  .logo-icon {
    font-size: 1.2rem;
  }
}
</style>