<template>
  <div class="my-collections-container">
    <h1>我的收藏</h1>
    <div class="collections-card">
      <h2>我收藏的内容</h2>
      <div v-if="collections.length > 0" class="collection-list">
        <div v-for="item in collections" :key="item.id" class="collection-item">
          <h3>{{ item.title }}</h3>
          <p>{{ item.content }}</p>
          <div class="collection-meta">
            <span>{{ formatDate(item.createdAt) }}</span>
            <button @click="removeCollection(item.id)" class="remove-btn">取消收藏</button>
          </div>
        </div>
      </div>
      <div v-else class="empty-state">
        <p>您还没有收藏任何内容</p>
        <RouterLink to="/community" class="explore-btn">去社区探索</RouterLink>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter, RouterLink } from 'vue-router';
import { getMyCollections, removeCollection as removeCollectionApi } from '../api/travel';

const router = useRouter();
const collections = ref<any[]>([]);

const loadMyCollections = async () => {
  try {
    const response = await getMyCollections();
    collections.value = response.data;
  } catch (error: any) {
    console.error('获取我的收藏失败:', error);
    console.error('错误详情:', error.response?.data);
    alert('获取我的收藏失败，请检查后端服务是否运行');
  }
};

const removeCollection = async (postId: number) => {
  if (confirm('确定要取消收藏吗？')) {
    try {
      await removeCollectionApi(postId);
      // 重新加载收藏列表
      await loadMyCollections();
      alert('取消收藏成功');
    } catch (error: any) {
      console.error('取消收藏失败:', error);
      alert('取消收藏失败');
    }
  }
};

const formatDate = (dateString: string) => {
  const date = new Date(dateString);
  return date.toLocaleString();
};

onMounted(async () => {
  await loadMyCollections();
});
</script>

<style scoped>
.my-collections-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.collections-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
  margin-top: 30px;
}

.collections-card h2 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #303133;
  font-size: 20px;
}

.collection-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.collection-item {
  padding: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  transition: all 0.3s;
}

.collection-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.collection-item h3 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #303133;
  font-size: 16px;
}

.collection-item p {
  margin-bottom: 15px;
  color: #606266;
  line-height: 1.5;
}

.collection-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #909399;
}

.remove-btn {
  background: #f56c6c;
  color: white;
  border: none;
  padding: 5px 10px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: background 0.2s;
}

.remove-btn:hover {
  background: #f78989;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
  background: #f5f7fa;
  border-radius: 4px;
}

.explore-btn {
  display: inline-block;
  margin-top: 20px;
  background: #409EFF;
  color: white;
  padding: 10px 20px;
  border-radius: 4px;
  text-decoration: none;
  transition: background 0.2s;
}

.explore-btn:hover {
  background: #66b1ff;
}
</style>