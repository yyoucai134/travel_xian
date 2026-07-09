<!-- FeedbackView.vue - 优化后 -->
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { submitFeedback as apiSubmitFeedback, getFeedbackHistory, deleteFeedback } from '../api/travel';

const feedbackType = ref('suggestion');
const feedbackForm = ref({
  name: '',
  contact: '',
  content: ''
});

const isSubmitting = ref(false);
const submitSuccess = ref(false);
const submitError = ref('');
const validationError = ref('');
const feedbackHistory = ref<any[]>([]);
const showHistory = ref(false);

// 验证表单
const validateForm = () => {
  validationError.value = '';

  if (feedbackForm.value.contact) {
    const contact = feedbackForm.value.contact.trim();
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const phoneRegex = /^1[3-9]\d{9}$/;

    if (!emailRegex.test(contact) && !phoneRegex.test(contact)) {
      validationError.value = '请输入正确的邮箱地址或手机号码';
      return false;
    }
  }

  if (!feedbackForm.value.content || feedbackForm.value.content.trim() === '') {
    validationError.value = '请输入反馈内容';
    return false;
  }

  return true;
};

// 提交反馈
const submitFeedback = async () => {
  if (!validateForm()) return;

  isSubmitting.value = true;
  submitError.value = '';

  try {
    await apiSubmitFeedback({
      type: feedbackType.value,
      name: feedbackForm.value.name,
      contact: feedbackForm.value.contact,
      content: feedbackForm.value.content
    });

    submitSuccess.value = true;
    setTimeout(() => {
      submitSuccess.value = false;
      feedbackForm.value = {
        name: '',
        contact: '',
        content: ''
      };
      loadFeedbackHistory();
    }, 3000);
  } catch (error) {
    submitError.value = '提交反馈失败，请稍后重试';
  } finally {
    isSubmitting.value = false;
  }
};

// 加载历史反馈记录
const loadFeedbackHistory = async () => {
  try {
    const data = await getFeedbackHistory();
    feedbackHistory.value = data;
  } catch (error) {
    feedbackHistory.value = [];
  }
};

// 切换历史记录显示
const toggleHistory = () => {
  showHistory.value = !showHistory.value;
  if (showHistory.value) {
    loadFeedbackHistory();
  }
};

// 过滤个人建议
const suggestionHistory = computed(() => {
  return feedbackHistory.value.filter(item => item.type === 'suggestion');
});

// 过滤吐槽
const complaintHistory = computed(() => {
  return feedbackHistory.value.filter(item => item.type === 'complaint');
});

// 删除反馈记录
const deleteFeedbackRecord = async (id: number) => {
  if (confirm('确定要删除这条反馈记录吗？')) {
    try {
      await deleteFeedback(id);
      await loadFeedbackHistory();
    } catch (error) {
      alert('删除失败，请稍后重试');
    }
  }
};

onMounted(() => {});
</script>

