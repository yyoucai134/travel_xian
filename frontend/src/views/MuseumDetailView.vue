<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getMuseumById, getMuseumSchedules, createReservation, type Museum, type MuseumSchedule, type Reservation } from '../api/travel';

const route = useRoute();
const router = useRouter();
const museumId = computed(() => parseInt(route.params.id as string));

const museum = ref<Museum | null>(null);
const schedules = ref<MuseumSchedule[]>([]);
const selectedSchedule = ref<MuseumSchedule | null>(null);
const loading = ref(true);
const submitting = ref(false);
const reservationSuccess = ref(false);
const reservationCode = ref('');
const errorMessage = ref('');

const reservationForm = ref({
  name: '',
  phone: '',
  idCard: '',
  visitors: 1
});

const formErrors = ref({
  name: '',
  phone: '',
  idCard: '',
  visitors: ''
});

const validateName = () => {
  if (!reservationForm.value.name || reservationForm.value.name.trim().length < 2) {
    formErrors.value.name = '姓名至少为2个字符';
    return false;
  }
  if (reservationForm.value.name.length > 20) {
    formErrors.value.name = '姓名最多为20个字符';
    return false;
  }
  formErrors.value.name = '';
  return true;
};

const validatePhone = () => {
  const phone = reservationForm.value.phone.trim();
  if (!phone) {
    formErrors.value.phone = '请输入手机号码';
    return false;
  }
  
  const phoneRegex = /^1[3-9]\d{9}$/;
  if (!phoneRegex.test(phone)) {
    formErrors.value.phone = '手机号码格式不正确，请输入11位有效的手机号码';
    return false;
  }
  
  formErrors.value.phone = '';
  return true;
};

const validateIdCard = () => {
  const idCard = reservationForm.value.idCard.trim();
  if (!idCard) {
    formErrors.value.idCard = '请输入身份证号码';
    return false;
  }
  
  const idCardRegex = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
  if (!idCardRegex.test(idCard)) {
    formErrors.value.idCard = '身份证号码格式不正确，请输入18位有效的身份证号码';
    return false;
  }
  
  if (idCard.length === 18) {
    const weights = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2];
    const codes = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'];
    
    let sum = 0;
    for (let i = 0; i < 17; i++) {
      sum += parseInt(idCard.charAt(i)) * weights[i];
    }
    
    const lastCode = idCard.charAt(17).toUpperCase();
    const expectedCode = codes[sum % 11];
    
    if (lastCode !== expectedCode) {
      formErrors.value.idCard = '身份证号码校验位不正确，请检查后重新输入';
      return false;
    }
  }
  
  formErrors.value.idCard = '';
  return true;
};

const validateVisitors = () => {
  if (!reservationForm.value.visitors || reservationForm.value.visitors < 1) {
    formErrors.value.visitors = '预约人数至少为1人';
    return false;
  }
  if (reservationForm.value.visitors > 10) {
    formErrors.value.visitors = '预约人数最多为10人';
    return false;
  }
  if (selectedSchedule.value && reservationForm.value.visitors > selectedSchedule.value.remaining) {
    formErrors.value.visitors = `剩余名额不足，当前仅剩${selectedSchedule.value.remaining}个名额`;
    return false;
  }
  formErrors.value.visitors = '';
  return true;
};

const validateForm = () => {
  const isNameValid = validateName();
  const isPhoneValid = validatePhone();
  const isIdCardValid = validateIdCard();
  const isVisitorsValid = validateVisitors();
  
  return isNameValid && isPhoneValid && isIdCardValid && isVisitorsValid;
};

onMounted(async () => {
  try {
    const museumResponse = await getMuseumById(museumId.value);
    museum.value = museumResponse.data;
    
    const schedulesResponse = await getMuseumSchedules(museumId.value);
    schedules.value = schedulesResponse.data || [];
  } catch (error) {
    console.error('获取博物馆信息失败:', error);
    errorMessage.value = '获取博物馆信息失败，请稍后重试';
  } finally {
    loading.value = false;
  }
});

const selectSchedule = (schedule: MuseumSchedule) => {
  selectedSchedule.value = schedule;
  formErrors.value.visitors = '';
};

