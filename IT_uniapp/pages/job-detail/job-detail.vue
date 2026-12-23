<template>
  <view class="job-detail-container">
    <announcement-bar />
    
    <scroll-view class="content" scroll-y="true" v-if="jobDetail">
      <view class="job-info-card">
        <view class="job-title">{{ jobDetail.title }}</view>
        <view class="salary">{{ jobDetail.salaryMin }}-{{ jobDetail.salaryMax }}{{ jobDetail.salaryUnit }}</view>
        <view class="job-tags">
          <view class="tag">{{ jobDetail.workCity }}</view>
          <view class="tag">{{ jobDetail.experienceRequired }}</view>
          <view class="tag">{{ jobDetail.educationRequired }}</view>
          <view class="tag">{{ jobDetail.workType }}</view>
        </view>
        <view class="publish-info">
          <text>发布于 {{ formatPublishTime(jobDetail.publishTime) }}</text>
          <text>浏览 {{ jobDetail.viewCount }}次</text>
        </view>
      </view>

      <view class="company-card">
        <view class="company-header">
          <view class="company-logo">
            <image v-if="jobDetail.companyLogo" :src="jobDetail.companyLogo" mode="aspectFit"></image>
            <text v-else class="logo-placeholder">企</text>
          </view>
          <view class="company-info">
            <view class="company-name">{{ jobDetail.companyName }}</view>
          </view>
        </view>
      </view>

      <view class="description-card">
        <view class="card-title">职位描述</view>
        <view class="description-content">{{ jobDetail.description }}</view>
      </view>

      <view class="requirements-card">
        <view class="card-title">任职要求</view>
        <view class="requirements-content">{{ jobDetail.requirements }}</view>
      </view>

      <view class="bottom-spacer"></view>
    </scroll-view>

    <view class="loading" v-if="loading">
      <text>加载中...</text>
    </view>

    <view class="error-message" v-if="error">
      <text>{{ error }}</text>
    </view>

    <view class="bottom-bar">
      <view class="collect-btn" @click="toggleCollect">
        <text class="collect-icon">{{ isCollected ? '❤️' : '🤍' }}</text>
        <text class="collect-text">{{ isCollected ? '已收藏' : '收藏' }}</text>
      </view>
      <view class="chat-btn" @click="chat">
        <text>在线沟通</text>
      </view>
      <view class="apply-btn" :class="{ 'delivered': hasDelivered }" @click="applyJob">
        <text>{{ hasDelivered ? '已投递' : '立即投递' }}</text>
      </view>
    </view>

    <DeliveryResume 
      :visible="deliveryVisible" 
      :position-id="jobDetail?.id"
      @close="handleDeliveryClose"
      @success="handleDeliverySuccess"
    />
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import DeliveryResume from '@/components/delivery-resume/delivery-resume.vue'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const jobId = ref('')
const jobDetail = ref(null)
const loading = ref(false)
const error = ref('')
const isCollected = ref(false)
const hasDelivered = ref(false)
const deliveryVisible = ref(false)

const fetchJobDetail = async () => {
  try {
    loading.value = true
    error.value = ''
    
    const response = await uni.request({
      url: `http://localhost:8080/api/job/detail/${jobId.value}`,
      method: 'GET',
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      jobDetail.value = data.data
      await checkCollectStatus()
      await checkDeliveryStatus()
    } else {
      error.value = data.message || '获取职位详情失败'
    }
  } catch (err) {
    error.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}

const checkCollectStatus = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    isCollected.value = false
    return
  }
  
  try {
    const response = await uni.request({
      url: `http://localhost:8080/api/job-collect/check?positionId=${Number(jobId.value)}`,
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + token
      }
    })
    
    const data = response.data
    if (data.code === 200) {
      isCollected.value = data.data
    }
  } catch (err) {
  }
}

const checkDeliveryStatus = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    hasDelivered.value = false
    return
  }
  
  try {
    const response = await uni.request({
      url: `http://localhost:8080/api/delivery/check?positionId=${Number(jobId.value)}`,
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + token
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      hasDelivered.value = data.data.hasDelivered
    }
  } catch (err) {
  }
}

