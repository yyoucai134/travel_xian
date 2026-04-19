<!-- MyCollectionsView.vue - 优化后 -->
<template>
  <div class="my-collections-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>我的收藏</h1>
      <p>您收藏的精彩内容都在这里</p>
    </div>

    <div class="collections-card">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">⭐</span>
          <h2>收藏列表</h2>
          <span class="collection-count" v-if="collections.length > 0">
            {{ collections.length }}条内容
          </span>
        </div>
      </div>

      <!-- 有收藏内容 -->
      <div v-if="collections.length > 0" class="collection-list">
        <div v-for="item in collections" :key="item.id" class="collection-item">
          <div class="item-header">
            <h3>{{ item.title }}</h3>
            <button @click="removeCollection(item.id)" class="remove-btn" title="取消收藏">
              <span>🗑️</span> 取消收藏
            </button>
          </div>
          <p class="item-content">{{ item.content }}</p>
          <div class="item-meta">
            <span class="meta-time">📅 {{ formatDate(item.createdAt) }}</span>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">⭐</div>
        <p>您还没有收藏任何内容</p>
        <p class="empty-hint">收藏喜欢的帖子，方便随时查看</p>
        <RouterLink to="/community" class="explore-btn">
          <span>👉</span> 去社区探索
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { RouterLink } from 'vue-router';
import { getMyCollections, removeCollection as removeCollectionApi } from '../api/travel';

const collections = ref<any[]>([]);

const loadMyCollections = async () => {
  try {
    const response = await getMyCollections();
    collections.value = response.data || [];
  } catch (error: any) {
    console.error('获取我的收藏失败:', error);
  }
};

const removeCollection = async (postId: number) => {
  if (confirm('确定要取消收藏吗？')) {
    try {
      await removeCollectionApi(postId);
      await loadMyCollections();
    } catch (error: any) {
      console.error('取消收藏失败:', error);
      alert('取消收藏失败，请稍后重试');
    }
  }
};

const formatDate = (dateString: string) => {
  const date = new Date(dateString);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const days = Math.floor(diff / (1000 * 60 * 60 * 24));

  if (days === 0) {
    return `今天 ${date.toLocaleTimeString().slice(0, 5)}`;
  } else if (days === 1) {
    return `昨天 ${date.toLocaleTimeString().slice(0, 5)}`;
  } else if (days < 7) {
    return `${days}天前`;
  } else {
    return date.toLocaleDateString();
  }
};

onMounted(async () => {
  await loadMyCollections();
});
</script>

<style scoped>
.my-collections-container {
  max-width: 900px;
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

/* 收藏卡片 */
.collections-card {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.card-header {
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.header-icon {
  font-size: 1.2rem;
}

.card-header h2 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.collection-count {
  font-size: 0.7rem;
  color: #d9b382;
  background: rgba(217, 179, 130, 0.1);
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
}

/* 收藏列表 */
.collection-list {
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.collection-item {
  background: #ffffff;
  border: 1px solid #f0ebe4;
  border-radius: 20px;
  padding: 1.2rem;
  transition: all 0.2s ease;
}

.collection-item:hover {
  border-color: #e0d8d0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
  transform: translateX(4px);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
}

.item-header h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
  flex: 1;
}

.remove-btn {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  background: transparent;
  border: none;
  font-size: 0.7rem;
  color: #aaa;
  cursor: pointer;
  padding: 0.3rem 0.6rem;
  border-radius: 40px;
  transition: all 0.2s ease;
}

.remove-btn:hover {
  background: #ffebee;
  color: #e53e3e;
}

.item-content {
  font-size: 0.85rem;
  color: #666;
  line-height: 1.5;
  margin: 0 0 0.75rem 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  display: flex;
  justify-content: flex-end;
}

.meta-time {
  font-size: 0.7rem;
  color: #bbb;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 3rem 2rem;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-state p {
  color: #999;
  font-size: 0.9rem;
  margin: 0.25rem 0;
}

.empty-hint {
  font-size: 0.8rem;
  color: #bbb;
  margin-bottom: 1.5rem;
}

.explore-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: #b45f2b;
  color: white;
  text-decoration: none;
  padding: 0.7rem 1.5rem;
  border-radius: 60px;
  font-size: 0.85rem;
  font-weight: 500;
  transition: all 0.2s ease;
}

.explore-btn:hover {
  background: #9a4e22;
  transform: translateY(-2px);
}

/* 响应式 */
@media (max-width: 768px) {
  .my-collections-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .collection-list {
    padding: 0.75rem;
  }

  .collection-item {
    padding: 1rem;
  }

  .item-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .remove-btn {
    align-self: flex-end;
  }

  .item-header h3 {
    font-size: 0.95rem;
  }

  .item-content {
    font-size: 0.8rem;
  }
}
</style>