const submitReservation = async () => {
  if (!validateForm()) {
    return;
  }
  
  if (!selectedSchedule.value) {
    errorMessage.value = '请选择预约日期';
    return;
  }
  
  submitting.value = true;
  errorMessage.value = '';
  
  try {
    const response = await createReservation({
      museumId: museumId.value,
      scheduleId: selectedSchedule.value.id,
      name: reservationForm.value.name,
      phone: reservationForm.value.phone,
      idCard: reservationForm.value.idCard,
      visitors: reservationForm.value.visitors
    });
    
    // 检查响应数据是否存在
    if (response.data) {
      // 只有预约成功且响应数据存在才扣减库存
      const scheduleIndex = schedules.value.findIndex(s => s.id === selectedSchedule.value?.id);
      if (scheduleIndex !== -1) {
        schedules.value[scheduleIndex].remaining -= reservationForm.value.visitors;
      }
      
      reservationCode.value = response.data.reservationCode;
      reservationSuccess.value = true;
    } else {
      // 响应数据不存在，说明预约失败
      throw new Error(response.message || '预约失败，请稍后重试');
    }
  } catch (error: any) {
    console.error('提交预约失败:', error);
    const errorMsg = error.response?.data?.message || error.message || '预约失败，请稍后重试';
    errorMessage.value = errorMsg;
  } finally {
    submitting.value = false;
  }
};

const goBack = () => {
  router.push('/museum-reservation');
};

const makeAnotherReservation = () => {
  reservationSuccess.value = false;
  reservationForm.value = {
    name: '',
    phone: '',
    idCard: '',
    visitors: 1
  };
  selectedSchedule.value = null;
  formErrors.value = {
    name: '',
    phone: '',
    idCard: '',
    visitors: ''
  };
};
</script>

