<!-- CommunityView.vue - 优化后 -->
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

const optimizeStyleOptions = [
  { value: '生动有趣', label: '生动有趣' },
  { value: '专业详细', label: '专业详细' },
  { value: '情感丰富', label: '情感丰富' },
  { value: '幽默风趣', label: '幽默风趣' }
];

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
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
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
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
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

// 切换评论区
const toggleComments = async (postId: number) => {
  const post = posts.value.find(p => p.id === postId);
  if (post) {
    post.showComments = !post.showComments;
    if (post.showComments && post.commentsList.length === 0) {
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

// 切换收藏
const toggleSave = async (postId: number) => {
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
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
      post.collections = Math.max(0, (post.collections || 0) + (post.isSaved ? 1 : -1));
    } catch (error) {
      console.error('收藏操作失败:', error);
    }
  }
};

// 提交评论
const submitComment = async (postId: number) => {
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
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
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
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

      newPost.value = { title: '', content: '', image: '' };
      submitSuccess.value = true;
      setTimeout(() => { submitSuccess.value = false; }, 3000);
    }
  } catch (error) {
    submitError.value = '发布帖子失败，请稍后重试';
  } finally {
    isSubmitting.value = false;
  }
};

// AI生成贴文
const generatePostWithAI = async () => {
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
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
      showAiConfigModal.value = false;
    } else {
      generateError.value = '生成贴文失败，请重试';
    }
  } catch (error) {
    generateError.value = '生成贴文失败，请检查网络连接';
  } finally {
    isGenerating.value = false;
  }
};

// AI优化贴文
const optimizePostContent = async () => {
  isLoggedIn.value = !!localStorage.getItem('token');
  if (!isLoggedIn.value) {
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
      showAiOptimizeModal.value = false;
    } else {
      optimizeError.value = '优化贴文失败，请重试';
    }
  } catch (error) {
    optimizeError.value = '优化贴文失败，请检查网络连接';
  } finally {
    isOptimizing.value = false;
  }
};

// 处理图片选择
const handleImageSelect = (event: Event) => {
  const target = target as HTMLInputElement;
  if (target.files && target.files[0]) {
    const file = target.files[0];
    if (!file.type.startsWith('image/')) {
      uploadError.value = '请选择图片文件';
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      uploadError.value = '图片大小不能超过5MB';
      return;
    }

    selectedFile.value = file;
    const reader = new FileReader();
    reader.onload = (e) => {
      newPost.value.image = e.target?.result as string;
    };
    reader.readAsDataURL(file);
    uploadError.value = '';
  }
};

const removeImage = () => {
  newPost.value.image = '';
  selectedFile.value = null;
  uploadError.value = '';
};

onMounted(() => {
  loadPosts();
});
</script>

