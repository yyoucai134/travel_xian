<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { fetchHotAttractions, type Attraction } from "../api/travel";

const router = useRouter();
const loading = ref(true);
const error = ref<string | null>(null);
const hotList = ref<Attraction[]>([]);
const imageErrors = ref<Record<number, boolean>>({});

// 加载热门景点
const loadHotAttractions = async () => {
  loading.value = true;
  error.value = null;
  try {
    const res = await fetchHotAttractions();
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    hotList.value = res.data ?? [];
  } catch (e) {
    error.value = "请求失败，请确认后端已启动";
  } finally {
    loading.value = false;
  }
};

// 获取图片URL
const getImageUrl = (item: Attraction) => {
  if (item.imageUrl && !imageErrors.value[item.id]) {
    return item.imageUrl;
  }
  return `https://picsum.photos/120/80?random=${item.id}`;
};

// 图片加载失败处理
const handleImageError = (id: number) => {
  imageErrors.value[id] = true;
};

// 查看详情
const viewDetail = (id: number) => {
  router.push(`/attraction-detail/${id}?from=hot`);
};

// 购票跳转携程
const buyTicket = (name: string) => {
  const url = `https://piao.ctrip.com/dest/${encodeURIComponent(name)}-s-tickets`;
  window.open(url, "_blank");
};

// 获取人流等级显示
const getCrowdLevelText = (level: string) => {
  const map: Record<string, string> = {
    "SPARSE": "宽松",
    "NORMAL": "正常",
    "CROWDED": "拥挤"
  };
  return map[level] || level || "未知";
};

const getCrowdLevelClass = (level: string) => {
  const map: Record<string, string> = {
    "SPARSE": "level-sparse",
    "NORMAL": "level-normal",
    "CROWDED": "level-crowded"
  };
  return map[level] || "";
};

onMounted(() => {
  loadHotAttractions();
});
</script>

<template>
  <div class="hot-attractions">
    <h2>热门景区排行</h2>
    <p class="subtitle">西安必游景点推荐，根据热度实时更新</p>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error">
      <p>{{ error }}</p>
      <button @click="loadHotAttractions" class="retry-btn">重试</button>
    </div>

    <!-- 热门景点列表 -->
    <div v-else class="hot-grid">
      <div v-for="(item, index) in hotList" :key="item.id" class="hot-card">
        <div class="rank-badge" :class="{ 'top-3': index < 3 }">
          {{ index + 1 }}
        </div>
        <!-- 图片区域 -->
        <div class="hot-image">
          <img
              :src="getImageUrl(item)"
              :alt="item.name"
              @error="handleImageError(item.id)"
              loading="lazy"
          />
        </div>
        <div class="card-content">
          <div class="card-header">
            <h3>{{ item.name }}</h3>
            <span :class="['crowd-badge', getCrowdLevelClass(item.crowdLevel)]">
              {{ getCrowdLevelText(item.crowdLevel) }}
            </span>
          </div>
          <div class="card-body">
            <p class="description">{{ item.description || "暂无详细描述" }}</p>
            <div class="price-info">
              <span class="price-label">门票价格：</span>
              <span class="price-value">{{ item.ticketPrice ? `¥${item.ticketPrice}` : "待定" }}</span>
            </div>
            <div v-if="item.address" class="address-info">
              <span class="address-label">地址：</span>
              <span class="address-value">{{ item.address }}</span>
            </div>
            <div v-if="item.openTime" class="time-info">
              <span class="time-label">开放时间：</span>
              <span class="time-value">{{ item.openTime }}</span>
            </div>
            <div v-if="item.bookingNote" class="booking-info">
              <span class="booking-label">预约说明：</span>
              <span class="booking-value">{{ item.bookingNote }}</span>
            </div>
          </div>
          <div class="card-footer">
            <button class="detail-btn" @click="viewDetail(item.id)">查看详情</button>
            <button class="buy-btn" @click="buyTicket(item.name)">立即购票</button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="hotList.length === 0" class="empty">
        <p>暂无热门景点数据</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hot-attractions {
  max-width: 1000px;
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

.hot-grid {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.hot-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  transition: all 0.3s ease;
}

.hot-card:hover {
  transform: translateX(4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.rank-badge {
  width: 50px;
  height: 50px;
  background: #f0ebe3;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  font-weight: bold;
  color: #8b4513;
  border-radius: 50%;
  flex-shrink: 0;
}

.rank-badge.top-3 {
  background: linear-gradient(135deg, #c9a227 0%, #b8911e 100%);
  color: white;
}

.hot-image {
  width: 120px;
  height: 80px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 8px;
  background: #f0ebe3;
}

.hot-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-content {
  flex: 1;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.card-header h3 {
  margin: 0;
  font-size: 1.1rem;
  color: #3d2914;
}

.crowd-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.75rem;
  font-weight: 600;
}

.level-sparse {
  background: #e8f5e8;
  color: #2e7d32;
}

.level-normal {
  background: #fff3e0;
  color: #ed6c02;
}

.level-crowded {
  background: #ffebee;
  color: #d32f2f;
}

.card-body {
  margin-bottom: 0.75rem;
}

.card-body p {
  margin: 0.25rem 0;
  font-size: 0.85rem;
  color: #555;
  line-height: 1.4;
}

.description {
  color: #666;
  margin-bottom: 0.5rem;
}

.price-info, .address-info, .time-info, .booking-info {
  margin: 0.25rem 0;
  font-size: 0.8rem;
}

.price-label, .address-label, .time-label, .booking-label {
  font-weight: 600;
  color: #3d2914;
  display: inline-block;
  width: 65px;
}

.price-value {
  color: #c9a227;
  font-weight: 600;
}

.address-value, .time-value, .booking-value {
  color: #666;
}

.card-footer {
  display: flex;
  gap: 0.75rem;
}

.detail-btn, .buy-btn {
  flex: 1;
  padding: 0.5rem;
  border: none;
  border-radius: 6px;
  font-size: 0.85rem;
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

@media (max-width: 768px) {
  .hot-card {
    flex-wrap: wrap;
    padding: 0.75rem;
  }

  .rank-badge {
    width: 40px;
    height: 40px;
    font-size: 1.2rem;
  }

  .hot-image {
    width: 80px;
    height: 60px;
  }

  .price-label, .address-label, .time-label, .booking-label {
    width: auto;
    display: block;
    margin-bottom: 0.2rem;
  }
}
</style>