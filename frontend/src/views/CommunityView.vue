<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { generateSocialPost as apiGeneratePost, getCommunityPosts, createCommunityPost, likeCommunityPost, unlikeCommunityPost, isLiked, addComment, getComments, collectPost, uncollectPost, isCollected, optimizeCommunityPost } from '../api/travel';

const router = useRouter();
const isLoggedIn = ref(!!localStorage.getItem('token'));

// 评论类型定义
interface Comment {
  id: number;
  author: string;
  content: string;
  createdAt: string;
}

// 帖子类型定义
interface Post {
  id: number;
  title: string;
  content: string;
  author: string;
  createdAt: string;
  likes: number;
  comments: number;
  isLiked: boolean;
  isSaved: boolean;
  commentsList: Comment[];
  showComments: boolean;
  newComment: string;
  image: string;
  collections?: number;
}

// 社区帖子数据
const posts = ref<Post[]>([
  {
    id: 1,
    title: '大雁塔的夜景真美',
    content: '晚上去了大雁塔，夜景非常漂亮，音乐喷泉也很壮观。推荐大家傍晚时分去游览。',
    author: '游客小明',
    createdAt: '2026-04-11 19:30',
    likes: 45,
    comments: 12,
    isLiked: false,
    isSaved: false,
    commentsList: [],
    showComments: false,
    newComment: '',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Giant Wild Goose Pagoda night view, music fountain, colorful lights, tourists, beautiful scene&image_size=landscape_16_9'
  },
  {
    id: 2,
    title: '兵马俑一日游攻略',
    content: '今天去了兵马俑，人很多但很值得。建议早上早点去，避开人流高峰。讲解服务很专业，推荐购买。',
    author: '旅行爱好者',
    createdAt: '2026-04-10 14:20',
    likes: 89,
    comments: 23,
    isLiked: true,
    isSaved: false,
    commentsList: [],
    showComments: false,
    newComment: '',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Terracotta Army, ancient Chinese soldiers, museum, tourists visiting, historical site&image_size=landscape_16_9'
  },
  {
    id: 3,
    title: '西安美食推荐',
    content: '尝试了肉夹馍、凉皮、羊肉泡馍，都非常好吃。推荐去回民街，但要注意选择口碑好的店铺。',
    author: '美食达人',
    createdAt: '2026-04-09 18:45',
    likes: 123,
    comments: 34,
    isLiked: false,
    isSaved: true,
    commentsList: [],
    showComments: false,
    newComment: '',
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
const submitError = ref('');
const isGenerating = ref(false);
const generateError = ref('');
const isLoading = ref(false);
const showAiConfigModal = ref(false);

// 图片上传相关状态
const isUploading = ref(false);
const uploadError = ref('');
const selectedFile = ref<File | null>(null);

// AI优化贴文相关状态
const isOptimizing = ref(false);
const optimizeError = ref('');
const showAiOptimizeModal = ref(false);
const optimizeStyle = ref('生动有趣');

// 优化风格选项
const optimizeStyleOptions = [
  { value: '生动有趣', label: '生动有趣' },
  { value: '专业详细', label: '专业详细' },
  { value: '情感丰富', label: '情感丰富' },
  { value: '幽默风趣', label: '幽默风趣' }
];

// AI贴文生成配置
const aiPostConfig = ref({
  topic: '兵马俑',
  platform: 'wechat',
  style: 'casual',
  length: '200字'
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

// 加载社区帖子
const loadPosts = async () => {
  // 检查登录状态
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
    // 未登录，重定向到登录页面
    router.push('/login');
    return;
  }
  
  isLoading.value = true;
  try {
    const response = await getCommunityPosts();
    if (response.data && response.data.data && response.data.data.length > 0) {
      const username = localStorage.getItem('username') || 'anonymous';
      const postsWithStatus = await Promise.all(response.data.data.map(async (post: any) => {
        const isLikedResponse = await isLiked(post.id, username);
        const isCollectedResponse = await isCollected(post.id, username);
        return {
          ...post,
          isLiked: isLikedResponse.data.data,
          isSaved: isCollectedResponse.data.data,
          commentsList: [],
          showComments: false,
          newComment: ''
        };
      }));
      posts.value = postsWithStatus;
    }
  } catch (error) {
    console.error('加载帖子失败:', error);
  } finally {
    isLoading.value = false;
  }
};

// 点赞帖子
const toggleLike = async (postId: number) => {
  // 检查登录状态
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
    // 未登录，重定向到登录页面
    router.push('/login');
    return;
  }
  
  const post = posts.value.find(p => p.id === postId);
  if (post) {
    const username = localStorage.getItem('username') || 'anonymous';
    try {
      if (post.isLiked) {
        await unlikeCommunityPost(postId, username);
      } else {
        await likeCommunityPost(postId, username);
      }
      post.isLiked = !post.isLiked;
      post.likes += post.isLiked ? 1 : -1;
    } catch (error) {
      console.error('点赞操作失败:', error);
    }
  }
};

// 切换评论区显示
const toggleComments = async (postId: number) => {
  const post = posts.value.find(p => p.id === postId);
  if (post) {
    post.showComments = !post.showComments;
    if (post.showComments && post.commentsList.length === 0) {
      // 加载评论
      try {
        const response = await getComments(postId);
        if (response.data && response.data.data) {
          post.commentsList = response.data.data;
        }
      } catch (error) {
        console.error('加载评论失败:', error);
      }
    }
  }
};

// 切换收藏状态
const toggleSave = async (postId: number) => {
  // 检查登录状态
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
    // 未登录，重定向到登录页面
    router.push('/login');
    return;
  }
  
  const post = posts.value.find(p => p.id === postId);
  if (post) {
    const username = localStorage.getItem('username') || 'anonymous';
    try {
      if (post.isSaved) {
        await uncollectPost(postId, username);
      } else {
        await collectPost(postId, username);
      }
      post.isSaved = !post.isSaved;
      // 确保收藏数不为负数
      post.collections = Math.max(0, (post.collections || 0) + (post.isSaved ? 1 : -1));
    } catch (error) {
      console.error('收藏操作失败:', error);
    }
  }
};

// 提交评论
const submitComment = async (postId: number) => {
  // 检查登录状态
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
    // 未登录，重定向到登录页面
    router.push('/login');
    return;
  }
  
  const post = posts.value.find(p => p.id === postId);
  if (post && post.newComment.trim()) {
    const author = localStorage.getItem('username') || '匿名用户';
    try {
    const response = await addComment(postId, author, post.newComment.trim());
    if (response.data && response.data.data) {
      post.commentsList.push(response.data.data);
      post.comments += 1;
      post.newComment = '';
    }
  } catch (error) {
    console.error('提交评论失败:', error);
  }
  }
};

// 发布帖子
const submitPost = async () => {
  // 检查登录状态
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
    // 未登录，重定向到登录页面
    router.push('/login');
    return;
  }
  
  if (!newPost.value.title || !newPost.value.content) return;
  
  isSubmitting.value = true;
  submitError.value = '';
  
  try {
    const author = localStorage.getItem('username') || '匿名用户';
    const response = await createCommunityPost({
      title: newPost.value.title,
      content: newPost.value.content,
      author: author,
      image: newPost.value.image
    });
    
    if (response.data && response.data.data) {
        posts.value.unshift({
          ...response.data.data,
          isLiked: false,
          isSaved: false,
          commentsList: [],
          showComments: false,
          newComment: ''
        });
      
      // 重置表单
      newPost.value = {
        title: '',
        content: '',
        image: ''
      };
      
      submitSuccess.value = true;
      
      setTimeout(() => {
        submitSuccess.value = false;
      }, 3000);
    }
  } catch (error) {
    console.error('发布帖子失败:', error);
    submitError.value = '发布帖子失败，请稍后重试';
  } finally {
    isSubmitting.value = false;
  }
};

