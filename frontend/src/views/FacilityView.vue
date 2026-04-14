<template>
  <div class="facility">
    <!-- 页面标题 -->
    <div class="facility-header">
      <h2 class="main-title">附近设施查找</h2>
      <p class="subtitle">根据您的位置查找附近的卫生间、停车场和医院</p>
    </div>
    
    <div class="facility-content">
      <!-- 设施类型选择 -->
      <div class="facility-selector">
        <div class="selector-title">选择设施类型：</div>
        <div class="selector-buttons">
          <button 
            v-for="type in facilityTypes" 
            :key="type.value"
            :class="['selector-btn', { active: selectedType === type.value }]"
            @click="selectFacilityType(type.value)"
          >
            {{ type.label }}
          </button>
        </div>
      </div>
      
      <!-- 内容区域 -->
      <div class="content-area">
        <!-- 地图容器 -->
        <div class="map-container">
          <div id="map" class="map"></div>
          <div id="panel" class="route-panel"></div>
          <!-- 加载状态 -->
          <div v-if="loading" class="loading-overlay">
            <div class="loading-spinner"></div>
            <p>正在获取位置和设施数据...</p>
          </div>
          
          <!-- 错误信息 -->
          <div v-else-if="error" class="error-overlay">
            <p>{{ error }}</p>
            <button class="retry-btn" @click="initMap">重试</button>
          </div>
        </div>
        
        <!-- 设施列表 -->
        <div class="facility-list">
          <h3 class="list-title">附近{{ getFacilityTypeName(selectedType) }}（{{ facilities.length }}个）</h3>
          <div v-if="loading" class="loading">
            <div class="loading-spinner"></div>
            <p>正在获取设施数据...</p>
          </div>
          
          <div v-else-if="error" class="error">
            <p>{{ error }}</p>
            <button class="retry-btn" @click="initMap">重试</button>
          </div>
          
          <div v-else class="facility-items">
            <div 
              v-for="(facility, index) in facilities" 
              :key="index"
              class="facility-item"
              @click="showFacilityDetail(facility)"
            >
              <div class="facility-name">{{ facility.name }}</div>
              <div class="facility-address">{{ facility.address }}</div>
              <div class="facility-distance">{{ facility.distance }}米</div>
              <div v-if="selectedType === 'parking' && facility.availableSpaces !== undefined" class="facility-spaces">
                剩余车位：{{ facility.availableSpaces }}个
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 导航确认弹窗 -->
    <div v-if="showNavigationDialog" class="navigation-dialog">
      <div class="dialog-content">
        <h3>导航到{{ selectedFacility?.name }}</h3>
        <p>是否需要导航到该设施？</p>
        <div class="dialog-buttons">
          <button class="cancel-btn" @click="showNavigationDialog = false">取消</button>
          <button class="navigate-btn" @click="navigateToFacility">导航</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { getNearbyFacilities } from '../api/travel';

// 声明AMap类型
declare global {
  interface Window {
    AMap: any;
  }
}

// 响应式数据
const loading = ref(true);
const error = ref<string | null>(null);
const selectedType = ref('toilet');
const facilities = ref<any[]>([]);
let map: any = null;
let markers: any[] = [];
const showNavigationDialog = ref(false);
const selectedFacility = ref<any>(null);

// 设施类型选项
const facilityTypes = [
  { label: '卫生间', value: 'toilet' },
  { label: '停车场', value: 'parking' },
  { label: '医院', value: 'hospital' }
];

