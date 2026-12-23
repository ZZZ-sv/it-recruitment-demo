<template>
  <view v-if="visible" class="delivery-modal-overlay" @click="handleOverlayClick">
    <view class="delivery-modal" @click.stop>
      <view class="modal-header">
        <text class="modal-title">投递简历</text>
        <view class="close-btn" @click="handleClose">×</view>
      </view>

      <view class="modal-body">
        <view v-if="loading" class="loading-container">
          <view class="loading-spinner"></view>
          <text class="loading-text">加载中...</text>
        </view>

        <view v-else-if="errorMessage" class="error-container">
          <text class="error-message">{{ errorMessage }}</text>
          <view class="btn btn-retry" @click="fetchResumes">重试</view>
        </view>

        <view v-else-if="resumes.length === 0" class="empty-container">
          <text class="empty-message">您还没有创建任何简历</text>
          <view class="btn btn-create" @click="goToCreateResume">立即创建</view>
        </view>

        <view v-else class="resume-list">
          <view v-for="resume in resumes" :key="resume.id" 
               class="resume-item" 
               :class="{ 'selected': selectedResumeId === resume.id }"
               @click="selectResume(resume.id)">
            <view class="resume-item-header">
              <view class="resume-info">
                <text class="resume-name">{{ resume.resumeName }}</text>
                <text class="resume-name-label">{{ resume.name || '未填写姓名' }}</text>
              </view>
              <view v-if="selectedResumeId === resume.id" class="selected-icon">✓</view>
            </view>
            <view class="resume-item-body">
              <view class="resume-detail">
                <text class="detail-label">电话：</text>
                <text class="detail-value">{{ resume.phone || '未填写' }}</text>
              </view>
              <view class="resume-detail">
                <text class="detail-label">邮箱：</text>
                <text class="detail-value">{{ resume.email || '未填写' }}</text>
              </view>
              <view v-if="resume.isDefault" class="default-badge">默认简历</view>
            </view>
          </view>
        </view>
      </view>

      <view class="modal-footer">
        <view class="btn btn-cancel" @click="handleClose">取消</view>
        <view class="btn btn-confirm" 
              :class="{ 'disabled': !selectedResumeId || submitting }"
              @click="handleConfirm">
          {{ submitting ? '投递中...' : '确认投递' }}
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  positionId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['close', 'success'])

const resumes = ref([])
const loading = ref(false)
const errorMessage = ref('')
const selectedResumeId = ref(null)
const submitting = ref(false)

const fetchResumes = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const token = uni.getStorageSync('token')
    const response = await uni.request({
      url: 'http://localhost:8080/api/resume/list',
      method: 'GET',
      header: {
        'Authorization': `Bearer ${token}`
      }
    })
    
    const data = response.data
    if (data.code === 200) {
      resumes.value = data.data || []
      const defaultResume = resumes.value.find(r => r.isDefault)
      if (defaultResume) {
        selectedResumeId.value = defaultResume.id
      } else if (resumes.value.length > 0) {
        selectedResumeId.value = resumes.value[0].id
      }
    } else {
      errorMessage.value = data.message || '获取简历列表失败'
    }
  } catch (error) {
    errorMessage.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}

const selectResume = (resumeId) => {
  selectedResumeId.value = resumeId
}

const handleConfirm = async () => {
  if (!selectedResumeId.value) {
    uni.showToast({
      title: '请选择简历',
      icon: 'none'
    })
    return
  }

  submitting.value = true
  try {
    const token = uni.getStorageSync('token')
    
    const response = await uni.request({
      url: 'http://localhost:8080/api/delivery/deliver',
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: {
        positionId: props.positionId,
        resumeId: selectedResumeId.value
      }
    })

    const data = response.data
    
    if (data.code === 200) {
      uni.showToast({
        title: '投递成功',
        icon: 'success'
      })
      emit('success')
      handleClose()
    } else {
      uni.showToast({
        title: data.message || '投递失败',
        icon: 'none'
      })
    }
  } catch (error) {
    uni.showToast({
      title: '网络错误，请稍后重试',
      icon: 'none'
    })
  } finally {
    submitting.value = false
  }
}

const handleClose = () => {
  emit('close')
}

const handleOverlayClick = () => {
  handleClose()
}

const goToCreateResume = () => {
  handleClose()
  uni.navigateTo({
    url: '/pages/create-resume/create-resume'
  })
}

watch(() => props.visible, (newVal) => {
  if (newVal) {
    fetchResumes()
  }
})
</script>

<style scoped>
.delivery-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.delivery-modal {
  background: white;
  border-radius: 16rpx;
  width: 90%;
  max-width: 600rpx;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.15);
}

.modal-header {
  padding: 30rpx;
  border-bottom: 1rpx solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-title {
  font-size: 36rpx;
  color: #333;
  font-weight: 600;
}

.close-btn {
  width: 50rpx;
  height: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  color: #999;
  cursor: pointer;
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 30rpx;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 40rpx;
}

.loading-spinner {
  width: 60rpx;
  height: 60rpx;
  border: 4rpx solid #f3f3f3;
  border-top: 4rpx solid #1890ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20rpx;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  color: #666;
  font-size: 28rpx;
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 40rpx;
}

.error-message {
  color: #ff4d4f;
  font-size: 28rpx;
  margin-bottom: 30rpx;
  text-align: center;
}

.btn-retry {
  background-color: #1890ff;
  color: white;
  padding: 16rpx 40rpx;
  border-radius: 8rpx;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80rpx 40rpx;
}

.empty-message {
  color: #999;
  font-size: 28rpx;
  margin-bottom: 30rpx;
}

.btn-create {
  background-color: #52c41a;
  color: white;
  padding: 16rpx 40rpx;
  border-radius: 8rpx;
}

.resume-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.resume-item {
  border: 2rpx solid #e8e8e8;
  border-radius: 12rpx;
  padding: 30rpx;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.resume-item.selected {
  border-color: #1890ff;
  background-color: #e6f7ff;
}

.resume-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.resume-info {
  flex: 1;
}

.resume-name {
  font-size: 32rpx;
  color: #333;
  font-weight: 600;
  display: block;
  margin-bottom: 8rpx;
}

.resume-name-label {
  font-size: 28rpx;
  color: #666;
}

.selected-icon {
  width: 48rpx;
  height: 48rpx;
  background-color: #1890ff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  font-weight: bold;
}

.resume-item-body {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.resume-detail {
  display: flex;
  font-size: 26rpx;
}

.detail-label {
  color: #999;
  min-width: 100rpx;
}

.detail-value {
  color: #666;
  flex: 1;
}

.default-badge {
  display: inline-block;
  padding: 4rpx 16rpx;
  background-color: #52c41a;
  color: white;
  border-radius: 8rpx;
  font-size: 24rpx;
  align-self: flex-start;
}

.modal-footer {
  padding: 30rpx;
  border-top: 1rpx solid #e8e8e8;
  display: flex;
  justify-content: flex-end;
  gap: 24rpx;
}

.btn {
  padding: 20rpx 48rpx;
  border: none;
  border-radius: 8rpx;
  font-size: 28rpx;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #666;
}

.btn-confirm {
  background-color: #1890ff;
  color: white;
}

.btn-confirm.disabled {
  background-color: #d9d9d9;
  color: #999;
}
</style>
