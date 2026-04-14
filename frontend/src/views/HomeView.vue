<template>
  <div class="home-container">
    <section class="card">
      <h2>首页 - 主要服务模块</h2>
      <div class="module-grid-irregular">
        <RouterLink to="/attractions" class="module-entry scenic" tabindex="0">
          <span class="module-icon">🏞️</span>
          <span class="module-title">景区信息</span>
          <span class="module-desc">浏览景点排行、详细信息、门票与预约及实时人流</span>
        </RouterLink>
        <RouterLink to="/attractions" class="module-entry hot" tabindex="0">
          <span class="module-icon">🌟</span>
          <span class="module-title">热门景区推荐</span>
          <span class="module-desc">了解西安必游热门景区推荐和精彩介绍</span>
        </RouterLink>
        <RouterLink to="/smart-itinerary" class="module-entry assistant" tabindex="0">
          <span class="module-icon">🤖</span>
          <span class="module-title">游玩助手服务</span>
          <span class="module-desc">智能行程、美食识别、天气及周边服务助手</span>
        </RouterLink>
        <RouterLink to="/feedback" class="module-entry feedback" tabindex="0">
          <span class="module-icon">💬</span>
          <span class="module-title">用户反馈</span>
          <span class="module-desc">联系客服、提交建议或吐槽，畅所欲言</span>
        </RouterLink>
        <RouterLink to="/community" class="module-entry community" tabindex="0">
          <span class="module-icon">👥</span>
          <span class="module-title">游客社区</span>
          <span class="module-desc">发帖、点赞、评论，生成精彩内容交流</span>
        </RouterLink>
        <RouterLink to="/attractions" class="module-entry profile" tabindex="0">
          <span class="module-icon">🧑‍💼</span>
          <span class="module-title">个人中心</span>
          <span class="module-desc">管理订单、我的线路、帖子及个人收藏</span>
        </RouterLink>
      </div>
      <div class="note">各服务模块大小不一，越重要占比越大</div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router';
</script>

<style scoped>
.home-container {
  max-width: 1000px;
  margin: 0 auto;
}

.card {
  background: #fffdf9;
  border: 1px solid #e5ddd0;
  border-radius: 16px;
  padding: 2rem 2.2rem 2rem 2.2rem;
  margin-bottom: 1.5rem;
  box-shadow: 0 8px 24px rgba(44, 36, 22, 0.07);
  text-align: center;
}

.card h2 {
  margin: 0 0 1.25rem;
  font-size: 1.35rem;
  color: #8b4513;
  border-bottom: 2.5px solid #c9a227;
  padding-bottom: 0.5rem;
  display: inline-block;
  letter-spacing: 0.07em;
  font-weight: 700;
}

/* 首页模块入口 - 不等比例布局 grid */
.module-grid-irregular {
  display: grid;
  grid-template-areas: 
    "scenic scenic hot assistant"
    "scenic scenic profile feedback"
    "community community profile feedback";
  grid-template-columns: 2.1fr 2.1fr 1.3fr 1.2fr;
  grid-template-rows: minmax(120px, 1.1fr) minmax(95px, 0.93fr) minmax(85px, 0.8fr);
  gap: 1.25rem 1.5rem;
  margin: 2rem 0 0.5rem 0;
}

/* 各模块占格子大小 */
.module-entry {
  background: linear-gradient(120deg, #f9e6ca 87%, #faecd4 100%);
  border: 1.5px solid #e5ddd0;
  border-radius: 18px;
  box-shadow: 0 4px 16px 0 rgba(139, 69, 19, 0.11);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-decoration: none;
  cursor: pointer;
  outline: none;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  transform-style: preserve-3d;
  transform: perspective(1000px) rotateX(0deg) rotateY(0deg);

  &:hover {
    transform: perspective(1000px) rotateX(5deg) rotateY(5deg) translateY(-10px);
    box-shadow: 0 12px 24px 0 rgba(139, 69, 19, 0.2);
    border-color: #c9a227;
  }

  &:active {
    transform: perspective(1000px) rotateX(0deg) rotateY(0deg) translateY(-5px);
    box-shadow: 0 6px 12px 0 rgba(139, 69, 19, 0.15);
  }
  min-width: 0;
  min-height: 0;
  padding: 1.5rem 1.1rem 1.1rem 1.1rem;
  transition: transform 0.19s cubic-bezier(0.4,0,0.2,1), box-shadow 0.19s, border-color 0.15s;
}

.module-entry:before {
  content: "";
  position: absolute;
  top: -55px;
  right: -65px;
  width: 110px;
  height: 110px;
  background: rgba(201, 162, 39, 0.08);
  border-radius: 50%;
  z-index: 0;
  pointer-events: none;
}

.module-entry:hover, .module-entry:focus {
  transform: translateY(-5px) scale(1.038);
  box-shadow: 0 10px 40px 0 rgba(139,69,19,0.19);
  border-color: #c9a227;
  z-index: 2;
}

/* 按重要性调节模块大小、风格和字体（可再调） */
.module-entry.scenic {
  grid-area: scenic;
  min-height: 230px;
  font-size: 1.1rem;
  padding-top: 2.3rem;
  padding-bottom: 2.3rem;
}

.module-entry.hot {
  grid-area: hot;
  min-height: 130px;
  font-size: 1rem;
}

.module-entry.assistant {
  grid-area: assistant;
  min-height: 130px;
  font-size: 0.98rem;
}

.module-entry.profile {
  grid-area: profile;
  min-height: 100px;
  font-size: 0.96rem;
}

.module-entry.feedback {
  grid-area: feedback;
  min-height: 90px;
  font-size: 0.95rem;
}

.module-entry.community {
  grid-area: community;
  min-height: 100px;
  font-size: 0.97rem;
}

.module-icon {
  font-size: 2.6rem;
  margin-bottom: 1.1rem;
  color: #8b4513;
  filter: drop-shadow(0 4px 10px #c9a22718);
  z-index: 2;
  pointer-events: none;
  user-select: none;
}

.module-title {
  font-size: 1.15rem;
  color: #2c2416;
  font-weight: bold;
  letter-spacing: 0.01em;
  margin-bottom: 0.25rem;
  z-index: 2;
  position: relative;
  pointer-events: none;
  user-select: none;
  text-shadow: 0 1px 2px #fff4;
}

.module-desc {
  font-size: 0.97rem;
  color: #6b6358;
  z-index: 2;
  position: relative;
  pointer-events: none;
  user-select: none;
  margin: 0 auto;
  line-height: 1.5;
  text-align: center;
}

.note {
  font-size: 0.92rem;
  color: #6b6358;
  margin-top: 1.4rem;
  opacity: 0.88;
}

@media (max-width: 850px) {
  .module-grid-irregular {
    grid-template-areas:
      "scenic scenic"
      "hot assistant"
      "community profile"
      "feedback feedback";
    grid-template-columns: 1.7fr 1.6fr;
    grid-template-rows: minmax(120px, 1.1fr) minmax(95px, 0.9fr) minmax(85px,0.8fr) minmax(60px,0.7fr);
    gap: 1.15rem 1.1rem;
  }
  
  .module-entry, .module-entry.scenic {
    min-height: 88px;
    padding: 1.1rem 0.5rem 1.2rem 0.5rem;
  }
}

@media (max-width: 600px) {
  .module-grid-irregular {
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }
  
  .module-entry {
    min-width: unset;
  }
  
  .module-title { font-size: 1.08rem; }
  .card { padding: 1rem 1vw; }
  .note { font-size: 0.88rem; }
}
</style>
