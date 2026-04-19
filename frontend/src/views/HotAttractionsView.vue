<!-- HotAttractionsView.vue - 优化后 -->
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
  return `https://picsum.photos/400/300?random=${item.id}`;
};

// 图片加载失败处理
const handleImageError = (id: number) => {
  imageErrors.value[id] = true;
};

// 查看详情
const viewDetail = (id: number) => {
  router.push(`/attraction-detail/${id}?from=hot`);
};

// 购票跳转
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

// 获取排名奖牌图标
const getRankIcon = (index: number) => {
  if (index === 0) return "🥇";
  if (index === 1) return "🥈";
  if (index === 2) return "🥉";
  return `${index + 1}`;
};

onMounted(() => {
  loadHotAttractions();
});
</script>

<template>
  <div class="hot-attractions-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>热门景区排行</h1>
      <p>西安必游景点推荐，根据热度实时更新</p>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载热门景点中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-state">
      <div class="error-icon">🔥</div>
      <p>{{ error }}</p>
      <button @click="loadHotAttractions" class="retry-btn">重新加载</button>
    </div>

    <!-- 热门景点列表 -->
    <div v-else class="hot-list">
      <div v-for="(item, index) in hotList" :key="item.id" class="hot-card">
        <!-- 排名徽章 -->
        <div class="rank-section">
          <div class="rank-badge" :class="{ 'top-3': index < 3 }">
            <span v-if="index < 3" class="rank-icon">{{ getRankIcon(index) }}</span>
            <span v-else class="rank-number">{{ getRankIcon(index) }}</span>
          </div>
        </div>

        <!-- 图片区域 -->
        <div class="image-section">
          <img
              :src="getImageUrl(item)"
              :alt="item.name"
              @error="handleImageError(item.id)"
              class="attraction-image"
          />
          <div class="image-overlay">
            <span class="hot-tag" v-if="index < 3">🔥 热门推荐</span>
          </div>
        </div>

        <!-- 内容区域 -->
        <div class="content-section">
          <div class="card-header">
            <h3>{{ item.name }}</h3>
            <span :class="['crowd-badge', getCrowdLevelClass(item.crowdLevel)]">
              <span class="crowd-icon">
                {{ item.crowdLevel === 'SPARSE' ? '😊' : item.crowdLevel === 'NORMAL' ? '😐' : '😫' }}
              </span>
              {{ getCrowdLevelText(item.crowdLevel) }}
            </span>
          </div>

          <p class="description">{{ item.description || "暂无详细描述" }}</p>

          <div class="info-grid">
            <div class="info-item" v-if="item.ticketPrice">
              <div class="info-icon">🎫</div>
              <div class="info-text">
                <span class="info-label">门票价格</span>
                <span class="info-value price">¥{{ item.ticketPrice }}</span>
              </div>
            </div>

            <div class="info-item" v-if="item.address">
              <div class="info-icon">📍</div>
              <div class="info-text">
                <span class="info-label">详细地址</span>
                <span class="info-value">{{ item.address }}</span>
              </div>
            </div>

            <div class="info-item" v-if="item.openTime">
              <div class="info-icon">🕐</div>
              <div class="info-text">
                <span class="info-label">开放时间</span>
                <span class="info-value">{{ item.openTime }}</span>
              </div>
            </div>

            <div class="info-item" v-if="item.bookingNote">
              <div class="info-icon">📋</div>
              <div class="info-text">
                <span class="info-label">预约说明</span>
                <span class="info-value">{{ item.bookingNote }}</span>
              </div>
            </div>
          </div>

          <div class="card-footer">
            <button class="detail-btn" @click="viewDetail(item.id)">
              <span>📖</span> 查看详情
            </button>
            <button class="buy-btn" @click="buyTicket(item.name)">
              <span>🎟️</span> 立即购票
            </button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="hotList.length === 0" class="empty-state">
        <div class="empty-icon">🏛️</div>
        <p>暂无热门景点数据</p>
        <p class="empty-hint">请稍后再试</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hot-attractions-container {
  max-width: 1000px;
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
  transition: all 0.2s ease;
}

