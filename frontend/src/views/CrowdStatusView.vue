<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import {
  fetchHotAttractionsTraffic,
  searchTrafficByName,
  fetchTrafficByDistrict,
  type TrafficStatus
} from '../api/travel';

const router = useRouter();
const loading = ref(true);
const error = ref<string | null>(null);
const trafficList = ref<TrafficStatus[]>([]);
const searchKeyword = ref("");
const selectedDistrict = ref("");

// 西安所有区县
const districts = [
  "全部", "新城区", "碑林区", "莲湖区", "灞桥区", "未央区",
  "雁塔区", "阎良区", "临潼区", "长安区", "高陵区", "鄠邑区",
  "蓝田县", "周至县"
];

// 加载热门景点人流状态
const loadHotTraffic = async () => {
  loading.value = true;
  error.value = null;
  try {
    const res = await fetchHotAttractionsTraffic();
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    trafficList.value = res.data ?? [];
  } catch (e) {
    error.value = "请求失败，请确认后端已启动";
  } finally {
    loading.value = false;
  }
};

// 按名称搜索人流状态
const searchByName = async () => {
  if (!searchKeyword.value.trim()) {
    await loadHotTraffic();
    return;
  }
  loading.value = true;
  error.value = null;
  try {
    const res = await searchTrafficByName(searchKeyword.value.trim());
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    trafficList.value = res.data ?? [];
  } catch (e) {
    error.value = "搜索失败，请稍后重试";
  } finally {
    loading.value = false;
  }
};

// 按区县搜索人流状态
const searchByDistrict = async () => {
  if (!selectedDistrict.value || selectedDistrict.value === "全部") {
    await loadHotTraffic();
    return;
  }
  loading.value = true;
  error.value = null;
  try {
    const res = await fetchTrafficByDistrict(selectedDistrict.value);
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    trafficList.value = res.data ?? [];
  } catch (e) {
    error.value = "搜索失败，请稍后重试";
  } finally {
    loading.value = false;
  }
};

// 搜索按钮点击
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    searchByName();
  } else if (selectedDistrict.value && selectedDistrict.value !== "全部") {
    searchByDistrict();
  } else {
    loadHotTraffic();
  }
};

// 重置搜索
const resetSearch = () => {
  searchKeyword.value = "";
  selectedDistrict.value = "";
  loadHotTraffic();
};

// 获取状态显示文字和样式
const getStatusInfo = (status: string) => {
  const statusMap: Record<string, { text: string; class: string; icon: string }> = {
    "1": { text: "畅通", class: "status-smooth", icon: "🚗" },
    "2": { text: "缓行", class: "status-slow", icon: "🚙" },
    "3": { text: "拥堵", class: "status-congested", icon: "🚗💨" },
    "4": { text: "严重拥堵", class: "status-heavy", icon: "🚗🚗🚗" }
  };
  return statusMap[status] || { text: "未知", class: "status-unknown", icon: "❓" };
};

// 获取推荐建议
const getRecommendation = (status: string, name: string) => {
  const statusMap: Record<string, string> = {
    "1": `✅ ${name}周边交通畅通，非常适合前往游玩！`,
    "2": `⚠️ ${name}周边车流缓慢，建议预留充足时间。`,
    "3": `🔴 ${name}周边较为拥堵，建议错峰出行或选择公共交通。`,
    "4": `⛔ ${name}周边严重拥堵，强烈建议改日前往或选择地铁出行。`
  };
  return statusMap[status] || `📊 ${name}当前交通状况未知。`;
};

// 查看详情
const viewDetail = (id: number) => {
  router.push(`/attraction-detail/${id}`);
};

// 购票跳转携程
const buyTicket = (name: string) => {
  const url = `https://piao.ctrip.com/dest/${encodeURIComponent(name)}-s-tickets`;
  window.open(url, "_blank");
};

onMounted(() => {
  loadHotTraffic();
});
</script>

<template>
  <div class="crowd-status">
    <h2>景点实时人流状态</h2>
    <p class="subtitle">基于高德交通态势数据，智能推荐最佳游玩时间</p>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-row">
        <select v-model="selectedDistrict" class="district-select">
          <option v-for="district in districts" :key="district" :value="district">
            {{ district }}
          </option>
        </select>
        <input
            v-model="searchKeyword"
            type="text"
            placeholder="输入景点名称搜索..."
            class="search-input"
            @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
        <button class="reset-btn" @click="resetSearch">重置</button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>正在获取实时交通数据...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error">
      <p>{{ error }}</p>
      <button @click="loadHotTraffic" class="retry-btn">重试</button>
    </div>

    <!-- 人流状态列表 -->
    <div v-else class="traffic-grid">
      <div v-for="item in trafficList" :key="item.id" class="traffic-card">
        <div class="card-header">
          <div class="title-section">
            <h3>{{ item.name }}</h3>
            <span class="district-badge">{{ item.district }}</span>
          </div>
          <div :class="['status-badge', getStatusInfo(item.status).class]">
            <span class="status-icon">{{ getStatusInfo(item.status).icon }}</span>
            <span class="status-text">{{ getStatusInfo(item.status).text }}</span>
          </div>
        </div>

        <div class="card-body">
          <div class="info-line">
            <span class="label">📍 地址：</span>
            <span class="text">{{ item.address }}</span>
          </div>

          <div v-if="item.hasTrafficData" class="traffic-detail">
            <div v-if="item.speed" class="info-line">
              <span class="label">🚗 平均速度：</span>
              <span class="text">{{ item.speed }} km/h</span>
            </div>
            <div v-if="item.congestion" class="info-line">
              <span class="label">📊 拥堵指数：</span>
              <span class="text">{{ item.congestion.toFixed(2) }}</span>
            </div>
          </div>

          <div class="info-line">
            <span class="label">📝 路况描述：</span>
            <span class="text description-text">{{ item.description || "暂无详细数据" }}</span>
          </div>

          <div class="recommendation" :class="getStatusInfo(item.status).class">
            {{ getRecommendation(item.status, item.name) }}
          </div>
        </div>

        <div class="card-footer">
          <button class="detail-btn" @click="viewDetail(item.id)">查看详情</button>
          <button class="buy-btn" @click="buyTicket(item.name)">购票</button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="trafficList.length === 0" class="empty">
        <p>暂无数据，请尝试其他搜索条件</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.crowd-status {
  max-width: 1200px;
  margin: 0 auto;
}

