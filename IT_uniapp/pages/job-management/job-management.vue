<template>
  <view class="job-management-container">
    <view class="tabs">
      <view 
        class="tab-item" 
        :class="{ active: currentTab === 0 }" 
        @click="switchTab(0)"
      >
        <text class="tab-text">全部投递</text>
      </view>
      <view 
        class="tab-item" 
        :class="{ active: currentTab === 1 }" 
        @click="switchTab(1)"
      >
        <text class="tab-text">面试邀请</text>
      </view>
      <view 
        class="tab-item" 
        :class="{ active: currentTab === 2 }" 
        @click="switchTab(2)"
      >
        <text class="tab-text">已获offer</text>
      </view>
    </view>

    <view class="job-list">
      <view v-if="filteredJobs.length === 0" class="empty-state">
        <text class="empty-icon">📭</text>
        <text class="empty-text">暂无记录</text>
      </view>
      
      <view 
        v-for="job in filteredJobs" 
        :key="job.id" 
        class="job-item"
        @click="viewJobDetail(job.positionId)"
      >
        <view class="job-header">
          <text class="job-title">{{ job.jobPosition?.title || '职位名称' }}</text>
          <view class="job-status" :class="getStatusClass(job.status)">
            {{ getStatusText(job.status) }}
          </view>
        </view>
        
        <view class="job-info">
          <text class="info-item">💰 {{ formatSalary(job.jobPosition) }}</text>
          <text class="info-item">📍 {{ job.jobPosition?.workCity || '地点' }}</text>
        </view>
        
        <view class="job-company">
          <text class="company-name">{{ job.jobPosition?.companyName || '公司名称' }}</text>
        </view>
        
        <view class="job-time">
          <text class="time-text">投递时间: {{ formatDate(job.deliveryTime) }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'

const currentTab = ref(0)
const jobs = ref([])

const switchTab = (index) => {
  currentTab.value = index
}

const filteredJobs = computed(() => {
  if (currentTab.value === 0) {
    return jobs.value
  } else if (currentTab.value === 1) {
    return jobs.value.filter(job => job.status === 3)
  } else {
    return jobs.value.filter(job => job.status === 4)
  }
})

const getStatusText = (status) => {
  const statusMap = {
    0: '待查看',
    1: '感兴趣',
    2: '通过初筛',
    3: '面试中',
    4: '已录用',
    5: '不合适'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status) => {
  const classMap = {
    0: 'status-pending',
    1: 'status-interested',
    2: 'status-screened',
    3: 'status-interview',
    4: 'status-hired',
    5: 'status-rejected'
  }
  return classMap[status] || 'status-default'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  
  let formattedDateStr = dateStr
  if (typeof dateStr === 'string' && dateStr.includes(' ')) {
    formattedDateStr = dateStr.replace(' ', 'T')
  }
  
  const date = new Date(formattedDateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const formatSalary = (jobPosition) => {
  if (!jobPosition) return '薪资面议'
  
  const { salaryMin, salaryMax, salaryUnit } = jobPosition
  
  if (salaryMin && salaryMax) {
    return `${salaryMin}-${salaryMax}${salaryUnit || 'K'}`
  } else if (salaryMin) {
    return `${salaryMin}${salaryUnit || 'K'}起`
  } else if (salaryMax) {
    return `${salaryMax}${salaryUnit || 'K'}以下`
  } else {
    return '薪资面议'
  }
}

const viewJobDetail = (jobId) => {
  if (jobId) {
    uni.navigateTo({
      url: `/pages/job-detail/job-detail?id=${jobId}`
    })
  }
}

const fetchJobs = async () => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }

    const response = await uni.request({
      url: 'http://localhost:8080/api/delivery/my-deliveries',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      jobs.value = data.data
    } else {
      jobs.value = []
    }
  } catch (error) {
    uni.showToast({
      title: '获取数据失败',
      icon: 'none'
    })
  }
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
.job-management-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 20rpx 0;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  position: relative;
}

.tab-item.active {
  color: #2c7be5;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60rpx;
  height: 4rpx;
  background: #2c7be5;
  border-radius: 2rpx;
}

.tab-text {
  font-size: 28rpx;
  font-weight: 500;
}

.job-list {
  padding: 20rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.empty-icon {
  font-size: 120rpx;
  margin-bottom: 20rpx;
  opacity: 0.5;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}

.job-item {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
}

.job-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.job-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  flex: 1;
  margin-right: 20rpx;
}

.job-status {
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-size: 24rpx;
  font-weight: 500;
  white-space: nowrap;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-interview {
  background: #d1ecf1;
  color: #0c5460;
}

.status-offer {
  background: #d4edda;
  color: #155724;
}

.status-rejected {
  background: #f8d7da;
  color: #721c24;
}

.status-interested {
  background: #d1ecf1;
  color: #0c5460;
}

.status-screened {
  background: #d4edda;
  color: #155724;
}

.status-hired {
  background: #c3e6cb;
  color: #155724;
}

.status-default {
  background: #e2e3e5;
  color: #383d41;
}

.job-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.info-item {
  font-size: 26rpx;
  color: #666;
  background: #f8f9fa;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
}

.job-company {
  margin-bottom: 15rpx;
}

.company-name {
  font-size: 28rpx;
  color: #555;
}

.job-time {
  border-top: 1rpx solid #f0f0f0;
  padding-top: 15rpx;
}

.time-text {
  font-size: 24rpx;
  color: #999;
}
</style>
