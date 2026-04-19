<!-- NearbyFacilitiesView.vue - 优化后 -->
<script setup lang="ts">
import { ref, computed } from 'vue';

interface Facility {
  id: string;
  name: string;
  type: 'parking' | 'restroom';
  distance: string;
  address: string;
  availableSpaces?: string;
  totalSpaces?: string;
  openHours?: string;
  cleanliness?: string;
  facilities?: string;
}

const currentLocation = ref('大雁塔附近');
const selectedFacility = ref('parking');
const isLocating = ref(false);

const facilities = ref<Facility[]>([
  {
    id: '1',
    name: '大雁塔地下停车场',
    type: 'parking',
    distance: '350米',
    address: '西安市雁塔区大雁塔南广场',
    availableSpaces: '120',
    totalSpaces: '300',
    openHours: '24小时'
  },
  {
    id: '2',
    name: '大唐芙蓉园停车场',
    type: 'parking',
    distance: '800米',
    address: '西安市雁塔区芙蓉西路99号',
    availableSpaces: '85',
    totalSpaces: '200',
    openHours: '08:00-22:00'
  },
  {
    id: '3',
    name: '大雁塔北广场卫生间',
    type: 'restroom',
    distance: '150米',
    address: '西安市雁塔区大雁塔北广场',
    cleanliness: '干净',
    facilities: '免费、有纸巾'
  },
  {
    id: '4',
    name: '陕西历史博物馆卫生间',
    type: 'restroom',
    distance: '600米',
    address: '西安市雁塔区小寨东路91号',
    cleanliness: '非常干净',
    facilities: '免费、有纸巾、无障碍设施'
  }
]);

const facilityTypes = [
  { value: 'parking', label: '停车场', icon: '🅿️' },
  { value: 'restroom', label: '卫生间', icon: '🚻' }
];

const filteredFacilities = computed(() => {
  return facilities.value.filter(facility => facility.type === selectedFacility.value);
});

const locateMe = () => {
  isLocating.value = true;
  setTimeout(() => {
    currentLocation.value = '您的当前位置';
    isLocating.value = false;
  }, 1500);
};

const getAvailablePercent = (available: string, total: string) => {
  const avail = parseInt(available);
  const tot = parseInt(total);
  if (isNaN(avail) || isNaN(tot) || tot === 0) return 0;
  return (avail / tot) * 100;
};
</script>

<template>
  <div class="nearby-facilities-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>附近设施查询</h1>
      <p>基于定位寻找附近停车场、卫生间等设施</p>
    </div>

    <!-- 定位区域 -->
    <div class="location-card">
      <div class="location-info">
        <div class="location-icon">📍</div>
        <div class="location-text">
          <span class="location-label">当前位置</span>
          <span class="location-value">{{ currentLocation }}</span>
        </div>
      </div>
      <button class="locate-btn" @click="locateMe" :disabled="isLocating">
        <span>{{ isLocating ? '⏳' : '📍' }}</span>
        {{ isLocating ? '定位中...' : '重新定位' }}
      </button>
    </div>

    <!-- 设施类型选择 -->
    <div class="type-selector">
      <button
          v-for="type in facilityTypes"
          :key="type.value"
          :class="['type-btn', { active: selectedFacility === type.value }]"
          @click="selectedFacility = type.value"
      >
        <span class="type-icon">{{ type.icon }}</span>
        <span class="type-label">{{ type.label }}</span>
      </button>
    </div>

    <!-- 结果统计 -->
    <div class="result-stats" v-if="filteredFacilities.length > 0">
      <span class="result-count">共 {{ filteredFacilities.length }} 个{{ selectedFacility === 'parking' ? '停车场' : '卫生间' }}</span>
      <span class="result-hint">按距离排序</span>
    </div>

    <!-- 设施列表 -->
    <div class="facilities-list">
      <div v-for="facility in filteredFacilities" :key="facility.id" class="facility-card">
        <div class="card-header">
          <div class="facility-icon">
            {{ selectedFacility === 'parking' ? '🅿️' : '🚻' }}
          </div>
          <h3>{{ facility.name }}</h3>
          <span class="distance-badge">{{ facility.distance }}</span>
        </div>

        <div class="card-body">
          <div class="info-item">
            <div class="info-icon">📍</div>
            <div class="info-text">
              <span class="info-label">地址</span>
              <span class="info-value">{{ facility.address }}</span>
            </div>
          </div>

          <!-- 停车场特有信息 -->
          <template v-if="selectedFacility === 'parking'">
            <div class="info-item">
              <div class="info-icon">🕐</div>
              <div class="info-text">
                <span class="info-label">开放时间</span>
                <span class="info-value">{{ facility.openHours }}</span>
              </div>
            </div>
            <div class="parking-status">
              <div class="status-header">
                <span class="status-label">车位状态</span>
                <span class="status-count">
                  剩余 {{ facility.availableSpaces }} / {{ facility.totalSpaces }}
                </span>
              </div>
              <div class="progress-bar">
                <div
                    class="progress-fill"
                    :style="{ width: getAvailablePercent(facility.availableSpaces!, facility.totalSpaces!) + '%' }"
                    :class="{
                    'high': getAvailablePercent(facility.availableSpaces!, facility.totalSpaces!) > 50,
                    'medium': getAvailablePercent(facility.availableSpaces!, facility.totalSpaces!) <= 50 && getAvailablePercent(facility.availableSpaces!, facility.totalSpaces!) > 20,
                    'low': getAvailablePercent(facility.availableSpaces!, facility.totalSpaces!) <= 20
                  }"
                ></div>
              </div>
            </div>
          </template>

          <!-- 卫生间特有信息 -->
          <template v-else>
            <div class="info-item">
              <div class="info-icon">✨</div>
              <div class="info-text">
                <span class="info-label">卫生状况</span>
                <span class="info-value">
                  {{ facility.cleanliness }}
                  <span class="cleanliness-badge" :class="{
                    'excellent': facility.cleanliness === '非常干净',
                    'good': facility.cleanliness === '干净'
                  }">
                    {{ facility.cleanliness === '非常干净' ? '优秀' : '良好' }}
                  </span>
                </span>
              </div>
            </div>
            <div class="info-item">
              <div class="info-icon">🛠️</div>
              <div class="info-text">
                <span class="info-label">配套设施</span>
                <span class="info-value">{{ facility.facilities }}</span>
              </div>
            </div>
          </template>
        </div>

        <div class="card-footer">
          <button class="nav-btn" @click="alert('导航功能开发中')">
            <span>🧭</span> 导航前往
          </button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="filteredFacilities.length === 0" class="empty-state">
        <div class="empty-icon">🗺️</div>
        <p>附近暂无{{ selectedFacility === 'parking' ? '停车场' : '卫生间' }}</p>
        <p class="empty-hint">试试其他设施类型</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.nearby-facilities-container {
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

/* 定位卡片 */
.location-card {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  padding: 1rem 1.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.location-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.location-icon {
  font-size: 1.2rem;
}

.location-text {
  display: flex;
  flex-direction: column;
}

.location-label {
  font-size: 0.7rem;
  color: #aaa;
}

.location-value {
  font-size: 0.9rem;
  font-weight: 500;
  color: #2c2416;
}

.locate-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  padding: 0.5rem 1.2rem;
  border-radius: 40px;
  font-size: 0.85rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.locate-btn:hover:not(:disabled) {
  border-color: #d9b382;
  color: #b45f2b;
  background: #f5f0ea;
}

.locate-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 设施类型选择器 */
.type-selector {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.type-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.8rem;
  background: white;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.95rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.type-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
}

.type-btn.active {
  background: #b45f2b;
  border-color: #b45f2b;
  color: white;
}

.type-icon {
  font-size: 1.1rem;
}

/* 结果统计 */
.result-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding: 0 0.25rem;
}

.result-count {
  font-size: 0.85rem;
  color: #888;
}

.result-hint {
  font-size: 0.7rem;
  color: #bbb;
}

/* 设施列表 */
.facilities-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

/* 设施卡片 */
.facility-card {
  background: white;
  border-radius: 24px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  transition: all 0.3s ease;
}

.facility-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.2rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.facility-icon {
  font-size: 1.3rem;
}

.card-header h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
  flex: 1;
}

