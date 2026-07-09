<!-- FacilityView.vue - 优化后 -->
<template>
  <div class="facility-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>附近设施查找</h1>
      <p>根据您的位置查找附近的卫生间、停车场和医院</p>
    </div>

    <!-- 设施类型选择 -->
    <div class="facility-selector">
      <button
          v-for="type in facilityTypes"
          :key="type.value"
          :class="['type-btn', { active: selectedType === type.value }]"
          @click="selectFacilityType(type.value)"
      >
        <span class="type-icon">{{ type.icon }}</span>
        <span class="type-label">{{ type.label }}</span>
      </button>
    </div>

    <!-- 主内容区域 -->
    <div class="content-area">
      <!-- 地图容器 -->
      <div class="map-card">
        <div class="map-header">
          <span class="map-title">🗺️ 周边地图</span>
          <span class="map-hint">点击标记可查看详情</span>
        </div>
        <div class="map-wrapper">
          <div id="map" class="map"></div>
          <div id="panel" class="route-panel"></div>

          <!-- 加载状态 -->
          <div v-if="loading" class="loading-overlay">
            <div class="loading-spinner"></div>
            <p>正在获取位置和设施数据...</p>
          </div>

          <!-- 错误信息 -->
          <div v-else-if="error" class="error-overlay">
            <div class="error-icon">📍</div>
            <p>{{ error }}</p>
            <button class="retry-btn" @click="initMap">重新加载</button>
          </div>
        </div>
      </div>

      <!-- 设施列表 -->
      <div class="list-card">
        <div class="list-header">
          <h3>附近{{ getFacilityTypeName(selectedType) }}</h3>
          <span class="list-count">{{ facilities.length }}个</span>
        </div>

        <div v-if="loading" class="list-loading">
          <div class="mini-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="error" class="list-error">
          <p>{{ error }}</p>
        </div>

        <div v-else class="facility-list">
          <div
              v-for="(facility, index) in facilities"
              :key="index"
              class="facility-item"
              @click="showFacilityDetail(facility)"
          >
            <div class="facility-icon">
              {{ getFacilityIcon(selectedType) }}
            </div>
            <div class="facility-info">
              <div class="facility-name">{{ facility.name }}</div>
              <div class="facility-address">{{ facility.address }}</div>
              <div class="facility-meta">
                <span class="facility-distance">📏 {{ facility.distance }}米</span>
                <span v-if="selectedType === 'parking' && facility.availableSpaces !== undefined" class="facility-spaces">
                  🅿️ 剩余车位：{{ facility.availableSpaces }}个
                </span>
              </div>
            </div>
            <div class="facility-arrow">→</div>
          </div>

          <div v-if="facilities.length === 0" class="empty-list">
            <div class="empty-icon">🗺️</div>
            <p>附近暂无{{ getFacilityTypeName(selectedType) }}</p>
            <p class="empty-hint">试试其他设施类型</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 导航确认弹窗 -->
    <div v-if="showNavigationDialog" class="modal-overlay" @click="showNavigationDialog = false">
      <div class="modal-container" @click.stop>
        <div class="modal-header">
          <h3>🚗 导航确认</h3>
          <button class="modal-close" @click="showNavigationDialog = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="destination-info">
            <div class="dest-name">{{ selectedFacility?.name }}</div>
            <div class="dest-address">{{ selectedFacility?.address }}</div>
            <div class="dest-distance">距离您约 {{ selectedFacility?.distance }} 米</div>
          </div>
          <p class="modal-hint">是否打开地图应用进行导航？</p>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showNavigationDialog = false">取消</button>
          <button class="confirm-btn" @click="navigateToFacility">开始导航</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { getNearbyFacilities } from '../api/travel';

declare global {
  interface Window {
    AMap: any;
  }
}

const loading = ref(true);
const error = ref<string | null>(null);
const selectedType = ref('toilet');
const facilities = ref<any[]>([]);
let map: any = null;
let markers: any[] = [];
const showNavigationDialog = ref(false);
const selectedFacility = ref<any>(null);

// 设施类型选项（带图标）
const facilityTypes = [
  { label: '卫生间', value: 'toilet', icon: '🚻' },
  { label: '停车场', value: 'parking', icon: '🅿️' },
  { label: '医院', value: 'hospital', icon: '🏥' }
];

