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
    {
      date: '',
      temperature: '',
      weather: '',
      icon: 'sunny'
    },
    {
      date: '',
      temperature: '',
      weather: '',
      icon: 'sunny'
    },
    {
      date: '',
      temperature: '',
      weather: '',
      icon: 'sunny'
    }
  ]
});

// 加载状态
const loading = ref(true);
// 错误信息
const error = ref('');

// 获取天气图标
const getWeatherIcon = (weather: string) => {
  // 根据天气状况返回对应的图标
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
  } else if (weather.includes('雾') || weather.includes('霾')) {
    return '🌫️';
  } else {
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

// 加载天气数据
const loadWeatherData = async () => {
  loading.value = true;
  error.value = '';
  
  try {
    // 调用API获取完整天气数据
    console.log('开始获取天气数据...');
    const result = await getFullWeather('610100'); // 610100是西安的城市编码
    console.log('API响应:', result);
    
    // 检查响应是否成功
    if (result.code === 0) {
      const data = result.data;
      console.log('天气数据:', data);
      
      // 处理实时天气数据 - 从forecasts中获取今日天气作为实时天气
        if (data.forecasts && data.forecasts.length > 0) {
          const forecastData = data.forecasts[0];
          if (forecastData.casts && forecastData.casts.length > 0) {
            const todayCast = forecastData.casts[0];
            weatherData.value.current = {
              date: todayCast.date,
              temperature: parseInt(todayCast.daytemp),
              weather: todayCast.dayweather,
              wind: `${todayCast.daywind}风 ${todayCast.daypower}级`,
              humidity: '50%', // 预报数据中没有湿度信息，使用默认值
              icon: todayCast.dayweather
            };
          }
        }
      
      // 处理天气预报数据
      if (data.forecasts && data.forecasts.length > 0) {
        const forecastData = data.forecasts[0];
        console.log('预报数据:', forecastData);
        if (forecastData.casts && forecastData.casts.length > 0) {
          console.log('预报详情:', forecastData.casts);
          // 只取未来三天的预报（从第二天开始）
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
      console.error('API返回错误:', result.message);
    }
  } catch (err: any) {
    console.error('获取天气数据失败:', err);
    if (err.response) {
      // 服务器返回错误状态码
      error.value = `获取天气数据失败: ${err.response.status} ${err.response.statusText}`;
      console.error('响应数据:', err.response.data);
    } else if (err.request) {
      // 请求已发送但没有收到响应
      error.value = '获取天气数据失败: 服务器无响应，请检查后端服务是否运行';
    } else {
      // 请求配置出错
      error.value = `获取天气数据失败: ${err.message}`;
    }
  } finally {
    loading.value = false;
  }
};

// 组件挂载时加载数据
onMounted(() => {
  loadWeatherData();
});
</script>

<template>
  <div class="weather">
    <!-- 标题部分 -->
    <div class="weather-header">
      <div class="header-left">
        <h2 class="main-title">实时天气</h2>
        <p class="subtitle">西安当日及未来三日天气情况</p>
      </div>
    </div>
    
    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <div class="loading-spinner"></div>
      <p>正在获取天气数据...</p>
    </div>
    
    <!-- 错误信息 -->
    <div v-else-if="error" class="error">
      <p>{{ error }}</p>
      <button class="retry-btn" @click="loadWeatherData">重试</button>
    </div>
    
    <!-- 天气数据 -->
    <template v-else>
      <div class="weather-content">
        <!-- 今日天气部分 -->
        <div class="current-weather-section">
          <h3 class="section-title">今日天气</h3>
          <div class="current-weather-card">
            <div class="weather-date">{{ formatDate(weatherData.current.date) }}</div>
            <div class="weather-main">
              <div class="temp-weather">
                <div class="temperature">{{ weatherData.current.temperature }}°C</div>
                <div class="weather-desc">{{ weatherData.current.weather }}</div>
              </div>
              <div class="weather-icon">
                <span class="icon">{{ getWeatherIcon(weatherData.current.weather) }}</span>
              </div>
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
        </div>
        
        <!-- 未来三日预报 -->
        <div class="forecast-section">
          <h3 class="section-title">未来三日预报</h3>
          <div class="forecast-list">
            <div v-for="(day, index) in weatherData.forecast" :key="index" class="forecast-card">
              <div class="forecast-date">{{ formatDate(day.date) }}</div>
              <div class="forecast-icon">{{ getWeatherIcon(day.weather) }}</div>
              <div class="forecast-temp">{{ day.temperature }}</div>
              <div class="forecast-weather-text">{{ day.weather }}</div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.weather {
  max-width: 1000px;
  margin: 0 auto;
  padding: 2rem;
}

/* 标题部分 */
.weather-header {
  margin-bottom: 2rem;
}

.header-left {
  display: flex;
  flex-direction: column;
}

.main-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #333;
  margin-bottom: 0.5rem;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

/* 天气内容 */
.weather-content {
  display: flex;
  gap: 2rem;
  align-items: flex-start;
}

/* 今日天气部分 */
.current-weather-section {
  flex: 1;
  min-width: 300px;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.section-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
  margin: 0;
  text-align: left;
}

/* 今日天气卡片 */
.current-weather-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  gap: 1rem;
  transition: all 0.3s ease;
  transform-style: preserve-3d;
  transform: perspective(1000px) rotateX(0deg) rotateY(0deg);

  &:hover {
    transform: perspective(1000px) rotateX(5deg) rotateY(5deg) translateY(-5px);
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
  }
}

.weather-date {
  font-size: 0.875rem;
  color: #666;
}

.weather-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.temp-weather {
  display: flex;
  align-items: baseline;
  gap: 1rem;
}

.temperature {
  font-size: 2.5rem;
  font-weight: 700;
  color: #333;
}

.weather-desc {
  font-size: 1.25rem;
  color: #666;
}

.weather-icon {
  font-size: 3.5rem;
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

/* 未来三日预报 */
.forecast-section {
  flex: 2;
  min-width: 500px;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}



.forecast-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 1rem;
  width: 100%;
}

.forecast-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  text-align: center;
  transition: transform 0.2s;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-between;
  height: 180px;
  overflow: hidden;
}

.forecast-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.forecast-date {
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 0.5rem;
  word-break: break-all;
}

.forecast-icon {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.forecast-temp {
  font-size: 1.1rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 0.5rem;
  word-break: break-all;
  text-align: center;
}

.forecast-weather-text {
  font-size: 0.875rem;
  color: #666;
  word-break: break-all;
  text-align: center;
}

/* 加载状态 */
.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem 0;
  text-align: center;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #c9a227;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 错误信息 */
.error {
  background: #ffebee;
  border: 1px solid #ffcdd2;
  border-radius: 8px;
  padding: 2rem;
  text-align: center;
  margin: 2rem 0;
}

.error p {
  color: #c62828;
  margin-bottom: 1rem;
}

.retry-btn {
  background: #c9a227;
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background 0.3s ease;
}

.retry-btn:hover {
  background: #b89120;
}

@media (max-width: 768px) {
  .weather {
    padding: 1rem;
  }
  
  .weather-content {
    flex-direction: column;
  }
  
  .current-weather-card,
  .forecast-section {
    width: 100%;
    min-width: unset;
  }
  
  .weather-main {
    flex-direction: column;
    text-align: center;
    gap: 1rem;
  }
  
  .temp-weather {
    justify-content: center;
  }
  
  .forecast-list {
    grid-template-columns: 1fr;
  }
}
</style>