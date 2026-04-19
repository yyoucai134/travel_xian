<!-- AttractionsView.vue - 优化后 -->
<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import {
  fetchAllAttractions,
  fetchAttractionsByDistrict,
  searchAttractionsByName,
  type AllAttraction
} from "../api/travel";

const router = useRouter();
const loading = ref(true);
const error = ref<string | null>(null);
const attractions = ref<AllAttraction[]>([]);
const searchKeyword = ref("");
const selectedDistrict = ref("");

// 西安所有区县
const districts = [
  "全部", "新城区", "碑林区", "莲湖区", "灞桥区", "未央区",
  "雁塔区", "阎良区", "临潼区", "长安区", "高陵区", "鄠邑区",
  "蓝田县", "周至县"
];

// 加载所有景点
const loadAllAttractions = async () => {
  loading.value = true;
  error.value = null;
  try {
    const res = await fetchAllAttractions();
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    attractions.value = (res.data ?? []).slice(0, 50);
  } catch (e) {
    error.value = "请求失败，请确认后端已启动";
  } finally {
    loading.value = false;
  }
};

// 按区县搜索
const searchByDistrict = async () => {
  if (!selectedDistrict.value || selectedDistrict.value === "全部") {
    await loadAllAttractions();
    return;
  }
  loading.value = true;
  error.value = null;
  try {
    const res = await fetchAttractionsByDistrict(selectedDistrict.value);
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    attractions.value = (res.data ?? []).slice(0, 50);
  } catch (e) {
    error.value = "搜索失败，请稍后重试";
  } finally {
    loading.value = false;
  }
};

// 按名称搜索
const searchByName = async () => {
  if (!searchKeyword.value.trim()) {
    await loadAllAttractions();
    return;
  }
  loading.value = true;
  error.value = null;
  try {
    const res = await searchAttractionsByName(searchKeyword.value.trim());
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    attractions.value = (res.data ?? []).slice(0, 50);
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
    loadAllAttractions();
  }
};

// 重置搜索
const resetSearch = () => {
  searchKeyword.value = "";
  selectedDistrict.value = "";
  loadAllAttractions();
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
  loadAllAttractions();
});
</script>

<template>
  <div class="attractions-view">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>景点大全</h1>
      <p>探索千年古都的每一处风景</p>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <div class="search-container">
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
    </div>

    <!-- 结果统计 -->
    <div class="result-stats" v-if="!loading && !error">
      <span class="result-count">共 {{ attractions.length }} 个景点</span>
      <span class="result-hint">✨ 为您精选西安优质景点</span>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载景点中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-state">
      <div class="error-icon">🏛️</div>
      <p>{{ error }}</p>
      <button @click="loadAllAttractions" class="retry-btn">重新加载</button>
    </div>

    <!-- 景点列表 -->
    <div v-else class="attractions-grid">
      <div v-for="attraction in attractions" :key="attraction.id" class="attraction-card">
        <div class="card-header">
          <h3>{{ attraction.name }}</h3>
          <span class="district-badge">{{ attraction.district }}</span>
        </div>

        <div class="card-body">
          <div class="info-item">
            <div class="info-icon">📍</div>
            <div class="info-text">
              <span class="info-label">地址</span>
              <span class="info-value">{{ attraction.address }}</span>
            </div>
          </div>

          <div v-if="attraction.tel" class="info-item">
            <div class="info-icon">📞</div>
            <div class="info-text">
              <span class="info-label">电话</span>
              <span class="info-value">{{ attraction.tel }}</span>
            </div>
          </div>

          <div class="info-item">
            <div class="info-icon">🕐</div>
            <div class="info-text">
              <span class="info-label">开放时间</span>
              <span class="info-value">{{ attraction.openTime || "暂未知" }}</span>
            </div>
          </div>

          <div class="info-item">
            <div class="info-icon">🎫</div>
            <div class="info-text">
              <span class="info-label">门票价格</span>
              <span class="info-value price">{{ attraction.ticketPrice || "暂未知" }}</span>
            </div>
          </div>
        </div>

        <div class="card-footer">
          <button class="detail-btn" @click="viewDetail(attraction.id)">
            <span>📖</span> 查看详情
          </button>
          <button class="buy-btn" @click="buyTicket(attraction.name)">
            <span>🎟️</span> 购票
          </button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="attractions.length === 0" class="empty-state">
        <div class="empty-icon">🗺️</div>
        <p>暂无景点数据</p>
        <p class="empty-hint">请尝试其他搜索条件</p>
        <button @click="resetSearch" class="empty-btn">查看全部景点</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.attractions-view {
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

/* 景点网格 */
.attractions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

/* 景点卡片 */
.attraction-card {
  background: white;
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid #f0ebe4;
  transition: all 0.3s ease;
}

.attraction-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

.card-header {
  background: linear-gradient(135deg, #2c2416 0%, #4a3a28 100%);
  padding: 1rem 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.info-value.price {
  color: #b45f2b;
  font-weight: 500;
}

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
  .attractions-grid {
    gap: 1rem;
  }
}

@media (max-width: 768px) {
  .attractions-view {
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

  .attractions-grid {
    grid-template-columns: 1fr;
  }

  .empty-state {
    grid-column: span 1;
  }

  .card-header h3 {
    font-size: 1rem;
  }

  .card-body {
    padding: 1rem;
  }

  .info-value {
    font-size: 0.8rem;
  }
}
</style>
