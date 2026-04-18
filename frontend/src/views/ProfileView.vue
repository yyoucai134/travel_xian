<template>
  <div class="profile-container">
    <h1>个人主页</h1>
    <div class="profile-content">
      <!-- 左侧：用户基本信息 -->
      <div class="profile-left">
        <div class="profile-card">
          <div class="profile-header">
            <div class="avatar">
              {{ user?.username?.charAt(0).toUpperCase() }}
            </div>
            <h2>{{ user?.username }}</h2>
          </div>
          <div class="profile-info">
            <div class="info-item">
              <span class="label">用户名：</span>
              <span class="value">{{ user?.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱：</span>
              <span class="value">{{ user?.email }}</span>
            </div>
          </div>
          <button type="button" @click="logout" class="logout-btn">退出登录</button>
        </div>
      </div>

      <!-- 右侧：个人中心功能入口 -->
      <div class="profile-right">
        <div class="profile-section">
          <h2>个人中心</h2>
          <div class="feature-grid">
            <div class="feature-item">
              <RouterLink to="/ticket-orders" class="feature-link">
                <div class="feature-icon">🎫</div>
                <h3>门票订单</h3>
                <p>查看和管理您的门票订单</p>
              </RouterLink>
            </div>
            <div class="feature-item">
              <RouterLink to="/my-itineraries" class="feature-link">
                <div class="feature-icon">🗺️</div>
                <h3>我的线路</h3>
                <p>查看和管理您的旅游线路</p>
              </RouterLink>
            </div>
            <div class="feature-item">
              <RouterLink to="/my-posts" class="feature-link">
                <div class="feature-icon">📝</div>
                <h3>我的帖子</h3>
                <p>查看和管理您发布的帖子</p>
              </RouterLink>
            </div>
            <div class="feature-item">
              <RouterLink to="/my-collections" class="feature-link">
                <div class="feature-icon">❤️</div>
                <h3>我的收藏</h3>
                <p>查看和管理您收藏的内容</p>
              </RouterLink>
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
import { getUserInfo } from '../api/travel';

const router = useRouter();
const user = ref<any>(null);

const loadUserInfo = async () => {
  try {
    const response = await getUserInfo();
    user.value = response.data;
  } catch (error) {
    alert('获取用户信息失败，显示本地存储的用户名');
    console.error('获取用户信息失败:', error);
    // 从本地存储获取用户名作为备用
    const username = localStorage.getItem('username');
    if (username) {
      user.value = { username };
    }
  }
};

const logout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  alert('退出登录成功');
  router.push('/login');
};

onMounted(async () => {
  await loadUserInfo();
});
</script>

<style scoped>
.profile-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.profile-content {
  display: flex;
  gap: 30px;
  margin-top: 30px;
}

.profile-left {
  flex: 1;
  min-width: 300px;
}

.profile-right {
  flex: 2;
  min-width: 500px;
}

.profile-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
  text-align: center;
}

.profile-header {
  margin-bottom: 30px;
}

.avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: #409EFF;
  color: #fff;
  font-size: 48px;
  line-height: 100px;
  margin: 0 auto 20px;
}

.profile-info {
  text-align: left;
  margin-bottom: 30px;
}

.info-item {
  margin-bottom: 15px;
  font-size: 16px;
}

.label {
  font-weight: bold;
  margin-right: 10px;
  color: #606266;
}

.value {
  color: #303133;
}

.logout-btn {
  margin-top: 20px;
  background: #3d2914;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
}

.logout-btn:hover {
  background: #6b4423;
}

.profile-section {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
  margin-bottom: 30px;
}

.profile-section h2 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #303133;
  font-size: 20px;
}

.post-list, .feedback-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.post-item, .feedback-item {
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  transition: all 0.3s;
}

.post-item:hover, .feedback-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.post-item h3, .feedback-item h3 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #303133;
  font-size: 16px;
}

.post-item p, .feedback-item p {
  margin-bottom: 15px;
  color: #606266;
  line-height: 1.5;
}

.post-meta, .feedback-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #909399;
}

.delete-btn {
  background: #f56c6c;
  color: white;
  border: none;
  padding: 5px 10px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: background 0.2s;
}

.delete-btn:hover {
  background: #f78989;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
  background: #f5f7fa;
  border-radius: 4px;
}

/* 个人中心功能入口样式 */
.feature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.feature-item {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
}

.feature-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #409EFF;
}

.feature-link {
  display: block;
  text-decoration: none;
  color: #303133;
  transition: color 0.3s ease;
}

.feature-link:hover {
  color: #409EFF;
}

.feature-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.feature-item h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.feature-item p {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
}
</style>