<template>
  <div class="feedback-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>用户反馈</h1>
      <p>您的反馈对我们很重要，帮助我们不断改进</p>
    </div>

    <div class="feedback-grid">
      <!-- 反馈表单卡片 -->
      <div class="form-card">
        <div class="card-header">
          <span class="header-icon">📝</span>
          <h3>反馈表单</h3>
          <span class="required-badge">必填项已标注</span>
        </div>

        <form @submit.prevent="submitFeedback" class="feedback-form">
          <!-- 反馈类型 -->
          <div class="form-group">
            <label class="form-label">反馈类型 <span class="required">*</span></label>
            <div class="type-selector">
              <button
                  type="button"
                  :class="['type-option', { active: feedbackType === 'suggestion' }]"
                  @click="feedbackType = 'suggestion'"
              >
                <span class="type-icon">💡</span>
                <span>个人建议</span>
              </button>
              <button
                  type="button"
                  :class="['type-option', { active: feedbackType === 'complaint' }]"
                  @click="feedbackType = 'complaint'"
              >
                <span class="type-icon">😤</span>
                <span>我要吐槽</span>
              </button>
            </div>
          </div>

          <!-- 姓名 -->
          <div class="form-group">
            <label class="form-label">姓名</label>
            <div class="input-wrapper">
              <span class="input-icon">👤</span>
              <input
                  type="text"
                  v-model="feedbackForm.name"
                  placeholder="请输入您的姓名（可选）"
                  class="form-input"
              />
            </div>
          </div>

          <!-- 联系方式 -->
          <div class="form-group">
            <label class="form-label">联系方式</label>
            <div class="input-wrapper">
              <span class="input-icon">📞</span>
              <input
                  type="text"
                  v-model="feedbackForm.contact"
                  placeholder="电话或邮箱（可选）"
                  class="form-input"
              />
            </div>
            <p class="form-hint">支持手机号（11位）或邮箱格式</p>
          </div>

          <!-- 反馈内容 -->
          <div class="form-group">
            <label class="form-label">反馈内容 <span class="required">*</span></label>
            <div class="textarea-wrapper">
              <span class="textarea-icon">💬</span>
              <textarea
                  v-model="feedbackForm.content"
                  placeholder="请详细描述您的反馈内容..."
                  rows="5"
                  class="form-textarea"
              ></textarea>
            </div>
          </div>

          <!-- 验证错误 -->
          <div v-if="validationError" class="error-tip">
            <span>⚠️</span> {{ validationError }}
          </div>

          <!-- 提交按钮 -->
          <button
              type="submit"
              class="submit-btn"
              :disabled="isSubmitting"
          >
            <span>✈️</span>
            {{ isSubmitting ? '提交中...' : '提交反馈' }}
          </button>

          <!-- 成功消息 -->
          <div v-if="submitSuccess" class="success-message">
            <span>✓</span> 感谢您的反馈，我们会认真处理！
          </div>

          <!-- 错误消息 -->
          <div v-if="submitError" class="error-message">
            <span>⚠️</span> {{ submitError }}
          </div>
        </form>
      </div>

      <!-- 历史反馈记录卡片 -->
      <div class="history-card">
        <div class="card-header clickable" @click="toggleHistory">
          <div class="header-left">
            <span class="header-icon">📋</span>
            <h3>历史反馈记录</h3>
            <span class="record-count" v-if="feedbackHistory.length > 0">
              {{ feedbackHistory.length }}条
            </span>
          </div>
          <span class="toggle-icon">{{ showHistory ? '▼' : '▶' }}</span>
        </div>

        <div v-if="showHistory" class="history-content">
          <div v-if="feedbackHistory.length === 0" class="empty-history">
            <div class="empty-icon">📭</div>
            <p>暂无历史反馈记录</p>
            <p class="empty-hint">提交第一条反馈吧~</p>
          </div>

          <div v-else>
            <!-- 个人建议部分 -->
            <div v-if="suggestionHistory.length > 0" class="history-section">
              <div class="section-header">
                <span class="section-icon">💡</span>
                <h4>个人建议</h4>
              </div>
              <div class="history-list">
                <div v-for="item in suggestionHistory" :key="item.id" class="history-item">
                  <div class="history-header">
                    <div class="history-meta">
                      <span class="history-date">{{ item.createdAt }}</span>
                    </div>
                    <button class="delete-btn" @click="deleteFeedbackRecord(item.id)" title="删除">
                      🗑️
                    </button>
                  </div>
                  <div class="history-body">
                    <p v-if="item.name" class="history-name">{{ item.name }}</p>
                    <p v-if="item.contact" class="history-contact">{{ item.contact }}</p>
                    <p class="history-content">{{ item.content }}</p>
                  </div>
                </div>
              </div>
            </div>

            <!-- 吐槽部分 -->
            <div v-if="complaintHistory.length > 0" class="history-section">
              <div class="section-header">
                <span class="section-icon">😤</span>
                <h4>我要吐槽</h4>
              </div>
              <div class="history-list">
                <div v-for="item in complaintHistory" :key="item.id" class="history-item">
                  <div class="history-header">
                    <div class="history-meta">
                      <span class="history-date">{{ item.createdAt }}</span>
                    </div>
                    <button class="delete-btn" @click="deleteFeedbackRecord(item.id)" title="删除">
                      🗑️
                    </button>
                  </div>
                  <div class="history-body">
                    <p v-if="item.name" class="history-name">{{ item.name }}</p>
                    <p v-if="item.contact" class="history-contact">{{ item.contact }}</p>
                    <p class="history-content">{{ item.content }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.feedback-container {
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

/* 双栏布局 */
.feedback-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

/* 卡片通用样式 */
.form-card, .history-card {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  transition: box-shadow 0.3s ease;
}

.form-card:hover, .history-card:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.card-header.clickable {
  cursor: pointer;
}

.card-header.clickable:hover {
  background: #f5f0ea;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.header-icon {
  font-size: 1.2rem;
}

.card-header h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.required-badge {
  font-size: 0.65rem;
  color: #b45f2b;
  background: rgba(217, 179, 130, 0.15);
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
}

.record-count {
  font-size: 0.7rem;
  color: #d9b382;
  background: rgba(217, 179, 130, 0.1);
  padding: 0.15rem 0.5rem;
  border-radius: 40px;
}

.toggle-icon {
  font-size: 0.7rem;
  color: #aaa;
  transition: transform 0.2s;
}

/* 表单样式 */
.feedback-form {
  padding: 1.5rem;
}

.form-group {
  margin-bottom: 1.25rem;
}

.form-label {
  display: block;
  font-size: 0.85rem;
  font-weight: 500;
  color: #4a4a4a;
  margin-bottom: 0.5rem;
}

.required {
  color: #e53e3e;
}

/* 类型选择器 */
.type-selector {
  display: flex;
  gap: 0.75rem;
}

.type-option {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.7rem;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.85rem;
  color: #888;
  cursor: pointer;
  transition: all 0.2s ease;
}

.type-option:hover {
  border-color: #d9b382;
  color: #b45f2b;
}

.type-option.active {
  background: #b45f2b;
  border-color: #b45f2b;
  color: white;
}

.type-icon {
  font-size: 1rem;
}

/* 输入框 */
.input-wrapper, .textarea-wrapper {
  position: relative;
}

.input-icon, .textarea-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  font-size: 0.9rem;
  color: #bbb;
}

.textarea-icon {
  top: 1rem;
  transform: none;
}

.form-input {
  width: 100%;
  padding: 0.8rem 1rem 0.8rem 2.5rem;
  border: 1px solid #e0d8d0;
  border-radius: 16px;
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.form-input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.form-textarea {
  width: 100%;
  padding: 0.8rem 1rem 0.8rem 2.5rem;
  border: 1px solid #e0d8d0;
  border-radius: 16px;
  font-size: 0.9rem;
  font-family: inherit;
  resize: vertical;
  transition: all 0.2s ease;
}

.form-textarea:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.form-hint {
  margin-top: 0.4rem;
  font-size: 0.7rem;
  color: #bbb;
}

/* 按钮 */
.submit-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.8rem;
  background: #b45f2b;
  color: white;
  border: none;
  border-radius: 60px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-top: 0.5rem;
}

.submit-btn:hover:not(:disabled) {
  background: #9a4e22;
  transform: translateY(-1px);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 消息提示 */
.success-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 1rem;
  padding: 0.75rem;
  background: #e8f5e9;
  border-radius: 16px;
  color: #2e7d32;
  font-size: 0.85rem;
}

.error-message, .error-tip {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 1rem;
  padding: 0.75rem;
  background: #ffebee;
  border-radius: 16px;
  color: #c62828;
  font-size: 0.85rem;
}

.error-tip {
  margin-top: 0;
  margin-bottom: 0.5rem;
}

/* 历史记录内容 */
.history-content {
  padding: 1.5rem;
  max-height: 500px;
  overflow-y: auto;
}

.empty-history {
  text-align: center;
  padding: 2rem;
}

.empty-icon {
  font-size: 2.5rem;
  margin-bottom: 0.5rem;
}

.empty-history p {
  color: #999;
  font-size: 0.85rem;
  margin: 0.25rem 0;
}

.empty-hint {
  font-size: 0.75rem;
  color: #bbb;
}

.history-section {
  margin-bottom: 1.5rem;
}

.history-section:last-child {
  margin-bottom: 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #f0ebe4;
}

.section-icon {
  font-size: 1rem;
}

.section-header h4 {
  font-size: 0.9rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.history-item {
  background: #faf8f5;
  border-radius: 20px;
  padding: 1rem;
  transition: all 0.2s ease;
}

.history-item:hover {
  background: #f5f0ea;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0.75rem;
}

.history-meta {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.history-date {
  font-size: 0.7rem;
  color: #bbb;
}

.delete-btn {
  background: none;
  border: none;
  font-size: 0.9rem;
  cursor: pointer;
  opacity: 0.5;
  transition: opacity 0.2s ease;
}

.delete-btn:hover {
  opacity: 1;
}

.history-body {
  word-break: break-word;
}

.history-name {
  font-size: 0.85rem;
  font-weight: 500;
  color: #b45f2b;
  margin: 0 0 0.25rem 0;
}

.history-contact {
  font-size: 0.7rem;
  color: #aaa;
  margin: 0 0 0.5rem 0;
}

.history-content {
  font-size: 0.85rem;
  color: #666;
  line-height: 1.5;
  margin: 0;
}

/* 滚动条 */
.history-content::-webkit-scrollbar {
  width: 5px;
}

.history-content::-webkit-scrollbar-track {
  background: #f0ebe4;
  border-radius: 10px;
}

.history-content::-webkit-scrollbar-thumb {
  background: #d9b382;
  border-radius: 10px;
}

/* 响应式 */
@media (max-width: 800px) {
  .feedback-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
}

@media (max-width: 768px) {
  .feedback-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .feedback-form {
    padding: 1rem;
  }

  .history-content {
    padding: 1rem;
  }

  .type-selector {
    flex-direction: column;
  }

  .type-option {
    padding: 0.6rem;
  }

  .card-header {
    padding: 0.8rem 1rem;
  }
}
</style>