// AI生成贴文
const generatePostWithAI = async () => {
  // 检查登录状态
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
    // 未登录，重定向到登录页面
    router.push('/login');
    return;
  }
  
  isGenerating.value = true;
  generateError.value = '';
  
  try {
    const response = await apiGeneratePost({
      topic: aiPostConfig.value.topic,
      platform: aiPostConfig.value.platform,
      style: aiPostConfig.value.style,
      length: aiPostConfig.value.length,
      includeImage: true
    });
    
    if (response.data) {
      newPost.value = {
        title: response.data.title || '',
        content: response.data.content || '',
        image: response.data.imageUrl || ''
      };
      // 生成成功后关闭弹窗
      showAiConfigModal.value = false;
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

// AI优化贴文
const optimizePostContent = async () => {
  // 检查登录状态
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
    // 未登录，重定向到登录页面
    router.push('/login');
    return;
  }
  
  if (!newPost.value.content.trim()) {
    optimizeError.value = '请输入要优化的内容';
    return;
  }
  
  isOptimizing.value = true;
  optimizeError.value = '';
  
  try {
    const response = await optimizeCommunityPost(newPost.value.content);
    if (response.data && response.data.data) {
      newPost.value.content = response.data.data.optimizedContent;
      // 优化成功后关闭弹窗
      showAiOptimizeModal.value = false;
    } else {
      optimizeError.value = '优化贴文失败，请重试';
    }
  } catch (error) {
    console.error('优化贴文失败:', error);
    optimizeError.value = '优化贴文失败，请检查网络连接或稍后重试';
  } finally {
    isOptimizing.value = false;
  }
};

// 处理图片选择
const handleImageSelect = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    const file = target.files[0];
    
    // 检查文件类型
    if (!file.type.startsWith('image/')) {
      uploadError.value = '请选择图片文件';
      return;
    }
    
    // 检查文件大小（限制为5MB）
    if (file.size > 5 * 1024 * 1024) {
      uploadError.value = '图片大小不能超过5MB';
      return;
    }
    
    selectedFile.value = file;
    
    // 生成预览URL
    const reader = new FileReader();
    reader.onload = (e) => {
      newPost.value.image = e.target?.result as string;
    };
    reader.readAsDataURL(file);
    
    uploadError.value = '';
  }
};

