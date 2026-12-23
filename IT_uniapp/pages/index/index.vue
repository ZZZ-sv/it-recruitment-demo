<template>
  <view class="jobseeker-home">
    <announcement-bar />
    
    <!-- 顶部导航栏 -->
    <view class="header">
      <view class="search-bar">
        <text class="search-icon">🔍</text>
        <input type="text" v-model="searchKeyword" placeholder="搜索职位、公司、关键词" class="search-input" @confirm="handleSearch" />
      </view>
      <view class="search-btn" @click="handleSearch">
        <text>搜索</text>
      </view>
    </view>

    <!-- 轮播图区域 -->
    <view class="carousel-section">
      <swiper 
        class="carousel-swiper" 
        :indicator-dots="true" 
        :autoplay="true" 
        :interval="2000" 
        :duration="500"
        indicator-color="rgba(255, 255, 255, 0.5)"
        indicator-active-color="#667eea"
        circular
      >
        <swiper-item v-for="(item, index) in carousels" :key="item.id">
          <image 
            :src="getImageUrl(item.imageUrl)" 
            class="carousel-image" 
            mode="aspectFill"
            @click="handleCarouselClick(item)"
          />
          <view class="carousel-caption" v-if="item.title">
            <text class="carousel-title">{{ item.title }}</text>
          </view>
        </swiper-item>
      </swiper>
      <view v-if="carousels.length === 0" class="carousel-empty">
        <text>暂无轮播图</text>
      </view>
    </view>

    <!-- 职位分类 -->
    <view class="category-section">
      <view class="section-title">热门行业</view>
      <scroll-view class="category-scroll" scroll-x="true" show-scrollbar="false">
        <view class="category-list">
          <view v-for="industry in industries" :key="industry.id" class="category-item" @click="navigateToIndustryJobs(industry)">
            <view class="category-icon">{{ getIndustryIcon(industry.industryName) }}</view>
            <view class="category-name">{{ industry.industryName }}</view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 推荐职位 -->
    <view class="recommend-section">
      <view class="section-header">
        <view class="section-title">为你推荐</view>
        <view class="section-more" @click="navigateToRecommendJobs">查看更多</view>
      </view>
      <view class="recommend-list">
        <view v-for="job in recommendJobs" :key="job.positionId" class="job-card" @click="viewJobDetail(job, 'recommend')">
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
          <view class="job-info">
            <view class="company-size">{{ job.category }}</view>
            <view class="recommend-reason" v-if="job.recommendReason">{{ job.recommendReason }}</view>
          </view>
        </view>
        <view v-if="recommendJobs.length === 0 && !recommendLoading" class="no-data">
          <text>登录后查看智能推荐</text>
        </view>
        <view v-if="recommendLoading" class="loading">
          <text>加载中...</text>
        </view>
      </view>
    </view>

    <!-- 最新职位 -->
    <view class="latest-section">
      <view class="section-header">
        <view class="section-title">最新职位</view>
        <view class="section-more" @click="navigateToPositionList">查看更多</view>
      </view>
      <view class="latest-list">
        <view v-for="job in latestJobs" :key="job.id" class="job-item" @click="viewJobDetail(job, 'latest')">
          <view class="job-left">
            <view class="job-title">{{ job.title }}</view>
            <view class="job-company">{{ job.companyName }}</view>
            <view class="job-tags">
              <view class="tag">{{ job.experienceRequired }}</view>
              <view class="tag">{{ job.educationRequired }}</view>
            </view>
          </view>
          <view class="job-right">
            <view class="job-salary">{{ job.salaryMin }}-{{ job.salaryMax }}{{ job.salaryUnit }}</view>
            <view class="publish-time">{{ formatPublishTime(job.publishTime) }}</view>
          </view>
        </view>
        <view v-if="latestJobs.length === 0 && !loading" class="no-data">
          <text>暂无最新职位</text>
        </view>
        <view v-if="loading" class="loading">
          <text>加载中...</text>
        </view>
      </view>
    </view>

    <!-- AI客服机器人图标 -->
    <view 
      class="ai-chat-float-button"
      :style="{ left: buttonPosition.left + 'px', top: buttonPosition.top + 'px' }"
      @touchstart="handleTouchStart"
      @touchmove="handleTouchMove"
      @touchend="handleTouchEnd"
      @click="goToChat"
    >
      <image src="/static/aiChat.jpg" class="ai-chat-icon" mode="aspectFill" />
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const searchKeyword = ref('')
const carousels = ref([])
const latestJobs = ref([])
const industries = ref([])
const recommendJobs = ref([])
const loading = ref(false)
const recommendLoading = ref(false)

