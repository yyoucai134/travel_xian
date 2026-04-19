<script setup lang="ts">
import { ref } from 'vue';

// 定义设施类型接口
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
const selectedFacility = ref('parking'); // parking, restroom
const isLocating = ref(false);
const facilities = ref<Facility[]>([
  {
    id: '1',
    name: '大雁塔地下停车场',
    type: 'parking',
    distance: '350米',
    address: '西安市雁塔区大雁塔南广场',
    availableSpaces: '120个',
    totalSpaces: '300个',
    openHours: '24小时'
  },
  {
    id: '2',
    name: '大唐芙蓉园停车场',
    type: 'parking',
    distance: '800米',
    address: '西安市雁塔区芙蓉西路99号',
    availableSpaces: '85个',
    totalSpaces: '200个',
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
  { value: 'parking', label: '停车场' },
  { value: 'restroom', label: '卫生间' }
];

const locateMe = () => {
  isLocating.value = true;
  // 模拟定位过程
  setTimeout(() => {
    currentLocation.value = '您的当前位置';
    isLocating.value = false;
  }, 1500);
};

// 过滤设施
const filteredFacilities = ref<Facility[]>([]);
const updateFilteredFacilities = () => {
  filteredFacilities.value = facilities.value.filter(facility => facility.type === selectedFacility.value);
};

// 初始化过滤
updateFilteredFacilities();
</script>

<template>
  <div class="nearby-facilities">
    <div class="page-header">
      <h2>附近设施查询</h2>
      <p class="subtitle">基于定位寻找附近停车场、卫生间等设施</p>
    </div>
    
    <div class="location-section">
      <div class="location-info">
        <span class="location-label">当前位置：</span>
        <span class="location-value">{{ currentLocation }}</span>
      </div>
      <button 
        class="locate-btn" 
        @click="locateMe" 
        :disabled="isLocating"
      >
        {{ isLocating ? '定位中...' : '定位我' }}
      </button>
    </div>
    
    <div class="filter-section">
      <label for="facility-type">设施类型：</label>
      <select id="facility-type" v-model="selectedFacility" @change="updateFilteredFacilities">
        <option v-for="type in facilityTypes" :key="type.value" :value="type.value">
          {{ type.label }}
        </option>
      </select>
    </div>
    
    <div class="facilities-list">
      <div v-for="facility in filteredFacilities" :key="facility.id" class="facility-card">
        <h3>{{ facility.name }}</h3>
        <div class="facility-details">
          <div class="detail-item">
            <span class="label">距离：</span>
            <span class="value">{{ facility.distance }}</span>
          </div>
          <div class="detail-item">
            <span class="label">地址：</span>
            <span class="value">{{ facility.address }}</span>
          </div>
          <div v-if="facility.type === 'parking'" class="detail-item">
            <span class="label">可用车位：</span>
            <span class="value">{{ facility.availableSpaces }} / {{ facility.totalSpaces }}</span>
          </div>
          <div v-if="facility.type === 'parking'" class="detail-item">
            <span class="label">开放时间：</span>
            <span class="value">{{ facility.openHours }}</span>
          </div>
          <div v-if="facility.type === 'restroom'" class="detail-item">
            <span class="label">卫生状况：</span>
            <span class="value">{{ facility.cleanliness }}</span>
          </div>
          <div v-if="facility.type === 'restroom'" class="detail-item">
            <span class="label">设施：</span>
            <span class="value">{{ facility.facilities }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.nearby-facilities {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 3rem;
  padding: 2rem 0;
  background: linear-gradient(135deg, #f8f5f0 0%, #f0ebe3 100%);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

h2 {
  color: #8b4513;
  margin-bottom: 0.5rem;
  font-size: 2rem;
  font-weight: 700;
}

.subtitle {
  color: #666;
  margin-bottom: 0;
  font-size: 1.1rem;
}

.location-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 1.5rem;
}

.location-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.location-label {
  font-weight: 500;
  color: #666;
}

.location-value {
  color: #3d2914;
  font-weight: 600;
}

.locate-btn {
  padding: 0.5rem 1.5rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
}

.locate-btn:hover:not(:disabled) {
  background: #6b4423;
}

.locate-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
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
}

.filter-section label {
  font-weight: 500;
  color: #333;
}

.filter-section select {
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  flex: 1;
  max-width: 200px;
}

.facilities-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.facility-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s;
}

.facility-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.facility-card h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1rem;
}

.facility-details {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.detail-item {
  display: flex;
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

@media (max-width: 768px) {
  .location-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 1rem;
  }
  
  .filter-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.75rem;
  }
  
  .filter-section select {
    width: 100%;
    max-width: none;
  }
  
  .facilities-list {
    grid-template-columns: 1fr;
  }
}
</style>