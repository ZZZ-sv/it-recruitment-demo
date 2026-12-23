<template>
  <view class="recommend-jobs-container">
    <view class="jobs-list">
      <view v-for="job in sortedJobs" :key="job.positionId" class="job-item" @click="viewJobDetail(job)">
        <view class="job-header">
          <view class="job-title">{{ job.positionName }}</view>
          <view class="job-salary">{{ job.minSalary }}-{{ job.maxSalary }}K/月</view>
        </view>
        <view class="job-company">{{ job.companyName }}</view>
        <view class="job-tags">
          <view class="tag">{{ job.workExperience }}</view>
          <view class="tag">{{ job.education }}</view>
          <view class="tag">{{ job.city }}</view>
        </view>
        <view class="job-footer">
          <view class="company-size">{{ job.category }}</view>
          <view class="match-score" v-if="job.similarityScore">
            <text class="score-label">匹配度:</text>
            <text class="score-value">{{ (job.similarityScore * 100).toFixed(0) }}%</text>
          </view>
        </view>
        <view class="recommend-reason" v-if="job.recommendReason">
          <text class="reason-icon">💡</text>
          <text class="reason-text">{{ job.recommendReason }}</text>
        </view>
      </view>
      <view v-if="jobs.length === 0 && !loading" class="no-data">
        <text>登录后查看智能推荐</text>
      </view>
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

const jobs = ref([])
const loading = ref(false)

const sortedJobs = computed(() => {
  return [...jobs.value].sort((a, b) => {
    const scoreA = a.similarityScore || 0
    const scoreB = b.similarityScore || 0
    return scoreB - scoreA
  })
})

const viewJobDetail = (job) => {
  uni.navigateTo({
    url: `/pages/job-detail/job-detail?id=${job.positionId}`
  })
}

const fetchRecommendJobs = async () => {
  try {
    loading.value = true
    const token = uni.getStorageSync('token')
    
    if (!token) {
      jobs.value = []
      return
    }
    
    const response = await uni.request({
      url: 'http://localhost:8080/api/recommendation/jobs',
      method: 'GET',
      data: {
        topN: 20
      },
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
    jobs.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRecommendJobs()
})
</script>

<style scoped>
.recommend-jobs-container {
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
  align-items: center;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 10rpx;
}

.company-size {
  flex: 1;
}

.match-score {
  display: flex;
  align-items: center;
  gap: 5rpx;
}

.score-label {
  font-size: 24rpx;
  color: #999;
}

.score-value {
  font-size: 28rpx;
  font-weight: bold;
  color: #667eea;
}

.recommend-reason {
  background-color: #f8f9ff;
  border-left: 4rpx solid #667eea;
  padding: 15rpx;
  border-radius: 8rpx;
  margin-top: 10rpx;
  display: flex;
  align-items: flex-start;
  gap: 10rpx;
}

.reason-icon {
  font-size: 28rpx;
  flex-shrink: 0;
}

.reason-text {
  font-size: 24rpx;
  color: #666;
  line-height: 1.5;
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
