<script setup lang="ts">
import { ref } from 'vue';
import { generatePost as apiGeneratePost } from '../api/travel';

// 模拟社区帖子数据
const posts = ref([
  {
    id: '1',
    title: '大雁塔的夜景真美',
    content: '晚上去了大雁塔，夜景非常漂亮，音乐喷泉也很壮观。推荐大家傍晚时分去游览。',
    author: '游客小明',
    date: '2026-04-11 19:30',
    likes: 45,
    comments: 12,
    isLiked: false,
    isSaved: false,
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Giant Wild Goose Pagoda night view, music fountain, colorful lights, tourists, beautiful scene&image_size=landscape_16_9'
  },
  {
    id: '2',
    title: '兵马俑一日游攻略',
    content: '今天去了兵马俑，人很多但很值得。建议早上早点去，避开人流高峰。讲解服务很专业，推荐购买。',
    author: '旅行爱好者',
    date: '2026-04-10 14:20',
    likes: 89,
    comments: 23,
    isLiked: true,
    isSaved: false,
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Terracotta Army, ancient Chinese soldiers, museum, tourists visiting, historical site&image_size=landscape_16_9'
  },
  {
    id: '3',
    title: '西安美食推荐',
    content: '尝试了肉夹馍、凉皮、羊肉泡馍，都非常好吃。推荐去回民街，但要注意选择口碑好的店铺。',
    author: '美食达人',
    date: '2026-04-09 18:45',
    likes: 123,
    comments: 34,
    isLiked: false,
    isSaved: true,
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xian food, roujiamo (meat sandwich), liangpi (cold noodles), yangrou paomo (lamb soup), traditional Chinese dishes&image_size=landscape_16_9'
  }
]);

const newPost = ref({
  title: '',
  content: '',
  image: ''
});

const isSubmitting = ref(false);
const submitSuccess = ref(false);
const isGenerating = ref(false);
const generateError = ref('');

// AI贴文生成配置
const aiPostConfig = ref({
  topic: '兵马俑',
  platform: 'wechat',
  style: 'casual',
  includeImage: true
});

const topicOptions = [
  { value: '兵马俑', label: '兵马俑' },
  { value: '回民街', label: '回民街' },
  { value: '明城墙', label: '明城墙' },
  { value: '大雁塔', label: '大雁塔' },
  { value: '华清宫', label: '华清宫' },
  { value: '陕西历史博物馆', label: '陕西历史博物馆' }
];

const platformOptions = [
  { value: 'wechat', label: '微信朋友圈' },
  { value: 'weibo', label: '微博' },
  { value: 'douyin', label: '抖音' },
  { value: 'xiaohongshu', label: '小红书' }
];

const styleOptions = [
  { value: 'casual', label: '轻松随意' },
  { value: 'professional', label: '专业客观' },
  { value: 'emotional', label: '情感丰富' },
  { value: 'humorous', label: '幽默风趣' }
];

const toggleLike = (postId: string) => {
  const post = posts.value.find(p => p.id === postId);
  if (post) {
    post.isLiked = !post.isLiked;
    post.likes += post.isLiked ? 1 : -1;
  }
};

const toggleSave = (postId: string) => {
  const post = posts.value.find(p => p.id === postId);
  if (post) {
    post.isSaved = !post.isSaved;
  }
};

const submitPost = () => {
  if (!newPost.value.title || !newPost.value.content) return;
  
  isSubmitting.value = true;
  // 模拟提交过程
  setTimeout(() => {
    const newPostData = {
      id: (posts.value.length + 1).toString(),
      title: newPost.value.title,
      content: newPost.value.content,
      author: '当前用户',
      date: new Date().toLocaleString('zh-CN'),
      likes: 0,
      comments: 0,
      isLiked: false,
      isSaved: false,
      image: newPost.value.image
    };
    posts.value.unshift(newPostData);
    
    // 重置表单
    newPost.value = {
      title: '',
      content: '',
      image: ''
    };
    
    isSubmitting.value = false;
    submitSuccess.value = true;
    
    setTimeout(() => {
      submitSuccess.value = false;
    }, 3000);
  }, 1500);
};

const generatePostWithAI = async () => {
  isGenerating.value = true;
  generateError.value = '';
  
  try {
    const response = await apiGeneratePost({
      topic: aiPostConfig.value.topic,
      platform: aiPostConfig.value.platform,
      style: aiPostConfig.value.style,
      includeImage: aiPostConfig.value.includeImage
    });
    
    if (response.data) {
      newPost.value = {
        title: response.data.title || '',
        content: response.data.content || '',
        image: response.data.imageUrl || ''
      };
    } else {
      generateError.value = '生成贴文失败，请重试';
    }
  } catch (error) {
    console.error('生成贴文失败:', error);
    generateError.value = '生成贴文失败，请检查网络连接或稍后重试';
  } finally {
    isGenerating.value = false;
  }
};
</script>

