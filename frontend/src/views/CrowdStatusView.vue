-<!-- CrowdStatusView.vue - 优化后 -->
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
  const statusMap: Record<string, { text: string; class: string; icon: string; color: string }> = {
    "1": { text: "畅通", class: "status-smooth", icon: "🚗", color: "#2e7d32" },
    "2": { text: "缓行", class: "status-slow", icon: "🚙", color: "#ed6c02" },
    "3": { text: "拥堵", class: "status-congested", icon: "🚗💨", color: "#d32f2f" },
    "4": { text: "严重拥堵", class: "status-heavy", icon: "🚗🚗🚗", color: "#9c27b0" }
  };
  return statusMap[status] || { text: "未知", class: "status-unknown", icon: "❓", color: "#999" };
};

// 获取推荐建议
const getRecommendation = (status: string, name: string) => {
  const statusMap: Record<string, { text: string; icon: string }> = {
    "1": { text: `周边交通畅通，非常适合前往游玩！`, icon: "✅" },
    "2": { text: `周边车流缓慢，建议预留充足时间。`, icon: "⚠️" },
    "3": { text: `周边较为拥堵，建议错峰出行或选择公共交通。`, icon: "🔴" },
    "4": { text: `周边严重拥堵，强烈建议改日前往或选择地铁出行。`, icon: "⛔" }
  };
  const info = statusMap[status] || { text: `当前交通状况未知。`, icon: "📊" };
  return `${info.icon} ${name}${info.text}`;
};

// 查看详情
const viewDetail = (id: number) => {
  router.push(`/attraction-detail/${id}`);
};

// 购票跳转
const buyTicket = (name: string) => {
  const url = `https://piao.ctrip.com/dest/${encodeURIComponent(name)}-s-tickets`;
  window.open(url, "_blank");
};

onMounted(() => {
  loadHotTraffic();
});
</script>

<template>
  <div class="crowd-status-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>实时人流状态</h1>
      <p>基于高德交通态势数据，智能推荐最佳游玩时间</p>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-filters">
        <div class="filter-group">
          <span class="filter-label">📍 区域筛选</span>
          <div class="district-tabs">
            <button
                v-for="district in districts.slice(0, 8)"
                :key="district"
                :class="['district-tab', { active: selectedDistrict === district }]"
                @click="selectedDistrict = district; handleSearch()"
            >
              {{ district }}
            </button>
            <div class="district-dropdown">
              <select v-model="selectedDistrict" @change="handleSearch()" class="district-select">
                <option v-for="district in districts" :key="district" :value="district">
                  {{ district }}
                </option>
              </select>
            </div>
          </div>
        </div>

        <div class="search-bar-wrapper">
          <div class="search-input-group">
            <span class="search-icon">🔍</span>
            <input
                v-model="searchKeyword"
                type="text"
                placeholder="输入景点名称搜索..."
                class="search-input"
                @keyup.enter="handleSearch"
            />
            <button v-if="searchKeyword" class="clear-input" @click="searchKeyword = ''">✕</button>
          </div>
          <button class="search-btn" @click="handleSearch">搜索</button>
          <button class="reset-btn" @click="resetSearch">重置</button>
        </div>
      </div>
    </div>

    <!-- 结果统计 -->
    <div class="result-stats" v-if="!loading && !error">
      <span class="result-count">共 {{ trafficList.length }} 个景点</span>
      <span class="result-hint">🔄 数据实时更新</span>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>正在获取实时交通数据...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-state">
      <div class="error-icon">🚦</div>
      <p>{{ error }}</p>
      <button @click="loadHotTraffic" class="retry-btn">重新加载</button>
    </div>

    <!-- 人流状态列表 -->
    <div v-else class="traffic-grid">
      <div v-for="item in trafficList" :key="item.id" class="traffic-card">
        <!-- 卡片头部 -->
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

        <!-- 卡片主体 -->
        <div class="card-body">
          <div class="info-item">
            <div class="info-icon">📍</div>
            <div class="info-text">
              <span class="info-label">地址</span>
              <span class="info-value">{{ item.address }}</span>
            </div>
          </div>

          <div v-if="item.hasTrafficData" class="traffic-detail">
            <div class="info-item" v-if="item.speed">
              <div class="info-icon">🚗</div>
              <div class="info-text">
                <span class="info-label">平均速度</span>
                <span class="info-value">{{ item.speed }} km/h</span>
              </div>
            </div>
            <div class="info-item" v-if="item.congestion">
              <div class="info-icon">📊</div>
              <div class="info-text">
                <span class="info-label">拥堵指数</span>
                <span class="info-value">{{ item.congestion.toFixed(2) }}</span>
              </div>
            </div>
          </div>

          <div class="info-item">
            <div class="info-icon">📝</div>
            <div class="info-text">
              <span class="info-label">路况描述</span>
              <span class="info-value description">{{ item.description || "暂无详细数据" }}</span>
            </div>
          </div>

          <!-- 推荐建议 -->
          <div class="recommendation" :class="getStatusInfo(item.status).class">
            <span class="rec-icon">{{ getStatusInfo(item.status).icon === '🚗' ? '✅' : getStatusInfo(item.status).icon }}</span>
            <span>{{ getRecommendation(item.status, item.name) }}</span>
          </div>
        </div>

        <!-- 卡片底部 -->
        <div class="card-footer">
          <button class="detail-btn" @click="viewDetail(item.id)">
            <span>📖</span> 查看详情
          </button>
          <button class="buy-btn" @click="buyTicket(item.name)">
            <span>🎟️</span> 购票
          </button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="trafficList.length === 0" class="empty-state">
        <div class="empty-icon">🗺️</div>
        <p>暂无数据</p>
        <p class="empty-hint">请尝试其他搜索条件</p>
        <button @click="resetSearch" class="empty-btn">查看全部景点</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.crowd-status-container {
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
  letter-spacing: -0.01em;
}