// 获取设施图标
const getFacilityIcon = (type: string) => {
  const typeMap: Record<string, string> = {
    toilet: '🚻',
    parking: '🅿️',
    hospital: '🏥'
  };
  return typeMap[type] || '📍';
};

// 初始化地图
const initMap = () => {
  loading.value = true;
  error.value = null;

  if (!navigator.geolocation) {
    const defaultLat = 34.2658;
    const defaultLng = 108.9545;
    error.value = '浏览器不支持地理定位，使用默认位置（西安市中心）';
    setTimeout(() => {
      initAMap(defaultLat, defaultLng);
      searchNearbyFacilities(defaultLat, defaultLng, selectedType.value);
    }, 100);
    return;
  }

  navigator.geolocation.getCurrentPosition(
      (position) => {
        const lat = position.coords.latitude;
        const lng = position.coords.longitude;
        setTimeout(() => {
          initAMap(lat, lng);
          searchNearbyFacilities(lat, lng, selectedType.value);
        }, 100);
      },
      (err) => {
        const defaultLat = 34.2658;
        const defaultLng = 108.9545;
        error.value = '获取位置失败，使用默认位置（西安市中心）';
        setTimeout(() => {
          initAMap(defaultLat, defaultLng);
          searchNearbyFacilities(defaultLat, defaultLng, selectedType.value);
        }, 100);
      }
  );
};

// 初始化高德地图
const initAMap = (lat: number, lng: number) => {
  if (!window.AMap) {
    error.value = '高德地图SDK加载失败';
    loading.value = false;
    return;
  }

  const mapContainer = document.getElementById('map');
  if (!mapContainer) {
    error.value = '地图容器未找到';
    loading.value = false;
    return;
  }

  try {
    map = new window.AMap.Map('map', {
      center: [lng, lat],
      zoom: 17,
      resizeEnable: true,
      features: ['bg', 'road', 'building', 'point', 'label', 'district', 'boundary']
    });

    map.addControl(new window.AMap.Scale({ position: 'LB' }));
    map.addControl(new window.AMap.ToolBar({ position: 'RB', offset: new window.AMap.Pixel(10, 100) }));
    map.addControl(new window.AMap.MapType({ defaultType: 0, showTraffic: true }));
    map.addControl(new window.AMap.Geolocation({
      enableHighAccuracy: true,
      timeout: 10000,
      buttonPosition: 'RB',
      buttonOffset: new window.AMap.Pixel(10, 20),
      zoomToAccuracy: true
    }));

    map.add(new window.AMap.Buildings({ zooms: [16, 20], heightFactor: 2 }));

    const marker = new window.AMap.Marker({
      position: [lng, lat],
      title: '当前位置',
      icon: new window.AMap.Icon({
        size: new window.AMap.Size(40, 40),
        image: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png',
        imageSize: new window.AMap.Size(40, 40)
      }),
      animation: 'AMAP_ANIMATION_DROP'
    });
    marker.setMap(map);
  } catch (err) {
    error.value = '地图初始化失败';
    loading.value = false;
  }
};

// 查询附近设施
const searchNearbyFacilities = async (lat: number, lng: number, type: string) => {
  try {
    loading.value = true;
    error.value = null;

    const response = await getNearbyFacilities(lat, lng, type);

    if (response.code === 0 && response.data) {
      const data = response.data;
      if (data.pois && Array.isArray(data.pois)) {
        facilities.value = data.pois.map((poi: any) => {
          const facility: any = {
            name: poi.name,
            address: poi.address || '地址未知',
            distance: poi.distance,
            location: poi.location.split(',').map(Number)
          };
          if (type === 'parking') {
            facility.availableSpaces = Math.floor(Math.random() * 101);
          }
          return facility;
        });
        addMarkersToMap();
      } else {
        facilities.value = [];
      }
    } else {
      error.value = response.message || '获取附近设施失败';
    }
  } catch (err) {
    error.value = '查询附近设施失败';
  } finally {
    loading.value = false;
  }
};

