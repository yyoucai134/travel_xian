<!-- ProfileView.vue - 优化后 -->
<template>
  <div class="profile-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>个人主页</h1>
      <p>管理您的账号和内容</p>
    </div>

    <div class="profile-content">
      <!-- 左侧：用户信息卡片 -->
      <div class="profile-left">
        <div class="user-card">
          <div class="user-avatar">
            <span class="avatar-text">{{ user?.username?.charAt(0).toUpperCase() || 'U' }}</span>
            <span class="online-dot"></span>
          </div>
          <h2 class="user-name">{{ user?.username || '游客' }}</h2>
          <p class="user-role">普通会员</p>

          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-number">{{ postCount }}</span>
              <span class="stat-label">帖子</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-number">{{ collectionCount }}</span>
              <span class="stat-label">收藏</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-number">{{ itineraryCount }}</span>
              <span class="stat-label">行程</span>
            </div>
          </div>

          <div class="user-info">
            <div class="info-item">
              <span class="info-icon">👤</span>
              <div class="info-text">
                <span class="info-label">用户名</span>
                <span class="info-value">{{ user?.username || '未登录' }}</span>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon">📧</span>
              <div class="info-text">
                <span class="info-label">邮箱</span>
                <span class="info-value">{{ user?.email || '未绑定' }}</span>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon">📅</span>
              <div class="info-text">
                <span class="info-label">注册时间</span>
                <span class="info-value">{{ user?.createdAt ? formatDate(user.createdAt) : '未知' }}</span>
              </div>
            </div>
          </div>

          <button class="logout-btn" @click="logout">
            <span>🚪</span> 退出登录
          </button>
        </div>
      </div>

      <!-- 右侧：功能入口 -->
      <div class="profile-right">
        <div class="features-card">
          <div class="card-header">
            <span class="header-icon">✨</span>
            <h2>个人中心</h2>
          </div>

          <div class="features-grid">
            <RouterLink to="/my-posts" class="feature-link">
              <div class="feature-icon">📝</div>
              <div class="feature-info">
                <h3>我的帖子</h3>
                <p>查看和管理您发布的帖子</p>
              </div>
              <span class="feature-arrow">→</span>
            </RouterLink>

            <RouterLink to="/my-collections" class="feature-link">
              <div class="feature-icon">⭐</div>
              <div class="feature-info">
                <h3>我的收藏</h3>
                <p>查看和管理您收藏的内容</p>
              </div>
              <span class="feature-arrow">→</span>
            </RouterLink>

            <RouterLink to="/my-itineraries" class="feature-link">
              <div class="feature-icon">🗺️</div>
              <div class="feature-info">
                <h3>我的线路</h3>
                <p>查看和管理您的智能行程</p>
              </div>
              <span class="feature-arrow">→</span>
            </RouterLink>
          </div>
        </div>

        <!-- 最近动态 -->
        <div class="activity-card">
          <div class="card-header">
            <span class="header-icon">📢</span>
            <h2>最近动态</h2>
          </div>
          <div class="activity-list">
            <div class="activity-item" v-if="recentPosts.length > 0">
              <span class="activity-icon">📝</span>
              <span class="activity-text">发布了新帖子</span>
              <span class="activity-time">{{ recentPosts[0]?.createdAt ? formatRelativeTime(recentPosts[0].createdAt) : '' }}</span>
            </div>
            <div class="activity-item" v-else>
              <span class="activity-icon">✨</span>
              <span class="activity-text">暂无动态，快去发布帖子吧~</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter, RouterLink } from 'vue-router';
import { getUserInfo, getMyPosts, getMyCollections, getUserItineraries } from '../api/travel';

const router = useRouter();
const user = ref<any>(null);
const postCount = ref(0);
const collectionCount = ref(0);
const itineraryCount = ref(0);
const recentPosts = ref<any[]>([]);

const loadUserInfo = async () => {
  try {
    const response = await getUserInfo();
    user.value = response.data;
  } catch (error) {
    console.error('获取用户信息失败:', error);
    const username = localStorage.getItem('username');
    if (username) {
      user.value = { username };
    }
  }
};

const loadStats = async () => {
  try {
    const [postsRes, collectionsRes, itinerariesRes] = await Promise.all([
      getMyPosts().catch(() => ({ data: [] })),
      getMyCollections().catch(() => ({ data: [] })),
      getUserItineraries().catch(() => ({ data: [] }))
    ]);

    postCount.value = postsRes.data?.length || 0;
    collectionCount.value = collectionsRes.data?.length || 0;
    itineraryCount.value = itinerariesRes.data?.length || 0;

    if (postsRes.data && postsRes.data.length > 0) {
      recentPosts.value = postsRes.data.slice(0, 3);
    }
  } catch (error) {
    console.error('加载统计数据失败:', error);
  }
};

const logout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('username');
  router.push('/login');
};

const formatDate = (dateString: string) => {
  const date = new Date(dateString);
  return date.toLocaleDateString();
};

