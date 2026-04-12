<script setup lang="ts">
import { ref } from 'vue';

const selectedFile = ref<File | null>(null);
const previewImage = ref<string>('');
const isRecognizing = ref(false);
const recognitionResult = ref({
  foodName: '',
  description: '',
  recommendedShops: [
    {
      name: '老西安饭庄',
      address: '西安市碑林区南大街',
      rating: 4.8,
      distance: '1.2公里'
    },
    {
      name: '西安饭庄',
      address: '西安市莲湖区西大街',
      rating: 4.6,
      distance: '2.5公里'
    },
    {
      name: '同盛祥饭庄',
      address: '西安市碑林区东大街',
      rating: 4.7,
      distance: '3.1公里'
    }
  ]
});

const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    selectedFile.value = target.files[0];
    const reader = new FileReader();
    reader.onload = (e) => {
      previewImage.value = e.target?.result as string;
    };
    reader.readAsDataURL(target.files[0]);
  }
};

const recognizeFood = () => {
  if (!selectedFile.value) return;
  
  isRecognizing.value = true;
  // 模拟AI识别过程
  setTimeout(() => {
    recognitionResult.value = {
      foodName: '肉夹馍',
      description: '西安特色美食，外酥里嫩，肉质鲜美',
      recommendedShops: [
        {
          name: '老潼关肉夹馍',
          address: '西安市雁塔区小寨东路',
          rating: 4.9,
          distance: '0.8公里'
        },
        {
          name: '秦豫肉夹馍',
          address: '西安市碑林区东木头市',
          rating: 4.7,
          distance: '1.5公里'
        },
        {
          name: '樊记肉夹馍',
          address: '西安市新城区案板街',
          rating: 4.6,
          distance: '2.3公里'
        }
      ]
    };
    isRecognizing.value = false;
  }, 2000);
};
</script>

<template>
  <div class="ai-food-recognition">
    <h2>AI美食识别</h2>
    <p class="subtitle">上传美食照片，AI帮您识别并推荐店铺</p>
    
    <div class="upload-section">
      <input 
        type="file" 
        id="food-image" 
        accept="image/*" 
        @change="handleFileChange"
      />
      <label for="food-image" class="upload-label">
        <div v-if="!previewImage" class="upload-placeholder">
          <span>点击上传美食照片</span>
        </div>
        <div v-else class="image-preview">
          <img :src="previewImage" alt="美食预览" />
        </div>
      </label>
      <button 
        class="recognize-btn" 
        @click="recognizeFood" 
        :disabled="!selectedFile || isRecognizing"
      >
        {{ isRecognizing ? '识别中...' : '开始识别' }}
      </button>
    </div>
    
    <div v-if="recognitionResult.foodName" class="result-section">
      <h3>识别结果</h3>
      <div class="food-info">
        <h4>{{ recognitionResult.foodName }}</h4>
        <p>{{ recognitionResult.description }}</p>
      </div>
      
      <h3>推荐店铺</h3>
      <div class="shops-list">
        <div v-for="(shop, index) in recognitionResult.recommendedShops" :key="index" class="shop-card">
          <h4>{{ shop.name }}</h4>
          <div class="shop-details">
            <div class="detail-item">
              <span class="label">地址：</span>
              <span class="value">{{ shop.address }}</span>
            </div>
            <div class="detail-item">
              <span class="label">评分：</span>
              <span class="value">{{ shop.rating }} ★</span>
            </div>
            <div class="detail-item">
              <span class="label">距离：</span>
              <span class="value">{{ shop.distance }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ai-food-recognition {
  max-width: 800px;
  margin: 0 auto;
}

.subtitle {
  color: #666;
  margin-bottom: 2rem;
}

.upload-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 2rem;
  text-align: center;
}

#food-image {
  display: none;
}

.upload-label {
  display: block;
  cursor: pointer;
}

.upload-placeholder {
  border: 2px dashed #ddd;
  border-radius: 8px;
  padding: 3rem;
  background: #f9f9f9;
  transition: all 0.2s;
}

.upload-placeholder:hover {
  border-color: #3d2914;
  background: #f5f5f5;
}

.image-preview {
  width: 100%;
  max-width: 400px;
  margin: 0 auto;
}

.image-preview img {
  width: 100%;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.recognize-btn {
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

.recognize-btn:hover:not(:disabled) {
  background: #6b4423;
}

.recognize-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.result-section {
  background: white;
  border-radius: 8px;
  padding: 2rem;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.food-info {
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid #f0f0f0;
}

.food-info h4 {
  margin-top: 0;
  color: #3d2914;
}

.food-info p {
  color: #666;
  line-height: 1.6;
}

.shops-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1rem;
}

.shop-card {
  border: 1px solid #f0f0f0;
  border-radius: 6px;
  padding: 1rem;
  transition: box-shadow 0.2s;
}

.shop-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.shop-card h4 {
  margin-top: 0;
  color: #3d2914;
  font-size: 1rem;
}

.shop-details {
  margin-top: 0.75rem;
}

.detail-item {
  display: flex;
  font-size: 0.875rem;
  margin-bottom: 0.25rem;
}

.label {
  font-weight: 500;
  min-width: 60px;
  color: #666;
}

.value {
  color: #333;
}
</style>