h2 {
  color: #8b4513;
  margin-bottom: 0.5rem;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.search-bar {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 2rem;
}

.search-row {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.district-select {
  padding: 0.75rem 1rem;
  border: 1px solid #e5ddd0;
  border-radius: 8px;
  font-size: 1rem;
  background: white;
  cursor: pointer;
  min-width: 120px;
}

.search-input {
  flex: 1;
  padding: 0.75rem 1rem;
  border: 1px solid #e5ddd0;
  border-radius: 8px;
  font-size: 1rem;
  outline: none;
}

.search-input:focus {
  border-color: #c9a227;
}

.search-btn, .reset-btn {
  padding: 0.75rem 1.5rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s;
}

.search-btn {
  background: #8b4513;
  color: white;
}

.search-btn:hover {
  background: #6b3410;
}

.reset-btn {
  background: #f0ebe3;
  color: #666;
}

.reset-btn:hover {
  background: #e5ddd0;
}

.traffic-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

.traffic-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.traffic-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 100%);
  padding: 1rem 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.card-header h3 {
  color: white;
  margin: 0;
  font-size: 1.1rem;
}

.district-badge {
  background: rgba(255, 255, 255, 0.2);
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  color: #f5e6c8;
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.3rem 0.8rem;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
}

.status-smooth {
  background: #e8f5e8;
  color: #2e7d32;
}

.status-slow {
  background: #fff3e0;
  color: #ed6c02;
}

.status-congested {
  background: #ffebee;
  color: #d32f2f;
}

.status-heavy {
  background: #f3e5f5;
  color: #9c27b0;
}

.status-unknown {
  background: #f0ebe3;
  color: #666;
}

.card-body {
  padding: 1.25rem;
}

.info-line {
  margin-bottom: 0.75rem;
  font-size: 0.9rem;
  line-height: 1.4;
}

.info-line:last-child {
  margin-bottom: 0;
}

.label {
  font-weight: 600;
  color: #3d2914;
  display: inline-block;
}

.text {
  color: #555;
  word-break: break-word;
}

.description-text {
  line-height: 1.5;
}

.traffic-detail {
  background: #f9f5ee;
  padding: 0.75rem;
  border-radius: 8px;
  margin: 0.5rem 0;
}

.traffic-detail .info-line {
  margin-bottom: 0.5rem;
}

.traffic-detail .info-line:last-child {
  margin-bottom: 0;
}

.recommendation {
  margin-top: 0.75rem;
  padding: 0.75rem;
  border-radius: 8px;
  font-size: 0.85rem;
  font-weight: 500;
  line-height: 1.4;
}

.recommendation.status-smooth {
  background: #e8f5e8;
  color: #2e7d32;
}

.recommendation.status-slow {
  background: #fff3e0;
  color: #ed6c02;
}

.recommendation.status-congested {
  background: #ffebee;
  color: #d32f2f;
}

.recommendation.status-heavy {
  background: #f3e5f5;
  color: #9c27b0;
}

.card-footer {
  padding: 1rem 1.25rem;
  border-top: 1px solid #f0ebe3;
  display: flex;
  gap: 1rem;
}

.detail-btn, .buy-btn {
  flex: 1;
  padding: 0.6rem;
  border: none;
  border-radius: 6px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s;
}

.detail-btn {
  background: #f0ebe3;
  color: #3d2914;
}

.detail-btn:hover {
  background: #e5ddd0;
}

.buy-btn {
  background: #c9a227;
  color: white;
}

.buy-btn:hover {
  background: #b8911e;
}

.loading {
  text-align: center;
  padding: 3rem;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 3px solid #f0ebe3;
  border-top-color: #c9a227;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error, .empty {
  text-align: center;
  padding: 3rem;
  color: #666;
}

.retry-btn {
  margin-top: 1rem;
  padding: 0.5rem 1.5rem;
  background: #8b4513;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

/* 桌面端：标签和内容在同一行 */
@media (min-width: 769px) {
  .info-line {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-start;
  }

  .label {
    min-width: 85px;
    flex-shrink: 0;
  }

  .text {
    flex: 1;
  }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .search-row {
    flex-direction: column;
  }

  .traffic-grid {
    grid-template-columns: 1fr;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .info-line {
    display: block;
  }

  .label {
    display: block;
    margin-bottom: 0.25rem;
  }

  .text {
    display: block;
  }
}
</style>