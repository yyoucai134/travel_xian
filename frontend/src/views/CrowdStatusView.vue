<script setup lang="ts">
import { ref } from 'vue';

// 模拟景点人流数据
const attractions = ref([
  {
    id: '1',
    name: '大雁塔',
    status: 'normal', // crowded, normal, quiet
    crowdLevel: '中等',
    recommendation: '推荐游玩',
    currentVisitors: '3200人',
    maxCapacity: '5000人',
    waitTime: '15分钟'
  },
  {
    id: '2',
    name: '兵马俑',
    status: 'crowded',
    crowdLevel: '拥挤',
    recommendation: '建议避开高峰期',
    currentVisitors: '8500人',
    maxCapacity: '10000人',
    waitTime: '45分钟'
  },
  {
    id: '3',
    name: '陕西历史博物馆',
    status: 'quiet',
    crowdLevel: '宽松',
    recommendation: '非常推荐游玩',
    currentVisitors: '1800人',
    maxCapacity: '6000人',
    waitTime: '5分钟'
  },
  {
    id: '4',
    name: '城墙',
    status: 'normal',
    crowdLevel: '中等',
    recommendation: '推荐游玩',
    currentVisitors: '2500人',
    maxCapacity: '8000人',
    waitTime: '10分钟'
  }
]);

// 获取状态对应的样式类
const getStatusClass = (status: string) => {
  switch (status) {
    case 'crowded': return 'status-crowded';
    case 'normal': return 'status-normal';
    case 'quiet': return 'status-quiet';
    default: return 'status-normal';
  }
};
</script>

<template>
  <div class="crowd-status">
    <h2>景点实时人流状态</h2>
    <p class="subtitle">AI智能推荐，让您的游玩更舒适</p>
    
    <div class="attractions-list">
      <div v-for="attraction in attractions" :key="attraction.id" class="attraction-card">
        <h3>{{ attraction.name }}</h3>
        <div class="status-container">
          <div :class="['status', getStatusClass(attraction.status)]">
            {{ attraction.crowdLevel }}
          </div>
          <div class="recommendation">
            {{ attraction.recommendation }}
          </div>
        </div>
        <div class="details">
          <div class="detail-item">
            <span class="label">当前游客：</span>
            <span class="value">{{ attraction.currentVisitors }}</span>
          </div>
          <div class="detail-item">
            <span class="label">最大容量：</span>
            <span class="value">{{ attraction.maxCapacity }}</span>
          </div>
          <div class="detail-item">
            <span class="label">预计等待：</span>
            <span class="value">{{ attraction.waitTime }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.crowd-status {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.attractions-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.attraction-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s;
}

.attraction-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.attraction-card h3 {
  margin-top: 0;
  color: #3d2914;
}

.status-container {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin: 1rem 0;
}

.status {
  padding: 0.25rem 0.75rem;
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 600;
}

.status-crowded {
  background: #ffebee;
  color: #c62828;
}

.status-normal {
  background: #e8f5e8;
  color: #2e7d32;
}

.status-quiet {
  background: #e3f2fd;
  color: #1565c0;
}

.recommendation {
  font-size: 0.875rem;
  color: #666;
}

.details {
  margin-top: 1rem;
  border-top: 1px solid #f0f0f0;
  padding-top: 1rem;
}

.detail-item {
  display: flex;
  margin-bottom: 0.5rem;
  font-size: 0.875rem;
}

.label {
  font-weight: 500;
  min-width: 80px;
  color: #666;
}

.value {
  color: #333;
}
</style>