// 初始化地图
const initMap = () => {
  loading.value = true;
  error.value = null;
  
  console.log('开始初始化地图');
  
  // 检查浏览器是否支持地理定位
  if (!navigator.geolocation) {
    console.log('浏览器不支持地理定位，使用默认位置');
    // 使用默认位置（西安市中心）
    const defaultLatitude = 34.2658;
    const defaultLongitude = 108.9545;
    // 使用setTimeout确保地图容器已经渲染
    setTimeout(() => {
      console.log('使用默认位置初始化地图');
      initAMap(defaultLatitude, defaultLongitude);
      searchNearbyFacilities(defaultLatitude, defaultLongitude, selectedType.value);
    }, 100);
    return;
  }
  
  console.log('浏览器支持地理定位，开始请求位置权限');
  
  // 获取用户位置，设置10秒超时
  const positionOptions = {
    enableHighAccuracy: true,
    timeout: 10000,
    maximumAge: 0
  };
  
  try {
    navigator.geolocation.getCurrentPosition(
      (position) => {
        console.log('位置获取成功', position);
        const latitude = position.coords.latitude;
        const longitude = position.coords.longitude;
        
        // 使用setTimeout确保地图容器已经渲染
        setTimeout(() => {
          console.log('位置获取成功，初始化地图');
          // 初始化高德地图
          initAMap(latitude, longitude);
          
          // 查询附近设施
          searchNearbyFacilities(latitude, longitude, selectedType.value);
        }, 100);
      },
      (err) => {
        console.error('位置获取失败', err);
        // 使用默认位置（西安市中心）
        const defaultLatitude = 34.2658;
        const defaultLongitude = 108.9545;
        error.value = '获取位置失败，使用默认位置（西安市中心）';
        
        // 使用setTimeout确保地图容器已经渲染
        setTimeout(() => {
          console.log('位置获取失败，使用默认位置初始化地图');
          initAMap(defaultLatitude, defaultLongitude);
          searchNearbyFacilities(defaultLatitude, defaultLongitude, selectedType.value);
        }, 100);
      },
      positionOptions
    );
  } catch (err) {
    console.error('位置请求异常', err);
    // 使用默认位置（西安市中心）
    const defaultLatitude = 34.2658;
    const defaultLongitude = 108.9545;
    error.value = '位置请求异常，使用默认位置（西安市中心）';
    
    // 使用setTimeout确保地图容器已经渲染
    setTimeout(() => {
      console.log('位置请求异常，使用默认位置初始化地图');
      initAMap(defaultLatitude, defaultLongitude);
      searchNearbyFacilities(defaultLatitude, defaultLongitude, selectedType.value);
    }, 100);
  }
};

// 初始化高德地图
const initAMap = (latitude: number, longitude: number) => {
  console.log('初始化高德地图', { latitude, longitude });
  // 确保高德地图SDK已加载
  if (!window.AMap) {
    console.error('高德地图SDK未加载');
    error.value = '高德地图SDK加载失败';
    loading.value = false;
    return;
  }
  
  // 检查地图容器是否存在
  const mapContainer = document.getElementById('map');
  if (!mapContainer) {
    console.error('地图容器div不存在');
    error.value = '地图容器未找到';
    loading.value = false;
    return;
  }
  
  try {
    // 创建地图实例
    map = new window.AMap.Map('map', {
      center: [longitude, latitude],
      zoom: 17, // 进一步提高缩放级别
      resizeEnable: true,
      // 不设置mapStyle，使用默认样式
      features: ['bg', 'road', 'building', 'point', 'label', 'district', 'boundary'] // 显示所有必要要素
    });
    
    // 添加地图控件
    map.addControl(new window.AMap.Scale({
      position: 'LB' // 左下角
    }));
    
    map.addControl(new window.AMap.ToolBar({
      position: 'RB', // 右下角
      offset: new window.AMap.Pixel(10, 100) // 偏移
    }));
    
    // 添加地图类型切换控件
    map.addControl(new window.AMap.MapType({
      defaultType: 0, // 默认地图类型：0-标准地图，1-卫星地图，2-混合地图
      showTraffic: true // 显示交通状况
    }));
    
    // 添加定位控件
    map.addControl(new window.AMap.Geolocation({
      enableHighAccuracy: true, // 启用高精度定位
      timeout: 10000, // 定位超时时间
      buttonPosition: 'RB', // 定位按钮位置
      buttonOffset: new window.AMap.Pixel(10, 20), // 定位按钮偏移
      zoomToAccuracy: true // 定位成功后自动缩放到定位点
    }));
    
    // 添加建筑物图层
    map.add(new window.AMap.Buildings({
      zooms: [16, 20],
      heightFactor: 2 // 建筑物高度因子
    }));
    
    // 添加当前位置标记
    const marker = new window.AMap.Marker({
      position: [longitude, latitude],
      title: '当前位置',
      icon: new window.AMap.Icon({
        size: new window.AMap.Size(40, 40),
        image: '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png',
        imageSize: new window.AMap.Size(40, 40)
      }),
      animation: 'AMAP_ANIMATION_DROP' // 添加下落动画
    });
    marker.setMap(map);
    console.log('地图初始化成功');
  } catch (err) {
    console.error('地图初始化失败', err);
    error.value = '地图初始化失败';
    loading.value = false;
  }
};

