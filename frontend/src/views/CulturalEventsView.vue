<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { getPerformances, type Performance } from '../api/travel';

const events = ref<Performance[]>([]);
const loading = ref(false);
const error = ref('');

const categories = ref([
  { value: 'all', label: '全部' },
  { value: '音乐', label: '音乐' },
  { value: '展览', label: '展览' },
  { value: '戏剧', label: '戏剧' },
  { value: '活动', label: '活动' }
]);

const selectedCategory = ref('all');
const searchKeyword = ref('');

// 过滤活动
const filteredEvents = ref<Performance[]>([]);
const updateFilteredEvents = () => {
  let result = events.value;
  
  if (selectedCategory.value !== 'all') {
    result = result.filter(event => event.category === selectedCategory.value);
  }
  
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase();
    result = result.filter(event => 
      event.title.toLowerCase().includes(keyword) || 
      event.venue.toLowerCase().includes(keyword)
    );
  }
  
  filteredEvents.value = result;
};

// 加载演出数据
const loadPerformances = async () => {
  loading.value = true;
  error.value = '';
  
  try {
    const response = await getPerformances();
    if (response.code === 0 && response.data) {
      events.value = response.data;
      updateFilteredEvents();
    } else {
      error.value = response.message || '获取演出数据失败';
    }
  } catch (err) {
    console.error('加载演出数据失败:', err);
    error.value = '网络错误，请稍后重试';
  } finally {
    loading.value = false;
  }
};

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  const date = new Date(dateTime);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hours}:${minutes}`;
};

// 格式化日期范围
const formatDateRange = (startTime: string, endTime: string | null) => {
  if (!endTime) {
    return formatDateTime(startTime);
  }
  const start = new Date(startTime);
  const end = new Date(endTime);
  const startStr = `${start.getFullYear()}-${String(start.getMonth() + 1).padStart(2, '0')}-${String(start.getDate()).padStart(2, '0')}`;
  const endStr = `${end.getFullYear()}-${String(end.getMonth() + 1).padStart(2, '0')}-${String(end.getDate()).padStart(2, '0')}`;
  return `${startStr} 至 ${endStr}`;
};

// 初始化
onMounted(() => {
  loadPerformances();
});
</script>

<template>
  <div class="cultural-events">
    <h2>文化活动信息</h2>
    <p class="subtitle">近期文化活动，感受西安的文化魅力</p>
    
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>正在加载演出数据...</p>
    </div>
    
    <!-- 错误状态 -->
    <div v-else-if="error" class="error-state">
      <p>{{ error }}</p>
      <button @click="loadPerformances" class="retry-btn">重试</button>
    </div>
    
    <!-- 正常显示 -->
    <div v-else>
      <div class="filter-section">
        <div class="filter-group">
          <label for="category">活动类型：</label>
          <select id="category" v-model="selectedCategory" @change="updateFilteredEvents">
            <option v-for="category in categories" :key="category.value" :value="category.value">
              {{ category.label }}
            </option>
          </select>
        </div>
        
        <div class="search-group">
          <input 
            type="text" 
            v-model="searchKeyword" 
            @input="updateFilteredEvents"
            placeholder="搜索演出名称或场馆..."
            class="search-input"
          />
        </div>
      </div>
      
      <div v-if="filteredEvents.length === 0" class="empty-state">
        <p>没有找到符合条件的演出</p>
      </div>
      
      <div v-else class="events-list">
        <div v-for="event in filteredEvents" :key="event.id" class="event-card">
          <div class="event-info">
            <h3>{{ event.title }}</h3>
            <div class="event-meta">
              <div class="meta-item">
                <span class="label">时间：</span>
                <span class="value">{{ formatDateRange(event.startTime, event.endTime) }}</span>
              </div>
              <div class="meta-item">
                <span class="label">地点：</span>
                <span class="value">{{ event.venue }}</span>
              </div>
              <div class="meta-item">
                <span class="label">价格：</span>
                <span class="value">{{ event.priceRange || '免费' }}</span>
              </div>
              <div class="meta-item">
                <span class="label">类型：</span>
                <span class="value">{{ event.category }}</span>
              </div>
              <div v-if="event.remainingTickets > 0" class="meta-item">
                <span class="label">剩余票数：</span>
                <span class="value">{{ event.remainingTickets }}张</span>
              </div>
              <div v-if="event.status" class="meta-item">
                <span class="label">状态：</span>
                <span class="value" :class="'status-' + event.status">{{ event.status }}</span>
              </div>
            </div>
            <p class="event-description">{{ event.description }}</p>
            <div v-if="event.ticketUrl" class="ticket-link">
              <a :href="event.ticketUrl" target="_blank" class="buy-ticket-btn">购票链接</a>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.cultural-events {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.loading-state {
  text-align: center;
  padding: 3rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.loading-spinner {
  width: 40px;
  height: 40px;
  margin: 0 auto 1rem;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3d2914;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-state {
  text-align: center;
  padding: 3rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.error-state p {
  color: #d32f2f;
  margin-bottom: 1rem;
}

.retry-btn {
  padding: 0.5rem 1.5rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
}

.retry-btn:hover {
  background: #6b4423;
}

.empty-state {
  text-align: center;
  padding: 3rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  color: #666;
}

.filter-section {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex: 1;
  min-width: 200px;
}

.filter-group label {
  font-weight: 500;
  color: #333;
  white-space: nowrap;
}

.filter-group select {
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  flex: 1;
  max-width: 200px;
}

.search-group {
  flex: 1;
  min-width: 200px;
}

.search-input {
  width: 100%;
  padding: 0.5rem 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  outline: none;
  transition: border-color 0.2s;
}

.search-input:focus {
  border-color: #3d2914;
}

.events-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.event-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s;
}

.event-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.event-info h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1rem;
}

.event-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  margin-bottom: 1rem;
  font-size: 0.875rem;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.label {
  font-weight: 500;
  color: #666;
}

.value {
  color: #333;
}

.status-在售 {
  color: #52c41a;
  font-weight: 600;
}

.status-售罄 {
  color: #d32f2f;
  font-weight: 600;
}

.status-已结束 {
  color: #999;
  font-weight: 600;
}

.event-description {
  color: #666;
  line-height: 1.6;
  margin: 1rem 0;
  font-size: 0.9rem;
}

.ticket-link {
  margin-top: 1rem;
}

.buy-ticket-btn {
  display: inline-block;
  padding: 0.5rem 1.5rem;
  background: #3d2914;
  color: white;
  text-decoration: none;
  border-radius: 4px;
  font-weight: 600;
  transition: background 0.2s;
}

.buy-ticket-btn:hover {
  background: #6b4423;
}

@media (max-width: 768px) {
  .filter-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  
  .filter-group {
    width: 100%;
  }
  
  .filter-group select {
    width: 100%;
    max-width: none;
  }
  
  .search-group {
    width: 100%;
  }
  
  .event-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}
</style>