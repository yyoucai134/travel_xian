<script setup lang="ts">
import { onMounted, ref } from "vue";
import { fetchAttractions, type Attraction } from "../api/travel";

const loading = ref(true);
const error = ref<string | null>(null);
const list = ref<Attraction[]>([]);

onMounted(async () => {
  loading.value = true;
  error.value = null;
  try {
    const res = await fetchAttractions();
    if (res.code !== 0) {
      error.value = res.message || "接口返回异常";
      return;
    }
    list.value = res.data ?? [];
  } catch (e) {
    error.value = "请求失败：请确认后端已启动且 MySQL 已按 README 初始化";
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <section class="card">
    <h2>热门景点排行（示例接口）</h2>
    <p v-if="loading">加载中…</p>
    <p v-else-if="error" class="err">{{ error }}</p>
    <ul v-else-if="list.length" class="list">
      <li v-for="a in list" :key="a.id">
        <strong>{{ a.name }}</strong>
        <span class="meta">人流：{{ a.crowdLevel }}</span>
        <span v-if="a.ticketPrice != null" class="meta">门票：¥{{ a.ticketPrice }}</span>
        <p v-if="a.description" class="desc">{{ a.description }}</p>
      </li>
    </ul>
    <p v-else>暂无数据：请执行 <code>docs/schema-mysql.sql</code> 并启动后端。</p>
  </section>
</template>

<style scoped>
.card {
  background: #fffdf9;
  border: 1px solid #e5ddd0;
  border-radius: 12px;
  padding: 1.5rem;
}
h2 {
  margin-top: 0;
  color: #8b4513;
}
.err {
  color: #a63d3d;
}
.list {
  list-style: none;
  padding: 0;
  margin: 0;
}
.list li {
  border-bottom: 1px solid #e5ddd0;
  padding: 0.75rem 0;
}
.meta {
  margin-left: 0.75rem;
  color: #6b6358;
  font-size: 0.9rem;
}
.desc {
  margin: 0.35rem 0 0;
  color: #4a433a;
  font-size: 0.95rem;
}
code {
  background: #f0ebe3;
  padding: 0.1rem 0.35rem;
  border-radius: 4px;
}
</style>
