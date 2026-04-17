<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { submitFeedback as apiSubmitFeedback, getFeedbackHistory, deleteFeedback } from '../api/travel';

const feedbackType = ref('suggestion'); // suggestion, complaint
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
  
  // 验证联系信息
  if (feedbackForm.value.contact) {
    const contact = feedbackForm.value.contact.trim();
    // 验证邮箱格式
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    // 验证电话格式（简单验证）
    const phoneRegex = /^1[3-9]\d{9}$/;
    
    if (emailRegex.test(contact)) {
      // 邮箱格式正确
    } else if (phoneRegex.test(contact)) {
      // 电话格式正确
    } else {
      validationError.value = '请输入正确的邮箱地址或手机号码';
      return false;
    }
  }
  
  // 验证内容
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
    // 重置表单
    setTimeout(() => {
      submitSuccess.value = false;
      feedbackForm.value = {
        name: '',
        contact: '',
        content: ''
      };
      // 重新加载历史记录
      loadFeedbackHistory();
    }, 3000);
  } catch (error) {
    console.error('提交反馈失败:', error);
    submitError.value = '提交反馈失败，请稍后重试';
  } finally {
    isSubmitting.value = false;
  }
};

// 加载历史反馈记录
const loadFeedbackHistory = async () => {
  try {
    const data = await getFeedbackHistory();
    console.log('获取到的历史反馈数据:', data);
    feedbackHistory.value = data;
  } catch (error) {
    console.error('加载历史反馈记录失败:', error);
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

// 过滤个人吐槽
const complaintHistory = computed(() => {
  return feedbackHistory.value.filter(item => item.type === 'complaint');
});

// 删除反馈记录
const deleteFeedbackRecord = async (id: number) => {
  console.log('删除反馈记录，ID:', id);
  if (confirm('确定要删除这条反馈记录吗？')) {
    try {
      console.log('开始调用删除API');
      await deleteFeedback(id);
      console.log('删除API调用成功');
      // 重新加载历史记录
      await loadFeedbackHistory();
      console.log('历史记录重新加载成功');
    } catch (error) {
      console.error('删除反馈记录失败:', error);
      alert('删除失败，请稍后重试');
    }
  }
};

// 页面加载时初始化
onMounted(() => {
  // 可以在这里加载历史记录
});
</script>

<template>
  <div class="feedback">
    <h2>用户反馈</h2>
    <p class="subtitle">您的反馈对我们很重要，帮助我们不断改进</p>
    
    <div class="feedback-form-section">
      <h3>反馈表单</h3>
      <form @submit.prevent="submitFeedback">
        <div class="form-group">
          <label>反馈类型：</label>
          <div class="radio-group">
            <label class="radio-item">
              <input type="radio" value="suggestion" v-model="feedbackType" />
              个人建议
            </label>
            <label class="radio-item">
              <input type="radio" value="complaint" v-model="feedbackType" />
              我要吐槽
            </label>
          </div>
        </div>
        
        <div class="form-group">
          <label for="name">姓名（可选）：</label>
          <input type="text" id="name" v-model="feedbackForm.name" placeholder="请输入您的姓名" />
        </div>
        
        <div class="form-group">
          <label for="contact">联系方式（可选）：</label>
          <input type="text" id="contact" v-model="feedbackForm.contact" placeholder="请输入您的电话或邮箱" />
          <p class="form-hint">请输入正确的邮箱地址（如：example@mail.com）或手机号码（如：13800138000）</p>
        </div>
        
        <div class="form-group">
          <label for="content">反馈内容（必填）：</label>
          <textarea 
            id="content" 
            v-model="feedbackForm.content" 
            placeholder="请详细描述您的反馈内容" 
            rows="5"
          ></textarea>
        </div>
        
        <div v-if="validationError" class="error-message validation-error">
          {{ validationError }}
        </div>
        
        <button 
          type="submit" 
          class="submit-btn" 
          :disabled="isSubmitting"
        >
          {{ isSubmitting ? '提交中...' : '提交反馈' }}
        </button>
      </form>
      
      <div v-if="submitSuccess" class="success-message">
        <p>感谢您的反馈，我们会认真处理！</p>
      </div>
      
      <div v-if="submitError" class="error-message">
        {{ submitError }}
      </div>
    </div>
    
    <!-- 历史反馈记录 -->
    <div class="feedback-history-section">
      <div class="history-header" @click="toggleHistory">
        <h3>历史反馈记录</h3>
        <span class="toggle-icon">{{ showHistory ? '▼' : '▶' }}</span>
      </div>
      
      <div v-if="showHistory" class="history-content">
        <div v-if="feedbackHistory.length === 0" class="empty-history">
          <p>暂无历史反馈记录</p>
        </div>
        <div v-else>
          <!-- 个人建议部分 -->
          <div v-if="suggestionHistory.length > 0" class="history-section">
            <h4 class="section-title">个人建议</h4>
            <div class="history-list">
              <div v-for="item in suggestionHistory" :key="item.id" class="history-item">
                <div class="history-item-header">
                  <span class="history-type" data-type="suggestion">个人建议</span>
                  <span class="history-date">{{ item.createdAt }}</span>
                  <button 
                    class="delete-btn" 
                    @click="deleteFeedbackRecord(item.id)"
                    title="删除记录"
                  >
                    删除
                  </button>
                </div>
                <div class="history-item-body">
                  <p class="history-name">{{ item.name }}</p>
                  <p class="history-contact">{{ item.contact }}</p>
                  <p class="history-content">{{ item.content }}</p>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 个人吐槽部分 -->
          <div v-if="complaintHistory.length > 0" class="history-section">
            <h4 class="section-title">我要吐槽</h4>
            <div class="history-list">
              <div v-for="item in complaintHistory" :key="item.id" class="history-item">
                <div class="history-item-header">
                  <span class="history-type" data-type="complaint">我要吐槽</span>
                  <span class="history-date">{{ item.createdAt }}</span>
                  <button 
                    class="delete-btn" 
                    @click="deleteFeedbackRecord(item.id)"
                    title="删除记录"
                  >
                    删除
                  </button>
                </div>
                <div class="history-item-body">
                  <p class="history-name">{{ item.name }}</p>
                  <p class="history-contact">{{ item.contact }}</p>
                  <p class="history-content">{{ item.content }}</p>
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
.feedback {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.feedback-form-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.feedback-form-section h3 {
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

.radio-group {
  display: flex;
  gap: 2rem;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
}

.submit-btn {
  margin-top: 1.5rem;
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

.error-message {
  margin-top: 1.5rem;
  padding: 1rem;
  background: #ffebee;
  border-radius: 4px;
  text-align: center;
  color: #c62828;
  font-weight: 600;
}

.form-hint {
  margin-top: 0.5rem;
  font-size: 0.875rem;
  color: #666;
}

.validation-error {
  margin-top: 1rem;
  margin-bottom: 1rem;
}

.feedback-form-section {
  margin-bottom: 2rem;
}

/* 历史反馈记录样式 */
.feedback-history-section {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
  background-color: #f8f5f0;
  cursor: pointer;
  transition: background-color 0.3s;
}

.history-header:hover {
  background-color: #f0e8d8;
}

.history-header h3 {
  margin: 0;
  color: #3d2914;
}

.toggle-icon {
  font-size: 0.8rem;
  color: #666;
  transition: transform 0.3s;
}

.history-content {
  padding: 2rem;
}

.history-section {
  margin-bottom: 2rem;
}

.history-section:last-child {
  margin-bottom: 0;
}

.section-title {
  margin: 0 0 1.5rem 0;
  color: #3d2914;
  font-size: 1.2rem;
  font-weight: 600;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #3d2914;
}

.empty-history {
  text-align: center;
  padding: 3rem 0;
  color: #999;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.history-item {
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 1.5rem;
  transition: box-shadow 0.3s;
}

.history-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.history-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  padding-bottom: 0.5rem;
  border-bottom: 1px solid #eee;
  gap: 1rem;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .history-item-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
  
  .delete-btn {
    align-self: flex-end;
  }
}

.history-type {
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 500;
}

.history-type[data-type="suggestion"] {
  background-color: #e3f2fd;
  color: #1976d2;
}

.history-type[data-type="complaint"] {
  background-color: #ffebee;
  color: #c62828;
}

.history-date {
  font-size: 0.85rem;
  color: #666;
}

.delete-btn {
  background-color: #dc3545;
  color: white;
  border: none;
  padding: 0.3rem 0.6rem;
  border-radius: 4px;
  font-size: 0.8rem;
  cursor: pointer;
  transition: background-color 0.3s;
}

.delete-btn:hover {
  background-color: #c82333;
}

.delete-btn:active {
  background-color: #a71e2e;
}

.history-item-body {
  font-size: 0.95rem;
}

.history-name {
  font-weight: 500;
  margin-bottom: 0.3rem;
  color: #333;
}

.history-contact {
  color: #666;
  margin-bottom: 0.8rem;
  font-size: 0.85rem;
}

.history-content {
  color: #333;
  line-height: 1.4;
  margin: 0;
}

@media (max-width: 768px) {
  .feedback {
    padding: 1rem;
  }
  
  .feedback-form-section,
  .history-content {
    padding: 1.5rem;
  }
  
  .history-header {
    padding: 1.2rem 1.5rem;
  }
  
  .radio-group {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .history-item-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}

@media (max-width: 768px) {
  .radio-group {
    flex-direction: column;
    gap: 0.75rem;
  }
}

.optional {
  font-size: 0.8rem;
  color: #999;
  font-weight: normal;
}
</style>