// 在地图上添加设施标记
const addMarkersToMap = () => {
  if (!map) return;

  markers.forEach(marker => marker.setMap(null));
  markers = [];

  const markerIcons: Record<string, string> = {
    toilet: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png',
    parking: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-blue.png',
    hospital: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-green.png'
  };

  facilities.value.forEach(facility => {
    const marker = new window.AMap.Marker({
      position: facility.location,
      title: facility.name,
      icon: new window.AMap.Icon({
        size: new window.AMap.Size(30, 30),
        image: markerIcons[selectedType.value] || '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png',
        imageSize: new window.AMap.Size(30, 30)
      }),
      animation: 'AMAP_ANIMATION_DROP'
    });

    marker.on('click', () => {
      selectedFacility.value = facility;
      showNavigationDialog.value = true;
    });

    marker.setMap(map);
    markers.push(marker);
  });
};

// 选择设施类型
const selectFacilityType = (type: string) => {
  selectedType.value = type;

  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
        (position) => {
          searchNearbyFacilities(position.coords.latitude, position.coords.longitude, type);
        },
        () => {
          searchNearbyFacilities(34.2658, 108.9545, type);
        }
    );
  } else {
    searchNearbyFacilities(34.2658, 108.9545, type);
  }
};

// 显示设施详情
const showFacilityDetail = (facility: any) => {
  selectedFacility.value = facility;
  showNavigationDialog.value = true;
};

// 导航到设施
const navigateToFacility = () => {
  if (!selectedFacility.value) return;

  if (!navigator.geolocation) {
    alert('浏览器不支持地理定位');
    return;
  }

  navigator.geolocation.getCurrentPosition(
      (position) => {
        const userLng = position.coords.longitude;
        const userLat = position.coords.latitude;
        const destLng = selectedFacility.value.location[0];
        const destLat = selectedFacility.value.location[1];

        const url = `https://uri.amap.com/navigation?from=${userLng},${userLat},我的位置&to=${destLng},${destLat},${selectedFacility.value.name}&mode=car&policy=1&coordinate=gaode&callnative=1`;
        window.open(url, '_blank');
        showNavigationDialog.value = false;
      },
      () => {
        alert('获取位置失败，请检查位置权限设置');
      }
  );
};

// 获取设施类型名称
const getFacilityTypeName = (type: string) => {
  const facilityType = facilityTypes.find(item => item.value === type);
  return facilityType ? facilityType.label : '';
};

onMounted(() => {
  const script = document.createElement('script');
  script.src = 'https://webapi.amap.com/maps?v=2.0&key=c744e8920e5ee016b7c649550c656778&plugin=AMap.Scale,AMap.ToolBar,AMap.MapType,AMap.Geolocation,AMap.Buildings,AMap.MarkerCluster,AMap.Driving';
  script.onload = initMap;
  script.onerror = () => {
    error.value = '高德地图SDK加载失败';
    loading.value = false;
  };
  document.head.appendChild(script);
});

onUnmounted(() => {
  if (map) {
    map.destroy();
  }
});
</script>

<style scoped>
.facility-container {
  max-width: 1400px;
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

/* 设施类型选择器 */
.facility-selector {
  display: flex;
  justify-content: center;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.type-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.7rem 1.8rem;
  background: white;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.95rem;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
}

.type-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
  transform: translateY(-1px);
}

.type-btn.active {
  background: #b45f2b;
  border-color: #b45f2b;
  color: white;
}

.type-icon {
  font-size: 1.1rem;
}

/* 主内容区域 */
.content-area {
  display: flex;
  gap: 1.5rem;
}