<template>
  <div class="community">
    <h2>游客社区</h2>
    <p class="subtitle">分享您的旅行经历，交流游玩心得</p>
    
    <div class="post-form-section">
      <h3>发布帖子</h3>
      <form @submit.prevent="submitPost">
        <div class="form-group">
          <label for="post-title">标题：</label>
          <input type="text" id="post-title" v-model="newPost.title" placeholder="请输入帖子标题" />
        </div>
        
        <div class="form-group">
          <label for="post-content">内容：</label>
          <textarea 
            id="post-content" 
            v-model="newPost.content" 
            placeholder="请分享您的旅行经历或心得" 
            rows="4"
          ></textarea>
        </div>
        
        <div v-if="newPost.image" class="form-group">
          <label>生成的图片：</label>
          <div class="generated-image">
            <img :src="newPost.image" :alt="newPost.title" />
          </div>
        </div>
        
        <div class="form-actions">
          <button type="button" class="ai-generate-btn" @click="generatePostWithAI" :disabled="isGenerating">
            {{ isGenerating ? '生成中...' : 'AI生成内容' }}
          </button>
          <button 
            type="submit" 
            class="submit-btn" 
            :disabled="isSubmitting || !newPost.title || !newPost.content"
          >
            {{ isSubmitting ? '发布中...' : '发布帖子' }}
          </button>
        </div>
      </form>
      
      <div v-if="submitSuccess" class="success-message">
        <p>帖子发布成功！</p>
      </div>
      
      <div v-if="generateError" class="error-message">
        {{ generateError }}
      </div>
    </div>
    
    <div class="ai-config-section">
      <h3>AI贴文生成配置</h3>
      <div class="ai-config-form">
        <div class="form-group">
          <label for="topic">主题：</label>
          <select id="topic" v-model="aiPostConfig.topic">
            <option v-for="option in topicOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label for="platform">平台：</label>
          <select id="platform" v-model="aiPostConfig.platform">
            <option v-for="option in platformOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </div>
        
        <div class="form-group">
          <label for="style">风格：</label>
          <select id="style" v-model="aiPostConfig.style">
            <option v-for="option in styleOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </div>
        
        <div class="form-group checkbox-group">
          <label class="checkbox-item">
            <input type="checkbox" v-model="aiPostConfig.includeImage" />
            包含图片
          </label>
        </div>
      </div>
    </div>
    
    <div class="posts-section">
      <h3>社区帖子</h3>
      <div class="posts-list">
        <div v-for="post in posts" :key="post.id" class="post-card">
          <div class="post-header">
            <h4>{{ post.title }}</h4>
            <div class="post-meta">
              <span class="author">{{ post.author }}</span>
              <span class="date">{{ post.date }}</span>
            </div>
          </div>
          
          <div v-if="post.image" class="post-image">
            <img :src="post.image" :alt="post.title" />
          </div>
          
          <div class="post-content">
            {{ post.content }}
          </div>
          
          <div class="post-actions">
            <button 
              class="action-btn like-btn" 
              :class="{ 'liked': post.isLiked }"
              @click="toggleLike(post.id)"
            >
              {{ post.isLiked ? '❤️' : '🤍' }} {{ post.likes }}
            </button>
            <button class="action-btn comment-btn">
              💬 {{ post.comments }}
            </button>
            <button 
              class="action-btn save-btn" 
              :class="{ 'saved': post.isSaved }"
              @click="toggleSave(post.id)"
            >
              {{ post.isSaved ? '⭐' : '☆' }} 收藏
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.community {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.post-form-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.post-form-section h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 500;
  color: #333;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  font-family: inherit;
}

.form-group textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

.ai-generate-btn {
  padding: 0.75rem 1.5rem;
  background: #f0f0f0;
  color: #333;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.2s;
}

.ai-generate-btn:hover {
  background: #e0e0e0;
}

.submit-btn {
  padding: 0.75rem 2rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
}

.submit-btn:hover:not(:disabled) {
  background: #6b4423;
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.success-message {
  margin-top: 1.5rem;
  padding: 1rem;
  background: #e8f5e8;
  border-radius: 4px;
  text-align: center;
  color: #2e7d32;
  font-weight: 600;
}

.posts-section h3 {
  color: #3d2914;
  margin-bottom: 1rem;
}

.posts-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.post-card {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.post-header h4 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 0.5rem;
}

.post-meta {
  display: flex;
  gap: 1rem;
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 1rem;
}

.post-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: 6px;
  margin-bottom: 1rem;
}

.post-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-content {
  line-height: 1.6;
  color: #333;
  margin-bottom: 1rem;
}

.post-actions {
  display: flex;
  gap: 1.5rem;
  padding-top: 1rem;
  border-top: 1px solid #f0f0f0;
}

.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.875rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem;
  border-radius: 4px;
  transition: background 0.2s;
}

.action-btn:hover {
  background: #f5f5f5;
}

.like-btn.liked {
  color: #e53935;
}

.save-btn.saved {
  color: #ff9800;
}

.ai-config-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
}

.ai-config-section h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1.5rem;
}

.ai-config-form {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
}

.generated-image {
  width: 100%;
  max-height: 300px;
  overflow: hidden;
  border-radius: 6px;
  margin-top: 0.5rem;
}

.generated-image img {
  width: 100%;
  height: auto;
  object-fit: cover;
}

.error-message {
  margin-top: 1rem;
  padding: 1rem;
  background: #ffebee;
  color: #c62828;
  border-radius: 4px;
  font-size: 0.875rem;
  text-align: center;
}

@media (max-width: 768px) {
  .form-actions {
    flex-direction: column;
  }
  
  .action-btn {
    font-size: 0.75rem;
  }
  
  .ai-config-form {
    grid-template-columns: 1fr;
  }
}

</style>