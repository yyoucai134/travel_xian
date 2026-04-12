<script setup lang="ts">
import { ref } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();
const attractionId = route.params.id as string;

// 模拟景点数据
const attraction = ref({
  id: attractionId,
  name: '大雁塔',
  description: '大雁塔位于陕西省西安市雁塔区大慈恩寺内，是现存最早、规模最大的唐代四方楼阁式砖塔。',
  image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Giant Wild Goose Pagoda in Xi%27an, ancient Chinese architecture, blue sky, day time&image_size=landscape_16_9',
  ticketPrice: '50元',
  openingHours: '08:00-17:30',
  address: '陕西省西安市雁塔区大慈恩寺内',
  bookingTime: '可提前7天预约',
  facilities: ['停车场', '卫生间', '讲解服务', '纪念品商店']
});
</script>

<template>
  <div class="attraction-detail">
    <h2>{{ attraction.name }}</h2>
    <div class="attraction-info">
      <div class="image-container">
        <img :src="attraction.image" :alt="attraction.name" />
      </div>
      <div class="details">
        <p class="description">{{ attraction.description }}</p>
        <div class="info-item">
          <span class="label">门票价格：</span>
          <span class="value">{{ attraction.ticketPrice }}</span>
        </div>
        <div class="info-item">
          <span class="label">开放时间：</span>
          <span class="value">{{ attraction.openingHours }}</span>
        </div>
        <div class="info-item">
          <span class="label">地址：</span>
          <span class="value">{{ attraction.address }}</span>
        </div>
        <div class="info-item">
          <span class="label">预约时间：</span>
          <span class="value">{{ attraction.bookingTime }}</span>
        </div>
        <div class="info-item">
          <span class="label">设施：</span>
          <span class="value">{{ attraction.facilities.join('、') }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.attraction-detail {
  max-width: 800px;
  margin: 0 auto;
}

.attraction-info {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  margin-top: 1.5rem;
}

.image-container {
  width: 100%;
  height: 300px;
  overflow: hidden;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.image-container img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.details {
  background: white;
  padding: 1.5rem;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.description {
  line-height: 1.6;
  margin-bottom: 1.5rem;
  color: #555;
}

.info-item {
  display: flex;
  margin-bottom: 0.75rem;
}

.label {
  font-weight: 600;
  min-width: 100px;
  color: #3d2914;
}

.value {
  color: #666;
}

@media (min-width: 768px) {
  .attraction-info {
    flex-direction: row;
  }
  
  .image-container {
    flex: 1;
    height: 400px;
  }
  
  .details {
    flex: 1;
  }
}
</style>