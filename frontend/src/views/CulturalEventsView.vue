<script setup lang="ts">
import { ref } from 'vue';

// 模拟文化活动数据
const events = ref([
  {
    id: '1',
    title: '2026西安国际音乐节',
    date: '2026-04-15 19:30',
    location: '西安音乐厅',
    description: '为期一周的国际音乐节，邀请国内外知名音乐家参演，带来精彩的古典音乐盛宴。',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xi%27an International Music Festival, concert hall, stage with musicians, audience, lights&image_size=landscape_16_9',
    price: '180-880元',
    category: '音乐'
  },
  {
    id: '2',
    title: '陕西民间艺术展',
    date: '2026-04-10 至 2026-04-20',
    location: '陕西历史博物馆',
    description: '展示陕西地区传统民间艺术，包括剪纸、泥塑、皮影等非物质文化遗产。',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Shaanxi Folk Art Exhibition, traditional Chinese paper cutting, clay figurines, shadow puppets, museum display&image_size=landscape_16_9',
    price: '免费',
    category: '展览'
  },
  {
    id: '3',
    title: '大唐芙蓉园灯会',
    date: '2026-04-01 至 2026-04-30',
    location: '大唐芙蓉园',
    description: '春季灯会，展示各种主题的花灯，重现大唐盛世的繁华景象。',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Tang Paradise Lantern Festival, colorful lanterns, traditional Chinese architecture, night scene, reflection in water&image_size=landscape_16_9',
    price: '60元',
    category: '活动'
  },
  {
    id: '4',
    title: '西安书法名家作品展',
    date: '2026-04-12 至 2026-04-22',
    location: '西安美术学院美术馆',
    description: '展示西安本地书法名家的作品，包括楷书、行书、草书等多种书体。',
    image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xi%27an Calligraphy Exhibition, traditional Chinese calligraphy works, museum gallery, scrolls on display&image_size=landscape_16_9',
    price: '免费',
    category: '展览'
  }
]);

const categories = ref([
  { value: 'all', label: '全部' },
  { value: '音乐', label: '音乐' },
  { value: '展览', label: '展览' },
  { value: '活动', label: '活动' }
]);

const selectedCategory = ref('all');

// 过滤活动
const filteredEvents = ref([]);
const updateFilteredEvents = () => {
  if (selectedCategory.value === 'all') {
    filteredEvents.value = events.value;
  } else {
    filteredEvents.value = events.value.filter(event => event.category === selectedCategory.value);
  }
};

// 初始化过滤
updateFilteredEvents();
</script>

<template>
  <div class="cultural-events">
    <h2>文化活动信息</h2>
    <p class="subtitle">近期文化活动，感受西安的文化魅力</p>
    
    <div class="filter-section">
      <label for="category">活动类型：</label>
      <select id="category" v-model="selectedCategory" @change="updateFilteredEvents">
        <option v-for="category in categories" :key="category.value" :value="category.value">
          {{ category.label }}
        </option>
      </select>
    </div>
    
    <div class="events-list">
      <div v-for="event in filteredEvents" :key="event.id" class="event-card">
        <div class="event-image">
          <img :src="event.image" :alt="event.title" />
        </div>
        <div class="event-info">
          <h3>{{ event.title }}</h3>
          <div class="event-meta">
            <div class="meta-item">
              <span class="label">时间：</span>
              <span class="value">{{ event.date }}</span>
            </div>
            <div class="meta-item">
              <span class="label">地点：</span>
              <span class="value">{{ event.location }}</span>
            </div>
            <div class="meta-item">
              <span class="label">价格：</span>
              <span class="value">{{ event.price }}</span>
            </div>
            <div class="meta-item">
              <span class="label">类型：</span>
              <span class="value">{{ event.category }}</span>
            </div>
          </div>
          <p class="event-description">{{ event.description }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.cultural-events {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.filter-section {
  background: white;
  border-radius: 8px;
  padding: 1.5rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.filter-section label {
  font-weight: 500;
  color: #333;
}

.filter-section select {
  padding: 0.5rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 1rem;
  flex: 1;
  max-width: 200px;
}

.events-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.event-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  transition: transform 0.2s;
}

.event-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.event-image {
  flex: 0 0 200px;
  height: 150px;
  overflow: hidden;
}

.event-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.event-info {
  flex: 1;
  padding: 1.5rem;
}

.event-info h3 {
  margin-top: 0;
  color: #3d2914;
  margin-bottom: 1rem;
}

.event-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  margin-bottom: 1rem;
  font-size: 0.875rem;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.label {
  font-weight: 500;
  color: #666;
}

.value {
  color: #333;
}

.event-description {
  color: #666;
  line-height: 1.6;
  margin: 0;
  font-size: 0.9rem;
}

@media (max-width: 768px) {
  .event-card {
    flex-direction: column;
  }
  
  .event-image {
    flex: none;
    width: 100%;
    height: 200px;
  }
  
  .event-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }
}
</style>