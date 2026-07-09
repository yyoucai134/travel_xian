<!-- MuseumDetailView.vue - 优化后 -->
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
    formErrors.value.phone = '手机号码格式不正确';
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
    formErrors.value.idCard = '身份证号码格式不正确';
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
      formErrors.value.idCard = '身份证号码校验位不正确';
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
    formErrors.value.visitors = `剩余名额不足，仅剩${selectedSchedule.value.remaining}个`;
    return false;
  }
  formErrors.value.visitors = '';
  return true;
};

const validateForm = () => {
  return validateName() && validatePhone() && validateIdCard() && validateVisitors();
};

onMounted(async () => {
  try {
    const museumResponse = await getMuseumById(museumId.value);
    museum.value = museumResponse.data;

    const schedulesResponse = await getMuseumSchedules(museumId.value);
    schedules.value = schedulesResponse.data || [];
  } catch (error) {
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
  if (!validateForm()) return;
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

    if (response.data) {
      const scheduleIndex = schedules.value.findIndex(s => s.id === selectedSchedule.value?.id);
      if (scheduleIndex !== -1) {
        schedules.value[scheduleIndex].remaining -= reservationForm.value.visitors;
      }

      reservationCode.value = response.data.reservationCode;
      reservationSuccess.value = true;
    } else {
      throw new Error(response.message || '预约失败');
    }
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || error.message || '预约失败，请稍后重试';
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
  <div class="museum-detail-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        <span class="back-icon">←</span>
        <span>返回</span>
      </button>
      <h1 class="page-title">{{ museum?.name || '博物馆详情' }}</h1>
      <div class="header-spacer"></div>
    </div>

    <div class="main-content" v-if="loading">
      <div class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载博物馆信息中...</p>
      </div>
    </div>

    <div class="main-content" v-else-if="museum">
      <!-- 博物馆信息卡片 -->
      <div class="info-card">
        <div class="card-header">
          <span class="card-icon">🏛️</span>
          <h2>博物馆信息</h2>
        </div>
        <div class="info-grid">
          <div class="info-item">
            <div class="info-icon">📍</div>
            <div class="info-text">
              <span class="info-label">详细地址</span>
              <span class="info-value">{{ museum.address }}</span>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">🕐</div>
            <div class="info-text">
              <span class="info-label">开放时间</span>
              <span class="info-value">{{ museum.openingHours }}</span>
            </div>
          </div>
          <div class="info-item">
            <div class="info-icon">🎫</div>
            <div class="info-text">
              <span class="info-label">门票价格</span>
              <span class="info-value price">{{ museum.ticketPrice || '免费' }}</span>
            </div>
          </div>
          <div class="info-item full-width">
            <div class="info-icon">📖</div>
            <div class="info-text">
              <span class="info-label">博物馆简介</span>
              <span class="info-value">{{ museum.description }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 预约日期选择 -->
      <div class="schedule-card">
        <div class="card-header">
          <span class="card-icon">📅</span>
          <h2>选择预约日期</h2>
        </div>

        <div class="schedules-grid">
          <div
              v-for="schedule in schedules"
              :key="schedule.id"
              class="schedule-item"
              :class="{
              selected: selectedSchedule?.id === schedule.id,
              disabled: schedule.remaining <= 0
            }"
              @click="schedule.remaining > 0 && selectSchedule(schedule)"
          >
            <div class="schedule-date">
              <span class="date-day">{{ schedule.date.split('-')[2] }}</span>
              <span class="date-month">{{ schedule.date.split('-')[1] }}月</span>
            </div>
            <div class="schedule-info">
              <div class="schedule-time">全天开放</div>
              <div class="schedule-remaining">
                <span class="remaining-label">剩余名额</span>
                <span class="remaining-count" :class="{ low: schedule.remaining < 10 }">
                  {{ schedule.remaining }}
                </span>
              </div>
            </div>
            <div v-if="schedule.remaining <= 0" class="disabled-badge">已满</div>
            <div v-else-if="selectedSchedule?.id === schedule.id" class="selected-badge">已选</div>
          </div>
        </div>

        <div v-if="schedules.length === 0" class="empty-schedules">
          <div class="empty-icon">📅</div>
          <p>暂无可预约日期</p>
        </div>
      </div>

      <!-- 预约表单 -->
      <div class="form-card" v-if="selectedSchedule">
        <div class="card-header">
          <span class="card-icon">📝</span>
          <h2>填写预约信息</h2>
          <span class="selected-date">预约日期：{{ selectedSchedule.date }}</span>
        </div>

        <form @submit.prevent="submitReservation" class="reservation-form">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">姓名 <span class="required">*</span></label>
              <div class="input-wrapper">
                <span class="input-icon">👤</span>
                <input
                    type="text"
                    v-model="reservationForm.name"
                    @blur="validateName"
                    class="form-input"
                    :class="{ error: formErrors.name }"
                    placeholder="请输入您的姓名"
                />
              </div>
              <span class="error-tip" v-if="formErrors.name">{{ formErrors.name }}</span>
            </div>

            <div class="form-group">
              <label class="form-label">手机号码 <span class="required">*</span></label>
              <div class="input-wrapper">
                <span class="input-icon">📞</span>
                <input
                    type="tel"
                    v-model="reservationForm.phone"
                    @blur="validatePhone"
                    class="form-input"
                    :class="{ error: formErrors.phone }"
                    placeholder="11位手机号码"
                />
              </div>
              <span class="error-tip" v-if="formErrors.phone">{{ formErrors.phone }}</span>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label class="form-label">身份证号码 <span class="required">*</span></label>
              <div class="input-wrapper">
                <span class="input-icon">🆔</span>
                <input
                    type="text"
                    v-model="reservationForm.idCard"
                    @blur="validateIdCard"
                    class="form-input"
                    :class="{ error: formErrors.idCard }"
                    placeholder="18位身份证号码"
                />
              </div>
              <span class="error-tip" v-if="formErrors.idCard">{{ formErrors.idCard }}</span>
            </div>

            <div class="form-group">
              <label class="form-label">预约人数 <span class="required">*</span></label>
              <div class="input-wrapper">
                <span class="input-icon">👥</span>
                <input
                    type="number"
                    v-model="reservationForm.visitors"
                    @blur="validateVisitors"
                    class="form-input"
                    :class="{ error: formErrors.visitors }"
                    min="1"
                    max="10"
                />
              </div>
              <span class="error-tip" v-if="formErrors.visitors">{{ formErrors.visitors }}</span>
            </div>
          </div>

          <div class="error-message global" v-if="errorMessage">
            <span>⚠️</span> {{ errorMessage }}
          </div>

          <button type="submit" class="submit-btn" :disabled="submitting">
            <span v-if="submitting">⏳ 提交中...</span>
            <span v-else>📋 确认预约</span>
          </button>
        </form>
      </div>
    </div>

    <!-- 预约成功弹窗 -->
    <div v-if="reservationSuccess" class="success-modal" @click="makeAnotherReservation">
      <div class="success-card" @click.stop>
        <div class="success-icon">✓</div>
        <h2 class="success-title">预约成功！</h2>
        <p class="success-message">您的预约已成功提交</p>

        <div class="reservation-info">
          <div class="info-row">
            <span class="row-label">预约码</span>
            <span class="row-value code">{{ reservationCode }}</span>
          </div>
          <div class="info-row">
            <span class="row-label">博物馆</span>
            <span class="row-value">{{ museum?.name }}</span>
          </div>
          <div class="info-row">
            <span class="row-label">预约日期</span>
            <span class="row-value">{{ selectedSchedule?.date }}</span>
          </div>
          <div class="info-row">
            <span class="row-label">预约时段</span>
            <span class="row-value">全天开放</span>
          </div>
          <div class="info-row">
            <span class="row-label">预约人数</span>
            <span class="row-value">{{ reservationForm.visitors }}人</span>
          </div>
        </div>

        <div class="success-actions">
          <button class="action-btn secondary" @click="makeAnotherReservation">
            继续预约
          </button>
          <button class="action-btn primary" @click="goBack">
            返回列表
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.museum-detail-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0.5rem 0;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 2rem;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background: transparent;
  border: none;
  font-size: 0.9rem;
  color: #888;
  cursor: pointer;
  padding: 0.5rem 0;
  transition: all 0.2s ease;
}

.back-btn:hover {
  color: #b45f2b;
  transform: translateX(-4px);
}

.back-icon {
  font-size: 1.1rem;
}

.page-title {
  font-size: 1.3rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
  text-align: center;
}

.header-spacer {
  width: 70px;
}

/* 主要内容区 */
.main-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* 卡片通用样式 */
.info-card, .schedule-card, .form-card {
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 1rem 1.5rem;
  background: #faf8f5;
  border-bottom: 1px solid #f0ebe4;
}

.card-icon {
  font-size: 1.2rem;
}

.card-header h2 {
  font-size: 1rem;
  font-weight: 600;
  color: #2c2416;
  margin: 0;
  flex: 1;
}

.selected-date {
  font-size: 0.8rem;
  color: #b45f2b;
  background: rgba(217, 179, 130, 0.1);
  padding: 0.25rem 0.75rem;
  border-radius: 40px;
}

/* 信息网格 */
.info-grid {
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.info-item {
  display: flex;
  gap: 0.8rem;
  align-items: flex-start;
}

.info-item.full-width {
  flex-direction: column;
}

.info-icon {
  font-size: 1.1rem;
  flex-shrink: 0;
}

.info-text {
  flex: 1;
}

.info-label {
  display: block;
  font-size: 0.7rem;
  color: #aaa;
  margin-bottom: 0.2rem;
}

.info-value {
  font-size: 0.9rem;
  color: #4a4a4a;
  line-height: 1.5;
}

.info-value.price {
  color: #b45f2b;
  font-weight: 500;
}

/* 日期选择网格 */
.schedules-grid {
  padding: 1.5rem;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1rem;
}

.schedule-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  background: #faf8f5;
  border-radius: 20px;
  border: 1px solid #f0ebe4;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.schedule-item:hover:not(.disabled) {
  border-color: #d9b382;
  background: #f5f0ea;
  transform: translateY(-2px);
}

.schedule-item.selected {
  border-color: #b45f2b;
  background: rgba(217, 179, 130, 0.1);
}

.schedule-item.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #f5f5f5;
}

.schedule-date {
  text-align: center;
  min-width: 60px;
}

.date-day {
  display: block;
  font-size: 1.4rem;
  font-weight: 700;
  color: #2c2416;
  line-height: 1.2;
}

.date-month {
  font-size: 0.7rem;
  color: #aaa;
}

.schedule-info {
  flex: 1;
}

.schedule-time {
  font-size: 0.85rem;
  font-weight: 500;
  color: #2c2416;
  margin-bottom: 0.25rem;
}

.schedule-remaining {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.remaining-label {
  font-size: 0.7rem;
  color: #aaa;
}

.remaining-count {
  font-size: 0.8rem;
  font-weight: 600;
  color: #4caf50;
}

.remaining-count.low {
  color: #f44336;
}

.disabled-badge, .selected-badge {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  font-size: 0.6rem;
  padding: 0.2rem 0.5rem;
  border-radius: 20px;
}

.disabled-badge {
  background: #e0e0e0;
  color: #999;
}

.selected-badge {
  background: #b45f2b;
  color: white;
}

.empty-schedules {
  text-align: center;
  padding: 2rem;
}

.empty-icon {
  font-size: 2rem;
  margin-bottom: 0.5rem;
}

.empty-schedules p {
  color: #999;
  font-size: 0.85rem;
}

/* 表单样式 */
.reservation-form {
  padding: 1.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
  margin-bottom: 1rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-size: 0.85rem;
  font-weight: 500;
  color: #4a4a4a;
}

.required {
  color: #e53e3e;
}

.input-wrapper {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  font-size: 0.9rem;
  color: #bbb;
}

.form-input {
  width: 100%;
  padding: 0.8rem 1rem 0.8rem 2.5rem;
  border: 1px solid #e0d8d0;
  border-radius: 16px;
  font-size: 0.9rem;
  transition: all 0.2s ease;
}

.form-input:focus {
  outline: none;
  border-color: #d9b382;
  box-shadow: 0 0 0 3px rgba(217, 179, 130, 0.1);
}

.form-input.error {
  border-color: #e53e3e;
}

.error-tip {
  font-size: 0.7rem;
  color: #e53e3e;
}

.error-message.global {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: #ffebee;
  border-radius: 16px;
  color: #c62828;
  font-size: 0.8rem;
}

.submit-btn {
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
  margin-top: 0.5rem;
}

.submit-btn:hover:not(:disabled) {
  background: #9a4e22;
  transform: translateY(-2px);
  box-shadow: 0 6px 14px rgba(180, 95, 43, 0.25);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 3rem 2rem;
  background: white;
  border-radius: 28px;
  border: 1px solid #f0ebe4;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 3px solid #f0ebe4;
  border-top-color: #d9b382;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
  margin: 0 auto 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #999;
  font-size: 0.9rem;
}

/* 成功弹窗 */
.success-modal {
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
}

.success-card {
  background: white;
  border-radius: 32px;
  padding: 2rem;
  max-width: 420px;
  width: 90%;
  text-align: center;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.2);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.success-icon {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #4caf50, #2e7d32);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2rem;
  margin: 0 auto 1rem;
}

.success-title {
  font-size: 1.4rem;
  font-weight: 600;
  color: #2c2416;
  margin-bottom: 0.5rem;
}

.success-message {
  color: #888;
  font-size: 0.85rem;
  margin-bottom: 1.5rem;
}

.reservation-info {
  background: #faf8f5;
  border-radius: 20px;
  padding: 1rem;
  margin-bottom: 1.5rem;
  text-align: left;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 0.5rem 0;
  border-bottom: 1px solid #f0ebe4;
}

.info-row:last-child {
  border-bottom: none;
}

.row-label {
  font-size: 0.8rem;
  color: #aaa;
}

.row-value {
  font-size: 0.85rem;
  font-weight: 500;
  color: #2c2416;
}

.row-value.code {
  font-family: monospace;
  color: #b45f2b;
}

.success-actions {
  display: flex;
  gap: 1rem;
}

.action-btn {
  flex: 1;
  padding: 0.7rem;
  border-radius: 60px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn.primary {
  background: #b45f2b;
  border: none;
  color: white;
}

.action-btn.primary:hover {
  background: #9a4e22;
}

.action-btn.secondary {
  background: #faf8f5;
  border: 1px solid #e0d8d0;
  color: #888;
}

.action-btn.secondary:hover {
  border-color: #d9b382;
  color: #b45f2b;
}

/* 响应式 */
@media (max-width: 700px) {
  .schedules-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .form-row {
    grid-template-columns: 1fr;
    gap: 0.8rem;
  }
}

@media (max-width: 768px) {
  .museum-detail-container {
    padding: 0;
  }

  .page-header {
    margin-bottom: 1rem;
  }

  .page-title {
    font-size: 1.1rem;
  }

  .header-spacer {
    width: 50px;
  }

  .info-grid, .schedules-grid, .reservation-form {
    padding: 1rem;
  }

  .schedule-item {
    padding: 0.8rem;
  }

  .date-day {
    font-size: 1.1rem;
  }

  .success-card {
    padding: 1.5rem;
  }

  .success-actions {
    flex-direction: column;
  }
}
</style>