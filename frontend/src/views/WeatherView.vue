<!-- WeatherView.vue - 优化后 -->
<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { getFullWeather } from '../api/travel';

// 天气数据
const weatherData = ref({
  current: {
    date: '',
    temperature: 0,
    weather: '',
    wind: '',
    humidity: '',
    icon: 'sunny'
  },
  forecast: [
    { date: '', temperature: '', weather: '', icon: 'sunny' },
    { date: '', temperature: '', weather: '', icon: 'sunny' },
    { date: '', temperature: '', weather: '', icon: 'sunny' }
  ]
});

const loading = ref(true);
const error = ref('');

// 获取天气图标
const getWeatherIcon = (weather: string) => {
  if (weather.includes('晴')) return '☀️';
  if (weather.includes('多云')) return '⛅';
  if (weather.includes('阴')) return '☁️';
  if (weather.includes('雨')) return '🌧️';
  if (weather.includes('雪')) return '❄️';
  if (weather.includes('雾') || weather.includes('霾')) return '🌫️';
  return '🌤️';
};

// 获取天气背景渐变色
const getWeatherGradient = (weather: string) => {
  if (weather.includes('晴')) return 'linear-gradient(135deg, #f5a623 0%, #f7d794 100%)';
  if (weather.includes('多云')) return 'linear-gradient(135deg, #a0a0a0 0%, #d0d0d0 100%)';
  if (weather.includes('阴')) return 'linear-gradient(135deg, #7a8a8a 0%, #a0b0b0 100%)';
  if (weather.includes('雨')) return 'linear-gradient(135deg, #4a6a7a 0%, #6a8a9a 100%)';
  return 'linear-gradient(135deg, #d9b382 0%, #b45f2b 100%)';
};

// 格式化日期
const formatDate = (dateStr: string) => {
  const date = new Date(dateStr);
  const month = date.getMonth() + 1;
  const day = date.getDate();
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
  const weekday = weekdays[date.getDay()];
  return `${month}月${day}日 ${weekday}`;
};

// 加载天气数据
const loadWeatherData = async () => {
  loading.value = true;
  error.value = '';

  try {
    const result = await getFullWeather('610100');

    if (result.code === 0) {
      const data = result.data;

      if (data.forecasts && data.forecasts.length > 0) {
        const forecastData = data.forecasts[0];
        if (forecastData.casts && forecastData.casts.length > 0) {
          const todayCast = forecastData.casts[0];
          weatherData.value.current = {
            date: todayCast.date,
            temperature: parseInt(todayCast.daytemp),
            weather: todayCast.dayweather,
            wind: `${todayCast.daywind}风 ${todayCast.daypower}级`,
            humidity: '50%',
            icon: todayCast.dayweather
          };
        }
      }

      if (data.forecasts && data.forecasts.length > 0) {
        const forecastData = data.forecasts[0];
        if (forecastData.casts && forecastData.casts.length > 0) {
          const casts = forecastData.casts.slice(1, 4);
          weatherData.value.forecast = casts.map((cast: any) => ({
            date: cast.date,
            temperature: `${cast.nighttemp}°C-${cast.daytemp}°C`,
            weather: cast.dayweather,
            icon: cast.dayweather
          }));
        }
      }
    } else {
      error.value = `获取天气数据失败: ${result.message}`;
    }
  } catch (err: any) {
    error.value = '获取天气数据失败，请检查网络连接';
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadWeatherData();
});
</script>

