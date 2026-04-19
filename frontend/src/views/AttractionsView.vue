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

// 加载所有景点（限制50个）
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

// 购票跳转携程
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
    <div class="page-header">
      <h2>西安景点大全</h2>
      <p class="subtitle">探索千年古都的每一处风景</p>
    </div>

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
      <p>加载中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error">
      <p>{{ error }}</p>
      <button @click="loadAllAttractions" class="retry-btn">重试</button>
    </div>

    <!-- 景点列表 - 一行两个 -->
    <div v-else class="attractions-grid">
      <div v-for="attraction in attractions" :key="attraction.id" class="attraction-card">
        <div class="card-header">
          <h3>{{ attraction.name }}</h3>
          <span class="district-badge">{{ attraction.district }}</span>
        </div>
        <div class="card-body">
          <div class="info-line">
            <span class="label">📍 地址：</span>
            <span class="text">{{ attraction.address }}</span>
          </div>
          <div v-if="attraction.tel" class="info-line">
            <span class="label">📞 电话：</span>
            <span class="text">{{ attraction.tel }}</span>
          </div>
          <div class="info-line">
            <span class="label">🕐 开放时间：</span>
            <span class="text">{{ attraction.openTime || "暂未知" }}</span>
          </div>
          <div class="info-line">
            <span class="label">🎫 门票：</span>
            <span class="text">{{ attraction.ticketPrice || "暂未知" }}</span>
          </div>
        </div>
        <div class="card-footer">
          <button class="detail-btn" @click="viewDetail(attraction.id)">查看详情</button>
          <button class="buy-btn" @click="buyTicket(attraction.name)">购票</button>
        </div>
      </div>

      <div v-if="attractions.length === 0" class="empty">
        <p>暂无景点数据，请尝试其他搜索条件</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.attractions-view {
  max-width: 1200px;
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

.attractions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

.attraction-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.attraction-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 100%);
  padding: 1rem 1.25rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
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
    min-width: 75px;
    flex-shrink: 0;
  }

  .text {
    flex: 1;
  }
}

/* 移动端：标签和内容分两行 */
@media (max-width: 768px) {
  .search-row {
    flex-direction: column;
  }

  .attractions-grid {
    grid-template-columns: 1fr;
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
