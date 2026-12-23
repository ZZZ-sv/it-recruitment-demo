<template>
  <view class="position-list-container">
    <announcement-bar />
    
    <!-- 顶部导航栏 -->
    <view class="header">
      <view class="search-bar">
        <text class="search-icon">🔍</text>
        <input type="text" v-model="searchKeyword" placeholder="搜索职位或企业" class="search-input" @confirm="handleSearch" />
      </view>
      <view class="filter-btn" @click="handleSearch">
        <text>搜索</text>
      </view>
    </view>

    <!-- 筛选标签栏 -->
    <view class="filter-tabs">
      <view class="tab filter-tab" @click="showFilterPopup = true">
        <text>筛选</text>
        <text class="filter-icon">⚙️</text>
      </view>
      <view class="tab" :class="{ active: activeFilter === 'all' }" @click="handleFilter('all')">全部</view>
      <view class="tab" :class="{ active: activeFilter === 'fresh' }" @click="handleFilter('fresh')">应届生</view>
      <view class="tab" :class="{ active: activeFilter === 'experience' }" @click="handleFilter('experience')">经验不限</view>
      <view class="tab" :class="{ active: activeFilter === 'fulltime' }" @click="handleFilter('fulltime')">全职</view>
    </view>

    <!-- 筛选弹窗 -->
    <view class="filter-popup" v-if="showFilterPopup" @click.self="closeFilterPopup">
      <view class="filter-content" @click.stop>
        <view class="filter-body">
          <view class="filter-left">
            <view class="left-item" :class="{ active: activeLeftTab === 'education' }" @click="activeLeftTab = 'education'">学历要求</view>
            <view class="left-item" :class="{ active: activeLeftTab === 'salary' }" @click="activeLeftTab = 'salary'">薪资范围</view>
            <view class="left-item" :class="{ active: activeLeftTab === 'experience' }" @click="activeLeftTab = 'experience'">工作经验</view>
            <view class="left-item" :class="{ active: activeLeftTab === 'workType' }" @click="activeLeftTab = 'workType'">工作性质</view>
          </view>
          <view class="filter-right">
            <view class="right-content" v-if="activeLeftTab === 'education'">
              <view class="right-item" :class="{ active: selectedEducation === '' }" @click="selectEducation('')">不限</view>
              <view class="right-item" :class="{ active: selectedEducation === '本科' }" @click="selectEducation('本科')">本科</view>
              <view class="right-item" :class="{ active: selectedEducation === '硕士' }" @click="selectEducation('硕士')">硕士</view>
              <view class="right-item" :class="{ active: selectedEducation === '博士' }" @click="selectEducation('博士')">博士</view>
              <view class="right-item" :class="{ active: selectedEducation === '大专' }" @click="selectEducation('大专')">大专</view>
              <view class="right-item" :class="{ active: selectedEducation === '高中' }" @click="selectEducation('高中')">高中</view>
            </view>
            <view class="right-content" v-if="activeLeftTab === 'salary'">
              <view class="right-item" :class="{ active: selectedSalary === '' }" @click="selectSalary('')">不限</view>
              <view class="right-item" :class="{ active: selectedSalary === '5k以下' }" @click="selectSalary('5k以下')">5k以下</view>
              <view class="right-item" :class="{ active: selectedSalary === '5k-10k' }" @click="selectSalary('5k-10k')">5k-10k</view>
              <view class="right-item" :class="{ active: selectedSalary === '10k-15k' }" @click="selectSalary('10k-15k')">10k-15k</view>
              <view class="right-item" :class="{ active: selectedSalary === '15k-20k' }" @click="selectSalary('15k-20k')">15k-20k</view>
              <view class="right-item" :class="{ active: selectedSalary === '20k-30k' }" @click="selectSalary('20k-30k')">20k-30k</view>
              <view class="right-item" :class="{ active: selectedSalary === '30k以上' }" @click="selectSalary('30k以上')">30k以上</view>
            </view>
            <view class="right-content" v-if="activeLeftTab === 'experience'">
              <view class="right-item" :class="{ active: selectedExperience === '' }" @click="selectExperience('')">不限</view>
              <view class="right-item" :class="{ active: selectedExperience === '应届生' }" @click="selectExperience('应届生')">应届生</view>
              <view class="right-item" :class="{ active: selectedExperience === '1年以内' }" @click="selectExperience('1年以内')">1年以内</view>
              <view class="right-item" :class="{ active: selectedExperience === '1-3年' }" @click="selectExperience('1-3年')">1-3年</view>
              <view class="right-item" :class="{ active: selectedExperience === '3-5年' }" @click="selectExperience('3-5年')">3-5年</view>
              <view class="right-item" :class="{ active: selectedExperience === '5-10年' }" @click="selectExperience('5-10年')">5-10年</view>
              <view class="right-item" :class="{ active: selectedExperience === '10年以上' }" @click="selectExperience('10年以上')">10年以上</view>
              <view class="right-item" :class="{ active: selectedExperience === '经验不限' }" @click="selectExperience('经验不限')">经验不限</view>
            </view>
            <view class="right-content" v-if="activeLeftTab === 'workType'">
              <view class="right-item" :class="{ active: selectedWorkType === '' }" @click="selectWorkType('')">不限</view>
              <view class="right-item" :class="{ active: selectedWorkType === '全职' }" @click="selectWorkType('全职')">全职</view>
              <view class="right-item" :class="{ active: selectedWorkType === '兼职' }" @click="selectWorkType('兼职')">兼职</view>
              <view class="right-item" :class="{ active: selectedWorkType === '实习' }" @click="selectWorkType('实习')">实习</view>
            </view>
          </view>
        </view>
        <view class="filter-footer">
          <view class="footer-btn reset-btn" @click="resetFilters">重置</view>
          <view class="footer-btn confirm-btn" @click="applyFilters">确定</view>
        </view>
      </view>
    </view>

    <!-- 职位列表 -->
    <scroll-view class="position-list" scroll-y="true" @scrolltolower="loadMore" lower-threshold="100">
      <view v-for="job in jobList" :key="job.id" class="position-item" @click="viewJobDetail(job)">
        <view class="position-header">
          <view class="position-title">{{ job.title }}</view>
          <view class="company-name">[{{ job.workCity }}] {{ job.companyName }}</view>
        </view>
        <view class="position-info">
          <view class="salary">{{ job.salaryMin }}-{{ job.salaryMax }}{{ job.salaryUnit }}</view>
          <view class="company-details">{{ job.category }} {{ job.experienceRequired }} {{ job.educationRequired }}</view>
        </view>
        <view class="position-footer">
          <view class="company-size">{{ job.industry }} | {{ job.companySize }}</view>
          <view class="publish-time">{{ formatPublishTime(job.publishTime) }}</view>
        </view>
      </view>
      <view v-if="jobList.length === 0 && !loading" class="no-data">
        <text>暂无职位</text>
      </view>
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>
      <view v-if="!loading && jobList.length > 0 && jobList.length >= total" class="no-more">
        <text>没有更多了</text>
      </view>
    </scroll-view>


  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const jobList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeFilter = ref('all')