<template>
  <div class="community-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>游客社区</h1>
      <p>分享您的旅行经历，交流游玩心得</p>
    </div>

    <!-- 发布帖子卡片 -->
    <div class="publish-card">
      <div class="card-header">
        <span class="header-icon">✍️</span>
        <h3>发布新帖</h3>
        <span class="ai-badge">AI 助手已上线</span>
      </div>

      <div class="publish-form">
        <div class="form-group">
          <input
              type="text"
              v-model="newPost.title"
              placeholder="给您的帖子起个标题..."
              class="title-input"
          />
        </div>

        <div class="form-group">
          <textarea
              v-model="newPost.content"
              placeholder="分享您的旅行故事、攻略心得..."
              rows="4"
              class="content-textarea"
          ></textarea>
        </div>

        <div class="form-group">
          <div class="image-upload-area" @click="$refs.fileInput.click()">
            <input
                ref="fileInput"
                type="file"
                accept="image/*"
                @change="handleImageSelect"
                style="display: none"
            />
            <div v-if="!newPost.image" class="upload-placeholder">
              <span class="upload-icon">🖼️</span>
              <span>点击上传图片</span>
              <span class="upload-hint">支持 JPG、PNG，不超过 5MB</span>
            </div>
            <div v-else class="image-preview">
              <img :src="newPost.image" alt="预览图片" />
              <button type="button" class="remove-image" @click.stop="removeImage">✕</button>
            </div>
          </div>
          <div v-if="uploadError" class="error-tip">{{ uploadError }}</div>
        </div>

        <div class="form-actions">
          <button type="button" class="ai-btn ai-generate" @click="showAiConfigModal = true" :disabled="isGenerating">
            <span>✨</span> {{ isGenerating ? '生成中...' : 'AI生成' }}
          </button>
          <button type="button" class="ai-btn ai-optimize" @click="showAiOptimizeModal = true" :disabled="isOptimizing || !newPost.content">
            <span>🪄</span> {{ isOptimizing ? '优化中...' : 'AI优化' }}
          </button>
          <button type="submit" class="submit-btn" @click="submitPost" :disabled="isSubmitting || !newPost.title || !newPost.content">
            {{ isSubmitting ? '发布中...' : '发布帖子' }}
          </button>
        </div>

        <div v-if="submitSuccess" class="success-message">
          <span>✓</span> 帖子发布成功！
        </div>
        <div v-if="submitError" class="error-message">{{ submitError }}</div>
        <div v-if="generateError" class="error-message">{{ generateError }}</div>
      </div>
    </div>

    <!-- 帖子列表 -->
    <div class="posts-section">
      <div class="section-header">
        <h3>社区热帖</h3>
        <span class="post-count">{{ posts.length }} 条动态</span>
      </div>

      <div v-if="isLoading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <div v-else class="posts-list">
        <div v-for="post in posts" :key="post.id" class="post-card">
          <!-- 帖子头部 -->
          <div class="post-header">
            <div class="author-info">
              <span class="author-avatar">👤</span>
              <div class="author-details">
                <span class="author-name">{{ post.author }}</span>
                <span class="post-time">{{ post.createdAt }}</span>
              </div>
            </div>
          </div>

          <!-- 帖子标题 -->
          <h4 class="post-title">{{ post.title }}</h4>

          <!-- 帖子图片 -->
          <div v-if="post.image" class="post-image" @click="window.open(post.image, '_blank')">
            <img :src="post.image" :alt="post.title" />
          </div>

          <!-- 帖子内容 -->
          <div class="post-content">
            {{ post.content }}
          </div>

          <!-- 操作按钮 -->
          <div class="post-actions">
            <button class="action-btn like" :class="{ active: post.isLiked }" @click="toggleLike(post.id)">
              <span>{{ post.isLiked ? '❤️' : '🤍' }}</span>
              <span>{{ post.likes }}</span>
            </button>
            <button class="action-btn comment" @click="toggleComments(post.id)">
              <span>💬</span>
              <span>{{ post.comments }}</span>
            </button>
            <button class="action-btn save" :class="{ active: post.isSaved }" @click="toggleSave(post.id)">
              <span>{{ post.isSaved ? '⭐' : '☆' }}</span>
              <span>收藏</span>
            </button>
          </div>

          <!-- 评论区 -->
          <div v-if="post.showComments" class="comments-section">
            <div class="comments-header">
              <span>💬 评论 ({{ post.comments }})</span>
            </div>

            <div v-if="post.commentsList.length > 0" class="comments-list">
              <div v-for="comment in post.commentsList" :key="comment.id" class="comment-item">
                <span class="comment-author">{{ comment.author }}</span>
                <span class="comment-content">{{ comment.content }}</span>
                <span class="comment-time">{{ comment.createdAt }}</span>
              </div>
            </div>

            <div v-else class="no-comments">
              暂无评论，快来发表第一条评论吧~
            </div>

            <div class="comment-form">
              <textarea
                  v-model="post.newComment"
                  placeholder="写下你的评论..."
                  rows="2"
                  class="comment-input"
              ></textarea>
              <button
                  class="submit-comment"
                  @click="submitComment(post.id)"
                  :disabled="!post.newComment.trim()"
              >
                发表
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- AI生成配置弹窗 -->
    <div v-if="showAiConfigModal" class="modal-overlay" @click="showAiConfigModal = false">
      <div class="modal-container" @click.stop>
        <div class="modal-header">
          <h3>✨ AI 贴文生成</h3>
          <button class="modal-close" @click="showAiConfigModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="config-group">
            <label>主题</label>
            <select v-model="aiPostConfig.topic" class="config-select">
              <option v-for="opt in topicOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
            </select>
          </div>
          <div class="config-group">
            <label>平台风格</label>
            <select v-model="aiPostConfig.platform" class="config-select">
              <option v-for="opt in platformOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
            </select>
          </div>
          <div class="config-group">
            <label>语言风格</label>
            <select v-model="aiPostConfig.style" class="config-select">
              <option v-for="opt in styleOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
            </select>
          </div>
          <div class="config-group">
            <label>内容长度</label>
            <select v-model="aiPostConfig.length" class="config-select">
              <option value="100字">100字</option>
              <option value="200字">200字</option>
              <option value="300字">300字</option>
              <option value="500字">500字</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showAiConfigModal = false">取消</button>
          <button class="confirm-btn" @click="generatePostWithAI" :disabled="isGenerating">
            {{ isGenerating ? '生成中...' : '生成贴文' }}
          </button>
        </div>
      </div>
    </div>

    <!-- AI优化配置弹窗 -->
    <div v-if="showAiOptimizeModal" class="modal-overlay" @click="showAiOptimizeModal = false">
      <div class="modal-container" @click.stop>
        <div class="modal-header">
          <h3>🪄 AI 贴文优化</h3>
          <button class="modal-close" @click="showAiOptimizeModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="config-group">
            <label>优化风格</label>
            <select v-model="optimizeStyle" class="config-select">
              <option v-for="opt in optimizeStyleOptions" :key="opt.value" :value="opt.value">{{ opt.label }}</option>
            </select>
          </div>
          <div class="content-preview">
            <label>当前内容</label>
            <p>{{ newPost.content || '请先输入要优化的内容' }}</p>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showAiOptimizeModal = false">取消</button>
          <button class="confirm-btn" @click="optimizePostContent" :disabled="isOptimizing">
            {{ isOptimizing ? '优化中...' : '优化内容' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.community-container {
  max-width: 800px;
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

/* 发布卡片 */
.publish-card {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  margin-bottom: 2rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.header-icon {
  font-size: 1.2rem;
}

.card-header h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
  flex: 1;
}

.ai-badge {
  font-size: 0.7rem;
  background: linear-gradient(135deg, #f5f0ea 0%, #e8e0d5 100%);
  padding: 0.25rem 0.75rem;
  border-radius: 40px;
  color: #b45f2b;
}

/* 表单样式 */
.publish-form {
  padding: 1.5rem;
}

.title-input {
  width: 100%;
  padding: 0.85rem 1rem;
  border: 1px solid #e0d8d0;
  border-radius: 16px;
  font-size: 0.95rem;
  transition: all 0.2s ease;
}

.title-input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.content-textarea {
  width: 100%;
  padding: 0.85rem 1rem;
  border: 1px solid #e0d8d0;
  border-radius: 16px;
  font-size: 0.9rem;
  font-family: inherit;
  resize: vertical;
  transition: all 0.2s ease;
}

.content-textarea:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.form-group {
  margin-bottom: 1rem;
}

/* 图片上传 */
.image-upload-area {
  border: 1px dashed #e0d8d0;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s ease;
}

.image-upload-area:hover {
  border-color: #d9b382;
  background: #faf8f5;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  padding: 2rem;
  color: #aaa;
}

.upload-icon {
  font-size: 2rem;
}

.upload-hint {
  font-size: 0.7rem;
  color: #ccc;
}

.image-preview {
  position: relative;
}

.image-preview img {
  width: 100%;
  max-height: 200px;
  object-fit: cover;
}

.remove-image {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border: none;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  cursor: pointer;
  font-size: 0.8rem;
}

/* 按钮区域 */
.form-actions {
  display: flex;
  gap: 0.75rem;
  margin-top: 1rem;
}

.ai-btn {
  padding: 0.7rem 1.2rem;
  border-radius: 40px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
}

.ai-generate {
  background: #f5f0ea;
  color: #b45f2b;
}

.ai-generate:hover:not(:disabled) {
  background: #e8e0d5;
}

.ai-optimize {
  background: #f5f0ea;
  color: #888;
}

.ai-optimize:hover:not(:disabled) {
  background: #e8e0d5;
  color: #b45f2b;
}

.ai-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.submit-btn {
  flex: 1;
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

.submit-btn:hover:not(:disabled) {
  background: #9a4e22;
  transform: translateY(-1px);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 成功/错误消息 */
.success-message {
  margin-top: 1rem;
  padding: 0.75rem;
  background: #e8f5e9;
  border-radius: 12px;
  color: #2e7d32;
  font-size: 0.85rem;
  text-align: center;
}

.error-message {
  margin-top: 1rem;
  padding: 0.75rem;
  background: #ffebee;
  border-radius: 12px;
  color: #c62828;
  font-size: 0.85rem;
  text-align: center;
}

.error-tip {
  font-size: 0.75rem;
  color: #c62828;
  margin-top: 0.5rem;
}

/* 帖子列表 */
.posts-section {
  margin-top: 1rem;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 1rem;
}

.section-header h3 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c2416;
}

.post-count {
  font-size: 0.8rem;
  color: #aaa;
}

/* 帖子卡片 */
.post-card {
  background: white;
  border-radius: 24px;
  border: 1px solid #f0ebe4;
  padding: 1.5rem;
  margin-bottom: 1rem;
  transition: all 0.2s ease;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.05);
}

.post-header {
  margin-bottom: 1rem;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.author-avatar {
  font-size: 1.5rem;
}

.author-details {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 0.9rem;
  font-weight: 500;
  color: #2c2416;
}

.post-time {
  font-size: 0.7rem;
  color: #bbb;
}

.post-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 0.75rem 0;
}

.post-image {
  margin: 0.75rem 0;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
}

.post-image img {
  width: 100%;
  max-height: 300px;
  object-fit: cover;
}

.post-content {
  font-size: 0.9rem;
  line-height: 1.6;
  color: #666;
  margin-bottom: 1rem;
}

/* 操作按钮 */
.post-actions {
  display: flex;
  gap: 1.5rem;
  padding-top: 0.75rem;
  border-top: 1px solid #f0ebe4;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  background: none;
  border: none;
  font-size: 0.85rem;
  color: #999;
  cursor: pointer;
  padding: 0.3rem 0.6rem;
  border-radius: 40px;
  transition: all 0.2s ease;
}

.action-btn:hover {
  background: #faf8f5;
}

.action-btn.like.active {
  color: #e53935;
}

.action-btn.save.active {
  color: #ff9800;
}

/* 评论区 */
.comments-section {
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #f0ebe4;
}

.comments-header {
  font-size: 0.85rem;
  color: #888;
  margin-bottom: 0.75rem;
}

.comments-list {
  margin-bottom: 1rem;
}

.comment-item {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 0.5rem;
  padding: 0.6rem 0;
  border-bottom: 1px solid #f5f0ea;
  font-size: 0.85rem;
}

.comment-author {
  font-weight: 500;
  color: #b45f2b;
}

.comment-content {
  flex: 1;
  color: #555;
}

.comment-time {
  font-size: 0.65rem;
  color: #bbb;
}

.no-comments {
  text-align: center;
  padding: 1rem;
  color: #aaa;
  font-size: 0.8rem;
}

.comment-form {
  display: flex;
  gap: 0.75rem;
  margin-top: 0.75rem;
}

.comment-input {
  flex: 1;
  padding: 0.7rem;
  border: 1px solid #e0d8d0;
  border-radius: 20px;
  font-size: 0.85rem;
  font-family: inherit;
  resize: vertical;
}

.comment-input:focus {
  outline: none;
  border-color: #d9b382;
}

.submit-comment {
  padding: 0.7rem 1.2rem;
  background: #b45f2b;
  color: white;
  border: none;
  border-radius: 40px;
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.submit-comment:hover:not(:disabled) {
  background: #9a4e22;
}

.submit-comment:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 2rem;
  background: white;
  border-radius: 24px;
  border: 1px solid #f0ebe4;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f0ebe4;
  border-top-color: #d9b382;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 0.75rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-container {
  background: white;
  border-radius: 28px;
  width: 90%;
  max-width: 460px;
  overflow: hidden;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.2rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.modal-header h3 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.modal-close {
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #aaa;
}

.modal-body {
  padding: 1.5rem;
}

.config-group {
  margin-bottom: 1.2rem;
}

.config-group label {
  display: block;
  font-size: 0.8rem;
  color: #888;
  margin-bottom: 0.4rem;
}

.config-select {
  width: 100%;
  padding: 0.7rem;
  border: 1px solid #e0d8d0;
  border-radius: 12px;
  font-size: 0.9rem;
  background: white;
}

.content-preview {
  margin-top: 1rem;
}

.content-preview label {
  display: block;
  font-size: 0.8rem;
  color: #888;
  margin-bottom: 0.4rem;
}

.content-preview p {
  padding: 0.75rem;
  background: #faf8f5;
  border-radius: 12px;
  font-size: 0.85rem;
  color: #666;
  margin: 0;
  max-height: 120px;
  overflow-y: auto;
}

.modal-footer {
  display: flex;
  gap: 0.75rem;
  padding: 1rem 1.5rem 1.5rem;
}

.cancel-btn {
  flex: 1;
  padding: 0.6rem;
  background: #f5f0ea;
  border: none;
  border-radius: 40px;
  font-size: 0.85rem;
  cursor: pointer;
}

.confirm-btn {
  flex: 1;
  padding: 0.6rem;
  background: #b45f2b;
  color: white;
  border: none;
  border-radius: 40px;
  font-size: 0.85rem;
  cursor: pointer;
}

.confirm-btn:hover:not(:disabled) {
  background: #9a4e22;
}

/* 响应式 */
@media (max-width: 768px) {
  .community-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .publish-form {
    padding: 1rem;
  }

  .form-actions {
    flex-wrap: wrap;
  }

  .ai-btn {
    flex: 1;
    text-align: center;
  }

  .post-card {
    padding: 1rem;
  }

  .comment-item {
    flex-direction: column;
    gap: 0.2rem;
  }

  .comment-form {
    flex-direction: column;
  }

  .submit-comment {
    align-self: flex-end;
  }
}
</style>