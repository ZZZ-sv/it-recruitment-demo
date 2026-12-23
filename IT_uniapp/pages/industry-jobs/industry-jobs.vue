<template>
  <view class="industry-jobs-container">
    <view class="jobs-list">
      <view v-for="job in jobs" :key="job.id" class="job-item" @click="viewJobDetail(job)">
        <view class="job-header">
          <view class="job-title">{{ job.title }}</view>
          <view class="job-salary">{{ job.salaryMin }}-{{ job.salaryMax }}{{ job.salaryUnit }}</view>
        </view>
        <view class="job-company">{{ job.companyName }}</view>
        <view class="job-tags">
          <view class="tag">{{ job.experienceRequired }}</view>
          <view class="tag">{{ job.educationRequired }}</view>
          <view class="tag">{{ job.workCity }}</view>
        </view>
        <view class="job-footer">
          <view class="company-size">{{ job.companySize }}</view>
          <view class="publish-time">{{ formatPublishTime(job.publishTime) }}</view>
        </view>
      </view>
      <view v-if="jobs.length === 0 && !loading" class="no-data">
        <text>暂无相关岗位</text>
      </view>
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const industryName = ref('')
const jobs = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const fetchJobsByIndustry = async () => {
  try {
    loading.value = true
    const response = await uni.request({
      url: 'http://localhost:8080/api/job/by-category',
      method: 'GET',
      data: {
        category: industryName.value,
        page: currentPage.value,
        pageSize: pageSize.value
      },
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      if (currentPage.value === 1) {
        jobs.value = data.data.list
      } else {
        jobs.value = [...jobs.value, ...data.data.list]
      }
      total.value = data.data.total
    }
  } catch (error) {
    uni.showToast({
      title: '获取岗位失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

const formatPublishTime = (time) => {
  if (!time) return ''
  
  let formattedTime = time
  if (typeof time === 'string' && time.includes(' ')) {
    formattedTime = time.replace(' ', 'T')
  }
  
  const date = new Date(formattedTime)
  const now = new Date()
  const diff = now - date
  
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)
  
  if (minutes < 60) {
    return `${minutes}分钟前`
  } else if (hours < 24) {
    return `${hours}小时前`
  } else if (days < 7) {
    return `${days}天前`
  } else {
    const month = date.getMonth() + 1
    const day = date.getDate()
    return `${month}月${day}日`
  }
}

const viewJobDetail = (job) => {
  uni.navigateTo({
    url: `/pages/job-detail/job-detail?id=${job.id}`
  })
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPageInstance = pages[pages.length - 1]
  const options = currentPageInstance.options || currentPageInstance.$page.options
  
  if (options && options.industryName) {
    industryName.value = decodeURIComponent(options.industryName)
    uni.setNavigationBarTitle({
      title: industryName.value + '岗位'
    })
    fetchJobsByIndustry()
  }
})
</script>

<style scoped>
.industry-jobs-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  display: flex;
  align-items: center;
  padding: 20rpx;
  background-color: #fff;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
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
  color: #333;
}

.title {
  flex: 1;
  text-align: center;
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-right: 60rpx;
}

.jobs-list {
  padding: 20rpx;
}

.job-item {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15rpx;
}

.job-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.job-salary {
  font-size: 32rpx;
  font-weight: bold;
  color: #ff6b6b;
}

.job-company {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 15rpx;
}

.job-tags {
  display: flex;
  gap: 15rpx;
  margin-bottom: 15rpx;
  flex-wrap: wrap;
}

.tag {
  background-color: #e6e9ff;
  color: #667eea;
  padding: 8rpx 16rpx;
  border-radius: 60rpx;
  font-size: 24rpx;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  font-size: 24rpx;
  color: #999;
}

.no-data {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 120rpx 20rpx;
  color: #999;
  font-size: 28rpx;
}

.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 120rpx 20rpx;
  color: #667eea;
  font-size: 28rpx;
}
</style>