.distance-badge {
  font-size: 0.7rem;
  color: #b45f2b;
  background: rgba(217, 179, 130, 0.1);
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
}

.card-body {
  padding: 1rem 1.2rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.info-item {
  display: flex;
  gap: 0.75rem;
  align-items: flex-start;
}

.info-icon {
  font-size: 0.9rem;
  flex-shrink: 0;
  margin-top: 0.1rem;
}

.info-text {
  flex: 1;
  min-width: 0;
}

.info-label {
  display: block;
  font-size: 0.65rem;
  color: #aaa;
  margin-bottom: 0.2rem;
}

.info-value {
  font-size: 0.85rem;
  color: #4a4a4a;
  line-height: 1.4;
  word-break: break-word;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.5rem;
}

/* 车位状态 */
.parking-status {
  margin-top: 0.25rem;
}

.status-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 0.4rem;
}

.status-label {
  font-size: 0.7rem;
  color: #aaa;
}

.status-count {
  font-size: 0.7rem;
  font-weight: 500;
  color: #b45f2b;
}

.progress-bar {
  height: 6px;
  background: #f0ebe4;
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.progress-fill.high {
  background: #4caf50;
}

.progress-fill.medium {
  background: #ff9800;
}

.progress-fill.low {
  background: #f44336;
}

/* 卫生状况徽章 */
.cleanliness-badge {
  font-size: 0.65rem;
  padding: 0.15rem 0.5rem;
  border-radius: 40px;
}

.cleanliness-badge.excellent {
  background: #e8f5e9;
  color: #2e7d32;
}

.cleanliness-badge.good {
  background: #e3f2fd;
  color: #1565c0;
}

.card-footer {
  padding: 0.8rem 1.2rem 1rem;
  border-top: 1px solid #f0ebe4;
}

.nav-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  padding: 0.6rem;
  border-radius: 40px;
  font-size: 0.8rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.nav-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
  background: #f5f0ea;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 3rem 2rem;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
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
}

/* 响应式 */
@media (max-width: 768px) {
  .nearby-facilities-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .location-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .locate-btn {
    align-self: stretch;
    justify-content: center;
  }

  .type-selector {
    gap: 0.75rem;
  }

  .type-btn {
    padding: 0.6rem;
    font-size: 0.85rem;
  }

  .card-header {
    padding: 0.8rem 1rem;
  }

  .card-header h3 {
    font-size: 0.9rem;
  }

  .card-body {
    padding: 0.8rem 1rem;
  }

  .info-value {
    font-size: 0.8rem;
  }
}
</style>