<script setup lang="ts">
import { ref } from 'vue';
import { generateItinerary as apiGenerateItinerary, saveItinerary as apiSaveItinerary, type ItineraryDay } from '../api/travel';

const formData = ref({
  days: 2,
  people: 1,
  interests: ['历史文化', '美食'],
  budget: 'medium',
  startDate: new Date().toISOString().split('T')[0],
  preferences: [],
  specialNeeds: []
});

const isGenerating = ref(false);
const isSaving = ref(false);
const errorMessage = ref('');
const saveSuccess = ref(false);
const itineraryName = ref('');
const generatedItinerary = ref<{ days: ItineraryDay[] }>({
  days: []
});

const generateItinerary = async () => {
  isGenerating.value = true;
  errorMessage.value = '';
  
  try {
    const response = await apiGenerateItinerary({
      days: formData.value.days,
      people: formData.value.people,
      interests: formData.value.interests,
      budget: formData.value.budget,
      startDate: formData.value.startDate,
      preferences: formData.value.preferences,
      specialNeeds: formData.value.specialNeeds
    });
    
    if (response && response.data && response.data.days) {
      generatedItinerary.value = { days: response.data.days };
    } else {
      errorMessage.value = '生成行程失败，请重试';
    }
  } catch (error) {
    console.error('生成行程失败:', error);
    errorMessage.value = '生成行程失败，请检查网络连接或稍后重试';
  } finally {
    isGenerating.value = false;
  }
};

const saveItinerary = async () => {
  if (!itineraryName.value.trim()) {
    errorMessage.value = '请输入行程名称';
    return;
  }
  
  isSaving.value = true;
  errorMessage.value = '';
  saveSuccess.value = false;
  
  try {
    const response = await apiSaveItinerary(itineraryName.value, {
      days: formData.value.days,
      people: formData.value.people,
      interests: formData.value.interests,
      budget: formData.value.budget,
      startDate: formData.value.startDate,
      preferences: formData.value.preferences,
      specialNeeds: formData.value.specialNeeds
    });
    
    if (response) {
      saveSuccess.value = true;
      setTimeout(() => {
        saveSuccess.value = false;
      }, 3000);
    } else {
      errorMessage.value = '保存行程失败，请重试';
    }
  } catch (error) {
    console.error('保存行程失败:', error);
    errorMessage.value = '保存行程失败，请先登录';
  } finally {
    isSaving.value = false;
  }
};

const interestOptions = [
  { value: '历史文化', label: '历史文化' },
  { value: '自然风光', label: '自然风光' },
  { value: '美食', label: '美食' },
  { value: '购物', label: '购物' },
  { value: '娱乐', label: '娱乐' }
];

const budgetOptions = [
  { value: 'low', label: '经济型' },
  { value: 'medium', label: '舒适型' },
  { value: 'high', label: '豪华型' }
];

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
</script>

<template>
  <div class="smart-itinerary">
    <h2>智能行程定制</h2>
    <p class="subtitle">根据您的偏好，AI为您定制个性化行程</p>
    
    <div class="content-container">
      <div class="form-section">
        <h3>行程偏好设置</h3>
        <form @submit.prevent="generateItinerary">
          <div class="form-group">
            <label for="days">游玩天数：</label>
            <input 
              type="number" 
              id="days" 
              v-model.number="formData.days" 
              min="1" 
              max="7"
            />
          </div>
          
          <div class="form-group">
            <label>兴趣爱好：</label>
            <div class="checkbox-group">
              <label v-for="option in interestOptions" :key="option.value" class="checkbox-item">
                <input 
                  type="checkbox" 
                  :value="option.value" 
                  v-model="formData.interests"
                />
                {{ option.label }}
              </label>
            </div>
          </div>
          
          <div class="form-group">
            <label for="budget">预算类型：</label>
            <select id="budget" v-model="formData.budget">
              <option v-for="option in budgetOptions" :key="option.value" :value="option.value">
                {{ option.label }}
              </option>
            </select>
          </div>
          
          <div class="form-group">
            <label for="startDate">开始日期：</label>
            <input type="date" id="startDate" v-model="formData.startDate" />
          </div>
          
          <button 
            type="submit" 
            class="generate-btn" 
            :disabled="isGenerating"
          >
            {{ isGenerating ? '生成中...' : '生成行程' }}
          </button>
        </form>
        
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
      </div>
      
      <div v-if="generatedItinerary.days.length" class="itinerary-section">
        <h3>生成的行程</h3>
        
        <!-- 保存行程表单 -->
        <div class="save-form">
          <div class="form-group">
            <label for="itineraryName">行程名称：</label>
            <input 
              type="text" 
              id="itineraryName" 
              v-model="itineraryName" 
              placeholder="请输入行程名称，如：西安3日文化之旅"
            />
          </div>
          <button 
            type="button" 
            class="save-btn" 
            :disabled="isSaving || !itineraryName.trim()"
            @click="saveItinerary"
          >
            {{ isSaving ? '保存中...' : '保存行程' }}
          </button>
        </div>
        
        <div v-if="saveSuccess" class="success-message">
          行程保存成功！可在个人中心查看
        </div>
        
        <div class="itinerary-days">
          <div v-for="day in generatedItinerary.days" :key="day.day" class="day-itinerary">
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
      
      <div v-if="!generatedItinerary.days.length && !isGenerating" class="empty-result">
        <div class="empty-icon">🗺️</div>
        <p>请填写行程偏好并点击"生成行程"</p>
        <p class="empty-hint">AI将根据您的需求为您定制专属行程</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.smart-itinerary {
  max-width: 850px;
  margin: 0 auto;
  padding: 2rem 1rem;
}

