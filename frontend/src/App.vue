<script setup lang="ts">
import { RouterLink, RouterView } from "vue-router";
</script>

<template>
  <div class="layout">
    <header class="header">
      <h1>西安文旅</h1>
      <nav>
        <RouterLink to="/">首页</RouterLink>
        <RouterLink to="/attractions">景点排行</RouterLink>
        <RouterLink to="/attraction-detail/1">景点详情</RouterLink>
        <RouterLink to="/crowd-status">人流状态</RouterLink>
        <RouterLink to="/ai-food-recognition">AI美食识别</RouterLink>
        <RouterLink to="/smart-itinerary">智能行程</RouterLink>
        <RouterLink to="/weather">天气</RouterLink>
        <RouterLink to="/nearby-facilities">附近设施</RouterLink>
        <RouterLink to="/cultural-events">文化活动</RouterLink>
        <RouterLink to="/feedback">用户反馈</RouterLink>
        <RouterLink to="/community">游客社区</RouterLink>
        <RouterLink to="/ai-demo">AI 对话</RouterLink>
      </nav>
    </header>
    <main class="main">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f7f3ed;
  color: #2c2416;
  font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
}
.header {
  background: linear-gradient(135deg, #3d2914, #6b4423);
  color: #faf6ef;
  padding: 1rem 1.5rem;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 1rem;
}
.header h1 {
  margin: 0;
  font-size: 1.25rem;
  letter-spacing: 0.06em;
  align-self: center;
}
nav {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  justify-content: center;
  width: 100%;
}
nav a {
  padding: 0.25rem 0.5rem;
  border-radius: 4px;
  transition: background 0.2s;
}
nav a:hover {
  background: rgba(255, 255, 255, 0.1);
}
nav a {
  color: #f5e6c8;
  text-decoration: none;
}
nav a.router-link-active {
  text-decoration: underline;
  font-weight: 600;
}
.main {
  max-width: 960px;
  margin: 0 auto;
  padding: 1.5rem 1rem 3rem;
}
</style>
