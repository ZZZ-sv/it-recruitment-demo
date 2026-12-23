<template>
  <view class="favorites-container">
    <announcement-bar />
    
    <view class="favorites-tabs">
      <view class="tab-item" :class="{ active: activeTab === 'jobs' }" @click="switchTab('jobs')">
        职位收藏
      </view>
      <view class="tab-item" :class="{ active: activeTab === 'companies' }" @click="switchTab('companies')">
        企业收藏
      </view>
    </view>

    <view class="favorites-content">
      <view v-if="activeTab === 'jobs'">
        <view v-if="favorites.length === 0" class="empty-state">
          <text class="empty-icon">⭐</text>
          <text class="empty-text">暂无收藏职位</text>
          <text class="empty-hint">浏览职位时点击收藏按钮即可添加</text>
          <button class="go-browse-btn" @click="goToBrowse">去逛逛</button>
        </view>
        
        <view v-else class="job-list">
          <view 
            v-for="job in favorites" 
            :key="job.id" 
            class="job-item"
            @click="viewJobDetail(job.id)"
          >
            <view class="job-header">
              <text class="job-title">{{ job.title || '职位名称' }}</text>
              <text class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</text>
            </view>
            
            <view class="job-tags">
              <text class="tag">{{ job.workCity || '地点' }}</text>
              <text class="tag">{{ job.experienceRequired || '经验要求' }}</text>
              <text class="tag">{{ job.educationRequired || '学历要求' }}</text>
            </view>
            
            <view class="job-company">
              <text class="company-name">{{ job.companyName || '公司名称' }}</text>
            </view>
            
            <view class="job-footer">
              <text class="collect-time">收藏于 {{ formatDate(job.createTime) }}</text>
              <view class="cancel-btn" @click.stop="cancelCollect(job.id)">
                <text class="cancel-text">取消收藏</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view v-else>
        <view v-if="companyFavorites.length === 0" class="empty-state">
          <text class="empty-icon">🏢</text>
          <text class="empty-text">暂无收藏企业</text>
          <text class="empty-hint">浏览企业时点击收藏按钮即可添加</text>
          <button class="go-browse-btn" @click="goToBrowse">去逛逛</button>
        </view>
        
        <view v-else class="company-list">
          <view 
            v-for="company in companyFavorites" 
            :key="company.id" 
            class="company-item"
            @click="viewCompanyDetail(company.id)"
          >
            <view class="company-header">
              <view class="company-logo">
                <image :src="company.logo ? (company.logo.startsWith('http') ? company.logo : `http://localhost:8080${company.logo}`) : '/static/gstouxiang.png'" class="logo-image" mode="aspectFill"></image>
              </view>
              <view class="company-info">
                <text class="company-name">{{ company.companyName || '公司名称' }}</text>
                <view class="company-tags">
                  <text class="tag">{{ company.industry || '行业' }}</text>
                  <text class="tag">{{ company.scale || '规模' }}</text>
                  <text class="tag">{{ company.city || '城市' }}</text>
                </view>
              </view>
            </view>
            
            <view class="company-footer">
              <text class="collect-time">收藏于 {{ formatDate(company.createTime) }}</text>
              <view class="cancel-btn" @click.stop="cancelCompanyCollect(company.id)">
                <text class="cancel-text">取消收藏</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const favorites = ref([])
const companyFavorites = ref([])
const activeTab = ref('jobs')

const switchTab = (tab) => {
  activeTab.value = tab
  if (tab === 'jobs') {
    fetchFavorites()
  } else {
    fetchCompanyFavorites()
  }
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

const formatSalary = (min, max, unit) => {
  if (!min && !max) return '薪资面议'
  if (!unit) unit = '元/月'
  if (min && max) {
    return `${min}-${max} ${unit}`
  }
  return min ? `${min}+ ${unit}` : `${max} ${unit}`
}

const viewJobDetail = (jobId) => {
  if (jobId) {
    uni.navigateTo({
      url: `/pages/job-detail/job-detail?id=${jobId}`
    })
  }
}

const viewCompanyDetail = (companyId) => {
  if (companyId) {
    uni.navigateTo({
      url: `/pages/company-detail/company-detail?id=${companyId}`
    })
  }
}

const cancelCollect = async (positionId) => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }

    uni.showModal({
      title: '确认取消',
      content: '确定要取消收藏这个职位吗？',
      success: async (res) => {
        if (res.confirm) {
          const response = await uni.request({
            url: 'http://localhost:8080/api/job-collect/remove',
            method: 'DELETE',
            header: {
              'Content-Type': 'application/json',
              'Authorization': `Bearer ${token}`
            },
            data: {
              positionId: positionId
            }
          })

          const data = response.data
          if (data.code === 200) {
            uni.showToast({
              title: '已取消收藏',
              icon: 'success'
            })
            fetchFavorites()
          } else {
            uni.showToast({
              title: data.message || '取消失败',
              icon: 'none'
            })
          }
        }
      }
    })
  } catch (error) {
    uni.showToast({
      title: '操作失败',
      icon: 'none'
    })
  }
}

