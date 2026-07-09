<!-- MyItinerariesView.vue - 优化后 -->
<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { getUserItineraries, getItineraryDetails, type Itinerary, type ItineraryDay } from '../api/travel';

const itineraries = ref<Itinerary[]>([]);
const selectedItinerary = ref<{ days: ItineraryDay[] } | null>(null);
const isLoading = ref(false);
const errorMessage = ref('');
const selectedId = ref<number | null>(null);

const loadItineraries = async () => {
  isLoading.value = true;
  errorMessage.value = '';

  try {
    const response = await getUserItineraries();
    if (response && response.data) {
      itineraries.value = response.data;
    } else {
      errorMessage.value = '获取行程列表失败';
    }
  } catch (error) {
    console.error('获取行程列表失败:', error);
    errorMessage.value = '获取行程列表失败，请先登录';
  } finally {
    isLoading.value = false;
  }
};

const viewItinerary = async (id: number) => {
  try {
    const response = await getItineraryDetails(id);
    if (response && response.data) {
      selectedItinerary.value = { days: response.data.days };
      selectedId.value = id;
    } else {
      errorMessage.value = '获取行程详情失败';
    }
  } catch (error) {
    console.error('获取行程详情失败:', error);
    errorMessage.value = '获取行程详情失败';
  }
};

const closeItinerary = () => {
  selectedItinerary.value = null;
  selectedId.value = null;
};

const getWeatherIcon = (weather: string): string => {
  if (weather.includes('晴')) return '☀️';
  if (weather.includes('多云')) return '⛅';
  if (weather.includes('阴')) return '☁️';
  if (weather.includes('雨')) return '🌧️';
  if (weather.includes('雪')) return '❄️';
  return '🌤️';
};

const getBudgetText = (budget: string) => {
  const map: Record<string, string> = {
    low: '经济型',
    medium: '舒适型',
    high: '豪华型'
  };
  return map[budget] || budget;
};

onMounted(() => {
  loadItineraries();
});
</script>