// 查询附近设施
const searchNearbyFacilities = async (latitude: number, longitude: number, type: string) => {
  console.log('查询附近设施', { latitude, longitude, type });
  try {
    loading.value = true;
    error.value = null;
    
    const response = await getNearbyFacilities(latitude, longitude, type);
    console.log('API响应', response);
    
    if (response.code === 0 && response.data) {
      const data = response.data;
      if (data.pois && Array.isArray(data.pois)) {
        // 处理设施数据
        facilities.value = data.pois.map((poi: any) => {
          const facility: any = {
            name: poi.name,
            address: poi.address || '地址未知',
            distance: poi.distance,
            location: poi.location.split(',').map(Number)
          };
          
          // 为停车场添加模拟的剩余车位信息
          if (type === 'parking') {
            // 生成随机的剩余车位数（0-100之间）
            facility.availableSpaces = Math.floor(Math.random() * 101);
          }
          
          return facility;
        });
        console.log('设施数据', facilities.value);
        
        // 在地图上标记设施
        addMarkersToMap();
      } else {
        facilities.value = [];
        console.log('没有设施数据');
      }
    } else {
      error.value = response.message || '获取附近设施失败';
      console.error('获取附近设施失败', response.message);
    }
  } catch (err) {
    console.error('获取附近设施异常', err);
    error.value = '查询附近设施失败';
  } finally {
    loading.value = false;
    console.log('加载状态已更新为false');
  }
};

// 在地图上添加设施标记
const addMarkersToMap = () => {
  console.log('在地图上添加设施标记', facilities.value);
  // 检查地图是否初始化
  if (!map) {
    console.error('地图未初始化，无法添加标记');
    return;
  }
  
  // 清除之前的标记
  if (markers.length > 0) {
    markers.forEach(marker => marker.setMap(null));
    markers = [];
  }
  
  // 添加新标记
  facilities.value.forEach(facility => {
    try {
      const marker = new window.AMap.Marker({
        position: facility.location,
        title: facility.name,
        icon: new window.AMap.Icon({
          size: new window.AMap.Size(30, 30),
          image: getMarkerIcon(selectedType.value),
          imageSize: new window.AMap.Size(30, 30)
        }),
        animation: 'AMAP_ANIMATION_DROP' // 添加下落动画
      });
      
      // 添加点击事件
      marker.on('click', () => {
        // 创建信息窗口
        const infoContent = `
          <div style="padding: 10px;">
            <h3>${facility.name}</h3>
            <p>地址：${facility.address}</p>
            <p>距离：${facility.distance}米</p>
            ${facility.availableSpaces !== undefined ? `<p>剩余车位：${facility.availableSpaces}个</p>` : ''}
            <button onclick="navigateToFacility(${facility.location[0]}, ${facility.location[1]})" style="margin-top: 10px; padding: 5px 10px; background-color: #1890ff; color: white; border: none; border-radius: 4px; cursor: pointer;">导航</button>
          </div>
        `;
        
        const infoWindow = new window.AMap.InfoWindow({
          content: infoContent,
          offset: new window.AMap.Pixel(0, -30)
        });
        
        infoWindow.open(map, facility.location);
      });
      
      marker.setMap(map);
      markers.push(marker);
    } catch (err) {
      console.error('添加标记失败', err);
    }
  });
  
  // 添加标记集群
  if (window.AMap.MarkerCluster && markers.length > 0) {
    try {
      new window.AMap.MarkerCluster(map, markers, {
        gridSize: 80, // 网格大小
        maxZoom: 18, // 最大聚合级别
        styles: [
          {
            url: '//a.amap.com/jsapi_demos/static/images/blue.png',
            size: new window.AMap.Size(30, 30),
            offset: new window.AMap.Pixel(-15, -15)
          }
        ]
      });
    } catch (err) {
      console.error('添加标记集群失败', err);
    }
  }
  
  console.log('标记添加完成');
};

// 获取标记图标
const getMarkerIcon = (type: string) => {
  switch (type) {
    case 'toilet':
      return '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-red.png';
    case 'parking':
      return '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-blue.png';
    case 'hospital':
      return '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-green.png';
    default:
      return '//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png';
  }
};

// 选择设施类型
const selectFacilityType = (type: string) => {
  selectedType.value = type;
  
  // 重新查询附近设施
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (position) => {
        const latitude = position.coords.latitude;
        const longitude = position.coords.longitude;
        searchNearbyFacilities(latitude, longitude, type);
      },
      () => {
        error.value = '获取位置失败，请检查位置权限设置';
      }
    );
  }
};

// 显示设施详情
const showFacilityDetail = (facility: any) => {
  selectedFacility.value = facility;
  showNavigationDialog.value = true;
};

// 导航到设施
const navigateToFacility = () => {
  if (!selectedFacility.value || !map) {
    console.error('没有选择设施或地图未初始化');
    alert('请先选择一个设施');
    return;
  }
  
  // 获取当前位置
  if (!navigator.geolocation) {
    console.error('浏览器不支持地理定位');
    alert('浏览器不支持地理定位，请手动导航');
    return;
  }
  
  navigator.geolocation.getCurrentPosition(
    (position) => {
      const userLat = position.coords.latitude;
      const userLng = position.coords.longitude;
      const destLng = selectedFacility.value.location[0];
      const destLat = selectedFacility.value.location[1];
      
      console.log('开始导航规划', { userLng, userLat, destLng, destLat });
      
      // 直接使用外部导航，不再尝试地图内导航
      openExternalNavigation(userLng, userLat, destLng, destLat);
      
      showNavigationDialog.value = false;
    },
    (err) => {
      console.error('获取位置失败', err);
      alert('获取位置失败，请检查位置权限设置');
    }
  );
};

