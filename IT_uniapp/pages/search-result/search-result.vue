<template>
  <view class="search-result-page">
    <view class="search-section">
      <view class="search-container">
        <text class="search-icon">🔍</text>
        <input type="text" v-model="searchKeyword" placeholder="请输入职位或企业名称" class="search-input" @confirm="handleSearch" />
        <view class="search-btn" @click="handleSearch">
          <text>搜索</text>
        </view>
      </view>
    </view>

    <view class="tabs-section">
      <view class="tab-item" :class="{ active: activeTab === 'job' }" @click="switchTab('job')">
        <text>职位</text>
      </view>
      <view class="tab-item" :class="{ active: activeTab === 'company' }" @click="switchTab('company')">
        <text>企业</text>
      </view>
    </view>

    <view class="results-section">
      <view class="results-header">
        <text class="results-title">搜索结果</text>
        <text class="results-count">共找到 {{ total }} 个{{ activeTab === 'job' ? '职位' : '企业' }}</text>
      </view>

      <scroll-view class="scroll-view" scroll-y="true" @scrolltolower="loadMore" lower-threshold="100">
        <view v-if="activeTab === 'job'">
          <view v-if="jobList.length > 0" class="job-list">
            <view v-for="job in jobList" :key="job.id" class="job-card" @click="goToJobDetail(job.id)">
              <view class="job-header">
                <text class="job-title">{{ job.title }}</text>
                <text class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</text>
              </view>
              <view class="job-company">
                <text class="company-name">{{ job.companyName }}</text>
              </view>
              <view class="job-tags">
                <text class="tag">{{ job.workCity }}</text>
                <text class="tag">{{ job.workType }}</text>
                <text class="tag">{{ job.educationRequired }}</text>
                <text class="tag">{{ formatExperience(job.experienceRequired) }}</text>
              </view>
              <view class="job-footer">
                <text class="publish-time">{{ formatPublishTime(job.publishTime) }}</text>
                <text class="view-count">{{ job.viewCount || 0 }}人浏览</text>
              </view>
            </view>
          </view>
          <view v-else class="no-results">
            <text class="no-data-icon">🔍</text>
            <text class="no-data-text">暂无相关职位</text>
            <text class="hint-text">试试其他关键词或调整筛选条件</text>
          </view>
        </view>

        <view v-if="activeTab === 'company'">
          <view v-if="companyList.length > 0" class="company-list">
            <view v-for="company in companyList" :key="company.id" class="company-card" @click="goToCompanyDetail(company.id)">
              <view class="company-header">
                <view class="company-logo">
                  <image v-if="company.logo" :src="getImageUrl(company.logo)" class="company-logo-img" mode="aspectFill"></image>
                  <view v-else class="default-logo">{{ company.companyName.charAt(0) }}</view>
                </view>
                <view class="company-info">
                  <text class="company-name">{{ company.companyName }}</text>
                  <view class="company-tags">
                    <text class="tag">{{ company.industry }}</text>
                    <text class="tag">{{ company.scale }}</text>
                    <text class="tag">{{ company.financingStage }}</text>
                  </view>
                </view>
              </view>
              <view class="company-location">
                <text class="location-icon">📍</text>
                <text>{{ company.city }}</text>
                <text v-if="company.address" class="address">{{ company.address }}</text>
              </view>
              <view class="company-description">
                <text>{{ company.description || '暂无企业介绍' }}</text>
              </view>
              <view class="company-footer">
                <text class="create-time">入驻时间：{{ formatCreateTime(company.createTime) }}</text>
                <text class="view-jobs-btn">查看职位</text>
              </view>
            </view>
          </view>
          <view v-else class="no-results">
            <text class="no-data-icon">🏢</text>
            <text class="no-data-text">暂无相关企业</text>
            <text class="hint-text">试试其他关键词或调整筛选条件</text>
          </view>
        </view>

        <view v-if="loading" class="loading">
          <text>加载中...</text>
        </view>
        <view v-if="!loading && (jobList.length > 0 || companyList.length > 0) && (jobList.length >= total || companyList.length >= total)" class="no-more">
          <text>没有更多了</text>
        </view>
      </scroll-view>

      <view v-if="total > pageSize" class="pagination">
        <view class="page-btn" :class="{ disabled: currentPage === 1 }" @click="changePage(currentPage - 1)">上一页</view>
        <text class="page-info">第 {{ currentPage }} 页 / 共 {{ totalPages }} 页</text>
        <view class="page-btn" :class="{ disabled: currentPage === totalPages }" @click="changePage(currentPage + 1)">下一页</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'

const searchKeyword = ref('')
const activeTab = ref('job')
const jobList = ref([])
const companyList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const loading = ref(false)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const formatSalary = (min, max, unit) => {
  if (!min && !max) return '薪资面议'
  if (!unit) unit = '元/月'
  if (min && max) {
    return `${min}-${max} ${unit}`
  }
  return min ? `${min}+ ${unit}` : `${max} ${unit}`
}

