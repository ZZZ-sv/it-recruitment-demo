<template>
  <view class="resume-management-container">
    <announcement-bar />
    
    <view class="tabs-container">
      <view class="tab-item" :class="{ active: activeTab === 'online' }" @click="switchTab('online')">
        在线简历
      </view>
      <view class="tab-item" :class="{ active: activeTab === 'attachment' }" @click="switchTab('attachment')">
        附件简历
      </view>
    </view>

    <view class="resume-list">
      <view v-if="loading" class="loading-container">
        <text class="loading-text">加载中...</text>
      </view>

      <view v-else-if="filteredResumes.length === 0" class="empty-container">
        <text class="empty-icon">📄</text>
        <text class="empty-text">{{ activeTab === 'online' ? '暂无在线简历' : '暂无附件简历' }}</text>
      </view>

      <view v-else>
        <view v-if="activeTab === 'online'">
          <view v-for="resume in filteredResumes" :key="resume.id" class="resume-card">
            <view class="resume-title-bar">
              <text class="resume-title-text">{{ resume.resumeName || '未命名简历' }}</text>
              <view v-if="resume.isDefault === 1" class="default-badge">默认</view>
            </view>

            <view class="resume-photo-section">
              <view class="photo-container">
                <image 
                  v-if="resume.photoPath" 
                  :src="resume.photoPath.startsWith('http') ? resume.photoPath : `http://localhost:8080${resume.photoPath}`" 
                  class="resume-photo" 
                  mode="aspectFill"
                ></image>
                <view v-else class="photo-placeholder">
                  <text class="placeholder-icon">👤</text>
                </view>
              </view>
            </view>

            <view class="resume-info-section">
              <view class="resume-info-row">
                <text class="info-label">姓名：</text>
                <text class="info-value">{{ resume.name || '未填写' }}</text>
              </view>
              <view class="resume-info-row">
                <text class="info-label">性别：</text>
                <text class="info-value">{{ resume.gender || '未填写' }}</text>
              </view>
              <view class="resume-info-row">
                <text class="info-label">电话：</text>
                <text class="info-value">{{ resume.phone || '未填写' }}</text>
              </view>
              <view class="resume-info-row">
                <text class="info-label">邮箱：</text>
                <text class="info-value">{{ resume.email || '未填写' }}</text>
              </view>
            </view>

            <view class="resume-footer">
              <text class="update-time">更新时间：{{ formatDate(resume.updateTime) }}</text>
            </view>
          </view>
        </view>

        <view v-else>
          <view v-for="resume in filteredResumes" :key="resume.id" class="attachment-card">
            <view class="attachment-header">
              <view class="attachment-title-section">
                <text class="attachment-name">{{ resume.resumeName || '未命名简历' }}</text>
                <view v-if="resume.isDefault === 1" class="default-badge">默认</view>
              </view>
              <text class="attachment-size">PDF文档</text>
            </view>
            
            <view class="attachment-content">
              <view class="file-preview">
                <text class="file-icon">📄</text>
                <text class="file-type">PDF</text>
              </view>
            </view>
            
            <view class="attachment-footer">
              <view class="footer-info">
                <text class="info-item">📅 {{ formatDate(resume.updateTime) }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const resumeList = ref([])
const loading = ref(false)
const activeTab = ref('online')

const filteredResumes = computed(() => {
  if (activeTab.value === 'online') {
    return resumeList.value
  } else {
    return resumeList.value.filter(resume => resume.attachmentPath && resume.attachmentPath.trim() !== '')
  }
})

const switchTab = (tab) => {
  activeTab.value = tab
}

const formatDate = (time) => {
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

const fetchResumeList = async () => {
  try {
    loading.value = true
    const token = uni.getStorageSync('token')
    
    if (!token) {
      resumeList.value = []
      return
    }
    
    const response = await uni.request({
      url: 'http://localhost:8080/api/resume/list',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      resumeList.value = data.data || []
    } else {
      resumeList.value = []
    }
  } catch (error) {
    resumeList.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchResumeList()
})

onShow(() => {
  fetchResumeList()
})
</script>

<style scoped>
.resume-management-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.tabs-container {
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

.resume-list {
  padding: 20rpx;
}

.loading-container {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
}

.loading-text {
  font-size: 28rpx;
  color: #999;
}

.empty-container {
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
}

.resume-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
}

.resume-title-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 25rpx;
  background: linear-gradient(135deg, #2c7be5 0%, #1a5dc2 100%);
  border-radius: 12rpx 12rpx 0 0;
  margin-bottom: 20rpx;
}

.resume-title-text {
  font-size: 32rpx;
  font-weight: 600;
  color: #fff;
  flex: 1;
}

.resume-photo-section {
  display: flex;
  justify-content: center;
  margin-bottom: 25rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.photo-container {
  display: flex;
  justify-content: center;
  align-items: center;
}

.resume-photo {
  width: 150rpx;
  height: 200rpx;
  border-radius: 12rpx;
  object-fit: cover;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.photo-placeholder {
  width: 150rpx;
  height: 200rpx;
  border-radius: 12rpx;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2rpx dashed #d9d9d9;
}

.placeholder-icon {
  font-size: 60rpx;
  color: #d9d9d9;
}

.resume-info-section {
  margin-bottom: 20rpx;
}

.resume-info-row {
  display: flex;
  margin-bottom: 18rpx;
  font-size: 28rpx;
}

.resume-info-row:last-child {
  margin-bottom: 0;
}

.info-label {
  color: #666;
  min-width: 100rpx;
  font-weight: 500;
}

.info-value {
  color: #333;
  flex: 1;
}

.resume-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1rpx solid #f0f0f0;
  padding-top: 15rpx;
}

.default-badge {
  background-color: #2c7be5;
  color: #fff;
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  font-size: 22rpx;
  font-weight: 500;
}

.update-time {
  font-size: 24rpx;
  color: #999;
}

.attachment-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 0;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.attachment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 25rpx;
  background: linear-gradient(135deg, #2c7be5 0%, #1a5dc2 100%);
  border-bottom: 1rpx solid #e9ecef;
}

.attachment-title-section {
  display: flex;
  align-items: center;
  gap: 15rpx;
  flex: 1;
}

.attachment-name {
  font-size: 32rpx;
  font-weight: 600;
  color: #fff;
}

.attachment-size {
  font-size: 24rpx;
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
}

.attachment-content {
  padding: 40rpx 30rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 30rpx;
}

.file-preview {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
  gap: 30rpx;
  width: 100%;
  height: 150rpx;
  background: linear-gradient(135deg, #e8f0fe 0%, #f0f4ff 100%);
  border-radius: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(44, 123, 229, 0.15);
  padding-left: 40rpx;
}

.file-icon {
  font-size: 100rpx;
  filter: drop-shadow(0 2rpx 4rpx rgba(0, 0, 0, 0.1));
}

.file-type {
  font-size: 28rpx;
  color: #2c7be5;
  font-weight: 600;
  letter-spacing: 2rpx;
}

.attachment-footer {
  padding: 20rpx 30rpx;
  background: #fafbfc;
  border-top: 1rpx solid #f0f0f0;
}

.footer-info {
  display: flex;
  align-items: center;
  justify-content: flex-start;
}

.info-item {
  font-size: 24rpx;
  color: #999;
}
</style>
