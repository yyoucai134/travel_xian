<script setup lang="ts">
import { ref } from 'vue';
import { generateItinerary as apiGenerateItinerary, type ItineraryDay } from '../api/travel';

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
const errorMessage = ref('');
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
</script>

<template>
  <div class="smart-itinerary">
    <h2>智能行程定制</h2>
    <p class="subtitle">根据您的偏好，AI为您定制个性化行程</p>
    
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
      <div class="itinerary-days">
        <div v-for="day in generatedItinerary.days" :key="day.day" class="day-itinerary">
          <h4>第 {{ day.day }} 天</h4>
          <div class="activities">
            <div v-for="(activity, index) in day.activities" :key="index" class="activity-item">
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
</template>

<style scoped>
.smart-itinerary {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.form-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.form-section h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #333;
}

.form-group input[type="number"],
.form-group select,
.form-group input[type="date"] {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
}

.checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
}

.generate-btn {
  margin-top: 1.5rem;
  padding: 0.75rem 2rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
}

.generate-btn:hover:not(:disabled) {
  background: #6b4423;
}

.generate-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.itinerary-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.itinerary-section h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1.5rem;
}

.day-itinerary {
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #f0f0f0;
}

.day-itinerary:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.day-itinerary h4 {
  color: #3d2914;
  margin-top: 0;
  margin-bottom: 1rem;
}

.activities {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.activity-item {
  display: flex;
  gap: 1rem;
  padding: 1rem;
  background: #f9f9f9;
  border-radius: 6px;
}

.activity-time {
  min-width: 120px;
  font-weight: 600;
  color: #3d2914;
}

.activity-content h5 {
  margin-top: 0;
  margin-bottom: 0.5rem;
  color: #333;
}

.activity-content p {
  margin: 0;
  color: #666;
  font-size: 0.875rem;
  line-height: 1.5;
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
</style>