const buttonPosition = ref({
  left: 0,
  top: 0
})

const isDragging = ref(false)
const startX = ref(0)
const startY = ref(0)
const buttonWidth = 100
const buttonHeight = 100
const screenWidth = ref(0)
const screenHeight = ref(0)

const handleTouchStart = (e) => {
  isDragging.value = true
  startX.value = e.touches[0].clientX - buttonPosition.value.left
  startY.value = e.touches[0].clientY - buttonPosition.value.top
}

const handleTouchMove = (e) => {
  if (!isDragging.value) return
  
  const currentX = e.touches[0].clientX - startX.value
  const currentY = e.touches[0].clientY - startY.value
  
  buttonPosition.value.left = currentX
  buttonPosition.value.top = currentY
}

const handleTouchEnd = () => {
  if (!isDragging.value) return
  isDragging.value = false
  
  const { left, top } = buttonPosition.value
  const halfWidth = buttonWidth / 2
  
  if (left < screenWidth.value / 2) {
    buttonPosition.value.left = 0
  } else {
    buttonPosition.value.left = screenWidth.value - buttonWidth
  }
  
  if (top < 0) {
    buttonPosition.value.top = 0
  } else if (top > screenHeight.value - buttonHeight) {
    buttonPosition.value.top = screenHeight.value - buttonHeight
  }
}

const initButtonPosition = () => {
  const systemInfo = uni.getSystemInfoSync()
  screenWidth.value = systemInfo.windowWidth
  screenHeight.value = systemInfo.windowHeight
  
  buttonPosition.value = {
    left: screenWidth.value - buttonWidth,
    top: screenHeight.value - buttonHeight - 200
  }
}

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return `http://localhost:8080${url}`
}

