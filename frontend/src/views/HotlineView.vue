<script setup lang="ts">
// 客服热线页面
</script>

<template>
  <div class="hotline">
    <h2>客服热线</h2>
    <p class="subtitle">如有紧急问题，请直接拨打客服热线</p>
    
    <div class="hotline-card">
      <h3>客服热线</h3>
      <p>如有紧急问题，请直接拨打客服热线：</p>
      <div class="hotline-number">400-123-4567</div>
      <p class="service-time">服务时间: 周一至周日 9:00-18:00</p>
    </div>
  </div>
</template>

<style scoped>
.hotline {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.hotline-card {
  background: white;
  border-radius: 8px;
  padding: 3rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.hotline-card h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1.5rem;
}

.hotline-card p {
  color: #666;
  margin-bottom: 1rem;
}

.hotline-number {
  font-size: 2.5rem;
  font-weight: bold;
  color: #3d2914;
  margin: 1.5rem 0;
}

.service-time {
  font-size: 1rem;
  color: #666;
  margin-top: 1.5rem;
}

@media (max-width: 768px) {
  .hotline {
    padding: 1rem;
  }
  
  .hotline-card {
    padding: 2rem;
  }
  
  .hotline-number {
    font-size: 2rem;
  }
}
</style>