<template>
  <div class="my-itineraries-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>我的线路</h1>
      <p>查看您保存的智能行程</p>
    </div>

    <div class="content-layout">
      <!-- 左侧：行程列表 -->
      <div class="list-panel">
        <div class="panel-header">
          <span class="panel-icon">🗺️</span>
          <h2>行程列表</h2>
          <span class="list-count" v-if="itineraries.length > 0">
            {{ itineraries.length }}个行程
          </span>
        </div>

        <!-- 加载状态 -->
        <div v-if="isLoading" class="loading-state">
          <div class="mini-spinner"></div>
          <p>加载中...</p>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="errorMessage" class="error-state">
          <span class="error-icon">⚠️</span>
          <p>{{ errorMessage }}</p>
        </div>

        <!-- 空状态 -->
        <div v-else-if="itineraries.length === 0" class="empty-state">
          <div class="empty-icon">🗺️</div>
          <p>您还没有保存任何行程</p>
          <p class="empty-hint">前往智能行程页面生成并保存行程</p>
          <RouterLink to="/smart-itinerary" class="create-btn">
            <span>✨</span> 创建行程
          </RouterLink>
        </div>

        <!-- 行程卡片列表 -->
        <div v-else class="itinerary-list">
          <div
              v-for="itinerary in itineraries"
              :key="itinerary.id"
              class="itinerary-card"
              :class="{ active: selectedId === itinerary.id }"
              @click="viewItinerary(itinerary.id)"
          >
            <div class="card-header">
              <h3>{{ itinerary.name }}</h3>
              <span class="days-badge">{{ itinerary.days }}天</span>
            </div>

            <div class="card-info">
              <div class="info-tag">
                <span>👥</span> {{ itinerary.people }}人
              </div>
              <div class="info-tag">
                <span>💰</span> {{ getBudgetText(itinerary.budget) }}
              </div>
              <div class="info-tag">
                <span>📅</span> {{ new Date(itinerary.startDate).toLocaleDateString() }}
              </div>
              <div class="info-tag interest">
                <span>🎯</span> {{ itinerary.interests }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：行程详情 -->
      <div class="detail-panel" v-if="selectedItinerary">
        <div class="detail-header">
          <div class="header-left">
            <span class="header-icon">📋</span>
            <h2>行程详情</h2>
          </div>
          <button class="close-btn" @click="closeItinerary">✕</button>
        </div>

        <div class="itinerary-days">
          <div v-for="day in selectedItinerary.days" :key="day.day" class="day-card">
            <div class="day-header">
              <div class="day-title">
                <span class="day-number">第 {{ day.day }} 天</span>
              </div>
              <div class="weather-badge">
                <span class="weather-icon">{{ getWeatherIcon(day.weather) }}</span>
                <span class="weather-text">{{ day.weather }}</span>
              </div>
            </div>

            <div class="activities-list">
              <div v-for="(activity, index) in day.activities" :key="index" class="activity-item">
                <div class="activity-time">
                  <span class="time-dot"></span>
                  {{ activity.time }}
                </div>
                <div class="activity-content">
                  <h4>{{ activity.activity }}</h4>
                  <p>{{ activity.description }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 未选择行程时的占位 -->
      <div v-else-if="itineraries.length > 0" class="detail-panel placeholder">
        <div class="placeholder-content">
          <div class="placeholder-icon">🗺️</div>
          <p>点击左侧行程查看详情</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.my-itineraries-container {
  max-width: 1200px;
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
.content-layout {
  display: flex;
  gap: 1.5rem;
}

/* 左侧面板 */
.list-panel {
  flex: 1;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.panel-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.panel-icon {
  font-size: 1.2rem;
}

.panel-header h2 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
  flex: 1;
}

.list-count {
  font-size: 0.7rem;
  color: #d9b382;
  background: rgba(217, 179, 130, 0.1);
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
}

/* 行程列表 */
.itinerary-list {
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-height: 600px;
  overflow-y: auto;
}

.itinerary-card {
  background: #ffffff;
  border: 1px solid #f0ebe4;
  border-radius: 20px;
  padding: 1rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.itinerary-card:hover {
  border-color: #e0d8d0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transform: translateX(4px);
}

.itinerary-card.active {
  border-color: #d9b382;
  background: #faf8f5;
  box-shadow: 0 2px 8px rgba(217, 179, 130, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.card-header h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.days-badge {
  background: #b45f2b;
  color: white;
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
  font-size: 0.7rem;
  font-weight: 500;
}

.card-info {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.info-tag {
  font-size: 0.7rem;
  color: #888;
  background: #faf8f5;
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
}

.info-tag.interest {
  background: rgba(217, 179, 130, 0.1);
  color: #b45f2b;
}

/* 右侧面板 */
.detail-panel {
  flex: 1.5;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  display: flex;
  flex-direction: column;
}

.detail-panel.placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-content {
  text-align: center;
}

.placeholder-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.placeholder-content p {
  color: #aaa;
  font-size: 0.9rem;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.header-icon {
  font-size: 1.2rem;
}

.detail-header h2 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.2rem;
  color: #aaa;
  cursor: pointer;
  padding: 0.3rem;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: #f0ebe4;
  color: #b45f2b;
}

/* 行程详情 */
.itinerary-days {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.day-card {
  background: #faf8f5;
  border-radius: 20px;
  overflow: hidden;
}

.day-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.2rem;
  background: #f5f0ea;
  border-bottom: 1px solid #f0ebe4;
}

.day-title {
  display: flex;
  align-items: baseline;
  gap: 0.5rem;
}

.day-number {
  font-size: 1rem;
  font-weight: 600;
  color: #b45f2b;
}

.weather-badge {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  background: white;
  padding: 0.25rem 0.75rem;
  border-radius: 40px;
  font-size: 0.75rem;
  color: #888;
}

.weather-icon {
  font-size: 0.85rem;
}

.activities-list {
  padding: 0.8rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.activity-item {
  display: flex;
  gap: 1rem;
  padding: 0.8rem;
  background: white;
  border-radius: 16px;
  transition: all 0.2s ease;
}

.activity-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transform: translateX(4px);
}

.activity-time {
  min-width: 70px;
  font-size: 0.8rem;
  font-weight: 500;
  color: #b45f2b;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.time-dot {
  width: 6px;
  height: 6px;
  background: #d9b382;
  border-radius: 50%;
  display: inline-block;
}

.activity-content {
  flex: 1;
}

.activity-content h4 {
  font-size: 0.85rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 0.25rem 0;
}

.activity-content p {
  font-size: 0.75rem;
  color: #888;
  line-height: 1.4;
  margin: 0;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 2rem;
}

.mini-spinner {
  width: 32px;
  height: 32px;
  border: 2px solid #f0ebe4;
  border-top-color: #d9b382;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 0.5rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #999;
  font-size: 0.8rem;
}

/* 错误状态 */
.error-state {
  text-align: center;
  padding: 2rem;
  color: #e53e3e;
  font-size: 0.85rem;
}

.error-icon {
  font-size: 2rem;
  display: block;
  margin-bottom: 0.5rem;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 2rem;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 0.5rem;
  opacity: 0.5;
}

.empty-state p {
  color: #999;
  margin: 0.25rem 0;
}

.empty-hint {
  font-size: 0.8rem;
  color: #bbb;
  margin-bottom: 1rem;
}

.create-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: #b45f2b;
  color: white;
  text-decoration: none;
  padding: 0.6rem 1.2rem;
  border-radius: 40px;
  font-size: 0.85rem;
  transition: all 0.2s ease;
}

.create-btn:hover {
  background: #9a4e22;
  transform: translateY(-2px);
}

/* 滚动条 */
.itinerary-list::-webkit-scrollbar,
.itinerary-days::-webkit-scrollbar {
  width: 5px;
}

.itinerary-list::-webkit-scrollbar-track,
.itinerary-days::-webkit-scrollbar-track {
  background: #f0ebe4;
  border-radius: 10px;
}

.itinerary-list::-webkit-scrollbar-thumb,
.itinerary-days::-webkit-scrollbar-thumb {
  background: #d9b382;
  border-radius: 10px;
}

/* 响应式 */
@media (max-width: 800px) {
  .content-layout {
    flex-direction: column;
  }

  .detail-panel {
    min-height: 400px;
  }
}

@media (max-width: 768px) {
  .my-itineraries-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .panel-header, .detail-header {
    padding: 0.8rem 1rem;
  }

  .itinerary-list {
    padding: 0.75rem;
    max-height: 400px;
  }

  .itinerary-days {
    padding: 1rem;
  }

  .activity-item {
    flex-direction: column;
    gap: 0.5rem;
  }

  .activity-time {
    min-width: auto;
  }
}
</style>