const fetchCarousels = async () => {
  try {
    const response = await uni.request({
      url: 'http://localhost:8080/api/carousel/enabled',
      method: 'GET',
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      carousels.value = data.data
    }
  } catch (error) {
  }
}

const fetchIndustries = async () => {
  try {
    const response = await uni.request({
      url: 'http://localhost:8080/api/industry/all',
      method: 'GET',
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      if (data.data.length <= 10) {
        industries.value = data.data
      } else {
        industries.value = data.data.slice(0, 10)
      }
    }
  } catch (error) {
  }
}

const fetchLatestJobs = async () => {
  try {
    loading.value = true
    const response = await uni.request({
      url: 'http://localhost:8080/api/job/latest',
      method: 'GET',
      data: {
        page: 1,
        pageSize: 3
      },
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data && data.data.list) {
      latestJobs.value = data.data.list
    }
  } catch (error) {
  } finally {
    loading.value = false
  }
}

const fetchRecommendJobs = async () => {
  try {
    recommendLoading.value = true
    const token = uni.getStorageSync('token')
    
    if (!token) {
      recommendJobs.value = []
      return
    }
    
    const response = await uni.request({
      url: 'http://localhost:8080/api/recommendation/jobs',
      method: 'GET',
      data: {
        topN: 3
      },
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      recommendJobs.value = data.data
    } else {
      recommendJobs.value = []
    }
  } catch (error) {
    recommendJobs.value = []
  } finally {
    recommendLoading.value = false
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

const handleCarouselClick = (item) => {
}

const viewJobDetail = (job, type) => {
  const jobId = type === 'recommend' ? job.positionId : job.id
  uni.navigateTo({
    url: `/pages/job-detail/job-detail?id=${jobId}`
  })
}

const navigateToPositionList = () => {
  uni.switchTab({
    url: '/pages/position-list/position-list'
  })
}

const navigateToRecommendJobs = () => {
  uni.navigateTo({
    url: '/pages/recommend-jobs/recommend-jobs'
  })
}

const navigateToIndustryJobs = (industry) => {
  uni.navigateTo({
    url: `/pages/industry-jobs/industry-jobs?industryName=${encodeURIComponent(industry.industryName)}`
  })
}

const getIndustryIcon = (industryName) => {
  const iconMap = {
    '互联网': '💻',
    '金融': '💰',
    '教育': '📚',
    '医疗': '🏥',
    '制造业': '🏭',
    '零售': '🛒',
    '物流': '🚚',
    '计算机软件': '💾',
    '大数据/云计算': '☁️',
    '电子商务/媒体': '📱',
    '其他': '📋'
  }
  return iconMap[industryName] || '📋'
}

const goToChat = () => {
  uni.navigateTo({
    url: '/pages/ai-chat/ai-chat'
  })
}

const handleSearch = () => {
  if (!searchKeyword.value || !searchKeyword.value.trim()) {
    uni.showToast({
      title: '请输入搜索关键词',
      icon: 'none'
    })
    return
  }

  const keyword = searchKeyword.value.trim()
  uni.setStorageSync('searchKeyword', keyword)
  uni.navigateTo({
    url: '/pages/search-result/search-result'
  })
}

onMounted(() => {
  initButtonPosition()
  fetchCarousels()
  fetchIndustries()
  fetchLatestJobs()
  fetchRecommendJobs()
})
</script>

<style scoped>
.jobseeker-home {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

/* 顶部导航栏 */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx;
  background-color: #fff;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.search-bar {
  display: flex;
  align-items: center;
  background-color: #f0f0f0;
  border-radius: 60rpx;
  padding: 15rpx 20rpx;
  flex: 1;
  margin-right: 20rpx;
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

/* 轮播图区域 */
.carousel-section {
  width: 100%;
  height: 360rpx;
  background-color: #f5f5f5;
  margin-bottom: 20rpx;
}

.carousel-swiper {
  width: 100%;
  height: 100%;
}

.carousel-image {
  width: 100%;
  height: 100%;
  display: block;
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
  padding: 30rpx 20rpx 20rpx;
}

.carousel-title {
  color: #fff;
  font-size: 28rpx;
  font-weight: 500;
}

.carousel-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 360rpx;
  background-color: #f5f5f5;
  color: #999;
  font-size: 28rpx;
}

/* 职位分类 */
.category-section {
  background-color: #fff;
  padding: 30rpx 20rpx;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.category-scroll {
  width: 100%;
  white-space: nowrap;
}

.category-list {
  display: inline-flex;
  padding-right: 20rpx;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 140rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.category-icon {
  font-size: 60rpx;
  margin-bottom: 10rpx;
}

.category-name {
  font-size: 26rpx;
  color: #666;
  text-align: center;
}

/* 推荐职位 */
.recommend-section {
  background-color: #fff;
  padding: 30rpx 20rpx;
  margin-bottom: 20rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-more {
  font-size: 26rpx;
  color: #667eea;
}

.recommend-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.job-card {
  background-color: #fafafa;
  border-radius: 20rpx;
  padding: 25rpx;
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
}

.tag {
  background-color: #e6e9ff;
  color: #667eea;
  padding: 8rpx 16rpx;
  border-radius: 60rpx;
  font-size: 24rpx;
}

.job-info {
  display: flex;
  justify-content: space-between;
  font-size: 24rpx;
  color: #999;
}

.recommend-reason {
  color: #667eea;
  font-size: 22rpx;
}

/* 最新职位 */
.latest-section {
  background-color: #fff;
  padding: 30rpx 20rpx;
}

.latest-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.job-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx;
  border-radius: 15rpx;
  background-color: #fafafa;
}

.job-left {
  flex: 1;
}

.job-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10rpx;
}

.no-data {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 20rpx;
  color: #999;
  font-size: 28rpx;
}

.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 20rpx;
  color: #667eea;
  font-size: 28rpx;
}

/* AI客服机器人图标 */
.ai-chat-float-button {
  position: fixed;
  width: 100rpx;
  height: 100rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4rpx 20rpx rgba(102, 126, 234, 0.4);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: left 0.3s ease, top 0.3s ease;
}

.ai-chat-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  border: 4rpx solid #fff;
}
</style>