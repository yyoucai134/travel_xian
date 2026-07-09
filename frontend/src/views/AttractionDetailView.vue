<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { fetchAttractionById, fetchHotAttractionDetail, type AllAttraction, type Attraction } from '../api/travel';

const route = useRoute();
const router = useRouter();
const attractionId = Number(route.params.id);
// 从 query 参数获取来源，如果是 hot 则使用热门景点API
const from = route.query.from as string || 'all';

const loading = ref(true);
const error = ref<string | null>(null);
const attraction = ref<AllAttraction | null>(null);
const hotAttraction = ref<Attraction | null>(null);
const imageError = ref(false);

// 获取图片URL（优先使用后端返回的图片）
const getImageUrl = () => {
  const url = from === 'hot' ? hotAttraction.value?.imageUrl : attraction.value?.imageUrl;
  if (url && !imageError.value) {
    return url;
  }
  // 如果没有图片或加载失败，使用占位图
  return `https://picsum.photos/400/300?random=${attractionId}`;
};

// 图片加载失败时使用占位图
const handleImageError = () => {
  imageError.value = true;
};

// 加载景点详情
const loadAttractionDetail = async () => {
  loading.value = true;
  error.value = null;
  imageError.value = false;
  try {
    if (from === 'hot') {
      // 热门景点：使用 attractions 表的数据
      const res = await fetchHotAttractionDetail(attractionId);
      if (res.code !== 0) {
        error.value = res.message || "景点不存在";
        return;
      }
      hotAttraction.value = res.data;
    } else {
      // 全部景点：使用 all_attractions 表的数据
      const res = await fetchAttractionById(attractionId);
      if (res.code !== 0) {
        error.value = res.message || "景点不存在";
        return;
      }
      attraction.value = res.data;
    }
  } catch (e) {
    error.value = "加载失败，请稍后重试";
  } finally {
    loading.value = false;
  }
};

// 购票跳转携程
const buyTicket = () => {
  const name = from === 'hot' ? hotAttraction.value?.name : attraction.value?.name;
  if (name) {
    // 携程景点门票搜索页
    const url = `https://piao.ctrip.com/dest/${encodeURIComponent(name)}-s-tickets`;
    window.open(url, "_blank");
  }
};

// 返回上一页
const goBack = () => {
  router.back();
};

onMounted(() => {
  loadAttractionDetail();
});
</script>

<template>
  <div class="attraction-detail">
    <button class="back-btn" @click="goBack">← 返回</button>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="error" class="error">
      <p>{{ error }}</p>
      <button @click="loadAttractionDetail" class="retry-btn">重试</button>
    </div>

    <!-- 全部景点详情（all_attractions） -->
    <div v-else-if="from !== 'hot' && attraction" class="detail-card">
      <div class="detail-container">
        <!-- 左侧图片 -->
        <div class="detail-image">
          <img
              :src="getImageUrl()"
              :alt="attraction.name"
              @error="handleImageError"
              loading="lazy"
          />
        </div>

        <!-- 右侧信息 -->
        <div class="detail-content">
          <div class="detail-header">
            <h2>{{ attraction.name }}</h2>
            <span class="district-tag">{{ attraction.district }}</span>
          </div>

          <div class="detail-info">
            <div class="info-row">
              <span class="label">📍 详细地址：</span>
              <span class="value">{{ attraction.address }}</span>
            </div>
            <div class="info-row">
              <span class="label">📞 联系电话：</span>
              <span class="value">{{ attraction.tel || "暂无" }}</span>
            </div>
            <div class="info-row">
              <span class="label">🕐 开放时间：</span>
              <span class="value">{{ attraction.openTime || "暂未知" }}</span>
            </div>
            <div class="info-row">
              <span class="label">🎫 门票价格：</span>
              <span class="value">{{ attraction.ticketPrice || "暂未知" }}</span>
            </div>
            <div class="info-row">
              <span class="label">🏷️ 景点类型：</span>
              <span class="value">{{ attraction.type || "暂无" }}</span>
            </div>
            <div class="info-row">
              <span class="label">📝 景点介绍：</span>
              <p class="description">{{ attraction.description || "暂无详细描述" }}</p>
            </div>
          </div>

          <div class="detail-footer">
            <button class="buy-ticket-btn" @click="buyTicket">立即购票</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 热门景点详情（attractions） -->
    <div v-else-if="from === 'hot' && hotAttraction" class="detail-card">
      <div class="detail-container">
        <div class="detail-image">
          <img
              :src="getImageUrl()"
              :alt="hotAttraction.name"
              @error="handleImageError"
              loading="lazy"
          />
        </div>

        <div class="detail-content">
          <div class="detail-header">
            <h2>{{ hotAttraction.name }}</h2>
          </div>

          <div class="detail-info">
            <div class="info-row">
              <span class="label">📍 详细地址：</span>
              <span class="value">{{ hotAttraction.address || "暂无" }}</span>
            </div>
            <div class="info-row">
              <span class="label">🕐 开放时间：</span>
              <span class="value">{{ hotAttraction.openTime || "暂未知" }}</span>
            </div>
            <div class="info-row">
              <span class="label">🎫 门票价格：</span>
              <span class="value">{{ hotAttraction.ticketPrice ? `¥${hotAttraction.ticketPrice}` : "暂未知" }}</span>
            </div>
            <div class="info-row">
              <span class="label">📝 景点介绍：</span>
              <p class="description">{{ hotAttraction.description || "暂无详细描述" }}</p>
            </div>
            <div v-if="hotAttraction.bookingNote" class="info-row">
              <span class="label">📋 预约说明：</span>
              <span class="value">{{ hotAttraction.bookingNote }}</span>
            </div>
          </div>

          <div class="detail-footer">
            <button class="buy-ticket-btn" @click="buyTicket">立即购票</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.attraction-detail {
  max-width: 1000px;
  margin: 0 auto;
}