const formatPublishTime = (time) => {
  if (!time) return ''
  
  let formattedTime = time
  if (typeof time === 'string' && time.includes(' ')) {
    formattedTime = time.replace(' ', 'T')
  }
  
  const date = new Date(formattedTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const toggleCollect = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    setTimeout(() => {
      uni.navigateTo({
        url: '/pages/login/login'
      })
    }, 1500)
    return
  }
  
  try {
    if (isCollected.value) {
      const response = await uni.request({
        url: 'http://localhost:8080/api/job-collect/remove',
        method: 'DELETE',
        header: {
          'Content-Type': 'application/json',
          'Authorization': 'Bearer ' + token
        },
        data: {
          positionId: Number(jobId.value)
        }
      })
      
      const data = response.data
      if (data.code === 200) {
        isCollected.value = false
        uni.showToast({
          title: '取消收藏成功',
          icon: 'success'
        })
      } else {
        uni.showToast({
          title: data.message || '取消收藏失败',
          icon: 'none'
        })
      }
    } else {
      const response = await uni.request({
        url: 'http://localhost:8080/api/job-collect/add',
        method: 'POST',
        header: {
          'Content-Type': 'application/json',
          'Authorization': 'Bearer ' + token
        },
        data: {
          positionId: Number(jobId.value)
        }
      })
      
      const data = response.data
      if (data.code === 200) {
        isCollected.value = true
        uni.showToast({
          title: '收藏成功',
          icon: 'success'
        })
      } else {
        uni.showToast({
          title: data.message || '收藏失败',
          icon: 'none'
        })
      }
    }
  } catch (err) {
    uni.showToast({
      title: '网络错误，请稍后重试',
      icon: 'none'
    })
  }
}

const applyJob = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    setTimeout(() => {
      uni.navigateTo({
        url: '/pages/login/login'
      })
    }, 1500)
    return
  }
  
  if (hasDelivered.value) {
    uni.showToast({
      title: '您已投递过该职位',
      icon: 'none'
    })
    return
  }
  
  deliveryVisible.value = true
}

const handleDeliveryClose = () => {
  deliveryVisible.value = false
}

const handleDeliverySuccess = () => {
  hasDelivered.value = true
  deliveryVisible.value = false
}

const chat = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    setTimeout(() => {
      uni.navigateTo({
        url: '/pages/login/login'
      })
    }, 1500)
    return
  }
  
  uni.navigateTo({
    url: `/pages/chat/chat?positionId=${jobId.value}`
  })
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || {}
  jobId.value = options.id
  
  if (jobId.value) {
    fetchJobDetail()
  } else {
    error.value = '职位ID不存在'
  }
})
</script>

<style scoped>
.job-detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 30rpx;
  background-color: #fff;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.back-btn {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-icon {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
}

.header-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.content {
  height: calc(100vh - 200rpx);
  padding: 20rpx;
}

.job-info-card {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
}

.job-title {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.salary {
  font-size: 44rpx;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 20rpx;
}

.job-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
  margin-bottom: 20rpx;
}

.tag {
  padding: 8rpx 20rpx;
  background-color: #f0f0f0;
  border-radius: 8rpx;
  font-size: 24rpx;
  color: #666;
}

.publish-info {
  display: flex;
  justify-content: space-between;
  font-size: 24rpx;
  color: #999;
}

.company-card {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
}

.company-header {
  display: flex;
  align-items: center;
  margin-bottom: 20rpx;
}

.company-logo {
  width: 100rpx;
  height: 100rpx;
  border-radius: 16rpx;
  background-color: #667eea;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20rpx;
  overflow: hidden;
}

.company-logo image {
  width: 100%;
  height: 100%;
}

.logo-placeholder {
  font-size: 40rpx;
  color: #fff;
  font-weight: bold;
}

.company-info {
  flex: 1;
}

.company-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.company-tags {
  display: flex;
  gap: 20rpx;
  font-size: 24rpx;
  color: #999;
}

.company-description {
  font-size: 28rpx;
  color: #666;
  line-height: 1.6;
}

.description-card,
.requirements-card {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
}

.card-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.description-content,
.requirements-content {
  font-size: 28rpx;
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
}

.bottom-spacer {
  height: 40rpx;
}

.loading,
.error-message {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 120rpx 20rpx;
  font-size: 28rpx;
}

.loading {
  color: #667eea;
}

.error-message {
  color: #ff6b6b;
}

.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  background-color: #fff;
  padding: 20rpx 30rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
  gap: 20rpx;
}

.collect-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 120rpx;
  padding: 10rpx 0;
  border: 1rpx solid #e0e0e0;
  border-radius: 12rpx;
}

.collect-icon {
  font-size: 40rpx;
  margin-bottom: 5rpx;
}

.collect-text {
  font-size: 24rpx;
  color: #666;
}

.chat-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
  padding: 25rpx 0;
  border-radius: 12rpx;
  font-size: 32rpx;
  font-weight: bold;
}

.apply-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 25rpx 0;
  border-radius: 12rpx;
  font-size: 32rpx;
  font-weight: bold;
}

.apply-btn.delivered {
  background: linear-gradient(135deg, #4caf50 0%, #45a049 100%);
}
</style>