<template>
  <div class="weather-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>实时天气</h1>
      <p>西安当日及未来三日天气情况</p>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>正在获取天气数据...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-state">
      <div class="error-icon">🌧️</div>
      <p>{{ error }}</p>
      <button class="retry-btn" @click="loadWeatherData">重新加载</button>
    </div>

    <!-- 天气数据 -->
    <div v-else class="weather-content">
      <!-- 今日天气卡片 -->
      <div class="current-card" :style="{ background: getWeatherGradient(weatherData.current.weather) }">
        <div class="current-header">
          <span class="current-label">今日天气</span>
          <span class="current-date">{{ formatDate(weatherData.current.date) }}</span>
        </div>

        <div class="current-main">
          <div class="temp-section">
            <div class="temperature">{{ weatherData.current.temperature }}°C</div>
            <div class="weather-desc">{{ weatherData.current.weather }}</div>
          </div>
          <div class="weather-icon-large">
            {{ getWeatherIcon(weatherData.current.weather) }}
          </div>
        </div>

        <div class="current-details">
          <div class="detail-item">
            <span class="detail-icon">💨</span>
            <span class="detail-label">风力</span>
            <span class="detail-value">{{ weatherData.current.wind }}</span>
          </div>
          <div class="detail-divider"></div>
          <div class="detail-item">
            <span class="detail-icon">💧</span>
            <span class="detail-label">湿度</span>
            <span class="detail-value">{{ weatherData.current.humidity }}</span>
          </div>
        </div>
      </div>

      <!-- 未来三日预报 -->
      <div class="forecast-section">
        <div class="section-header">
          <span class="section-icon">📅</span>
          <h3>未来三日预报</h3>
        </div>

        <div class="forecast-grid">
          <div v-for="(day, index) in weatherData.forecast" :key="index" class="forecast-card">
            <div class="forecast-date">{{ formatDate(day.date) }}</div>
            <div class="forecast-icon">{{ getWeatherIcon(day.weather) }}</div>
            <div class="forecast-temp">{{ day.temperature }}</div>
            <div class="forecast-weather">{{ day.weather }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.weather-container {
  max-width: 900px;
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

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 3rem 2rem;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid #f0ebe4;
  border-top-color: #d9b382;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #999;
  font-size: 0.9rem;
}

/* 错误状态 */
.error-state {
  text-align: center;
  padding: 3rem 2rem;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
}

.error-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.error-state p {
  color: #e53e3e;
  margin-bottom: 1rem;
}

.retry-btn {
  background: #b45f2b;
  color: white;
  border: none;
  padding: 0.6rem 1.5rem;
  border-radius: 40px;
  font-size: 0.85rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.retry-btn:hover {
  background: #9a4e22;
}

/* 天气内容 */
.weather-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* 今日天气卡片 */
.current-card {
  background: linear-gradient(135deg, #d9b382 0%, #b45f2b 100%);
  border-radius: 32px;
  padding: 1.8rem;
  color: white;
  box-shadow: 0 8px 20px rgba(180, 95, 43, 0.25);
}

.current-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.current-label {
  font-size: 0.85rem;
  font-weight: 500;
  background: rgba(255, 255, 255, 0.2);
  padding: 0.25rem 0.8rem;
  border-radius: 40px;
}

.current-date {
  font-size: 0.8rem;
  opacity: 0.8;
}

.current-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
}

.temp-section {
  text-align: left;
}

.temperature {
  font-size: 3.5rem;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 0.25rem;
}

.weather-desc {
  font-size: 1rem;
  opacity: 0.9;
}

.weather-icon-large {
  font-size: 4rem;
}

.current-details {
  display: flex;
  justify-content: center;
  gap: 2rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  font-size: 0.85rem;
}

.detail-icon {
  font-size: 1rem;
}

.detail-label {
  opacity: 0.7;
}

.detail-value {
  font-weight: 500;
}

.detail-divider {
  width: 1px;
  height: 20px;
  background: rgba(255, 255, 255, 0.3);
}

/* 预报区域 */
.forecast-section {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.section-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.section-icon {
  font-size: 1.2rem;
}

.section-header h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.forecast-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.5rem;
  padding: 1rem;
}

.forecast-card {
  background: #faf8f5;
  border-radius: 20px;
  padding: 1.2rem;
  text-align: center;
  transition: all 0.2s ease;
}

.forecast-card:hover {
  transform: translateY(-4px);
  background: #f5f0ea;
}

.forecast-date {
  font-size: 0.8rem;
  color: #b45f2b;
  font-weight: 500;
  margin-bottom: 0.75rem;
}

.forecast-icon {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

.forecast-temp {
  font-size: 0.9rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.25rem;
}

.forecast-weather {
  font-size: 0.7rem;
  color: #aaa;
}

/* 响应式 */
@media (max-width: 700px) {
  .forecast-grid {
    grid-template-columns: 1fr;
    gap: 0.75rem;
  }

  .forecast-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
    text-align: left;
    padding: 0.8rem 1rem;
  }

  .forecast-date {
    margin-bottom: 0;
    min-width: 100px;
  }

  .forecast-icon {
    margin-bottom: 0;
    font-size: 1.5rem;
  }

  .forecast-temp {
    margin-bottom: 0;
  }
}

@media (max-width: 768px) {
  .weather-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .current-card {
    padding: 1.2rem;
  }

  .temperature {
    font-size: 2.5rem;
  }

  .weather-icon-large {
    font-size: 3rem;
  }

  .current-details {
    gap: 1rem;
  }

  .detail-item {
    font-size: 0.75rem;
  }
}

@media (max-width: 480px) {
  .current-main {
    flex-direction: column;
    text-align: center;
    gap: 0.5rem;
  }

  .temp-section {
    text-align: center;
  }

  .current-details {
    flex-direction: column;
    align-items: center;
    gap: 0.5rem;
  }

  .detail-divider {
    display: none;
  }
}
</style>