.back-btn {
  background: none;
  border: none;
  font-size: 1rem;
  color: #8b4513;
  cursor: pointer;
  padding: 0.5rem 0;
  margin-bottom: 1rem;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  transition: transform 0.3s;
}

.back-btn:hover {
  transform: translateX(-4px);
  color: #c9a227;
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

.error {
  text-align: center;
  padding: 3rem;
  color: #d32f2f;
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

.detail-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.detail-container {
  display: flex;
  flex-wrap: wrap;
}

.detail-image {
  width: 40%;
  min-width: 280px;
  background: linear-gradient(135deg, #f0ebe3 0%, #e5ddd0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.detail-image img:hover {
  transform: scale(1.05);
}

.detail-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.detail-header {
  background: linear-gradient(135deg, #3d2914 0%, #6b4423 100%);
  padding: 1.25rem 1.5rem;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.detail-header h2 {
  color: white;
  margin: 0;
  font-size: 1.4rem;
}

.district-tag {
  background: rgba(255, 255, 255, 0.2);
  padding: 0.3rem 0.9rem;
  border-radius: 20px;
  font-size: 0.8rem;
  color: #f5e6c8;
}

.detail-info {
  padding: 1.25rem 1.5rem;
  flex: 1;
}

.info-row {
  margin-bottom: 0.85rem;
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
}

.label {
  font-weight: 600;
  color: #3d2914;
  min-width: 90px;
  font-size: 0.9rem;
}

.value {
  color: #555;
  flex: 1;
  font-size: 0.9rem;
  word-break: break-word;
}

.description {
  flex: 1;
  margin: 0;
  line-height: 1.5;
  color: #555;
  font-size: 0.9rem;
}

.detail-footer {
  padding: 1rem 1.5rem 1.5rem;
  border-top: 1px solid #f0ebe3;
}

.buy-ticket-btn {
  width: 100%;
  padding: 0.85rem;
  background: #c9a227;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.buy-ticket-btn:hover {
  background: #b8911e;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(201, 162, 39, 0.3);
}

@media (max-width: 768px) {
  .detail-container {
    flex-direction: column;
  }

  .detail-image {
    width: 100%;
    height: 220px;
  }

  .detail-header h2 {
    font-size: 1.2rem;
  }

  .label {
    min-width: 75px;
  }

  .info-row {
    flex-direction: column;
  }

  .label {
    margin-bottom: 0.25rem;
  }
}
</style>