const formatRelativeTime = (dateString: string) => {
  const date = new Date(dateString);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const days = Math.floor(diff / (1000 * 60 * 60 * 24));

  if (days === 0) return '今天';
  if (days === 1) return '昨天';
  if (days < 7) return `${days}天前`;
  return formatDate(dateString);
};

onMounted(async () => {
  await loadUserInfo();
  await loadStats();
});
</script>

<style scoped>
.profile-container {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0.5rem 0;
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: 2rem;
}

.page-header h1 {
  font-size: 1.8rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
}

.page-header p {
  color: #888;
  font-size: 0.9rem;
}

/* 双栏布局 */
.profile-content {
  display: flex;
  gap: 1.5rem;
}

.profile-left {
  flex: 1;
  min-width: 280px;
}

.profile-right {
  flex: 2;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* 用户卡片 */
.user-card {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  padding: 1.8rem;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.user-avatar {
  position: relative;
  display: inline-block;
  margin-bottom: 1rem;
}

.avatar-text {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #d9b382 0%, #b45f2b 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
  font-weight: 600;
  color: white;
  box-shadow: 0 8px 20px rgba(180, 95, 43, 0.3);
}

.online-dot {
  position: absolute;
  bottom: 5px;
  right: 5px;
  width: 14px;
  height: 14px;
  background: #4caf50;
  border-radius: 50%;
  border: 2px solid white;
}

.user-name {
  font-size: 1.3rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 0.25rem 0;
}

.user-role {
  font-size: 0.8rem;
  color: #d9b382;
  margin-bottom: 1.5rem;
}

/* 统计数据 */
.user-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 1rem;
  padding: 1rem 0;
  margin-bottom: 1rem;
  border-top: 1px solid #f0ebe4;
  border-bottom: 1px solid #f0ebe4;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 1.3rem;
  font-weight: 700;
  color: #b45f2b;
}

.stat-label {
  font-size: 0.7rem;
  color: #aaa;
}

.stat-divider {
  width: 1px;
  height: 30px;
  background: #f0ebe4;
}

/* 用户信息 */
.user-info {
  text-align: left;
  margin-bottom: 1.5rem;
}

.info-item {
  display: flex;
  gap: 0.75rem;
  padding: 0.6rem 0;
  border-bottom: 1px solid #f5f0ea;
}

.info-item:last-child {
  border-bottom: none;
}

.info-icon {
  font-size: 1rem;
  flex-shrink: 0;
}

.info-text {
  flex: 1;
}

.info-label {
  display: block;
  font-size: 0.65rem;
  color: #aaa;
  margin-bottom: 0.15rem;
}

.info-value {
  font-size: 0.85rem;
  color: #4a4a4a;
}

/* 退出按钮 */
.logout-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  padding: 0.7rem;
  border-radius: 40px;
  font-size: 0.85rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  background: #ffebee;
  border-color: #e53e3e;
  color: #e53e3e;
}

/* 功能卡片 */
.features-card, .activity-card {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.header-icon {
  font-size: 1.2rem;
}

.card-header h2 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

/* 功能网格 */
.features-grid {
  padding: 0.5rem;
}

.feature-link {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #ffffff;
  border-radius: 20px;
  text-decoration: none;
  transition: all 0.2s ease;
  border: 1px solid transparent;
}

.feature-link:hover {
  background: #faf8f5;
  border-color: #f0ebe4;
  transform: translateX(4px);
}

.feature-icon {
  font-size: 1.8rem;
  flex-shrink: 0;
}

.feature-info {
  flex: 1;
}

.feature-info h3 {
  font-size: 0.95rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 0.2rem 0;
}

.feature-info p {
  font-size: 0.7rem;
  color: #aaa;
  margin: 0;
}

.feature-arrow {
  font-size: 1rem;
  color: #ccc;
  transition: transform 0.2s ease;
}

.feature-link:hover .feature-arrow {
  transform: translateX(4px);
  color: #b45f2b;
}

/* 动态列表 */
.activity-list {
  padding: 1rem 1.5rem;
}

.activity-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.6rem 0;
  border-bottom: 1px solid #f5f0ea;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-icon {
  font-size: 1rem;
}

.activity-text {
  flex: 1;
  font-size: 0.85rem;
  color: #666;
}

.activity-time {
  font-size: 0.7rem;
  color: #bbb;
}

/* 响应式 */
@media (max-width: 800px) {
  .profile-content {
    flex-direction: column;
  }

  .profile-left {
    min-width: auto;
  }

  .features-grid {
    padding: 0.5rem;
  }
}

@media (max-width: 768px) {
  .profile-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .user-card {
    padding: 1.2rem;
  }

  .avatar-text {
    width: 80px;
    height: 80px;
    font-size: 2rem;
  }

  .user-name {
    font-size: 1.1rem;
  }

  .stat-number {
    font-size: 1.1rem;
  }

  .card-header {
    padding: 0.8rem 1rem;
  }

  .features-grid, .activity-list {
    padding: 0.5rem;
  }

  .feature-link {
    padding: 0.8rem;
  }

  .feature-icon {
    font-size: 1.5rem;
  }
}
</style>