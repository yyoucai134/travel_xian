<!-- SmartItineraryView.vue - 优化后 -->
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
    errorMessage.value = '生成行程失败，请检查网络连接';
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
    errorMessage.value = '保存行程失败，请先登录';
  } finally {
    isSaving.value = false;
  }
};

const interestOptions = [
  { value: '历史文化', label: '历史文化', icon: '🏛️' },
  { value: '自然风光', label: '自然风光', icon: '🌄' },
  { value: '美食', label: '美食', icon: '🍜' },
  { value: '购物', label: '购物', icon: '🛍️' },
  { value: '娱乐', label: '娱乐', icon: '🎢' }
];

const budgetOptions = [
  { value: 'low', label: '经济型', icon: '💰' },
  { value: 'medium', label: '舒适型', icon: '⭐' },
  { value: 'high', label: '豪华型', icon: '✨' }
];

const getWeatherIcon = (weather: string): string => {
  if (weather.includes('晴')) return '☀️';
  if (weather.includes('多云')) return '⛅';
  if (weather.includes('阴')) return '☁️';
  if (weather.includes('雨')) return '🌧️';
  if (weather.includes('雪')) return '❄️';
  return '🌤️';
};
</script>

<template>
  <div class="smart-itinerary-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>智能行程定制</h1>
      <p>根据您的偏好，AI为您定制个性化行程</p>
    </div>

    <div class="content-layout">
      <!-- 左侧：偏好设置表单 -->
      <div class="form-card">
        <div class="card-header">
          <span class="header-icon">⚙️</span>
          <h2>行程偏好设置</h2>
        </div>

        <form @submit.prevent="generateItinerary" class="preference-form">
          <!-- 游玩天数 -->
          <div class="form-group">
            <label class="form-label">游玩天数</label>
            <div class="days-selector">
              <button
                  v-for="d in [1,2,3,4,5,6,7]"
                  :key="d"
                  type="button"
                  :class="['day-btn', { active: formData.days === d }]"
                  @click="formData.days = d"
              >
                {{ d }}天
              </button>
            </div>
          </div>

          <!-- 兴趣爱好 -->
          <div class="form-group">
            <label class="form-label">兴趣爱好</label>
            <div class="interests-selector">
              <button
                  v-for="option in interestOptions"
                  :key="option.value"
                  type="button"
                  :class="['interest-btn', { active: formData.interests.includes(option.value) }]"
                  @click="formData.interests.includes(option.value) ?
                  formData.interests = formData.interests.filter(i => i !== option.value) :
                  formData.interests.push(option.value)"
              >
                <span class="interest-icon">{{ option.icon }}</span>
                <span>{{ option.label }}</span>
              </button>
            </div>
          </div>

          <!-- 预算类型 -->
          <div class="form-group">
            <label class="form-label">预算类型</label>
            <div class="budget-selector">
              <button
                  v-for="option in budgetOptions"
                  :key="option.value"
                  type="button"
                  :class="['budget-btn', { active: formData.budget === option.value }]"
                  @click="formData.budget = option.value"
              >
                <span class="budget-icon">{{ option.icon }}</span>
                <span>{{ option.label }}</span>
              </button>
            </div>
          </div>

          <!-- 开始日期 -->
          <div class="form-group">
            <label class="form-label">开始日期</label>
            <div class="date-input-wrapper">
              <span class="date-icon">📅</span>
              <input type="date" v-model="formData.startDate" class="date-input" />
            </div>
          </div>

          <div v-if="errorMessage" class="error-message">
            <span>⚠️</span> {{ errorMessage }}
          </div>

          <button type="submit" class="generate-btn" :disabled="isGenerating">
            <span>✨</span> {{ isGenerating ? '生成中...' : '生成行程' }}
          </button>
        </form>
      </div>

      <!-- 右侧：生成的行程 -->
      <div class="result-card" v-if="generatedItinerary.days.length">
        <div class="card-header">
          <span class="header-icon">🗺️</span>
          <h2>生成的行程</h2>
        </div>

        <!-- 保存行程 -->
        <div class="save-section">
          <div class="save-input-group">
            <input
                type="text"
                v-model="itineraryName"
                placeholder="给行程起个名字，如：西安3日文化之旅"
                class="save-input"
            />
            <button class="save-btn" :disabled="isSaving || !itineraryName.trim()" @click="saveItinerary">
              <span>💾</span> {{ isSaving ? '保存中...' : '保存行程' }}
            </button>
          </div>
          <div v-if="saveSuccess" class="success-message">
            <span>✓</span> 行程保存成功！可在个人中心查看
          </div>
        </div>

        <!-- 行程详情 -->
        <div class="itinerary-days">
          <div v-for="day in generatedItinerary.days" :key="day.day" class="day-card">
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

      <!-- 空状态 -->
      <div v-else-if="!isGenerating" class="empty-card">
        <div class="empty-icon">🗺️</div>
        <p>填写行程偏好并点击"生成行程"</p>
        <p class="empty-hint">AI将根据您的需求为您定制专属行程</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.smart-itinerary-container {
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
  flex-wrap: wrap;
}