.smart-itinerary h2 {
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
  flex-direction: column;
  gap: 2rem;
}

.form-section {
  background: white;
  border-radius: 12px;
  padding: 2.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: fadeIn 0.5s ease-in-out;
}

.itinerary-section {
  background: white;
  border-radius: 12px;
  padding: 2.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: slideIn 0.5s ease-in-out;
}

.empty-result {
  background: white;
  border-radius: 12px;
  padding: 3rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
}

.empty-result p {
  color: #666;
  font-size: 1.1rem;
  margin: 0.5rem 0;
}

.empty-hint {
  color: #999;
  font-size: 0.9rem !important;
}

.form-section h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 2rem;
  font-size: 1.5rem;
  font-weight: 600;
  border-bottom: 3px solid #e8e0d5;
  padding-bottom: 0.75rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.75rem;
  font-weight: 500;
  color: #333;
  font-size: 1.05rem;
}

.form-group input[type="number"],
.form-group select,
.form-group input[type="date"] {
  width: 100%;
  padding: 1rem;
  border: 2px solid #e8e0d5;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.form-group input[type="number"]:focus,
.form-group select:focus,
.form-group input[type="date"]:focus {
  outline: none;
  border-color: #3d2914;
  box-shadow: 0 0 0 3px rgba(61, 41, 20, 0.1);
}

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  cursor: pointer;
  padding: 0.5rem 1rem;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.checkbox-item:hover {
  background: #f8f5f2;
}

.checkbox-item input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
}

.generate-btn {
  margin-top: 2rem;
  padding: 1rem 3rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  font-size: 1.1rem;
  transition: all 0.3s ease;
  display: block;
  margin-left: auto;
  margin-right: auto;
  box-shadow: 0 4px 8px rgba(61, 41, 20, 0.2);
}

.generate-btn:hover:not(:disabled) {
  background: #6b4423;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(61, 41, 20, 0.3);
}

.generate-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.itinerary-section {
  background: white;
  border-radius: 12px;
  padding: 2.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  animation: slideIn 0.5s ease-in-out;
}

.itinerary-section h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 2rem;
  font-size: 1.5rem;
  font-weight: 600;
  text-align: center;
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

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.day-itinerary {
  margin-bottom: 2.5rem;
  padding: 1.5rem;
  background: #f8f5f2;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.day-itinerary:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.day-itinerary:last-child {
  margin-bottom: 0;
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
  .activity-item {
    flex-direction: column;
  }
  
  .activity-time {
    min-width: unset;
    margin-bottom: 0.5rem;
  }
}

.error-message {
  margin-top: 1rem;
  padding: 1rem;
  background: #ffebee;
  color: #c62828;
  border-radius: 4px;
  font-size: 0.875rem;
  text-align: center;
}

.save-form {
  margin-bottom: 2rem;
  padding: 1.5rem;
  background: #f8f5f2;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.save-form .form-group {
  margin-bottom: 1rem;
}

.save-form .form-group input[type="text"] {
  width: 100%;
  padding: 0.75rem;
  border: 2px solid #e8e0d5;
  border-radius: 6px;
  font-size: 1rem;
  transition: all 0.3s ease;
}

.save-form .form-group input[type="text"]:focus {
  outline: none;
  border-color: #3d2914;
  box-shadow: 0 0 0 3px rgba(61, 41, 20, 0.1);
}

.save-btn {
  margin-top: 0.5rem;
  padding: 0.75rem 2rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 600;
  font-size: 1rem;
  transition: all 0.3s ease;
  display: block;
  margin-left: auto;
  margin-right: auto;
  box-shadow: 0 3px 6px rgba(61, 41, 20, 0.2);
}

.save-btn:hover:not(:disabled) {
  background: #6b4423;
  transform: translateY(-2px);
  box-shadow: 0 5px 10px rgba(61, 41, 20, 0.3);
}

.save-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.success-message {
  margin-bottom: 1.5rem;
  padding: 1rem;
  background: #e8f5e8;
  color: #2e7d32;
  border-radius: 4px;
  font-size: 0.875rem;
  text-align: center;
  border-left: 4px solid #4caf50;
}
</style>