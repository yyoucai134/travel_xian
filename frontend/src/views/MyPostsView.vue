<!-- MyPostsView.vue - 优化后 -->
<template>
  <div class="my-posts-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>我的帖子</h1>
      <p>您发布的所有精彩内容</p>
    </div>

    <div class="posts-card">
      <div class="card-header">
        <div class="header-left">
          <span class="header-icon">📝</span>
          <h2>帖子列表</h2>
          <span class="post-count" v-if="posts.length > 0">
            {{ posts.length }}篇帖子
          </span>
        </div>
      </div>

      <!-- 有帖子内容 -->
      <div v-if="posts.length > 0" class="post-list">
        <div v-for="post in posts" :key="post.id" class="post-item">
          <div class="item-header">
            <h3>{{ post.title }}</h3>
            <button @click="deletePost(post.id)" class="delete-btn" title="删除帖子">
              <span>🗑️</span> 删除
            </button>
          </div>
          <p class="item-content">{{ post.content }}</p>
          <div class="item-meta">
            <span class="meta-time">📅 {{ formatDate(post.createdAt) }}</span>
            <div class="meta-stats">
              <span class="stat-item">👍 {{ post.likeCount || 0 }}</span>
              <span class="stat-item">💬 {{ post.commentCount || 0 }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">📝</div>
        <p>您还没有发布任何帖子</p>
        <p class="empty-hint">分享您的旅行故事，与大家一起交流</p>
        <RouterLink to="/community" class="create-btn">
          <span>✍️</span> 去发布帖子
        </RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { RouterLink } from 'vue-router';
import { getMyPosts, deletePost as deletePostApi } from '../api/travel';

const posts = ref<any[]>([]);

const loadMyPosts = async () => {
  try {
    const response = await getMyPosts();
    posts.value = response.data || [];
  } catch (error: any) {
    console.error('获取我的帖子失败:', error);
  }
};

const deletePost = async (postId: number) => {
  if (confirm('确定要删除这篇帖子吗？删除后无法恢复。')) {
    try {
      await deletePostApi(postId);
      await loadMyPosts();
    } catch (error: any) {
      console.error('删除帖子失败:', error);
      alert('删除失败，请稍后重试');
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
  await loadMyPosts();
});
</script>

<style scoped>
.my-posts-container {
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

/* 帖子卡片 */
.posts-card {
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

.post-count {
  font-size: 0.7rem;
  color: #d9b382;
  background: rgba(217, 179, 130, 0.1);
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
}

/* 帖子列表 */
.post-list {
  padding: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.post-item {
  background: #ffffff;
  border: 1px solid #f0ebe4;
  border-radius: 20px;
  padding: 1.2rem;
  transition: all 0.2s ease;
}

.post-item:hover {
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

.delete-btn {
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

.delete-btn:hover {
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
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 0.5rem;
}

.meta-time {
  font-size: 0.7rem;
  color: #bbb;
}

.meta-stats {
  display: flex;
  gap: 1rem;
}

.stat-item {
  font-size: 0.7rem;
  color: #aaa;
  display: inline-flex;
  align-items: center;
  gap: 0.2rem;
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

.create-btn {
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

.create-btn:hover {
  background: #9a4e22;
  transform: translateY(-2px);
}

/* 响应式 */
@media (max-width: 768px) {
  .my-posts-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .post-list {
    padding: 0.75rem;
  }

  .post-item {
    padding: 1rem;
  }

  .item-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .delete-btn {
    align-self: flex-end;
  }

  .item-header h3 {
    font-size: 0.95rem;
  }

  .item-content {
    font-size: 0.8rem;
  }

  .item-meta {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>