// 打开外部导航
const openExternalNavigation = (userLng: number, userLat: number, destLng: number, destLat: number) => {
  // 使用高德地图web端导航
  const url = `https://uri.amap.com/navigation?from=${userLng},${userLat},我的位置&to=${destLng},${destLat},${selectedFacility.value.name}&mode=car&policy=1&coordinate=gaode&callnative=1`;
  console.log('打开外部导航:', url);
  window.open(url, '_blank');
};

// 获取设施类型名称
const getFacilityTypeName = (type: string) => {
  const facilityType = facilityTypes.find(item => item.value === type);
  return facilityType ? facilityType.label : '';
};

// 生命周期钩子
onMounted(() => {
  // 加载高德地图SDK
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
  // 清理地图实例
  if (map) {
    map.destroy();
  }
});
</script>

<style scoped>
.facility {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
}

/* 页面标题 */
.facility-header {
  margin-bottom: 2rem;
  text-align: center;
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

/* 加载状态 */
.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  gap: 1rem;
}

.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  border-radius: 8px;
  z-index: 10;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 错误信息 */
.error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  gap: 1rem;
  color: #e74c3c;
}

.error-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.9);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  border-radius: 8px;
  z-index: 10;
  padding: 1rem;
}

.retry-btn {
  padding: 0.5rem 1rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.retry-btn:hover {
  background: #5a3e20;
}

.facility-content {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* 设施类型选择 */
.facility-selector {
  margin-bottom: 1rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  justify-content: center;
}

.selector-title {
  font-weight: 500;
  color: #333;
}

.selector-buttons {
  display: flex;
  gap: 1rem;
}

.selector-btn {
  padding: 0.5rem 1.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: white;
  cursor: pointer;
  transition: all 0.3s;
}

.selector-btn:hover {
  border-color: #3d2914;
  color: #3d2914;
}

.selector-btn.active {
  background: #3d2914;
  color: white;
  border-color: #3d2914;
}

.content-area {
  display: flex;
  gap: 2rem;
}

/* 地图容器 */
.map-container {
  flex: 1;
  min-width: 600px;
  position: relative;
}

.map {
  width: 100%;
  height: 600px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.route-panel {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 280px;
  max-height: 400px;
  overflow-y: auto;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 10;
  padding: 10px;
}

/* 设施列表 */
.facility-list {
  flex: 0 0 300px;
  max-height: 600px;
  overflow-y: auto;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 1rem;
}

.list-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 1rem;
  text-align: center;
}

.facility-items {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.facility-item {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  transform-style: preserve-3d;
  transform: perspective(1000px) rotateX(0deg) rotateY(0deg);
  cursor: pointer;
}

.facility-item:hover {
  transform: perspective(1000px) rotateX(5deg) rotateY(5deg) translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.facility-item:active {
  transform: perspective(1000px) rotateX(0deg) rotateY(0deg) translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.facility-name {
  font-weight: 600;
  color: #333;
  margin-bottom: 0.5rem;
}

.facility-address {
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 0.5rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.facility-distance {
  font-size: 0.875rem;
  color: #3d2914;
  font-weight: 500;
}

/* 导航弹窗样式 */
.navigation-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog-content {
  background-color: white;
  border-radius: 8px;
  padding: 2rem;
  width: 400px;
  max-width: 90%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.dialog-content h3 {
  margin-bottom: 1rem;
  color: #333;
}

.dialog-content p {
  margin-bottom: 2rem;
  color: #666;
}

.dialog-buttons {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.cancel-btn {
  padding: 0.5rem 1.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  border-color: #999;
}

.navigate-btn {
  padding: 0.5rem 1.5rem;
  border: 1px solid #3d2914;
  border-radius: 4px;
  background-color: #3d2914;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.navigate-btn:hover {
  background-color: #5a3e20;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .facility {
    padding: 1rem;
  }
  
  .facility-selector {
    flex-direction: column;
    align-items: center;
  }
  
  .selector-buttons {
    width: 100%;
    justify-content: space-between;
  }
  
  .selector-btn {
    flex: 1;
    text-align: center;
  }
  
  .content-area {
    flex-direction: column;
  }
  
  .map-container {
    min-width: 100%;
  }
  
  .map {
    height: 400px;
  }
  
  .facility-list {
    flex: 1;
    max-height: 400px;
  }
}
</style>
