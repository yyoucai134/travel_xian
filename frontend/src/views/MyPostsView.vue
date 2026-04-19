<template>
  <div class="my-posts-container">
    <h1>我的帖子</h1>
    <div class="posts-card">
      <h2>我发布的帖子</h2>
      <div v-if="posts.length > 0" class="post-list">
        <div v-for="post in posts" :key="post.id" class="post-item">
          <h3>{{ post.title }}</h3>
          <p>{{ post.content }}</p>
          <div class="post-meta">
            <span>{{ formatDate(post.createdAt) }}</span>
            <div class="post-actions">
              <span class="action-item">👍 {{ post.likeCount }}</span>
              <span class="action-item">💬 {{ post.commentCount }}</span>
              <button @click="deletePost(post.id)" class="delete-btn">删除</button>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="empty-state">
        <p>您还没有发布任何帖子</p>
        <RouterLink to="/community" class="create-btn">去发布帖子</RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter, RouterLink } from 'vue-router';
import { getMyPosts, deletePost as deletePostApi } from '../api/travel';

const router = useRouter();
const posts = ref<any[]>([]);

const loadMyPosts = async () => {
  try {
    const response = await getMyPosts();
    posts.value = response.data;
  } catch (error: any) {
    console.error('获取我的帖子失败:', error);
    console.error('错误详情:', error.response?.data);
    alert('获取我的帖子失败，请检查后端服务是否运行');
  }
};

const deletePost = async (postId: number) => {
  if (confirm('确定要删除这篇帖子吗？')) {
    try {
      await deletePostApi(postId);
      // 重新加载帖子列表
      await loadMyPosts();
      alert('删除成功');
    } catch (error: any) {
      console.error('删除帖子失败:', error);
      alert('删除帖子失败');
    }
  }
};

const formatDate = (dateString: string) => {
  const date = new Date(dateString);
  return date.toLocaleString();
};

onMounted(async () => {
  await loadMyPosts();
});
</script>

<style scoped>
.my-posts-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.posts-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
  margin-top: 30px;
}

.posts-card h2 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #303133;
  font-size: 20px;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.post-item {
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  transition: all 0.3s;
}

.post-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.post-item h3 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #303133;
  font-size: 16px;
}

.post-item p {
  margin-bottom: 15px;
  color: #606266;
  line-height: 1.5;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #909399;
}

.post-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.delete-btn {
  background: #f56c6c;
  color: white;
  border: none;
  padding: 5px 10px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: background 0.2s;
}

.delete-btn:hover {
  background: #f78989;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
  background: #f5f7fa;
  border-radius: 4px;
}

.create-btn {
  display: inline-block;
  margin-top: 20px;
  background: #409EFF;
  color: white;
  padding: 10px 20px;
  border-radius: 4px;
  text-decoration: none;
  transition: background 0.2s;
}

.create-btn:hover {
  background: #66b1ff;
}
</style>