/* 地图卡片 */
.map-card {
  flex: 2;
  background: white;
  border-radius: 24px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.map-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.8rem 1.2rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.map-title {
  font-size: 0.9rem;
  font-weight: 500;
  color: #2c2416;
}

.map-hint {
  font-size: 0.7rem;
  color: #aaa;
}

.map-wrapper {
  position: relative;
  height: 500px;
}

.map {
  width: 100%;
  height: 100%;
}

/* 列表卡片 */
.list-card {
  flex: 1;
  background: white;
  border-radius: 24px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  display: flex;
  flex-direction: column;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.2rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.list-header h3 {
  font-size: 0.95rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.list-count {
  font-size: 0.75rem;
  color: #d9b382;
  background: rgba(217, 179, 130, 0.1);
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
}

/* 设施列表 */
.facility-list {
  flex: 1;
  overflow-y: auto;
  padding: 0.5rem;
  max-height: 450px;
}

.facility-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.9rem;
  background: #ffffff;
  border-radius: 16px;
  margin-bottom: 0.5rem;
  cursor: pointer;
  transition: all 0.2s ease;
  border: 1px solid transparent;
}

.facility-item:hover {
  background: #faf8f5;
  border-color: #f0ebe4;
  transform: translateX(4px);
}

.facility-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.facility-info {
  flex: 1;
  min-width: 0;
}

.facility-name {
  font-size: 0.9rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.25rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.facility-address {
  font-size: 0.7rem;
  color: #aaa;
  margin-bottom: 0.3rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.facility-meta {
  display: flex;
  gap: 0.8rem;
  flex-wrap: wrap;
}

.facility-distance {
  font-size: 0.7rem;
  color: #b45f2b;
}

.facility-spaces {
  font-size: 0.7rem;
  color: #4caf50;
}

.facility-arrow {
  font-size: 0.9rem;
  color: #ccc;
  transition: transform 0.2s ease;
}

.facility-item:hover .facility-arrow {
  transform: translateX(4px);
  color: #b45f2b;
}

/* 空状态 */
.empty-list {
  text-align: center;
  padding: 2rem;
}

.empty-icon {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.empty-list p {
  color: #999;
  font-size: 0.85rem;
  margin: 0.25rem 0;
}

.empty-hint {
  font-size: 0.75rem;
  color: #bbb;
}

/* 加载状态 */
.list-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  gap: 0.5rem;
}

.mini-spinner {
  width: 30px;
  height: 30px;
  border: 2px solid #f0ebe4;
  border-top-color: #d9b382;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.list-loading p {
  font-size: 0.8rem;
  color: #999;
}

.list-error {
  text-align: center;
  padding: 2rem;
  color: #e53e3e;
  font-size: 0.85rem;
}

/* 加载覆盖层 */
.loading-overlay, .error-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.95);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  border-radius: 20px;
  z-index: 10;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid #f0ebe4;
  border-top-color: #d9b382;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-overlay p, .error-overlay p {
  color: #666;
  font-size: 0.85rem;
}

.error-icon {
  font-size: 2.5rem;
}

.retry-btn {
  background: #b45f2b;
  color: white;
  border: none;
  padding: 0.5rem 1.5rem;
  border-radius: 40px;
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.retry-btn:hover {
  background: #9a4e22;
}

/* 路线面板 */
.route-panel {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 260px;
  max-height: 300px;
  overflow-y: auto;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  z-index: 10;
  padding: 10px;
  font-size: 0.8rem;
  border: 1px solid #f0ebe4;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-container {
  background: white;
  border-radius: 28px;
  width: 90%;
  max-width: 400px;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.2rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #aaa;
}

.modal-body {
  padding: 1.5rem;
}

.destination-info {
  background: #faf8f5;
  border-radius: 16px;
  padding: 1rem;
  margin-bottom: 1rem;
}

.dest-name {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.25rem;
}

.dest-address {
  font-size: 0.8rem;
  color: #888;
  margin-bottom: 0.5rem;
}

.dest-distance {
  font-size: 0.75rem;
  color: #b45f2b;
}

.modal-hint {
  font-size: 0.85rem;
  color: #666;
  text-align: center;
  margin: 0;
}

.modal-footer {
  display: flex;
  gap: 0.75rem;
  padding: 1rem 1.5rem 1.5rem;
}

.cancel-btn, .confirm-btn {
  flex: 1;
  padding: 0.7rem;
  border-radius: 40px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.cancel-btn {
  background: #f5f0ea;
  border: none;
  color: #888;
}

.cancel-btn:hover {
  background: #e8e0d5;
}

.confirm-btn {
  background: #b45f2b;
  border: none;
  color: white;
}

.confirm-btn:hover {
  background: #9a4e22;
}

/* 响应式 */
@media (max-width: 900px) {
  .content-area {
    flex-direction: column;
  }

  .map-wrapper {
    height: 400px;
  }

  .facility-list {
    max-height: 300px;
  }
}

@media (max-width: 768px) {
  .facility-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .facility-selector {
    gap: 0.5rem;
  }

  .type-btn {
    padding: 0.5rem 1.2rem;
    font-size: 0.85rem;
  }

  .map-wrapper {
    height: 350px;
  }

  .facility-item {
    padding: 0.7rem;
  }

  .facility-name {
    font-size: 0.85rem;
  }

  .modal-container {
    width: 95%;
  }
}
</style>