const showFilterPopup = ref(false)
const activeLeftTab = ref('education')
const selectedEducation = ref('')
const selectedSalary = ref('')
const selectedExperience = ref('')
const selectedWorkType = ref('')

const fetchJobList = async (keyword = '', filter = '') => {
  try {
    loading.value = true
    
    let url = 'http://localhost:8080/api/job/latest'
    let data = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    
    if (keyword) {
      url = `http://localhost:8080/api/public/search/jobs`
      data.keyword = keyword
    } else if (filter && filter !== 'all') {
      url = `http://localhost:8080/api/job/filter`
      
      if (filter === 'fresh') {
        data.experienceRequired = '应届生'
      } else if (filter === 'experience') {
        data.experienceRequired = '经验不限'
      } else if (filter === 'fulltime') {
        data.workType = '全职'
      }
    }
    
    const response = await uni.request({
      url: url,
      method: 'GET',
      data: data,
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const responseData = response.data
    if (responseData.code === 200 && responseData.data) {
      if (currentPage.value === 1) {
        jobList.value = responseData.data.list
      } else {
        jobList.value = [...jobList.value, ...responseData.data.list]
      }
      total.value = responseData.data.total
    }
  } catch (error) {
    uni.showToast({
      title: '获取职位失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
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
  currentPage.value = 1
  jobList.value = []
  fetchJobList(keyword, activeFilter.value)
}

const handleFilter = (filter) => {
  activeFilter.value = filter
  currentPage.value = 1
  jobList.value = []
  
  const keyword = searchKeyword.value ? searchKeyword.value.trim() : ''
  fetchJobList(keyword, filter)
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

const loadMore = () => {
  if (loading.value || jobList.value.length >= total.value) {
    return
  }
  currentPage.value++
  
  // 如果有搜索关键词或筛选条件，继续搜索；否则加载最新职位
  const keyword = searchKeyword.value ? searchKeyword.value.trim() : ''
  const filter = activeFilter.value
  fetchJobList(keyword, filter)
}

const viewJobDetail = (job) => {
  uni.navigateTo({
    url: `/pages/job-detail/job-detail?id=${job.id}`
  })
}

const closeFilterPopup = () => {
  showFilterPopup.value = false
}

const selectEducation = (value) => {
  selectedEducation.value = value
}

const selectSalary = (value) => {
  selectedSalary.value = value
}

const selectExperience = (value) => {
  selectedExperience.value = value
}

const selectWorkType = (value) => {
  selectedWorkType.value = value
}

const resetFilters = () => {
  selectedEducation.value = ''
  selectedSalary.value = ''
  selectedExperience.value = ''
  selectedWorkType.value = ''
}

const applyFilters = () => {
  closeFilterPopup()
  
  let filterParams = {
    educationRequired: selectedEducation.value,
    salaryRange: selectedSalary.value,
    experienceRequired: selectedExperience.value,
    workType: selectedWorkType.value
  }
  
  fetchJobListWithFilters(filterParams)
}

const fetchJobListWithFilters = async (filters) => {
  try {
    loading.value = true
    currentPage.value = 1
    jobList.value = []
    
    let url = 'http://localhost:8080/api/job/filter'
    let data = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    
    if (filters.educationRequired) {
      data.educationRequired = filters.educationRequired
    }
    if (filters.salaryRange) {
      data.salaryRange = filters.salaryRange
    }
    if (filters.experienceRequired) {
      data.experienceRequired = filters.experienceRequired
    }
    if (filters.workType) {
      data.workType = filters.workType
    }
    
    const response = await uni.request({
      url: url,
      method: 'GET',
      data: data,
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const responseData = response.data
    if (responseData.code === 200 && responseData.data) {
      jobList.value = responseData.data.list
      total.value = responseData.data.total
    }
  } catch (error) {
    uni.showToast({
      title: '获取职位失败',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchJobList()
})

onShow(() => {
  fetchJobList()
})
</script>

<style scoped>
.position-list-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 100rpx;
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

.filter-btn {
  background-color: #667eea;
  color: #fff;
  padding: 15rpx 30rpx;
  border-radius: 60rpx;
  font-size: 28rpx;
}

/* 筛选标签栏 */
.filter-tabs {
  display: flex;
  padding: 20rpx;
  background-color: #fff;
  margin-bottom: 10rpx;
}

.tab {
  padding: 10rpx 30rpx;
  margin-right: 20rpx;
  border-radius: 60rpx;
  font-size: 28rpx;
  background-color: #f0f0f0;
  color: #666;
  white-space: nowrap;
  display: flex;
  align-items: center;
  justify-content: center;
}

.filter-tab {
  background-color: #f8f8f8;
  border: 1rpx solid #e0e0e0;
  color: #666;
  padding: 10rpx 20rpx;
  min-width: 100rpx;
}

.filter-icon {
  margin-left: 8rpx;
  font-size: 24rpx;
}

.tab.active {
  background-color: #667eea;
  color: #fff;
}

/* 筛选弹窗 */
.filter-popup {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  align-items: flex-end;
}

.filter-content {
  width: 100%;
  height: 80vh;
  background-color: #fff;
  border-radius: 20rpx 20rpx 0 0;
  display: flex;
  flex-direction: column;
}

.filter-body {
  display: flex;
  flex: 1;
}

.filter-left {
  width: 200rpx;
  background-color: #f8f8f8;
  padding: 20rpx 0;
}

.left-item {
  padding: 30rpx 20rpx;
  font-size: 28rpx;
  color: #333;
  text-align: center;
  position: relative;
}

.left-item.active {
  background-color: #fff;
  color: #667eea;
  font-weight: 500;
}

.left-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 6rpx;
  height: 30rpx;
  background-color: #667eea;
  border-radius: 0 3rpx 3rpx 0;
}

.filter-right {
  flex: 1;
  padding: 20rpx;
  overflow-y: auto;
}

.right-content {
  display: flex;
  flex-wrap: wrap;
}

.right-item {
  width: calc(33.33% - 20rpx);
  margin: 0 10rpx 20rpx;
  padding: 20rpx 10rpx;
  background-color: #f8f8f8;
  border-radius: 10rpx;
  font-size: 26rpx;
  color: #333;
  text-align: center;
}

.right-item.active {
  background-color: #eef2ff;
  color: #667eea;
  border: 1rpx solid #667eea;
}

.filter-footer {
  display: flex;
  padding: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.footer-btn {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 40rpx;
  font-size: 30rpx;
  margin: 0 10rpx;
}

.reset-btn {
  background-color: #f8f8f8;
  color: #666;
  border: 1rpx solid #e0e0e0;
}

.confirm-btn {
  background-color: #667eea;
  color: #fff;
}

/* 职位列表 */
.position-list {
  height: calc(100vh - 180rpx);
  padding: 0 20rpx;
  box-sizing: border-box;
}

.position-item {
  background-color: #fff;
  border-radius: 12rpx;
  padding: 28rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.position-item::before {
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

.position-item:active::before {
  opacity: 1;
}

.position-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;
}

.position-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #1a1a1a;
  line-height: 1.4;
  max-width: 420rpx;
}

.company-name {
  font-size: 26rpx;
  color: #667eea;
  font-weight: 500;
  padding: 8rpx 16rpx;
  background: linear-gradient(135deg, #f5f7ff 0%, #e8ecff 100%);
  border-radius: 8rpx;
  border: 1rpx solid #e0e7ff;
}

.position-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18rpx;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.salary {
  font-size: 36rpx;
  font-weight: 700;
  color: #ff6b6b;
  line-height: 1.4;
}

.company-details {
  font-size: 26rpx;
  color: #666;
  display: flex;
  gap: 12rpx;
}

.position-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
}

.company-size {
  font-size: 24rpx;
  color: #999;
  display: flex;
  align-items: center;
}

.company-size::before {
  content: '🏢';
  margin-right: 6rpx;
  font-size: 20rpx;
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

.no-more {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx 20rpx;
  color: #999;
  font-size: 24rpx;
}

/* 底部操作栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-around;
  align-items: center;
  background-color: #fff;
  padding: 10rpx 0;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
  height: 100rpx;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
}

.bar-icon {
  font-size: 40rpx;
  margin-bottom: 5rpx;
}

.bar-text {
  font-size: 24rpx;
  color: #666;
}
</style>