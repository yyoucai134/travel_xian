<!-- HotlineView.vue - 优化后 -->
<script setup lang="ts">
// 客服热线页面
</script>

<template>
  <div class="hotline-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>客服热线</h1>
      <p>如有紧急问题，请直接拨打客服热线</p>
    </div>

    <!-- 主要联系方式卡片 -->
    <div class="contact-grid">
      <div class="hotline-card">
        <div class="card-icon">📞</div>
        <h3>24h客服热线</h3>
        <div class="hotline-number">
          <a href="tel:400-123-4567">400-123-4567</a>
        </div>
        <div class="service-info">
          <span class="service-badge">人工服务</span>
          <span class="service-time">周一至周日 9:00-18:00</span>
        </div>
        <p class="service-note">紧急情况请直接拨打，我们将尽快为您处理</p>
      </div>

      <div class="hotline-card">
        <div class="card-icon">🤖</div>
        <h3>智能客服</h3>
        <div class="online-service">
          <span class="online-icon">💬</span>
          <span>点击右下角图标开启对话</span>
        </div>
        <div class="service-info">
          <span class="service-badge ai">AI助手</span>
          <span class="service-time">7×24h 在线</span>
        </div>
        <p class="service-note">智能客服可解答常见问题，随时为您服务</p>
      </div>
    </div>


    <!-- 温馨提示 -->
    <div class="notice-card">
      <div class="notice-icon">💡</div>
      <div class="notice-content">
        <h4>温馨提示</h4>
        <ul>
          <li>客服热线高峰时段可能繁忙，建议错峰拨打</li>
          <li>非工作时间可通过在线客服，我们会在24小时内回复</li>
          <li>紧急情况请拨打当地旅游投诉热线：12301</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hotline-container {
  max-width: 900px;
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

/* 联系方式网格 */
.contact-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
  margin-bottom: 2rem;
}

/* 热线卡片 */
.hotline-card {
  background: white;
  border-radius: 28px;
  padding: 2rem 1.5rem;
  text-align: center;
  border: 1px solid #f0ebe4;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
  transition: all 0.3s ease;
}

.hotline-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

.card-icon {
  font-size: 2.5rem;
  margin-bottom: 1rem;
}

.hotline-card h3 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 1rem 0;
}

.hotline-number {
  margin: 1rem 0;
}

.hotline-number a {
  font-size: 2rem;
  font-weight: 700;
  color: #b45f2b;
  text-decoration: none;
  letter-spacing: 1px;
  transition: all 0.2s ease;
}

.hotline-number a:hover {
  color: #9a4e22;
  text-decoration: underline;
}

/* 在线客服样式 */
.online-service {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  background: linear-gradient(135deg, #faf8f5 0%, #f5f0ea 100%);
  padding: 0.6rem 1.2rem;
  border-radius: 60px;
  font-size: 0.9rem;
  color: #b45f2b;
  margin: 1rem 0;
}

.online-icon {
  font-size: 1.1rem;
}

/* 服务信息 */
.service-info {
  display: flex;
  justify-content: center;
  gap: 0.75rem;
  flex-wrap: wrap;
  margin: 0.75rem 0;
}

.service-badge {
  background: #e8f5e9;
  color: #2e7d32;
  font-size: 0.7rem;
  padding: 0.2rem 0.6rem;
  border-radius: 40px;
}

.service-badge.ai {
  background: #e3f2fd;
  color: #1565c0;
}

.service-time {
  font-size: 0.75rem;
  color: #aaa;
}

.service-note {
  font-size: 0.75rem;
  color: #bbb;
  margin: 0.75rem 0 0 0;
}

/* 其他联系方式 */
.other-contacts {
  background: white;
  border-radius: 28px;
  padding: 1.5rem;
  border: 1px solid #f0ebe4;
  margin-bottom: 1.5rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.other-contacts h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0 0 1rem 0;
  padding-bottom: 0.5rem;
  border-bottom: 2px solid #f0ebe4;
}

.contacts-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 0.75rem;
  background: #faf8f5;
  border-radius: 20px;
  transition: all 0.2s ease;
}

.contact-item:hover {
  background: #f5f0ea;
  transform: translateX(4px);
}

.contact-icon {
  font-size: 1.5rem;
  width: 48px;
  text-align: center;
}

.contact-info {
  flex: 1;
}

.contact-label {
  font-size: 0.7rem;
  color: #aaa;
  margin-bottom: 0.2rem;
}

.contact-value {
  font-size: 0.9rem;
  font-weight: 500;
  color: #2c2416;
}

/* 温馨提示卡片 */
.notice-card {
  background: linear-gradient(135deg, #faf8f5 0%, #f5f0ea 100%);
  border-radius: 24px;
  padding: 1.5rem;
  display: flex;
  gap: 1rem;
  border: 1px solid #f0ebe4;
}

.notice-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.notice-content h4 {
  font-size: 0.9rem;
  font-weight: 600;
  color: #b45f2b;
  margin: 0 0 0.5rem 0;
}

.notice-content ul {
  margin: 0;
  padding-left: 1.2rem;
}

.notice-content li {
  font-size: 0.8rem;
  color: #888;
  line-height: 1.6;
  margin-bottom: 0.3rem;
}

.notice-content li:last-child {
  margin-bottom: 0;
}

/* 响应式 */
@media (max-width: 700px) {
  .contact-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
}

@media (max-width: 768px) {
  .hotline-container {
    padding: 0;
  }

  .page-header h1 {
    font-size: 1.5rem;
  }

  .hotline-card {
    padding: 1.5rem;
  }

  .hotline-number a {
    font-size: 1.6rem;
  }

  .card-icon {
    font-size: 2rem;
  }

  .contacts-list {
    gap: 0.75rem;
  }

  .contact-item {
    padding: 0.6rem;
  }

  .contact-icon {
    font-size: 1.2rem;
    width: 40px;
  }

  .notice-card {
    padding: 1rem;
    flex-direction: column;
  }

  .notice-icon {
    font-size: 1.2rem;
  }
}

@media (max-width: 480px) {
  .hotline-number a {
    font-size: 1.4rem;
  }

  .service-info {
    flex-direction: column;
    align-items: center;
    gap: 0.4rem;
  }
}
</style>