const cancelCompanyCollect = async (companyId) => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }

    uni.showModal({
      title: '确认取消',
      content: '确定要取消收藏这个企业吗？',
      success: async (res) => {
        if (res.confirm) {
          const response = await uni.request({
            url: 'http://localhost:8080/api/company-collect/remove',
            method: 'DELETE',
            header: {
              'Content-Type': 'application/json',
              'Authorization': `Bearer ${token}`
            },
            data: {
              companyId: companyId
            }
          })

          const data = response.data
          if (data.code === 200) {
            uni.showToast({
              title: '已取消收藏',
              icon: 'success'
            })
            fetchCompanyFavorites()
          } else {
            uni.showToast({
              title: data.message || '取消失败',
              icon: 'none'
            })
          }
        }
      }
    })
  } catch (error) {
    uni.showToast({
      title: '操作失败',
      icon: 'none'
    })
  }
}

const goToBrowse = () => {
  uni.switchTab({
    url: '/pages/index/index'
  })
}

const fetchFavorites = async () => {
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
      url: 'http://localhost:8080/api/job-collect/list',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      favorites.value = data.data
    } else {
      favorites.value = []
    }
  } catch (error) {
    uni.showToast({
      title: '获取数据失败',
      icon: 'none'
    })
  }
}

const fetchCompanyFavorites = async () => {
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
      url: 'http://localhost:8080/api/company-collect/list',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      companyFavorites.value = data.data
    } else {
      companyFavorites.value = []
    }
  } catch (error) {
    uni.showToast({
      title: '获取数据失败',
      icon: 'none'
    })
  }
}

onMounted(() => {
  fetchFavorites()
})

onShow(() => {
  if (activeTab.value === 'jobs') {
    fetchFavorites()
  } else {
    fetchCompanyFavorites()
  }
})
</script>

<style scoped>
.favorites-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.favorites-tabs {
  display: flex;
  gap: 20rpx;
  background: #fff;
  padding: 20rpx 30rpx;
  border-bottom: 2rpx solid #e0e0e0;
}

.tab-item {
  padding: 12rpx 24rpx;
  font-size: 30rpx;
  color: #666;
  cursor: pointer;
  position: relative;
  transition: all 0.3s;
}

.tab-item.active {
  color: #2c7be5;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -20rpx;
  left: 0;
  width: 100%;
  height: 4rpx;
  background-color: #2c7be5;
}

.favorites-content {
  padding: 20rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 150rpx 0;
}

.empty-icon {
  font-size: 150rpx;
  margin-bottom: 30rpx;
  opacity: 0.5;
}

.empty-text {
  font-size: 30rpx;
  color: #999;
  margin-bottom: 10rpx;
}

.empty-hint {
  font-size: 24rpx;
  color: #ccc;
  margin-bottom: 40rpx;
}

.go-browse-btn {
  background: #2c7be5;
  color: #fff;
  border: none;
  border-radius: 50rpx;
  padding: 20rpx 60rpx;
  font-size: 28rpx;
  font-weight: 500;
}

.job-list,
.company-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.job-item,
.company-item {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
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

.job-salary {
  font-size: 30rpx;
  font-weight: 600;
  color: #ff6b6b;
}

.job-tags,
.company-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 15rpx;
  margin-bottom: 20rpx;
}

.tag {
  font-size: 24rpx;
  color: #666;
  background: #f8f9fa;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
}

.job-company {
  margin-bottom: 20rpx;
}

.company-name {
  font-size: 28rpx;
  color: #555;
}

.company-header {
  display: flex;
  gap: 20rpx;
  align-items: center;
  margin-bottom: 20rpx;
}

.company-logo {
  width: 100rpx;
  height: 100rpx;
  border-radius: 12rpx;
  overflow: hidden;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-image {
  width: 100%;
  height: 100%;
}

.company-info {
  flex: 1;
}

.company-info .company-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 10rpx;
  display: block;
}

.job-footer,
.company-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1rpx solid #f0f0f0;
  padding-top: 15rpx;
}

.collect-time {
  font-size: 24rpx;
  color: #999;
}

.cancel-btn {
  padding: 10rpx 20rpx;
  background: #fff;
  border: 1rpx solid #ff6b6b;
  border-radius: 20rpx;
}

.cancel-text {
  font-size: 24rpx;
  color: #ff6b6b;
}
</style>