// 移除图片
const removeImage = () => {
  newPost.value.image = '';
  selectedFile.value = null;
  uploadError.value = '';
};

// 页面加载时获取帖子
onMounted(() => {
  loadPosts();
});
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
        
        <div class="form-group">
          <label>图片：</label>
          <input 
            type="file" 
            accept="image/*" 
            @change="handleImageSelect"
            :disabled="isUploading"
          />
          <div v-if="uploadError" class="error-message">
            {{ uploadError }}
          </div>
        </div>
        
        <div v-if="newPost.image" class="form-group">
          <label>预览图片：</label>
          <div class="generated-image">
            <img :src="newPost.image" :alt="newPost.title" />
            <button type="button" class="remove-image-btn" @click="removeImage">
              移除图片
            </button>
          </div>
        </div>
        
        <div class="form-actions">
          <button type="button" class="ai-generate-btn" @click="showAiConfigModal = true" :disabled="isGenerating || isOptimizing">
            {{ isGenerating ? '生成中...' : 'AI生成内容' }}
          </button>
          <button type="button" class="ai-optimize-btn" @click="showAiOptimizeModal = true" :disabled="isOptimizing || isGenerating || !newPost.content.trim()">
            {{ isOptimizing ? '优化中...' : 'AI优化内容' }}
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
      
      <div v-if="submitError" class="error-message">
        {{ submitError }}
      </div>
      
      <div v-if="generateError" class="error-message">
        {{ generateError }}
      </div>
    </div>
    
    <!-- AI配置弹窗 -->
    <div v-if="showAiConfigModal" class="modal-overlay" @click="showAiConfigModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>AI贴文生成配置</h3>
          <button class="close-btn" @click="showAiConfigModal = false">&times;</button>
        </div>
        <div class="modal-body">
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
            
            <div class="form-group">
              <label for="length">长度：</label>
              <select id="length" v-model="aiPostConfig.length">
                <option value="100字">100字</option>
                <option value="200字">200字</option>
                <option value="300字">300字</option>
                <option value="500字">500字</option>
              </select>
            </div>
            

          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showAiConfigModal = false">取消</button>
          <button class="generate-btn" @click="generatePostWithAI" :disabled="isGenerating">
            {{ isGenerating ? '生成中...' : '生成贴文' }}
          </button>
        </div>
      </div>
    </div>
    
    <!-- AI优化配置弹窗 -->
    <div v-if="showAiOptimizeModal" class="modal-overlay" @click="showAiOptimizeModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>AI贴文优化配置</h3>
          <button class="close-btn" @click="showAiOptimizeModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <div class="ai-config-form">
            <div class="form-group">
              <label for="optimize-style">优化风格：</label>
              <select id="optimize-style" v-model="optimizeStyle">
                <option v-for="option in optimizeStyleOptions" :key="option.value" :value="option.value">
                  {{ option.label }}
                </option>
              </select>
            </div>
            
            <div class="form-group">
              <label>当前内容预览：</label>
              <div class="content-preview">
                <p>{{ newPost.content || '请先输入要优化的内容' }}</p>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showAiOptimizeModal = false">取消</button>
          <button class="generate-btn" @click="optimizePostContent" :disabled="isOptimizing">
            {{ isOptimizing ? '优化中...' : '优化内容' }}
          </button>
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
              <span class="date">{{ post.createdAt }}</span>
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
            <button 
              class="action-btn comment-btn"
              @click="toggleComments(post.id)"
            >
              💬 {{ post.comments }}
            </button>
            <button 
              class="action-btn save-btn" 
              :class="{ 'saved': post.isSaved }"
              @click="toggleSave(post.id)"
            >
              {{ post.isSaved ? '⭐' : '☆' }} 收藏 {{ post.collections || 0 }}
            </button>
          </div>
          
          <!-- 评论区 -->
          <div v-if="post.showComments" class="comments-section">
            <h5>评论 ({{ post.comments }})</h5>
            
            <!-- 评论列表 -->
            <div v-if="post.commentsList.length > 0" class="comments-list">
              <div v-for="comment in post.commentsList" :key="comment.id" class="comment-item">
                <div class="comment-author">{{ comment.author }}</div>
                <div class="comment-content">{{ comment.content }}</div>
                <div class="comment-time">{{ comment.createdAt }}</div>
              </div>
            </div>
            
            <div v-else class="no-comments">
              暂无评论，快来发表第一条评论吧！
            </div>
            
            <!-- 评论输入框 -->
            <div class="comment-form">
              <textarea 
                v-model="post.newComment" 
                placeholder="写下你的评论..." 
                rows="2"
              ></textarea>
              <button 
                class="submit-comment-btn"
                @click="submitComment(post.id)"
                :disabled="!post.newComment.trim()"
              >
                发表评论
              </button>
            </div>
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

