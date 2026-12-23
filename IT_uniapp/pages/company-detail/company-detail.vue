<template>
  <view class="company-detail-page">
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>

    <view v-else-if="company" class="main-content">
      <view class="content-section company-info-section">
        <view class="section-header">
          <text class="section-title">企业基本信息</text>
          <view class="favorite-btn" :class="{ 'favorited': isFavorited }" @click="handleFavorite">
            <text class="btn-icon">{{ isFavorited ? '★' : '☆' }}</text>
            <text class="btn-text">{{ isFavorited ? '已收藏' : '收藏企业' }}</text>
          </view>
        </view>
        
        <view class="company-header">
          <view class="company-logo">
            <image :src="company.logo || '/static/yhtouxiang.png'" class="logo-img" mode="aspectFill"></image>
          </view>
          <view class="company-info">
            <text class="company-name">{{ company.companyName }}</text>
            <text class="company-status">状态：{{ company.status === 1 ? '正常' : '异常' }}</text>
          </view>
        </view>
        
        <view class="company-details">
          <view class="detail-item">
            <text class="detail-label">行业：</text>
            <text class="detail-value">{{ company.industry || '暂无' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">规模：</text>
            <text class="detail-value">{{ company.scale || '暂无' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">融资阶段：</text>
            <text class="detail-value">{{ company.financingStage || '暂无' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">城市：</text>
            <text class="detail-value">{{ company.city || '暂无' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">地址：</text>
            <text class="detail-value">{{ company.address || '暂无' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">联系电话：</text>
            <text class="detail-value">{{ company.contactPhone || '暂无' }}</text>
          </view>
          <view class="detail-item">
            <text class="detail-label">联系邮箱：</text>
            <text class="detail-value">{{ company.contactEmail || '暂无' }}</text>
          </view>
        </view>
        
        <view class="company-description">
          <text class="block-title">企业介绍</text>
          <text class="block-text">{{ company.description || '暂无企业介绍' }}</text>
        </view>
      </view>

      <view class="content-section jobs-section">
        <text class="section-title">企业职位</text>
        <view v-if="jobs.length > 0" class="jobs-list">
          <view v-for="job in jobs" :key="job.id" class="job-card" @click="goToJobDetail(job.id)">
            <view class="job-header">
              <text class="job-title">{{ job.title }}</text>
              <text class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</text>
            </view>
            <view class="job-tags">
              <text class="job-tag">{{ job.workCity }}</text>
              <text class="job-tag">{{ formatExperience(job.experienceRequired) }}</text>
              <text class="job-tag">{{ job.educationRequired }}</text>
              <text class="job-tag">{{ job.workType }}</text>
            </view>
            <view class="job-footer">
              <text class="job-time">{{ formatTime(job.publishTime) }}</text>
              <text class="job-views">{{ job.viewCount }} 次浏览</text>
            </view>
          </view>
        </view>
        <view v-else class="no-jobs">
          <text class="no-jobs-text">该企业暂无已发布的职位</text>
        </view>
        <view v-if="total > pageSize" class="pagination">
          <view class="pagination-btn" :class="{ disabled: currentPage === 1 }" @click="changePage(currentPage - 1)">上一页</view>
          <text class="pagination-info">{{ currentPage }} / {{ totalPages }}</text>
          <view class="pagination-btn" :class="{ disabled: currentPage === totalPages }" @click="changePage(currentPage + 1)">下一页</view>
        </view>
      </view>
    </view>

    <view v-else class="error-container">
      <text class="error-icon">❌</text>
      <text class="error-text">企业不存在或已被删除</text>
      <view class="back-btn" @click="goBack">返回</view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'

const company = ref(null)
const jobs = ref([])
const loading = ref(true)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const isFavorited = ref(false)
const companyId = ref('')

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value)
})

const formatSalary = (min, max, unit) => {
  if (!min && !max) return '薪资面议'
  if (!unit) unit = 'K'
  if (min && max) {
    return `${min}-${max}${unit}`
  }
  return min ? `${min}+${unit}` : `${max}${unit}`
}

const formatExperience = (exp) => {
  if (!exp) return '经验不限'
  return exp
}

const formatTime = (time) => {
  if (!time) return ''
  
  let formattedTime = time
  if (typeof time === 'string' && time.includes(' ')) {
    formattedTime = time.replace(' ', 'T')
  }
  
  const date = new Date(formattedTime)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) return '今天发布'
  if (days === 1) return '昨天发布'
  if (days < 7) return `${days}天前发布`
  
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const goToJobDetail = (jobId) => {
  uni.navigateTo({
    url: `/pages/job-detail/job-detail?id=${jobId}`
  })
}

const goBack = () => {
  uni.navigateBack()
}

const changePage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  fetchJobs()
}

const handleFavorite = async () => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      uni.navigateTo({
        url: '/pages/login/login'
      })
      return
    }

    let apiUrl = ''
    let method = ''
    let successMessage = ''

    if (isFavorited.value) {
      apiUrl = 'http://localhost:8080/api/company-collect/remove'
      method = 'DELETE'
      successMessage = '取消收藏成功'
    } else {
      apiUrl = 'http://localhost:8080/api/company-collect/add'
      method = 'POST'
      successMessage = '收藏成功'
    }

    const response = await uni.request({
      url: apiUrl,
      method: method,
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: {
        companyId: company.value.id
      }
    })

    const data = response.data
    if (data.code === 200) {
      isFavorited.value = !isFavorited.value
      uni.showToast({
        title: successMessage,
        icon: 'success'
      })
    } else {
      uni.showToast({
        title: data.message || '操作失败',
        icon: 'none'
      })
    }
  } catch (error) {
    uni.showToast({
      title: '操作失败，请重试',
      icon: 'none'
    })
  }
}

const checkFavoriteStatus = async () => {
  try {
    const token = uni.getStorageSync('token')
    if (!token || !company.value) return

    const response = await uni.request({
      url: `http://localhost:8080/api/company-collect/check?companyId=${company.value.id}`,
      method: 'GET',
      header: {
        'Authorization': `Bearer ${token}`
      }
    })

    const data = response.data
    if (data.code === 200) {
      isFavorited.value = data.data
    }
  } catch (error) {
  }
}

const fetchCompanyDetail = async () => {
  try {
    const response = await uni.request({
      url: `http://localhost:8080/api/company/detail/${companyId.value}`,
      method: 'GET'
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      company.value = data.data
      await checkFavoriteStatus()
    } else {
      company.value = null
    }
  } catch (error) {
    company.value = null
  }
}

const fetchJobs = async () => {
  try {
    const response = await uni.request({
      url: `http://localhost:8080/api/job/company/${companyId.value}?page=${currentPage.value}&pageSize=${pageSize.value}`,
      method: 'GET'
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      jobs.value = data.data.list || []
      total.value = data.data.total || 0
    } else {
      jobs.value = []
      total.value = 0
    }
  } catch (error) {
    jobs.value = []
    total.value = 0
  }
}

onMounted(async () => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options
  
  if (options.id) {
    companyId.value = options.id
    await fetchCompanyDetail()
    await fetchJobs()
  }
  
  loading.value = false
})
</script>

<style scoped>
.company-detail-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 40rpx;
}

.loading-spinner {
  width: 100rpx;
  height: 100rpx;
  border: 8rpx solid #f3f3f3;
  border-top: 8rpx solid #1976d2;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 40rpx;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  color: #666;
  font-size: 32rpx;
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 40rpx;
}

.error-icon {
  font-size: 120rpx;
  margin-bottom: 40rpx;
}

.error-text {
  color: #666;
  font-size: 32rpx;
  margin-bottom: 40rpx;
}

.back-btn {
  padding: 20rpx 40rpx;
  background-color: white;
  border: 2rpx solid #e0e0e0;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #666;
}

.main-content {
  display: flex;
  flex-direction: column;
}

.content-section {
  background: white;
  padding: 40rpx;
  border-radius: 16rpx;
  margin: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 36rpx;
  color: #333;
  font-weight: bold;
  margin-bottom: 30rpx;
  display: block;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
}

.favorite-btn {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 16rpx 32rpx;
  background-color: #4caf50;
  border-radius: 12rpx;
  font-size: 28rpx;
  font-weight: 500;
}

.favorite-btn .btn-icon {
  color: white;
  font-size: 32rpx;
}

.favorite-btn .btn-text {
  color: white;
}

.favorite-btn.favorited {
  background-color: #ff9800;
}

.company-header {
  display: flex;
  gap: 30rpx;
  margin-bottom: 30rpx;
}

.company-logo {
  width: 160rpx;
  height: 160rpx;
  border-radius: 16rpx;
  overflow: hidden;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.company-logo .logo-img {
  width: 100%;
  height: 100%;
}

.company-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.company-name {
  font-size: 36rpx;
  color: #333;
  font-weight: 600;
  margin-bottom: 20rpx;
}

.company-status {
  font-size: 28rpx;
  color: #666;
}

.company-details {
  margin-bottom: 30rpx;
}

.detail-item {
  display: flex;
  margin-bottom: 24rpx;
  font-size: 30rpx;
}

.detail-label {
  color: #999;
  min-width: 160rpx;
  font-weight: 500;
}

.detail-value {
  color: #333;
  flex: 1;
}

.company-description {
  margin-top: 40rpx;
}

.block-title {
  font-size: 32rpx;
  color: #333;
  font-weight: 600;
  margin-bottom: 20rpx;
  display: block;
}

.block-text {
  color: #666;
  font-size: 28rpx;
  line-height: 1.8;
}

.jobs-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.job-card {
  padding: 30rpx;
  background-color: #f9f9f9;
  border-radius: 16rpx;
  border: 2rpx solid #e0e0e0;
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.job-title {
  font-size: 32rpx;
  color: #333;
  font-weight: 600;
  flex: 1;
}

.job-salary {
  font-size: 32rpx;
  color: #f44336;
  font-weight: bold;
}

.job-tags {
  display: flex;
  gap: 15rpx;
  margin-bottom: 20rpx;
  flex-wrap: wrap;
}

.job-tag {
  padding: 10rpx 20rpx;
  background-color: #e3f2fd;
  color: #1976d2;
  border-radius: 8rpx;
  font-size: 24rpx;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 24rpx;
  color: #999;
}

.no-jobs {
  text-align: center;
  padding: 80rpx 40rpx;
}

.no-jobs-text {
  color: #999;
  font-size: 28rpx;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 30rpx;
  margin-top: 40rpx;
}

.pagination-btn {
  padding: 16rpx 32rpx;
  background-color: white;
  border: 2rpx solid #e0e0e0;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #666;
}

.pagination-btn.disabled {
  opacity: 0.5;
}

.pagination-info {
  font-size: 28rpx;
  color: #666;
}
</style>
