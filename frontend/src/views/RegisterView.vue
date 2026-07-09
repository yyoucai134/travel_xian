<!-- RegisterView.vue - 优化后 -->
<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { register } from '../api/travel';

const router = useRouter();
const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  email: ''
});
const isSubmitting = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

// 表单验证
const validateForm = () => {
  if (!registerForm.value.username) {
    errorMessage.value = '请输入用户名';
    return false;
  }
  if (registerForm.value.username.length < 2) {
    errorMessage.value = '用户名至少2个字符';
    return false;
  }
  if (!registerForm.value.email) {
    errorMessage.value = '请输入邮箱';
    return false;
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(registerForm.value.email)) {
    errorMessage.value = '请输入正确的邮箱格式';
    return false;
  }
  if (!registerForm.value.password) {
    errorMessage.value = '请输入密码';
    return false;
  }
  if (registerForm.value.password.length < 6) {
    errorMessage.value = '密码至少6个字符';
    return false;
  }
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致';
    return false;
  }
  return true;
};

const submitRegister = async (e: Event) => {
  e.preventDefault();

  if (!validateForm()) return;

  isSubmitting.value = true;
  errorMessage.value = '';
  successMessage.value = '';

  try {
    const response = await register(
        registerForm.value.username,
        registerForm.value.password,
        registerForm.value.email
    );

    successMessage.value = '注册成功！正在跳转到登录页面...';

    setTimeout(() => {
      router.push('/login');
    }, 3000);
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || '注册失败，请稍后重试';
  } finally {
    isSubmitting.value = false;
  }
};

const goToLogin = () => {
  router.push('/login');
};
</script>

<template>
  <div class="register-container">
    <!-- 左侧品牌区域 -->
    <div class="register-left">
      <div class="brand-content">
        <div class="brand-icon">🏯</div>
        <h1>古都智旅</h1>
        <p class="brand-subtitle">智慧旅游 · 畅游长安</p>

        <div class="feature-list">
          <div class="feature-item">
            <div class="feature-icon">🤖</div>
            <div class="feature-text">
              <h4>AI智能规划</h4>
              <p>个性化行程推荐</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">📊</div>
            <div class="feature-text">
              <h4>实时人流</h4>
              <p>避开高峰拥堵</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🎟️</div>
            <div class="feature-text">
              <h4>一键购票</h4>
              <p>快速预约景区</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">💬</div>
            <div class="feature-text">
              <h4>社区分享</h4>
              <p>记录旅行足迹</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧注册表单区域 -->
    <div class="register-right">
      <div class="register-card">
        <div class="register-header">
          <h2>创建账户</h2>
          <p>加入古都智旅，开启智慧旅行</p>
        </div>

        <form @submit="submitRegister" class="register-form">
          <div class="form-group">
            <div class="input-wrapper">
              <span class="input-icon">👤</span>
              <input
                  type="text"
                  v-model="registerForm.username"
                  placeholder="用户名"
                  :disabled="isSubmitting"
                  autocomplete="username"
              />
            </div>
          </div>

          <div class="form-group">
            <div class="input-wrapper">
              <span class="input-icon">📧</span>
              <input
                  type="email"
                  v-model="registerForm.email"
                  placeholder="邮箱"
                  :disabled="isSubmitting"
                  autocomplete="email"
              />
            </div>
          </div>

          <div class="form-group">
            <div class="input-wrapper">
              <span class="input-icon">🔒</span>
              <input
                  type="password"
                  v-model="registerForm.password"
                  placeholder="密码（至少6位）"
                  :disabled="isSubmitting"
                  autocomplete="new-password"
              />
            </div>
          </div>

          <div class="form-group">
            <div class="input-wrapper">
              <span class="input-icon">✓</span>
              <input
                  type="password"
                  v-model="registerForm.confirmPassword"
                  placeholder="确认密码"
                  :disabled="isSubmitting"
                  autocomplete="new-password"
              />
            </div>
          </div>

          <div v-if="errorMessage" class="error-message">
            <span>⚠️</span> {{ errorMessage }}
          </div>

          <div v-if="successMessage" class="success-message">
            <span>✓</span> {{ successMessage }}
          </div>

          <button type="submit" class="register-btn" :disabled="isSubmitting">
            {{ isSubmitting ? '注册中...' : '注册' }}
          </button>

          <div class="login-prompt">
            已有账户？<a href="#" @click.prevent="goToLogin">立即登录</a>
          </div>
        </form>

        <!-- 其他注册方式 -->
        <div class="other-register">
          <div class="divider">
            <span>其他注册方式</span>
          </div>
          <div class="social-icons">
            <button class="social-btn" title="微信注册">
              <span>💬</span>
            </button>
            <button class="social-btn" title="手机号注册">
              <span>📱</span>
            </button>
            <button class="social-btn" title="邮箱注册">
              <span>📧</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-container {
  display: flex;
  min-height: calc(100vh - 120px);
  background: #faf8f5;
  border-radius: 32px;
  overflow: hidden;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.05);
}

/* 左侧品牌区域 */
.register-left {
  flex: 1.2;
  background: linear-gradient(135deg, #2c2416 0%, #4a3a28 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.register-left::before {
  content: '';
  position: absolute;
  top: -30%;
  right: -30%;
  width: 80%;
  height: 80%;
  background: radial-gradient(circle, rgba(217, 179, 130, 0.1) 0%, transparent 70%);
  border-radius: 50%;
}

.register-left::after {
  content: '';
  position: absolute;
  bottom: -20%;
  left: -20%;
  width: 60%;
  height: 60%;
  background: radial-gradient(circle, rgba(217, 179, 130, 0.08) 0%, transparent 70%);
  border-radius: 50%;
}

.brand-content {
  position: relative;
  z-index: 1;
  color: white;
  text-align: center;
  max-width: 400px;
}

.brand-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.2));
}