<template>
  <div class="museum-detail">
    <div class="detail-header">
      <button class="back-btn" @click="goBack">
        <span class="back-icon">←</span>
        <span>返回</span>
      </button>
      <h1 class="page-title">{{ museum?.name }}</h1>
      <div class="header-spacer"></div>
    </div>

    <div class="container" v-if="loading">
      <div class="loading">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>
    </div>

    <div class="container" v-else-if="museum">
      <div class="museum-info">
        <div class="info-section">
          <h2 class="section-title">博物馆信息</h2>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">地址</span>
              <span class="info-value">{{ museum.address }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">开放时间</span>
              <span class="info-value">{{ museum.openingHours }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">票价</span>
              <span class="info-value">{{ museum.ticketPrice || '免费' }}</span>
            </div>
            <div class="info-item full-width">
              <span class="info-label">简介</span>
              <span class="info-value">{{ museum.description }}</span>
            </div>
          </div>
        </div>

        <div class="reservation-section">
          <h2 class="section-title">选择预约日期</h2>
          <div class="schedules-grid">
            <div 
              v-for="schedule in schedules" 
              :key="schedule.id"
              class="schedule-card"
              :class="{ 'selected': selectedSchedule?.id === schedule.id, 'disabled': schedule.remaining <= 0 }"
              @click="schedule.remaining > 0 && selectSchedule(schedule)"
            >
              <div class="schedule-date">{{ schedule.date }}</div>
              <div class="schedule-time">全天开放</div>
              <div class="schedule-remaining">
                <span class="remaining-label">剩余名额：</span>
                <span class="remaining-count" :class="{ 'low': schedule.remaining < 10 }">
                  {{ schedule.remaining }}
                </span>
              </div>
            </div>
          </div>

          <div v-if="schedules.length === 0" class="empty-schedules">
            <p>暂无可预约日期</p>
          </div>
        </div>

        <div class="form-section" v-if="selectedSchedule">
          <h2 class="section-title">预约信息</h2>
          <form @submit.prevent="submitReservation" class="reservation-form">
            <div class="form-group">
              <label class="form-label">姓名 *</label>
              <input 
                type="text" 
                v-model="reservationForm.name"
                @blur="validateName"
                class="form-input"
                :class="{ 'error': formErrors.name }"
                placeholder="请输入您的姓名"
                maxlength="20"
              />
              <span class="error-message" v-if="formErrors.name">{{ formErrors.name }}</span>
            </div>

            <div class="form-group">
              <label class="form-label">手机号码 *</label>
              <input 
                type="tel" 
                v-model="reservationForm.phone"
                @blur="validatePhone"
                class="form-input"
                :class="{ 'error': formErrors.phone }"
                placeholder="请输入11位手机号码"
                maxlength="11"
              />
              <span class="error-message" v-if="formErrors.phone">{{ formErrors.phone }}</span>
            </div>

            <div class="form-group">
              <label class="form-label">身份证号码 *</label>
              <input 
                type="text" 
                v-model="reservationForm.idCard"
                @blur="validateIdCard"
                class="form-input"
                :class="{ 'error': formErrors.idCard }"
                placeholder="请输入18位身份证号码"
                maxlength="18"
              />
              <span class="error-message" v-if="formErrors.idCard">{{ formErrors.idCard }}</span>
            </div>

            <div class="form-group">
              <label class="form-label">预约人数 *</label>
              <input 
                type="number" 
                v-model="reservationForm.visitors"
                @blur="validateVisitors"
                class="form-input"
                :class="{ 'error': formErrors.visitors }"
                min="1"
                max="10"
              />
              <span class="error-message" v-if="formErrors.visitors">{{ formErrors.visitors }}</span>
            </div>

            <div class="error-message global-error" v-if="errorMessage">
              {{ errorMessage }}
            </div>

            <button 
              type="submit" 
              class="submit-btn"
              :disabled="submitting"
            >
              <span v-if="submitting">提交中...</span>
              <span v-else>提交预约</span>
            </button>
          </form>
        </div>
      </div>
    </div>

    <div class="success-overlay" v-if="reservationSuccess">
      <div class="success-card">
        <div class="success-icon">✓</div>
        <h2 class="success-title">预约成功</h2>
        <p class="success-message">您的预约已成功提交</p>
        
        <div class="reservation-details">
          <div class="detail-row">
            <span class="detail-label">预约码</span>
            <span class="detail-value code">{{ reservationCode }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">博物馆</span>
            <span class="detail-value">{{ museum?.name }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">预约日期</span>
            <span class="detail-value">{{ selectedSchedule?.date }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">预约时段</span>
            <span class="detail-value">{{ selectedSchedule?.timeSlot }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">预约人数</span>
            <span class="detail-value">{{ reservationForm.visitors }}人</span>
          </div>
        </div>

        <div class="success-actions">
          <button class="action-btn back-action" @click="goBack">
            返回列表
          </button>
          <button class="action-btn another-action" @click="makeAnotherReservation">
            继续预约
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.museum-detail {
  min-height: 100vh;
  background: linear-gradient(135deg, #f7f3ed 0%, #f9f5ee 100%);
  color: #2c2416;
  font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.8) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.8) 1px, transparent 1px);
  background-size: 20px 20px;
  background-position: center center;
}

.detail-header {
  background: linear-gradient(135deg, #a81c00 0%, #c44536 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  background-image: 
    linear-gradient(rgba(255, 255, 255, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.1) 1px, transparent 1px);
  background-size: 20px 20px;
  background-position: center center;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.back-icon {
  font-size: 1.2rem;
  font-weight: bold;
}

.page-title {
  font-size: 1.5rem;
  font-weight: 700;
  font-family: '禹卫书法行书', '汉仪润圆', 'PingFang SC', sans-serif;
}

.header-spacer {
  width: 80px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #a81c00;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.museum-info {
  display: grid;
  gap: 30px;
}

.info-section,
.reservation-section,
.form-section {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 1.3rem;
  font-weight: 700;
  margin-bottom: 20px;
  color: #a81c00;
  font-family: '禹卫书法行书', '汉仪润圆', 'PingFang SC', sans-serif;
  position: relative;
  padding-bottom: 10px;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, #a81c00, #c44536);
  border-radius: 2px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-label {
  font-size: 0.9rem;
  color: #666;
  font-weight: 500;
}

.info-value {
  font-size: 1rem;
  color: #333;
  line-height: 1.4;
}

.schedules-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}

.schedule-card {
  background: #f9f5ee;
  border: 2px solid transparent;
  border-radius: 10px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-align: center;
  position: relative;
  overflow: hidden;
}

@media (max-width: 1024px) {
  .schedules-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .schedules-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

.schedule-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #a81c00, #c44536);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.schedule-card:hover {
  border-color: #a81c00;
  box-shadow: 0 4px 12px rgba(168, 28, 0, 0.15);
  transform: translateY(-2px);
}

.schedule-card:hover::before {
  transform: scaleX(1);
}

.schedule-card.selected {
  border-color: #a81c00;
  background: rgba(168, 28, 0, 0.05);
  box-shadow: 0 4px 12px rgba(168, 28, 0, 0.2);
}

.schedule-card.selected::before {
  transform: scaleX(1);
}

.schedule-card.disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background: #f0f0f0;
}

.schedule-date {
  font-size: 0.9rem;
  color: #666;
  margin-bottom: 8px;
}

.schedule-time {
  font-size: 1.1rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.schedule-remaining {
  font-size: 0.85rem;
  color: #666;
}

.remaining-count {
  font-weight: 600;
  color: #a81c00;
  margin-left: 5px;
}

.remaining-count.low {
  color: #e74c3c;
  font-weight: 700;
}

.empty-schedules {
  text-align: center;
  padding: 40px 20px;
  color: #666;
  font-style: italic;
}

.reservation-form {
  display: grid;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-size: 1rem;
  font-weight: 500;
  color: #333;
}

.form-input {
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background: #f9f9f9;
}

.form-input:focus {
  outline: none;
  border-color: #a81c00;
  box-shadow: 0 0 0 3px rgba(168, 28, 0, 0.1);
  background: white;
}

.form-input.error {
  border-color: #e74c3c;
  background: rgba(231, 76, 60, 0.05);
}

.error-message {
  font-size: 0.85rem;
  color: #e74c3c;
  margin-top: 4px;
}

.error-message.global-error {
  padding: 12px 16px;
  background: rgba(231, 76, 60, 0.1);
  border-radius: 8px;
  border-left: 4px solid #e74c3c;
  margin-bottom: 10px;
}

.submit-btn {
  background: linear-gradient(135deg, #a81c00 0%, #c44536 100%);
  color: white;
  border: none;
  padding: 14px 24px;
  border-radius: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 10px;
  position: relative;
  overflow: hidden;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(168, 28, 0, 0.4);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.submit-btn:hover::before {
  left: 100%;
}

.success-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.success-card {
  background: white;
  border-radius: 16px;
  padding: 40px;
  max-width: 500px;
  width: 90%;
  text-align: center;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  position: relative;
  animation: slideIn 0.3s ease;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-50px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.success-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #27ae60, #2ecc71);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 3rem;
  margin: 0 auto 20px;
  box-shadow: 0 4px 12px rgba(39, 174, 96, 0.3);
}

.success-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #2c2416;
  margin-bottom: 10px;
  font-family: '禹卫书法行书', '汉仪润圆', 'PingFang SC', sans-serif;
}

.success-message {
  color: #666;
  margin-bottom: 30px;
  font-size: 1.1rem;
}

.reservation-details {
  background: #f9f5ee;
  border-radius: 10px;
  padding: 20px;
  margin-bottom: 30px;
  text-align: left;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #e0e0e0;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  color: #666;
  font-weight: 500;
}

.detail-value {
  color: #333;
  font-weight: 600;
}

.detail-value.code {
  font-family: 'Courier New', monospace;
  color: #a81c00;
  font-size: 0.9rem;
  padding: 2px 8px;
  background: rgba(168, 28, 0, 0.1);
  border-radius: 4px;
}

.success-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.action-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  flex: 1;
  max-width: 180px;
}

.back-action {
  background: #f0f0f0;
  color: #333;
}

.back-action:hover {
  background: #e0e0e0;
  transform: translateY(-2px);
}

.another-action {
  background: linear-gradient(135deg, #a81c00 0%, #c44536 100%);
  color: white;
}

.another-action:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(168, 28, 0, 0.4);
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }

  .schedules-grid {
    grid-template-columns: 1fr;
  }

  .success-actions {
    flex-direction: column;
  }

  .container {
    padding: 20px 15px;
  }

  .info-section,
  .reservation-section,
  .form-section {
    padding: 20px;
  }
}
</style>