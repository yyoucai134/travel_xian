<script setup lang="ts">
import { ref } from 'vue';

// 模拟天气数据
const weatherData = ref({
  current: {
    date: '2026-04-12',
    temperature: 22,
    weather: '晴',
    wind: '东北风 3级',
    humidity: '45%',
    icon: 'sunny'
  },
  forecast: [
    {
      date: '2026-04-13',
      temperature: '18-24°C',
      weather: '多云',
      icon: 'cloudy'
    },
    {
      date: '2026-04-14',
      temperature: '16-22°C',
      weather: '阴',
      icon: 'overcast'
    },
    {
      date: '2026-04-15',
      temperature: '17-23°C',
      weather: '晴',
      icon: 'sunny'
    }
  ]
});

// 获取天气图标
const getWeatherIcon = (icon: string) => {
  switch (icon) {
    case 'sunny':
      return '☀️';
    case 'cloudy':
      return '⛅';
    case 'overcast':
      return '☁️';
    case 'rainy':
      return '🌧️';
    case 'snowy':
      return '❄️';
    default:
      return '☀️';
  }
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
</script>

<template>
  <div class="weather">
    <h2>实时天气</h2>
    <p class="subtitle">西安当日及未来三日天气情况</p>
    
    <div class="current-weather">
      <div class="weather-card">
        <div class="weather-info">
          <h3>{{ formatDate(weatherData.current.date) }}</h3>
          <div class="temperature">
            <span class="temp-value">{{ weatherData.current.temperature }}°C</span>
            <span class="weather-desc">{{ weatherData.current.weather }}</span>
          </div>
          <div class="weather-details">
            <div class="detail-item">
              <span class="label">风力：</span>
              <span class="value">{{ weatherData.current.wind }}</span>
            </div>
            <div class="detail-item">
              <span class="label">湿度：</span>
              <span class="value">{{ weatherData.current.humidity }}</span>
            </div>
          </div>
        </div>
        <div class="weather-icon">
          <span class="icon">{{ getWeatherIcon(weatherData.current.icon) }}</span>
        </div>
      </div>
    </div>
    
    <div class="forecast-weather">
      <h3>未来三日预报</h3>
      <div class="forecast-list">
        <div v-for="(day, index) in weatherData.forecast" :key="index" class="forecast-card">
          <div class="forecast-date">{{ formatDate(day.date) }}</div>
          <div class="forecast-icon">{{ getWeatherIcon(day.icon) }}</div>
          <div class="forecast-temp">{{ day.temperature }}</div>
          <div class="forecast-weather">{{ day.weather }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.weather {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.current-weather {
  margin-bottom: 2rem;
}

.weather-card {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.weather-info h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1rem;
}

.temperature {
  display: flex;
  align-items: baseline;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.temp-value {
  font-size: 2.5rem;
  font-weight: 700;
  color: #333;
}

.weather-desc {
  font-size: 1.25rem;
  color: #666;
}

.weather-details {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.detail-item {
  display: flex;
  font-size: 0.875rem;
}

.label {
  font-weight: 500;
  min-width: 60px;
  color: #666;
}

.value {
  color: #333;
}

.weather-icon {
  font-size: 4rem;
}

.forecast-weather h3 {
  color: #3d2914;
  margin-bottom: 1rem;
}

.forecast-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.forecast-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  text-align: center;
  transition: transform 0.2s;
}

.forecast-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.forecast-date {
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 0.75rem;
}

.forecast-icon {
  font-size: 2.5rem;
  margin-bottom: 0.75rem;
}

.forecast-temp {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 0.5rem;
}

.forecast-weather {
  font-size: 0.875rem;
  color: #666;
}

@media (max-width: 768px) {
  .weather-card {
    flex-direction: column;
    text-align: center;
    gap: 1.5rem;
  }
  
  .forecast-list {
    grid-template-columns: 1fr;
  }
}
</style>