<script setup lang="ts">
import { RouterLink, RouterView, useRoute } from "vue-router";
import { ref, onMounted, onUnmounted } from "vue";

const route = useRoute();
const isMenuOpen = ref(false);
const activeDropdown = ref<string | null>(null);
const isScrolled = ref(false);

// 导航菜单数据 - 分类管理（根据文旅.md）
const navItems = [
  { path: "/", name: "首页" },
  {
    name: "景区信息",
    children: [
      { path: "/attraction-detail/1", name: "景点详细信息" },
      { path: "/crowd-status", name: "实时人流状态" }
    ]
  },
  {
    name: "游玩助手服务",
    children: [
      { path: "/ai-food-recognition", name: "AI美食识别" },
      { path: "/smart-itinerary", name: "智能定制行程" },
      { path: "/weather", name: "实时天气" },
      { path: "/nearby-facilities", name: "附近设施" },
      { path: "/cultural-events", name: "文化活动信息" }
    ]
  },
  {
    name: "热门景区推荐",
    children: [
      { path: "/attractions", name: "热门景点排行榜" },
      { path: "/attractions", name: "核心景区信息" }
    ]
  },
  {
    name: "用户反馈",
    children: [
      { path: "/feedback", name: "客服热线" },
      { path: "/feedback", name: "个人建议" },
      { path: "/feedback", name: "我要吐槽" }
    ]
  },
  {
    name: "游客社区",
    children: [
      { path: "/community", name: "发帖互动" },
      { path: "/ai-demo", name: "AI智能生成贴文" }
    ]
  },
  {
    name: "个人中心",
    children: [
      { path: "/attractions", name: "门票订单" },
      { path: "/smart-itinerary", name: "我的线路" },
      { path: "/community", name: "我的帖子" },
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
          <RouterLink to="/">西安文旅</RouterLink>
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
        <span class="breadcrumb-separator">/</span>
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
            <li><RouterLink to="/attractions">热门景点</RouterLink></li>
            <li><RouterLink to="/smart-itinerary">智能行程</RouterLink></li>
            <li><RouterLink to="/community">游客社区</RouterLink></li>
            <li><RouterLink to="/feedback">用户反馈</RouterLink></li>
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
/* 全局样式 */
.layout {
  min-height: 100vh;
  background: linear-gradient(135deg, #f7f3ed 0%, #f9f5ee 100%);
  color: #2c2416;
  font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
  display: flex;
  flex-direction: column;
}

/* 头部导航 */
.header {
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 50%, #8b5a2b 100%);
  color: #faf6ef;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  position: sticky;
  top: 0;
  z-index: 100;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  transform-style: preserve-3d;
  perspective: 1000px;
}

.header.scrolled {
  padding: 0.5rem 0;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 100%);
  backdrop-filter: blur(10px);
  transform: translateY(-5px);
}

.header.scrolled .logo a {
  font-size: 1.3rem;
  transition: font-size 0.3s ease;
}

.header.scrolled .nav-link,
.header.scrolled .nav-dropdown-toggle {
  padding: 0.4rem 0.8rem;
  font-size: 0.9rem;
  transition: all 0.3s ease;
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
  font-size: 1.5rem;
  font-weight: bold;
  letter-spacing: 0.1em;
}

.logo a {
  color: #faf6ef;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  transition: transform 0.3s ease;
}

.logo a:hover {
  transform: scale(1.05);
}

/* 桌面导航 */
.desktop-nav {
  display: flex;
  gap: 1rem;
  align-items: center;
}

.nav-link {
  color: #f5e6c8;
  text-decoration: none;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.95rem;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
}

.nav-link:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.nav-link.active {
  background: rgba(201, 162, 39, 0.8);
  color: #3d2914;
  font-weight: 600;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(201, 162, 39, 0.4);
}

/* 下拉菜单 */
.nav-dropdown {
  position: relative;
}

.nav-dropdown-toggle {
  color: #f5e6c8;
  background: transparent;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
}

.nav-dropdown-toggle:hover {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.dropdown-arrow {
  display: inline-block;
  width: 0;
  height: 0;
  border-left: 5px solid transparent;
  border-right: 5px solid transparent;
  border-top: 5px solid #f5e6c8;
  transition: transform 0.3s ease;
}

.dropdown-arrow.rotate {
  transform: rotate(180deg);
}

.nav-dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  margin-top: 0.5rem;
  background: rgba(61, 41, 20, 0.95);
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3);
  padding: 0.5rem 0;
  min-width: 180px;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(15px);
  border: 1px solid rgba(201, 162, 39, 0.3);
  z-index: 1000;
}

.nav-dropdown-menu.open {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

.nav-dropdown-item {
  display: block;
  color: #f5e6c8;
  text-decoration: none;
  padding: 0.75rem 1.5rem;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  position: relative;
}

.nav-dropdown-item:hover {
  background: rgba(201, 162, 39, 0.3);
  color: #fff;
  padding-left: 2rem;
}

.nav-dropdown-item.active {
  background: rgba(201, 162, 39, 0.6);
  color: #3d2914;
  font-weight: 600;
}

/* 移动端下拉菜单 */
.mobile-nav-dropdown {
  margin-bottom: 0.5rem;
}

.mobile-nav-dropdown-toggle {
  width: 100%;
  color: #f5e6c8;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  padding: 1rem;
  text-align: left;
  font-size: 1rem;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.mobile-nav-dropdown-toggle:hover {
  background: rgba(255, 255, 255, 0.15);
}

.mobile-nav-dropdown-menu {
  margin-left: 1rem;
  max-height: 0;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.mobile-nav-dropdown-menu.open {
  max-height: 300px;
}

.mobile-nav-dropdown-item {
  display: block;
  color: #f5e6c8;
  text-decoration: none;
  padding: 0.75rem 1rem;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  border-left: 3px solid transparent;
}

.mobile-nav-dropdown-item:hover {
  background: rgba(255, 255, 255, 0.1);
  padding-left: 1.5rem;
  border-left-color: #c9a227;
}

.mobile-nav-dropdown-item.active {
  background: rgba(201, 162, 39, 0.6);
  color: #3d2914;
  font-weight: 600;
  border-left-color: #c9a227;
}

/* 移动端菜单按钮 */
.menu-toggle {
  display: none;
  background: none;
  border: none;
  cursor: pointer;
  padding: 0.5rem;
  z-index: 101;
}

.menu-icon {
  display: block;
  width: 24px;
  height: 2px;
  background: #faf6ef;
  position: relative;
  transition: all 0.3s ease;
}

.menu-icon::before,
.menu-icon::after {
  content: '';
  position: absolute;
  width: 24px;
  height: 2px;
  background: #faf6ef;
  transition: all 0.3s ease;
}

.menu-icon::before {
  top: -8px;
}

.menu-icon::after {
  top: 8px;
}

.menu-toggle.active .menu-icon {
  background: transparent;
}

.menu-toggle.active .menu-icon::before {
  transform: rotate(45deg);
  top: 0;
}

.menu-toggle.active .menu-icon::after {
  transform: rotate(-45deg);
  top: 0;
}

/* 移动端导航 */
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
}

.mobile-nav.open {
  right: 0;
}

.mobile-nav-link {
  display: block;
  color: #f5e6c8;
  text-decoration: none;
  padding: 1rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.mobile-nav-link:hover {
  background: rgba(255, 255, 255, 0.1);
  padding-left: 1.5rem;
}

.mobile-nav-link.active {
  background: rgba(201, 162, 39, 0.8);
  color: #3d2914;
  font-weight: 600;
}

/* 面包屑导航 */
.breadcrumb {
  background: #fff;
  border-bottom: 1px solid #e5ddd0;
  padding: 0.5rem 0;
}

.breadcrumb-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 1.5rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.9rem;
}

.breadcrumb-item {
  color: #6b6358;
  text-decoration: none;
  transition: color 0.3s ease;
}

.breadcrumb-item:hover {
  color: #8b4513;
}

.breadcrumb-item.current {
  color: #8b4513;
  font-weight: 500;
}

.breadcrumb-separator {
  color: #c9a227;
}

/* 主内容区 */
.main {
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem 1.5rem;
  animation: fadeIn 0.5s ease;
}

/* 底部信息栏 */
.footer {
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 100%);
  color: #f5e6c8;
  padding: 2rem 0 1rem;
  margin-top: 2rem;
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
}

.footer-section p {
  margin-bottom: 0.5rem;
  line-height: 1.5;
}

.footer-section ul {
  list-style: none;
  padding: 0;
}

.footer-section ul li {
  margin-bottom: 0.5rem;
}

.footer-section ul li a {
  color: #f5e6c8;
  text-decoration: none;
  transition: color 0.3s ease;
}

.footer-section ul li a:hover {
  color: #c9a227;
  padding-left: 5px;
}

.footer-bottom {
  text-align: center;
  margin-top: 2rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  font-size: 0.9rem;
  opacity: 0.8;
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

/* 响应式设计 */
@media (max-width: 992px) {
  .header-container {
    padding: 0.75rem 1rem;
  }
  
  .logo {
    font-size: 1.3rem;
  }
  
  .desktop-nav {
    gap: 0.5rem;
  }
  
  .nav-link {
    padding: 0.4rem 0.8rem;
    font-size: 0.9rem;
  }
  
  .main {
    padding: 1.5rem 1rem;
  }
}

@media (max-width: 768px) {
  .menu-toggle {
    display: block;
  }
  
  .desktop-nav {
    display: none;
  }
  
  .breadcrumb-container {
    padding: 0 1rem;
  }
  
  .footer-container {
    padding: 0 1rem;
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .header-container {
    padding: 0.5rem;
  }
  
  .logo {
    font-size: 1.1rem;
  }
  
  .main {
    padding: 1rem 0.5rem;
  }
  
  .footer {
    padding: 1.5rem 0 0.5rem;
  }
}

/* 滚动时的导航栏效果 */
.header.scrolled {
  padding: 0.5rem 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}
</style>