.retry-btn:hover {
  background: #9a4e22;
}

/* 热门列表 */
.hot-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* 热门卡片 */
.hot-card {
  background: white;
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid #f0ebe4;
  display: flex;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.hot-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

/* 排名区域 */
.rank-section {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  background: linear-gradient(135deg, #faf8f5 0%, #f5f0ea 100%);
  min-width: 80px;
}

.rank-badge {
  width: 56px;
  height: 56px;
  background: #f0ebe4;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  font-weight: 700;
  color: #888;
}

.rank-badge.top-3 {
  background: linear-gradient(135deg, #d9b382 0%, #b45f2b 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(180, 95, 43, 0.3);
}

.rank-icon {
  font-size: 2rem;
}

.rank-number {
  font-size: 1.5rem;
  font-weight: 700;
}

/* 图片区域 */
.image-section {
  position: relative;
  width: 200px;
  flex-shrink: 0;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f0ea 0%, #e8e0d5 100%);
}

.attraction-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.hot-card:hover .attraction-image {
  transform: scale(1.05);
}

.image-overlay {
  position: absolute;
  top: 0.5rem;
  left: 0.5rem;
}

.hot-tag {
  background: linear-gradient(135deg, #b45f2b 0%, #d9b382 100%);
  color: white;
  font-size: 0.7rem;
  padding: 0.25rem 0.6rem;
  border-radius: 40px;
  font-weight: 500;
}

/* 内容区域 */
.content-section {
  flex: 1;
  padding: 1.2rem 1.5rem;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
}

.card-header h3 {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

/* 人流徽章 */
.crowd-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  padding: 0.25rem 0.75rem;
  border-radius: 40px;
  font-size: 0.75rem;
  font-weight: 500;
}

.crowd-icon {
  font-size: 0.8rem;
}

.level-sparse {
  background: #e8f5e9;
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

/* 描述 */
.description {
  font-size: 0.85rem;
  line-height: 1.5;
  color: #666;
  margin: 0 0 1rem 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 0.6rem;
  margin-bottom: 1rem;
}

.info-item {
  display: flex;
  gap: 0.5rem;
  align-items: flex-start;
}

.info-icon {
  font-size: 0.8rem;
  flex-shrink: 0;
}

.info-text {
  flex: 1;
  min-width: 0;
}

.info-label {
  display: block;
  font-size: 0.6rem;
  color: #aaa;
  margin-bottom: 0.15rem;
}

.info-value {
  font-size: 0.75rem;
  color: #4a4a4a;
  word-break: break-word;
  line-height: 1.3;
}

.info-value.price {
  color: #b45f2b;
  font-weight: 600;
  font-size: 0.85rem;
}

/* 卡片底部 */
.card-footer {
  display: flex;
  gap: 0.8rem;
  margin-top: 0.5rem;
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
@media (max-width: 800px) {
  .hot-card {
    flex-direction: column;
  }

  .rank-section {
    min-width: auto;
    padding: 0.5rem;
    background: transparent;
  }

  .rank-badge {
    width: 44px;
    height: 44px;
    font-size: 1.2rem;
  }

  .rank-icon {
    font-size: 1.5rem;
  }

  .rank-number {
    font-size: 1.2rem;
  }

  .image-section {
    width: 100%;
    height: 180px;
  }

  .content-section {
    padding: 1rem;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .card-header h3 {
    font-size: 1rem;
  }
}

@media (max-width: 480px) {
  .page-header h1 {
    font-size: 1.5rem;
  }

  .image-section {
    height: 160px;
  }

  .card-footer {
    flex-direction: column;
  }

  .detail-btn, .buy-btn {
    padding: 0.5rem;
  }
}
</style>