.form-card {
  flex: 1;
  min-width: 280px;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  height: fit-content;
}

.result-card {
  flex: 1.5;
  min-width: 400px;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  display: flex;
  flex-direction: column;
  min-height: 600px;
}

.empty-card {
  flex: 1.5;
  min-width: 400px;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  padding: 3rem;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-card p {
  color: #999;
  margin: 0.25rem 0;
}

.empty-hint {
  font-size: 0.8rem;
  color: #bbb;
}

/* 卡片头部 */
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

/* 表单样式 */
.preference-form {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1.5rem;
}

.form-label {
  display: block;
  font-size: 0.85rem;
  font-weight: 500;
  color: #4a4a4a;
  margin-bottom: 0.75rem;
}

/* 天数选择器 */
.days-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.day-btn {
  min-width: 60px;
  padding: 0.5rem 0.8rem;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  border-radius: 40px;
  font-size: 0.85rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.day-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
}

.day-btn.active {
  background: #b45f2b;
  border-color: #b45f2b;
  color: white;
}

/* 兴趣选择器 */
.interests-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.interest-btn {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.5rem 1rem;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  border-radius: 40px;
  font-size: 0.85rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.interest-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
}

.interest-btn.active {
  background: #b45f2b;
  border-color: #b45f2b;
  color: white;
}

.interest-icon {
  font-size: 0.9rem;
}

/* 预算选择器 */
.budget-selector {
  display: flex;
  gap: 0.75rem;
}

.budget-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.4rem;
  padding: 0.6rem;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  border-radius: 40px;
  font-size: 0.85rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.budget-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
}

.budget-btn.active {
  background: #b45f2b;
  border-color: #b45f2b;
  color: white;
}

.budget-icon {
  font-size: 0.9rem;
}

/* 日期输入 */
.date-input-wrapper {
  position: relative;
}

.date-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  font-size: 0.9rem;
  color: #bbb;
}

.date-input {
  width: 100%;
  padding: 0.8rem 1rem 0.8rem 2.5rem;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.9rem;
  background: white;
  transition: all 0.2s ease;
}

.date-input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

/* 生成按钮 */
.generate-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.9rem;
  background: #b45f2b;
  color: white;
  border: none;
  border-radius: 60px;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-top: 0.5rem;
}

.generate-btn:hover:not(:disabled) {
  background: #9a4e22;
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(180, 95, 43, 0.25);
}

.generate-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 错误消息 */
.error-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: #ffebee;
  border-radius: 16px;
  color: #c62828;
  font-size: 0.8rem;
}

/* 保存区域 */
.save-section {
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #f0ebe4;
  background: #faf8f5;
}

.save-input-group {
  display: flex;
  gap: 0.75rem;
}

.save-input {
  flex: 1;
  padding: 0.7rem 1rem;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.85rem;
}

.save-input:focus {
  outline: none;
  border-color: #d9b382;
}

.save-btn {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.7rem 1.5rem;
  background: #b45f2b;
  color: white;
  border: none;
  border-radius: 60px;
  font-size: 0.85rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.save-btn:hover:not(:disabled) {
  background: #9a4e22;
}

.save-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.success-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.75rem;
  padding: 0.6rem;
  background: #e8f5e9;
  border-radius: 16px;
  color: #2e7d32;
  font-size: 0.75rem;
}

/* 行程详情 */
.itinerary-days {
  flex: 1;
  overflow-y: auto;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
  box-sizing: border-box;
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
  padding: 0.8rem 1.2rem;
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

/* 滚动条 */
.itinerary-days::-webkit-scrollbar {
  width: 5px;
}

.itinerary-days::-webkit-scrollbar-track {
  background: #f0ebe4;
  border-radius: 10px;
}

.itinerary-days::-webkit-scrollbar-thumb {
  background: #d9b382;
  border-radius: 10px;
}

/* 响应式 */
@media (max-width: 900px) {
  .content-layout {
    flex-direction: column;
  }

  .result-card, .empty-card {
    min-width: auto;
  }
}

@media (max-width: 768px) {
  .smart-itinerary-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .preference-form {
    padding: 1rem;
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

  .save-input-group {
    flex-direction: column;
  }

  .save-btn {
    justify-content: center;
  }

  .days-selector {
    gap: 0.4rem;
  }

  .day-btn {
    min-width: 50px;
    font-size: 0.75rem;
  }

  .interest-btn, .budget-btn {
    font-size: 0.75rem;
    padding: 0.4rem 0.8rem;
  }
}
</style>