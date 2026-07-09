<!-- LoginView.vue - 优化后 -->
<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/travel';

const router = useRouter();
const loginForm = ref({
  username: '',
  password: '',
  remember: false
});
const isSubmitting = ref(false);
const errorMessage = ref('');

const submitLogin = async (e: Event) => {
  e.preventDefault();

  if (!loginForm.value.username || !loginForm.value.password) {
    errorMessage.value = '请输入用户名和密码';
    return;
  }

  isSubmitting.value = true;
  errorMessage.value = '';

  try {
    const response = await login(loginForm.value.username, loginForm.value.password);

    localStorage.setItem('token', response.data.token);
    localStorage.setItem('username', response.data.user.username);

    router.push('/');
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || '登录失败，请检查用户名和密码';
  } finally {
    isSubmitting.value = false;
  }
};

const goToRegister = () => {
  router.push('/register');
};
</script>

<template>
  <div class="login-container">
    <!-- 左侧品牌区域 -->
    <div class="login-left">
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

    <!-- 右侧登录表单区域 -->
    <div class="login-right">
      <div class="login-card">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>请登录您的账号</p>
        </div>

        <form @submit="submitLogin" class="login-form">
          <div class="form-group">
            <div class="input-wrapper">
              <span class="input-icon">👤</span>
              <input
                  type="text"
                  v-model="loginForm.username"
                  placeholder="用户名"
                  :disabled="isSubmitting"
                  autocomplete="username"
              />
            </div>
          </div>

          <div class="form-group">
            <div class="input-wrapper">
              <span class="input-icon">🔒</span>
              <input
                  type="password"
                  v-model="loginForm.password"
                  placeholder="密码"
                  :disabled="isSubmitting"
                  autocomplete="current-password"
              />
            </div>
          </div>

          <div class="form-options">
            <label class="checkbox-label">
              <input type="checkbox" v-model="loginForm.remember" :disabled="isSubmitting" />
              <span>记住密码</span>
            </label>
            <a href="#" class="forgot-link">忘记密码？</a>
          </div>

          <div v-if="errorMessage" class="error-message">
            <span>⚠️</span> {{ errorMessage }}
          </div>

          <button type="submit" class="login-btn" :disabled="isSubmitting">
            {{ isSubmitting ? '登录中...' : '登录' }}
          </button>

          <div class="register-prompt">
            还没有账号？<a href="#" @click.prevent="goToRegister">立即注册</a>
          </div>
        </form>

        <!-- 其他登录方式 -->
        <div class="other-login">
          <div class="divider">
            <span>其他登录方式</span>
          </div>
          <div class="social-icons">
            <button class="social-btn" title="微信登录">
              <span>💬</span>
            </button>
            <button class="social-btn" title="手机号登录">
              <span>📱</span>
            </button>
            <button class="social-btn" title="邮箱登录">
              <span>📧</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  min-height: calc(100vh - 120px);
  background: #faf8f5;
  border-radius: 32px;
  overflow: hidden;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.05);
}

/* 左侧品牌区域 */
.login-left {
  flex: 1.2;
  background: linear-gradient(135deg, #2c2416 0%, #4a3a28 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
}

.login-left::before {
  content: '';
  position: absolute;
  top: -30%;
  right: -30%;
  width: 80%;
  height: 80%;
  background: radial-gradient(circle, rgba(217, 179, 130, 0.1) 0%, transparent 70%);
  border-radius: 50%;
}

.login-left::after {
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

/* 右侧登录区域 */
.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  background: white;
}

.login-card {
  width: 100%;
  max-width: 400px;
}

.login-header {
  text-align: center;
  margin-bottom: 2rem;
}

.login-header h2 {
  font-size: 1.6rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
}

.login-header p {
  color: #888;
  font-size: 0.85rem;
}

/* 表单样式 */
.login-form {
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

/* 表单选项 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 1rem 0 1.5rem;
  font-size: 0.8rem;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #888;
  cursor: pointer;
}

.checkbox-label input {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: #b45f2b;
}

.forgot-link {
  color: #b45f2b;
  text-decoration: none;
  transition: color 0.2s;
}

.forgot-link:hover {
  color: #9a4e22;
  text-decoration: underline;
}

/* 错误消息 */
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

/* 登录按钮 */
.login-btn {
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

.login-btn:hover:not(:disabled) {
  background: #9a4e22;
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(180, 95, 43, 0.25);
}

.login-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
}

/* 注册提示 */
.register-prompt {
  text-align: center;
  margin-top: 1.2rem;
  font-size: 0.85rem;
  color: #888;
}

.register-prompt a {
  color: #b45f2b;
  text-decoration: none;
  font-weight: 500;
  margin-left: 0.25rem;
}

.register-prompt a:hover {
  text-decoration: underline;
}

/* 其他登录方式 */
.other-login {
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
  .login-container {
    flex-direction: column;
    min-height: auto;
    border-radius: 28px;
  }

  .login-left {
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

  .login-right {
    padding: 2rem 1.5rem;
  }

  .login-header h2 {
    font-size: 1.4rem;
  }
}

@media (max-width: 480px) {
  .login-container {
    border-radius: 24px;
  }

  .login-left {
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

  .login-right {
    padding: 1.5rem 1rem;
  }

  .login-card {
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