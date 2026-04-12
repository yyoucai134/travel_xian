<script setup lang="ts">
import { ref } from 'vue';

const feedbackType = ref('suggestion'); // suggestion, complaint
const feedbackForm = ref({
  name: '',
  contact: '',
  content: ''
});

const isSubmitting = ref(false);
const submitSuccess = ref(false);

const submitFeedback = () => {
  isSubmitting.value = true;
  // 模拟提交过程
  setTimeout(() => {
    isSubmitting.value = false;
    submitSuccess.value = true;
    // 重置表单
    setTimeout(() => {
      submitSuccess.value = false;
      feedbackForm.value = {
        name: '',
        contact: '',
        content: ''
      };
    }, 3000);
  }, 1500);
};
</script>

<template>
  <div class="feedback">
    <h2>用户反馈</h2>
    <p class="subtitle">您的反馈对我们很重要，帮助我们不断改进</p>
    
    <div class="hotline-section">
      <h3>客服热线</h3>
      <div class="hotline-info">
        <p>如有紧急问题，请直接拨打客服热线：</p>
        <p class="hotline-number">400-123-4567</p>
        <p>服务时间：周一至周日 9:00-18:00</p>
      </div>
    </div>
    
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
          <label for="name">姓名：</label>
          <input type="text" id="name" v-model="feedbackForm.name" placeholder="请输入您的姓名" />
        </div>
        
        <div class="form-group">
          <label for="contact">联系方式：</label>
          <input type="text" id="contact" v-model="feedbackForm.contact" placeholder="请输入您的电话或邮箱" />
        </div>
        
        <div class="form-group">
          <label for="content">反馈内容：</label>
          <textarea 
            id="content" 
            v-model="feedbackForm.content" 
            placeholder="请详细描述您的反馈内容" 
            rows="5"
          ></textarea>
        </div>
        
        <button 
          type="submit" 
          class="submit-btn" 
          :disabled="isSubmitting || !feedbackForm.content"
        >
          {{ isSubmitting ? '提交中...' : '提交反馈' }}
        </button>
      </form>
      
      <div v-if="submitSuccess" class="success-message">
        <p>感谢您的反馈，我们会认真处理！</p>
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

.hotline-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
  text-align: center;
}

.hotline-section h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1rem;
}

.hotline-info p {
  margin: 0.5rem 0;
  color: #666;
}

.hotline-number {
  font-size: 1.5rem;
  font-weight: 700;
  color: #3d2914;
  margin: 1rem 0;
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

@media (max-width: 768px) {
  .radio-group {
    flex-direction: column;
    gap: 0.75rem;
  }
}
</style>