.brand-content h1 {
  font-size: 2.2rem;
  font-weight: 700;
  margin-bottom: 0.5rem;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #fff 0%, #d9b382 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.brand-subtitle {
  font-size: 0.9rem;
  opacity: 0.7;
  margin-bottom: 2.5rem;
}

.feature-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.2rem;
  text-align: left;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
  padding: 0.8rem;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  backdrop-filter: blur(4px);
  transition: all 0.2s ease;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.12);
  transform: translateX(4px);
}

.feature-icon {
  font-size: 1.8rem;
  flex-shrink: 0;
}

.feature-text h4 {
  font-size: 0.85rem;
  font-weight: 600;
  margin: 0 0 0.2rem 0;
}

.feature-text p {
  font-size: 0.7rem;
  opacity: 0.7;
  margin: 0;
}

/* 右侧注册区域 */
.register-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background: white;
}

.register-card {
  width: 100%;
  max-width: 400px;
}

.register-header {
  text-align: center;
  margin-bottom: 2rem;
}

.register-header h2 {
  font-size: 1.6rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
}

.register-header p {
  color: #888;
  font-size: 0.85rem;
}

/* 表单样式 */
.register-form {
  margin-bottom: 1.5rem;
}

.form-group {
  margin-bottom: 1rem;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 1rem;
  font-size: 1rem;
  color: #bbb;
  pointer-events: none;
}

.input-wrapper input {
  width: 100%;
  padding: 0.9rem 1rem 0.9rem 2.8rem;
  border: 1px solid #e0d8d0;
  border-radius: 60px;
  font-size: 0.9rem;
  transition: all 0.2s ease;
  background: #ffffff;
}

.input-wrapper input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.input-wrapper input:disabled {
  background: #faf8f5;
  cursor: not-allowed;
}

/* 消息样式 */
.error-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  padding: 0.75rem 1rem;
  background: #ffebee;
  border-radius: 16px;
  color: #c62828;
  font-size: 0.8rem;
}

.success-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  padding: 0.75rem 1rem;
  background: #e8f5e9;
  border-radius: 16px;
  color: #2e7d32;
  font-size: 0.8rem;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  padding: 0.9rem;
  background: #b45f2b;
  color: white;
  border: none;
  border-radius: 60px;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}

.register-btn:hover:not(:disabled) {
  background: #9a4e22;
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(180, 95, 43, 0.25);
}

.register-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
}

/* 登录提示 */
.login-prompt {
  text-align: center;
  margin-top: 1.2rem;
  font-size: 0.85rem;
  color: #888;
}

.login-prompt a {
  color: #b45f2b;
  text-decoration: none;
  font-weight: 500;
  margin-left: 0.25rem;
}

.login-prompt a:hover {
  text-decoration: underline;
}

/* 其他注册方式 */
.other-register {
  margin-top: 1.5rem;
}

.divider {
  position: relative;
  text-align: center;
  margin-bottom: 1.2rem;
}

.divider::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: #e0d8d0;
}

.divider span {
  position: relative;
  background: white;
  padding: 0 1rem;
  font-size: 0.7rem;
  color: #bbb;
}

.social-icons {
  display: flex;
  justify-content: center;
  gap: 1rem;
}

.social-btn {
  width: 44px;
  height: 44px;
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  border-radius: 50%;
  font-size: 1.2rem;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.social-btn:hover {
  background: #f5f0ea;
  border-color: #d9b382;
  transform: translateY(-2px);
}

/* 响应式 */
@media (max-width: 900px) {
  .register-container {
    flex-direction: column;
    min-height: auto;
    border-radius: 28px;
  }

  .register-left {
    padding: 2rem;
  }

  .brand-content {
    max-width: 100%;
  }

  .brand-icon {
    font-size: 3rem;
  }

  .brand-content h1 {
    font-size: 1.8rem;
  }

  .feature-list {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.8rem;
  }

  .feature-item {
    padding: 0.6rem;
  }

  .feature-icon {
    font-size: 1.5rem;
  }

  .register-right {
    padding: 2rem 1.5rem;
  }

  .register-header h2 {
    font-size: 1.4rem;
  }
}

@media (max-width: 480px) {
  .register-container {
    border-radius: 24px;
  }

  .register-left {
    padding: 1.5rem;
  }

  .brand-icon {
    font-size: 2.5rem;
  }

  .brand-content h1 {
    font-size: 1.5rem;
  }

  .feature-list {
    gap: 0.6rem;
  }

  .feature-item {
    padding: 0.5rem;
  }

  .feature-icon {
    font-size: 1.2rem;
  }

  .feature-text h4 {
    font-size: 0.75rem;
  }

  .feature-text p {
    font-size: 0.65rem;
  }

  .register-right {
    padding: 1.5rem 1rem;
  }

  .register-card {
    max-width: 100%;
  }

  .input-wrapper input {
    padding: 0.8rem 1rem 0.8rem 2.5rem;
  }

  .social-btn {
    width: 38px;
    height: 38px;
    font-size: 1rem;
  }
}
</style>