.ai-optimize-btn {
  padding: 0.75rem 1.5rem;
  background: #f0f5ff;
  color: #1890ff;
  border: 1px solid #d6e4ff;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.2s;
}

.ai-optimize-btn:hover:not(:disabled) {
  background: #e6f7ff;
  border-color: #91d5ff;
}

.ai-optimize-btn:disabled {
  background: #f0f0f0;
  color: #ccc;
  border-color: #ddd;
  cursor: not-allowed;
}

.content-preview {
  border: 1px solid #f0f0f0;
  border-radius: 4px;
  padding: 1rem;
  background: #f9f9f9;
  max-height: 150px;
  overflow-y: auto;
  margin-top: 0.5rem;
}

.content-preview p {
  margin: 0;
  line-height: 1.5;
  color: #333;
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
  position: relative;
}

.generated-image img {
  width: 100%;
  height: auto;
  object-fit: cover;
}

.remove-image-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background 0.2s;
}

.remove-image-btn:hover {
  background: rgba(0, 0, 0, 0.8);
}

/* 文件输入样式 */
input[type="file"] {
  width: 100%;
  padding: 0.75rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  margin-top: 0.5rem;
  background: #f9f9f9;
  cursor: pointer;
}

input[type="file"]:disabled {
  background: #f0f0f0;
  cursor: not-allowed;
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

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 500px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem;
  border-bottom: 1px solid #f0f0f0;
}

.modal-header h3 {
  margin: 0;
  color: #3d2914;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: background 0.2s;
}

.close-btn:hover {
  background: #f5f5f5;
}

.modal-body {
  padding: 1.5rem;
}

.modal-footer {
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
  padding: 1.5rem;
  border-top: 1px solid #f0f0f0;
  background: #f9f9f9;
}

.cancel-btn {
  padding: 0.75rem 1.5rem;
  background: #f0f0f0;
  color: #333;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.2s;
}

.cancel-btn:hover {
  background: #e0e0e0;
}

.generate-btn {
  padding: 0.75rem 1.5rem;
  background: #3d2914;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 600;
  transition: background 0.2s;
}

.generate-btn:hover:not(:disabled) {
  background: #6b4423;
}

.generate-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

/* 确保AI配置表单在弹窗中正确显示 */
.modal-body .ai-config-form {
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
}

@media (max-width: 768px) {
  .modal-body .ai-config-form {
    grid-template-columns: 1fr;
  }
}

</style>