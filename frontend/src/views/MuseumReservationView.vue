<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getMuseums, type Museum } from '../api/travel';

const router = useRouter();
const museums = ref<Museum[]>([]);
const loading = ref(true);

onMounted(async () => {
  try {
    const response = await getMuseums();
    museums.value = response.data || [];
  } catch (error) {
    console.error('获取博物馆列表失败:', error);
  } finally {
    loading.value = false;
  }
});

const goToReservation = (museumId: number) => {
  router.push(`/museum-reservation/${museumId}`);
};
</script>

<template>
  <div class="museum-reservation">
    <div class="hero-section">
      <div class="hero-content">
        <h1>文博预约</h1>
        <p>探索西安历史，预约博物馆之旅</p>
      </div>
    </div>

    <div class="container">
      <div v-if="loading" class="loading">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else class="museum-grid">
        <div v-for="museum in museums" :key="museum.id" class="museum-card">
          <div class="museum-image">
            <div class="museum-image-placeholder">
              <span class="museum-icon">🏛️</span>
            </div>
          </div>
          <div class="museum-info">
            <h2 class="museum-name">{{ museum.name }}</h2>
            <p class="museum-description">{{ museum.description }}</p>
            <div class="museum-details">
              <div class="detail-item">
                <span class="detail-icon">📍</span>
                <span class="detail-text">{{ museum.address }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-icon">🕐</span>
                <span class="detail-text">{{ museum.openingHours }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-icon">💰</span>
                <span class="detail-text">{{ museum.ticketPrice || '免费' }}</span>
              </div>
            </div>
            <button class="reserve-btn" @click="goToReservation(museum.id)">
              立即预约
            </button>
          </div>
        </div>
      </div>

      <div v-if="museums.length === 0 && !loading" class="empty-state">
        <p>暂无博物馆信息</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.museum-reservation {
  min-height: 100vh;
  background: linear-gradient(135deg, #f7f3ed 0%, #f9f5ee 100%);
  color: #2c2416;
  font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
}

.hero-section {
  background: linear-gradient(135deg, #a81c00 0%, #c44536 50%, #a81c00 100%);
  color: white;
  padding: 60px 20px;
  text-align: center;
  margin-bottom: 40px;
  border-radius: 0 0 20px 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: fadeIn 1s ease-in-out;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
  background-size: 30px 30px;
  background-position: center center;
}

.hero-content h1 {
  font-size: 2.5rem;
  margin-bottom: 10px;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  font-family: '禹卫书法行书', '汉仪润圆', 'PingFang SC', sans-serif;
}

.hero-content p {
  font-size: 1.2rem;
  opacity: 0.9;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #a81c00;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.museum-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 30px;
  margin-top: 20px;
}

.museum-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.museum-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.museum-image {
  height: 200px;
  background: linear-gradient(135deg, #e8e4dc 0%, #d4cfc4 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.museum-image-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.museum-icon {
  font-size: 4rem;
  opacity: 0.6;
}

.museum-info {
  padding: 24px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.museum-name {
  font-size: 1.5rem;
  font-weight: 700;
  color: #a81c00;
  margin-bottom: 12px;
  font-family: '禹卫书法行书', '汉仪润圆', 'PingFang SC', sans-serif;
}

.museum-description {
  color: #6b6358;
  line-height: 1.6;
  margin-bottom: 20px;
  flex: 1;
}

.museum-details {
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  color: #5a5247;
}

.detail-icon {
  font-size: 1.1rem;
  width: 24px;
  text-align: center;
}

.detail-text {
  font-size: 0.95rem;
  line-height: 1.5;
}

.reserve-btn {
  width: 100%;
  padding: 14px 24px;
  background: linear-gradient(135deg, #a81c00 0%, #c44536 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(168, 28, 0, 0.3);
}

.reserve-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(168, 28, 0, 0.4);
}

.reserve-btn:active {
  transform: translateY(0);
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #6b6358;
  font-size: 1.1rem;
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
  .hero-content h1 {
    font-size: 2rem;
  }

  .hero-content p {
    font-size: 1rem;
  }

  .museum-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .container {
    padding: 0 15px 30px;
  }
}
</style>