const formatExperience = (exp) => {
  if (!exp) return '经验不限'
  return exp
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

const formatCreateTime = (time) => {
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

const switchTab = (tab) => {
  activeTab.value = tab
  currentPage.value = 1
  if (tab === 'job') {
    jobList.value = []
  } else {
    companyList.value = []
  }
  if (searchKeyword.value) {
    handleSearch()
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value || !searchKeyword.value.trim()) {
    uni.showToast({
      title: '请输入搜索关键词',
      icon: 'none'
    })
    return
  }

  const keyword = searchKeyword.value.trim()
  currentPage.value = 1

  try {
    loading.value = true

    if (activeTab.value === 'job') {
      jobList.value = []
      const response = await uni.request({
        url: `http://localhost:8080/api/public/search/jobs?keyword=${encodeURIComponent(keyword)}&page=${currentPage.value}&pageSize=${pageSize.value}`,
        method: 'GET',
        header: {
          'Content-Type': 'application/json'
        }
      })

      const data = response.data
      if (data.code === 200 && data.data) {
        jobList.value = data.data.list || []
        total.value = data.data.total || 0
      } else {
        uni.showToast({
          title: data.message || '搜索失败',
          icon: 'none'
        })
      }
    } else {
      companyList.value = []
      const response = await uni.request({
        url: `http://localhost:8080/api/public/search/companies?keyword=${encodeURIComponent(keyword)}&page=${currentPage.value}&pageSize=${pageSize.value}`,
        method: 'GET',
        header: {
          'Content-Type': 'application/json'
        }
      })

      const data = response.data
      if (data.code === 200 && data.data) {
        companyList.value = data.data.list || []
        total.value = data.data.total || 0
      } else {
        uni.showToast({
          title: data.message || '搜索失败',
          icon: 'none'
        })
      }
    }
  } catch (error) {
    uni.showToast({
      title: '搜索失败，请稍后重试',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  if (loading.value) return
  const currentList = activeTab.value === 'job' ? jobList.value : companyList.value
  if (currentList.length >= total.value) return
  
  currentPage.value++
  handleSearch()
}

const changePage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  handleSearch()
}

const goToJobDetail = (jobId) => {
  uni.navigateTo({
    url: `/pages/job-detail/job-detail?id=${jobId}`
  })
}

const goToCompanyDetail = (companyId) => {
  uni.navigateTo({
    url: `/pages/company-detail/company-detail?id=${companyId}`
  })
}

const searchJobsAndCompanies = async (keyword) => {
  if (!keyword || !keyword.trim()) {
    return { hasJobs: false, hasCompanies: false }
  }

  try {
    loading.value = true
    currentPage.value = 1
    jobList.value = []
    companyList.value = []

    const [jobsResponse, companiesResponse] = await Promise.all([
      uni.request({
        url: `http://localhost:8080/api/public/search/jobs?keyword=${encodeURIComponent(keyword)}&page=1&pageSize=${pageSize.value}`,
        method: 'GET',
        header: {
          'Content-Type': 'application/json'
        }
      }),
      uni.request({
        url: `http://localhost:8080/api/public/search/companies?keyword=${encodeURIComponent(keyword)}&page=1&pageSize=${pageSize.value}`,
        method: 'GET',
        header: {
          'Content-Type': 'application/json'
        }
      })
    ])

    const jobsData = jobsResponse.data
    const companiesData = companiesResponse.data

    let hasJobs = false
    let hasCompanies = false

    if (jobsData.code === 200 && jobsData.data) {
      jobList.value = jobsData.data.list || []
      hasJobs = jobList.value.length > 0
    }

    if (companiesData.code === 200 && companiesData.data) {
      companyList.value = companiesData.data.list || []
      hasCompanies = companyList.value.length > 0
    }

    if (hasJobs && hasCompanies) {
      activeTab.value = 'job'
      total.value = jobsData.data.total || 0
    } else if (hasJobs) {
      activeTab.value = 'job'
      total.value = jobsData.data.total || 0
    } else if (hasCompanies) {
      activeTab.value = 'company'
      total.value = companiesData.data.total || 0
    } else {
      activeTab.value = 'job'
      total.value = 0
    }

    return { hasJobs, hasCompanies }
  } catch (error) {
    uni.showToast({
      title: '搜索失败，请稍后重试',
      icon: 'none'
    })
    return { hasJobs: false, hasCompanies: false }
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  const storedKeyword = uni.getStorageSync('searchKeyword')
  if (storedKeyword) {
    searchKeyword.value = storedKeyword
    uni.removeStorageSync('searchKeyword')
    await searchJobsAndCompanies(searchKeyword.value)
  }
})

onShow(async () => {
  const storedKeyword = uni.getStorageSync('searchKeyword')
  if (storedKeyword && storedKeyword !== searchKeyword.value) {
    searchKeyword.value = storedKeyword
    uni.removeStorageSync('searchKeyword')
    currentPage.value = 1
    jobList.value = []
    companyList.value = []
    await searchJobsAndCompanies(searchKeyword.value)
  }
})
</script>

<style scoped>
.search-result-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 40rpx;
}

.search-section {
  padding: 30rpx 20rpx;
  background-color: #fff;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.search-container {
  display: flex;
  align-items: center;
  background-color: #f0f0f0;
  border-radius: 60rpx;
  padding: 15rpx 20rpx;
}

.search-icon {
  font-size: 32rpx;
  margin-right: 10rpx;
  color: #999;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
  background: transparent;
  border: none;
}

.search-btn {
  background-color: #667eea;
  color: #fff;
  padding: 15rpx 30rpx;
  border-radius: 60rpx;
  font-size: 28rpx;
}

.tabs-section {
  display: flex;
  padding: 20rpx;
  background-color: #fff;
  margin-bottom: 20rpx;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx;
  font-size: 28rpx;
  color: #666;
  border-bottom: 4rpx solid transparent;
}

.tab-item.active {
  color: #667eea;
  border-bottom-color: #667eea;
  font-weight: bold;
}

.results-section {
  padding: 0 20rpx;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding: 0 10rpx;
}

.results-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.results-count {
  font-size: 26rpx;
  color: #666;
}

.scroll-view {
  height: calc(100vh - 300rpx);
}

.job-list,
.company-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.job-card {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.job-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 6rpx;
  height: 100%;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.job-card:active::before {
  opacity: 1;
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;
}

.job-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #1a1a1a;
  line-height: 1.4;
  max-width: 420rpx;
}

.job-salary {
  font-size: 36rpx;
  font-weight: 700;
  color: #ff6b6b;
  line-height: 1.4;
  flex-shrink: 0;
}

.job-company {
  display: flex;
  align-items: center;
  margin-bottom: 18rpx;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.company-name {
  font-size: 28rpx;
  color: #667eea;
  font-weight: 500;
}

.job-tags {
  display: flex;
  gap: 12rpx;
  margin-bottom: 20rpx;
  flex-wrap: wrap;
}

.tag {
  padding: 6rpx 14rpx;
  background: linear-gradient(135deg, #f5f7ff 0%, #e8ecff 100%);
  color: #667eea;
  border-radius: 8rpx;
  font-size: 24rpx;
  font-weight: 500;
  border: 1rpx solid #e0e7ff;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}

.publish-time {
  font-size: 24rpx;
  color: #999;
  display: flex;
  align-items: center;
}

.publish-time::before {
  content: '🕐';
  margin-right: 6rpx;
  font-size: 20rpx;
}

.view-count {
  font-size: 24rpx;
  color: #999;
  display: flex;
  align-items: center;
}

.view-count::before {
  content: '👁️';
  margin-right: 6rpx;
  font-size: 20rpx;
}

.company-card {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 28rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.company-header {
  display: flex;
  align-items: flex-start;
  margin-bottom: 20rpx;
}

.company-logo {
  width: 88rpx;
  height: 88rpx;
  border-radius: 12rpx;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 2rpx 8rpx rgba(102, 126, 234, 0.3);
}

.company-logo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.default-logo {
  color: white;
  font-size: 40rpx;
  font-weight: bold;
}

.company-info {
  flex: 1;
  margin-left: 20rpx;
  min-width: 0;
}

.company-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 12rpx;
  display: block;
}

.company-tags {
  display: flex;
  gap: 10rpx;
  flex-wrap: wrap;
}

.company-location {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
  font-size: 26rpx;
  color: #666;
  padding: 8rpx 0;
}

.location-icon {
  margin-right: 8rpx;
  font-size: 24rpx;
}

.address {
  margin-left: 8rpx;
  color: #999;
}

.company-description {
  margin-bottom: 20rpx;
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.company-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}

.create-time {
  font-size: 24rpx;
  color: #999;
}

.view-jobs-btn {
  color: #667eea;
  font-size: 26rpx;
  font-weight: 500;
  padding: 8rpx 20rpx;
  background: linear-gradient(135deg, #f5f7ff 0%, #e8ecff 100%);
  border-radius: 8rpx;
}

.no-results {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 20rpx;
}

.no-data-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.no-data-text {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 10rpx;
}

.hint-text {
  font-size: 24rpx;
  color: #999;
}

.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 20rpx;
  color: #667eea;
  font-size: 28rpx;
}

.no-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx 20rpx;
  color: #999;
  font-size: 24rpx;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20rpx;
  margin-top: 30rpx;
  padding: 20rpx;
  background: white;
  border-radius: 20rpx;
}

.page-btn {
  padding: 15rpx 30rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 10rpx;
  font-size: 26rpx;
}

.page-btn.disabled {
  background: #ccc;
}

.page-info {
  color: #666;
  font-size: 26rpx;
}
</style>
