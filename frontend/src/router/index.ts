// router/index.ts - 修复版
import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import HomeView from "../views/HomeView.vue";
import AttractionsView from "../views/AttractionsView.vue";
import HotAttractionsView from "../views/HotAttractionsView.vue";
import AiDemoView from "../views/AiDemoView.vue";
import AttractionDetailView from "../views/AttractionDetailView.vue";
import CrowdStatusView from "../views/CrowdStatusView.vue";
import SmartItineraryView from "../views/SmartItineraryView.vue";
import WeatherView from "../views/WeatherView.vue";
import FacilityView from "../views/FacilityView.vue";
import FeedbackView from "../views/FeedbackView.vue";
import HotlineView from "../views/HotlineView.vue";
import CommunityView from "../views/CommunityView.vue";
import MuseumReservationView from "../views/MuseumReservationView.vue";
import MuseumDetailView from "../views/MuseumDetailView.vue";
import LoginView from "../views/LoginView.vue";
import RegisterView from "../views/RegisterView.vue";

const routes: RouteRecordRaw[] = [
  { path: "/", name: "home", component: HomeView, meta: { requiresAuth: true } },
  { path: "/login", name: "login", component: LoginView, meta: { requiresAuth: false } },
  { path: "/register", name: "register", component: RegisterView, meta: { requiresAuth: false } },
  { path: "/profile", name: "profile", component: () => import('../views/ProfileView.vue'), meta: { requiresAuth: true } },
  { path: "/my-posts", name: "my-posts", component: () => import('../views/MyPostsView.vue'), meta: { requiresAuth: true } },
  { path: "/my-collections", name: "my-collections", component: () => import('../views/MyCollectionsView.vue'), meta: { requiresAuth: true } },
  { path: "/my-itineraries", name: "my-itineraries", component: () => import('../views/MyItinerariesView.vue'), meta: { requiresAuth: true } },
  { path: "/attractions", name: "attractions", component: AttractionsView, meta: { requiresAuth: true } },
  { path: "/hot-attractions", name: "hot-attractions", component: HotAttractionsView, meta: { requiresAuth: true } },
  { path: "/attraction-detail/:id", name: "attraction-detail", component: AttractionDetailView, meta: { requiresAuth: true } },
  { path: "/crowd-status", name: "crowd-status", component: CrowdStatusView, meta: { requiresAuth: true } },
  { path: "/ai-demo", name: "ai-demo", component: AiDemoView, meta: { requiresAuth: true } },
  { path: "/smart-itinerary", name: "smart-itinerary", component: SmartItineraryView, meta: { requiresAuth: true } },
  { path: "/weather", name: "weather", component: WeatherView, meta: { requiresAuth: true } },
  { path: "/nearby-facilities", name: "nearby-facilities", component: FacilityView, meta: { requiresAuth: true } },
  { path: "/feedback", name: "feedback", component: FeedbackView, meta: { requiresAuth: true } },
  { path: "/hotline", name: "hotline", component: HotlineView, meta: { requiresAuth: true } },
  { path: "/community", name: "community", component: CommunityView, meta: { requiresAuth: true } },
  { path: "/museum-reservation", name: "museum-reservation", component: MuseumReservationView, meta: { requiresAuth: true } },
  { path: "/museum-reservation/:id", name: "museum-detail", component: MuseumDetailView, meta: { requiresAuth: true } },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  // 添加滚动行为配置 - 解决跳转后停留在底部的问题
  scrollBehavior(to, _from, savedPosition) {
    // 使用下划线前缀表示未使用的参数，消除 ESLint 警告
    // 如果有保存的位置（浏览器前进/后退），则恢复到该位置
    if (savedPosition) {
      return savedPosition
    }

    // 如果有锚点（例如 #section），则滚动到锚点位置
    if (to.hash) {
      return {
        el: to.hash,
        behavior: 'smooth',
        top: 80 // 考虑固定导航栏的高度偏移
      }
    }

    // 默认滚动到页面顶部，使用平滑滚动
    return { top: 0, behavior: 'smooth' }
  }
});

// 路由守卫
router.beforeEach((to, _from, next) => {
  // 使用下划线前缀表示未使用的参数
  // 检查是否需要登录
  if (to.meta.requiresAuth !== false) {
    // 检查是否已登录
    const token = localStorage.getItem('token');
    if (!token) {
      // 未登录，重定向到登录页
      next({ path: '/login', query: { redirect: to.fullPath } });
    } else {
      // 已登录，继续访问
      next();
    }
  } else {
    // 不需要登录，直接访问
    next();
  }
});

// 添加路由后置守卫，确保每次路由切换后都滚动到顶部
router.afterEach(() => {
  // 双重保险：确保滚动到顶部
  setTimeout(() => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, 50);
});

export default router;