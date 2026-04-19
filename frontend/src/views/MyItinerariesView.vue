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
    console.log('开始获取行程详情，ID:', id);
    const response = await getItineraryDetails(id);
    console.log('获取行程详情响应:', response);
    if (response && response.data) {
      console.log('行程详情数据:', response.data);
      selectedItinerary.value = { days: response.data.days };
      selectedId.value = id;
    } else {
      console.error('获取行程详情失败: 响应数据不完整');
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

// 根据天气信息返回对应的天气图标
const getWeatherIcon = (weather: string): string => {
  if (weather.includes('晴')) {
    return '☀️';
  } else if (weather.includes('多云')) {
    return '⛅';
  } else if (weather.includes('阴')) {
    return '☁️';
  } else if (weather.includes('雨')) {
    return '🌧️';
  } else if (weather.includes('雪')) {
    return '❄️';
  } else {
    return '🌤️';
  }
};

onMounted(() => {
  loadItineraries();
});
</script>

<template>
  <div class="my-itineraries">
    <h2>我的线路</h2>
    <p class="subtitle">查看您保存的智能行程</p>
    
    <div class="content-container">
      <div class="itinerary-list">
        <h3>行程列表</h3>
        
        <div v-if="isLoading" class="loading">
          加载中...
        </div>
        
        <div v-else-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        
        <div v-else-if="itineraries.length === 0" class="empty-state">
          <div class="empty-icon">🗺️</div>
          <p>您还没有保存任何行程</p>
          <p class="empty-hint">前往智能行程页面生成并保存行程</p>
        </div>
        
        <div v-else class="itinerary-cards">
          <div 
            v-for="itinerary in itineraries" 
            :key="itinerary.id" 
            class="itinerary-card"
            :class="{ 'active': selectedId === itinerary.id }"
          >
            <div class="card-header">
              <h4>{{ itinerary.name }}</h4>
              <span class="days">{{ itinerary.days }}天</span>
            </div>
            <div class="card-info">
              <div class="info-item">
                <span class="label">人数：</span>
                <span class="value">{{ itinerary.people }}人</span>
              </div>
              <div class="info-item">
                <span class="label">预算：</span>
                <span class="value">{{ 
                  itinerary.budget === 'low' ? '经济型' : 
                  itinerary.budget === 'medium' ? '舒适型' : '豪华型' 
                }}</span>
              </div>
              <div class="info-item">
                <span class="label">开始日期：</span>
                <span class="value">{{ new Date(itinerary.startDate).toLocaleDateString() }}</span>
              </div>
              <div class="info-item">
                <span class="label">兴趣：</span>
                <span class="value">{{ itinerary.interests }}</span>
              </div>
            </div>
            <div class="card-actions">
              <button class="view-btn" @click="viewItinerary(itinerary.id)">
                查看详情
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <div v-if="selectedItinerary" class="itinerary-detail">
        <div class="detail-header">
          <h3>行程详情</h3>
          <button class="close-btn" @click="closeItinerary">
            ×
          </button>
        </div>
        
        <div class="itinerary-days">
          <div v-for="day in selectedItinerary.days" :key="day.day" class="day-itinerary">
            <div class="day-header">
              <h4>第 {{ day.day }} 天</h4>
              <div class="weather-info">
                <span class="weather-icon">{{ getWeatherIcon(day.weather) }}</span>
                <span class="weather-text">{{ day.weather }}</span>
              </div>
            </div>
            <div class="activities">
              <div v-for="(activity, index) in day.activities" :key="index" class="activity-item" :class="{ 'activity-item-even': index % 2 === 1 }">
                <div class="activity-time">{{ activity.time }}</div>
                <div class="activity-content">
                  <h5>{{ activity.activity }}</h5>
                  <p>{{ activity.description }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.my-itineraries {
  max-width: 1000px;
  margin: 0 auto;
  padding: 2rem 1rem;
}

.my-itineraries h2 {
  text-align: center;
  color: #3d2914;
  font-size: 2rem;
  margin-bottom: 0.5rem;
  font-weight: 700;
}

.subtitle {
  text-align: center;
  color: #666;
  margin-bottom: 3rem;
  font-size: 1.1rem;
}

.content-container {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
}

.itinerary-list {
  flex: 1;
  min-width: 300px;
  background: white;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.itinerary-detail {
  flex: 2;
  min-width: 400px;
  background: white;
  border-radius: 12px;
  padding: 2rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.itinerary-list h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1.5rem;
  font-size: 1.3rem;
  font-weight: 600;
  border-bottom: 3px solid #e8e0d5;
  padding-bottom: 0.75rem;
}

.itinerary-detail h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1.5rem;
  font-size: 1.3rem;
  font-weight: 600;
}

.loading {
  text-align: center;
  padding: 2rem;
  color: #666;
}

.error-message {
  margin: 1rem 0;
  padding: 1rem;
  background: #ffebee;
  color: #c62828;
  border-radius: 4px;
  font-size: 0.875rem;
  text-align: center;
}

.empty-state {
  text-align: center;
  padding: 3rem 1rem;
  color: #666;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.empty-hint {
  color: #999;
  font-size: 0.9rem;
  margin-top: 0.5rem;
}

.itinerary-cards {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.itinerary-card {
  padding: 1.5rem;
  background: #f8f5f2;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.itinerary-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
  border-color: #3d2914;
}

.itinerary-card.active {
  border-color: #3d2914;
  background: #f0ebe3;
  box-shadow: 0 4px 12px rgba(61, 41, 20, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.card-header h4 {
  margin: 0;
  color: #3d2914;
  font-size: 1.1rem;
  font-weight: 600;
}

.card-header .days {
  background: #3d2914;
  color: white;
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 500;
}

.card-info {
  margin-bottom: 1rem;
}

.info-item {
  display: flex;
  margin-bottom: 0.5rem;
  font-size: 0.875rem;
}

.info-item .label {
  font-weight: 500;
  color: #666;
  min-width: 70px;
}

.info-item .value {
  color: #333;
  flex: 1;
}

.card-actions {
  text-align: right;
}

.view-btn {
  padding: 0.5rem 1.25rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.875rem;
  font-weight: 500;
  transition: all 0.3s ease;
}

.view-btn:hover {
  background: #6b4423;
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(61, 41, 20, 0.2);
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #e8e0d5;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: #f0f0f0;
  color: #333;
}

/* 行程详情样式 */
.itinerary-days {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.day-itinerary {
  padding: 1.5rem;
  background: #f8f5f2;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.day-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 0.75rem;
  border-bottom: 2px solid #e8e0d5;
}

.day-header h4 {
  color: #3d2914;
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
}

.weather-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 20px;
  font-size: 0.875rem;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.weather-icon {
  font-size: 1.25rem;
}

.weather-text {
  color: #555;
  font-weight: 500;
}

.activities {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.activity-item {
  display: flex;
  gap: 1.25rem;
  padding: 1.25rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.activity-item:hover {
  box-shadow: 0 3px 8px rgba(0, 0, 0, 0.1);
  transform: translateX(5px);
}

.activity-item-even {
  background: #fefcf9;
}

.activity-time {
  min-width: 120px;
  font-weight: 600;
  color: #3d2914;
  padding-top: 0.25rem;
}

.activity-content {
  flex: 1;
}

.activity-content h5 {
  margin-top: 0;
  margin-bottom: 0.5rem;
  color: #333;
  font-size: 1.05rem;
  font-weight: 600;
}

.activity-content p {
  margin: 0;
  color: #666;
  font-size: 0.875rem;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .content-container {
    flex-direction: column;
  }
  
  .itinerary-list,
  .itinerary-detail {
    min-width: 100%;
  }
  
  .activity-item {
    flex-direction: column;
  }
  
  .activity-time {
    min-width: unset;
    margin-bottom: 0.5rem;
  }
}
</style>