.page-header p {
  color: #888;
  font-size: 0.9rem;
}

/* 搜索区域 */
.search-section {
  background: white;
  border-radius: 28px;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
  border: 1px solid #f0ebe4;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.search-filters {
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.filter-label {
  font-size: 0.85rem;
  font-weight: 500;
  color: #888;
  min-width: 70px;
}

.district-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  flex: 1;
}

.district-tab {
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  padding: 0.4rem 1rem;
  border-radius: 40px;
  font-size: 0.8rem;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
}

.district-tab:hover {
  border-color: #d9b382;
  color: #b45f2b;
}

.district-tab.active {
  background: #b45f2b;
  border-color: #b45f2b;
  color: white;
}

.district-dropdown {
  display: none;
}

.district-select {
  padding: 0.5rem 1rem;
  border: 1px solid #e0d8d0;
  border-radius: 40px;
  font-size: 0.8rem;
  background: white;
  cursor: pointer;
}

/* 搜索栏 */
.search-bar-wrapper {
  display: flex;
  gap: 0.75rem;
  align-items: center;
  flex-wrap: wrap;
}

.search-input-group {
  flex: 1;
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 1rem;
  font-size: 0.9rem;
  color: #bbb;
}

.search-input {
  width: 100%;
  padding: 0.8rem 2.5rem 0.8rem 2.5rem;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.9rem;
  background: #ffffff;
  transition: all 0.2s ease;
}

.search-input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.clear-input {
  position: absolute;
  right: 1rem;
  background: none;
  border: none;
  font-size: 0.9rem;
  color: #bbb;
  cursor: pointer;
  padding: 0;
}

.clear-input:hover {
  color: #b45f2b;
}

.search-btn, .reset-btn {
  padding: 0.7rem 1.5rem;
  border-radius: 60px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.search-btn {
  background: #b45f2b;
  border: none;
  color: white;
}

.search-btn:hover {
  background: #9a4e22;
  transform: translateY(-1px);
}

.reset-btn {
  background: transparent;
  border: 1px solid #e0d8d0;
  color: #888;
}

.reset-btn:hover {
  border-color: #d9b382;
  color: #b45f2b;
  background: #faf8f5;
}

/* 结果统计 */
.result-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding: 0 0.25rem;
}

.result-count {
  font-size: 0.85rem;
  color: #888;
}

.result-hint {
  font-size: 0.8rem;
  color: #d9b382;
}

/* 人流状态网格 */
.traffic-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

/* 卡片样式 */
.traffic-card {
  background: white;
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid #f0ebe4;
  transition: all 0.3s ease;
}

