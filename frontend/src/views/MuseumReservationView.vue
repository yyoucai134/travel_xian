<!-- MuseumReservationView.vue - 优化后 -->
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { getMuseums, searchMuseums, type Museum } from '../api/travel';

const router = useRouter();
const museums = ref<Museum[]>([]);
const loading = ref(true);
const searchKeyword = ref('');
const searchLoading = ref(false);

onMounted(async () => {
  try {
    const response = await getMuseums();
    museums.value = response.data || [];
  } catch (error) {
    console.error('获取博物馆列表失败:', error);
  } finally {
    loading.value = false;
  }
});

const filteredMuseums = computed(() => {
  return museums.value;
});

const goToReservation = (museumId: number) => {
  router.push(`/museum-reservation/${museumId}`);
};

const getImageUrl = (museum: Museum) => {
  return museum.imageUrl || '';
};

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loading.value = true;
    try {
      const response = await getMuseums();
      museums.value = response.data || [];
    } catch (error) {
      console.error('获取博物馆列表失败:', error);
    } finally {
      loading.value = false;
    }
    return;
  }

  searchLoading.value = true;
  try {
    const response = await searchMuseums(searchKeyword.value);
    museums.value = response.data || [];
  } catch (error) {
    console.error('搜索博物馆失败:', error);
  } finally {
    searchLoading.value = false;
  }
};

// 清除搜索
const clearSearch = () => {
  searchKeyword.value = '';
  handleSearch();
};
</script>

<template>
  <div class="museum-reservation-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>文博预约</h1>
      <p>探索西安历史，预约博物馆之旅</p>
    </div>

    <!-- 搜索栏 -->
    <div class="search-section">
      <div class="search-wrapper">
        <span class="search-icon">🔍</span>
        <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索博物馆名称..."
            class="search-input"
            @input="handleSearch"
        />
        <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">✕</button>
        <span v-if="searchLoading" class="loading-icon">⏳</span>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>加载博物馆信息中...</p>
    </div>

    <!-- 博物馆列表 -->
    <div v-else class="museum-grid">
      <div v-for="museum in filteredMuseums" :key="museum.id" class="museum-card">
        <!-- 图片区域 -->
        <div class="museum-image">
          <img
              v-if="getImageUrl(museum)"
              :src="getImageUrl(museum)"
              :alt="museum.name"
              class="museum-img"
              @error="($event.target as HTMLImageElement).style.display='none'"
          />
          <div v-else class="image-placeholder">
            <span class="placeholder-icon">🏛️</span>
          </div>
        </div>

        <!-- 内容区域 -->
        <div class="museum-content">
          <h3 class="museum-name">{{ museum.name }}</h3>
          <p class="museum-description">{{ museum.description }}</p>

          <div class="museum-details">
            <div class="detail-item">
              <span class="detail-icon">📍</span>
              <span class="detail-text">{{ museum.address }}</span>
            </div>
            <div v-if="museum.openingHours && museum.openingHours.trim()" class="detail-item">
              <span class="detail-icon">🕐</span>
              <span class="detail-text">{{ museum.openingHours }}</span>
            </div>
            <div v-if="museum.ticketPrice && museum.ticketPrice.trim()" class="detail-item">
              <span class="detail-icon">🎫</span>
              <span class="detail-text">{{ museum.ticketPrice }}</span>
            </div>
          </div>

          <button class="reserve-btn" @click="goToReservation(museum.id)">
            <span>📅</span> 立即预约
          </button>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-if="filteredMuseums.length === 0 && !loading" class="empty-state">
      <div class="empty-icon">🏛️</div>
      <p>{{ searchKeyword ? '未找到匹配的博物馆' : '暂无博物馆信息' }}</p>
      <p class="empty-hint" v-if="searchKeyword">试试其他关键词吧~</p>
    </div>
  </div>
</template>

<style scoped>
.museum-reservation-container {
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
}

.page-header p {
  color: #888;
  font-size: 0.9rem;
}

/* 搜索区域 */
.search-section {
  margin-bottom: 2rem;
  display: flex;
  justify-content: center;
}

.search-wrapper {
  position: relative;
  width: 100%;
  max-width: 400px;
}

.search-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  font-size: 0.9rem;
  color: #bbb;
}

.search-input {
  width: 100%;
  padding: 0.9rem 2.5rem 0.9rem 2.5rem;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.9rem;
  background: white;
  transition: all 0.2s ease;
}

.search-input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.clear-btn {
  position: absolute;
  right: 1rem;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 0.8rem;
  color: #bbb;
  cursor: pointer;
  padding: 0;
}

.clear-btn:hover {
  color: #b45f2b;
}

.loading-icon {
  position: absolute;
  right: 1rem;
  top: 50%;
  transform: translateY(-50%);
  font-size: 0.9rem;
  animation: spin 0.8s linear infinite;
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

/* 博物馆网格 */
.museum-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

/* 博物馆卡片 */
.museum-card {
  background: white;
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid #f0ebe4;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.museum-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

/* 图片区域 */
.museum-image {
  height: 180px;
  background: linear-gradient(135deg, #f5f0ea 0%, #e8e0d5 100%);
  overflow: hidden;
  position: relative;
}

.museum-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.museum-card:hover .museum-img {
  transform: scale(1.05);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 3.5rem;
  opacity: 0.5;
}

/* 内容区域 */
.museum-content {
  padding: 1.2rem;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.museum-name {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 0.5rem 0;
  line-height: 1.4;
}

.museum-description {
  font-size: 0.8rem;
  color: #888;
  line-height: 1.5;
  margin: 0 0 1rem 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 详情信息 */
.museum-details {
  margin-bottom: 1rem;
  flex: 1;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
  font-size: 0.75rem;
  color: #666;
}

.detail-icon {
  font-size: 0.8rem;
  flex-shrink: 0;
  width: 20px;
}

.detail-text {
  line-height: 1.4;
  word-break: break-word;
}

/* 预约按钮 */
.reserve-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.7rem;
  background: #b45f2b;
  color: white;
  border: none;
  border-radius: 40px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.reserve-btn:hover {
  background: #9a4e22;
  transform: translateY(-2px);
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
@media (max-width: 900px) {
  .museum-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
  }
}

@media (max-width: 768px) {
  .museum-reservation-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .search-wrapper {
    max-width: 100%;
  }

  .search-input {
    padding: 0.8rem 2rem 0.8rem 2.2rem;
    font-size: 0.85rem;
  }

  .museum-grid {
    grid-template-columns: 1fr;
  }

  .museum-image {
    height: 160px;
  }

  .museum-name {
    font-size: 1rem;
  }

  .museum-content {
    padding: 1rem;
  }

  .detail-item {
    font-size: 0.7rem;
  }

  .reserve-btn {
    padding: 0.6rem;
    font-size: 0.8rem;
  }
}
</style>