.traffic-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

.card-header {
  background: linear-gradient(135deg, #2c2416 0%, #4a3a28 100%);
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
  font-weight: 600;
}

.district-badge {
  background: rgba(217, 179, 130, 0.2);
  padding: 0.25rem 0.75rem;
  border-radius: 40px;
  font-size: 0.7rem;
  color: #d9b382;
}

/* 状态徽章 */
.status-badge {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.3rem 0.9rem;
  border-radius: 40px;
  font-size: 0.8rem;
  font-weight: 500;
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
  color: #999;
}

/* 卡片主体 */
.card-body {
  padding: 1.2rem;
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
  word-break: break-word;
  line-height: 1.4;
}

.info-value.description {
  line-height: 1.5;
}

/* 交通详情区域 */
.traffic-detail {
  background: #faf8f5;
  border-radius: 16px;
  padding: 0.75rem;
  margin-top: 0.25rem;
}

.traffic-detail .info-item {
  margin-bottom: 0.5rem;
}

.traffic-detail .info-item:last-child {
  margin-bottom: 0;
}

/* 推荐建议 */
.recommendation {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.5rem;
  padding: 0.75rem;
  border-radius: 16px;
  font-size: 0.8rem;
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

.recommendation.status-unknown {
  background: #f5f0ea;
  color: #888;
}

.rec-icon {
  font-size: 0.9rem;
  flex-shrink: 0;
}

/* 卡片底部 */
.card-footer {
  padding: 1rem 1.2rem 1.2rem;
  border-top: 1px solid #f0ebe4;
  display: flex;
  gap: 0.8rem;
}

.detail-btn, .buy-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.4rem;
  padding: 0.6rem 0;
  border-radius: 40px;
  font-size: 0.8rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.detail-btn {
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  color: #666;
}

.detail-btn:hover {
  background: #f5f0ea;
  border-color: #d9b382;
  color: #b45f2b;
}

.buy-btn {
  background: #b45f2b;
  border: none;
  color: white;
}

.buy-btn:hover {
  background: #9a4e22;
  transform: translateY(-1px);
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 3rem 2rem;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid #f0ebe4;
  border-top-color: #d9b382;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #999;
  font-size: 0.9rem;
}

/* 错误状态 */
.error-state {
  text-align: center;
  padding: 3rem 2rem;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
}

.error-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.error-state p {
  color: #e53e3e;
  margin-bottom: 1rem;
}

.retry-btn {
  background: #b45f2b;
  color: white;
  border: none;
  padding: 0.6rem 1.5rem;
  border-radius: 40px;
  font-size: 0.85rem;
  cursor: pointer;
}

.retry-btn:hover {
  background: #9a4e22;
}

/* 空状态 */
.empty-state {
  grid-column: span 2;
  text-align: center;
  padding: 3rem 2rem;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.empty-state p {
  color: #999;
  margin-bottom: 0.5rem;
}

.empty-hint {
  font-size: 0.85rem;
  color: #bbb;
}

.empty-btn {
  margin-top: 1rem;
  padding: 0.6rem 1.5rem;
  background: transparent;
  border: 1px solid #d9b382;
  color: #b45f2b;
  border-radius: 40px;
  font-size: 0.85rem;
  cursor: pointer;
}

.empty-btn:hover {
  background: #faf8f5;
}

/* 响应式 */
@media (max-width: 900px) {
  .traffic-grid {
    gap: 1rem;
  }
}

@media (max-width: 768px) {
  .crowd-status-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .search-section {
    padding: 1rem;
    border-radius: 20px;
  }

  .filter-group {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }

  .district-tabs {
    display: none;
  }

  .district-dropdown {
    display: block;
    width: 100%;
  }

  .district-select {
    width: 100%;
    padding: 0.6rem 1rem;
  }

  .search-bar-wrapper {
    flex-direction: column;
  }

  .search-btn, .reset-btn {
    width: 100%;
    padding: 0.6rem;
  }

  .traffic-grid {
    grid-template-columns: 1fr;
  }

  .empty-state {
    grid-column: span 1;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .card-header h3 {
    font-size: 1rem;
  }

  .card-body {
    padding: 1rem;
  }
}
</style>