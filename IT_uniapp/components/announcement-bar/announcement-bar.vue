<template>
  <view v-if="showAnnouncement" class="announcement-bar">
    <view class="announcement-content" @click="showDetail">
      <text class="announcement-icon">🔔</text>
      <view class="announcement-text-container">
        <text class="announcement-text">{{ currentAnnouncement }}</text>
      </view>
    </view>

    <view v-if="showModal" class="modal-overlay" @click="closeModal">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">{{ currentDetail.title }}</text>
          <text class="close-btn" @click="closeModal">&times;</text>
        </view>
        <view class="modal-body">
          <text class="publish-time">发布时间：{{ formatDate(currentDetail.publishTime) }}</text>
          <rich-text class="announcement-content-text" :nodes="currentDetail.content"></rich-text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const announcements = ref([])
const currentAnnouncement = ref('')
const currentIndex = ref(0)
const showAnnouncement = ref(false)
const showModal = ref(false)
const currentDetail = ref({})
let timer = null

const fetchAnnouncements = async () => {
  try {
    const response = await uni.request({
      url: 'http://localhost:8080/api/announcement/published',
      method: 'GET',
      header: {
        'Content-Type': 'application/json'
      }
    })
    
    const data = response.data
    
    if (data.code === 200 && data.data && data.data.length > 0) {
      announcements.value = data.data
      currentAnnouncement.value = data.data[0].title
      showAnnouncement.value = true
      
      if (data.data.length > 1) {
        startRotation()
      }
    } else {
      showAnnouncement.value = false
    }
  } catch (error) {
    showAnnouncement.value = false
  }
}

const startRotation = () => {
  if (timer) {
    clearInterval(timer)
  }
  
  timer = setInterval(() => {
    currentIndex.value = (currentIndex.value + 1) % announcements.value.length
    currentAnnouncement.value = announcements.value[currentIndex.value].title
  }, 3000)
}

const stopRotation = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

const showDetail = () => {
  if (announcements.value.length > 0) {
    currentDetail.value = announcements.value[currentIndex.value]
    showModal.value = true
    stopRotation()
  }
}

const closeModal = () => {
  showModal.value = false
  if (announcements.value.length > 1) {
    startRotation()
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  
  const date = new Date(dateString.replace(' ', 'T'))
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

onMounted(() => {
  fetchAnnouncements()
})

onUnmounted(() => {
  stopRotation()
})
</script>

<style scoped>
.announcement-bar {
  background: #fff;
  padding: 15rpx 20rpx;
}

.announcement-content {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.announcement-icon {
  font-size: 28rpx;
  flex-shrink: 0;
}

.announcement-text-container {
  flex: 1;
  overflow: hidden;
}

.announcement-text {
  font-size: 26rpx;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  display: block;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-content {
  background: #fff;
  width: 90%;
  max-width: 600rpx;
  max-height: 80vh;
  border-radius: 16rpx;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.modal-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  flex: 1;
}

.close-btn {
  font-size: 48rpx;
  color: #999;
  padding: 0 10rpx;
}

.modal-body {
  padding: 30rpx;
  max-height: 60vh;
  overflow-y: auto;
}

.publish-time {
  font-size: 24rpx;
  color: #999;
  display: block;
  margin-bottom: 20rpx;
}

.announcement-content-text {
  font-size: 28rpx;
  line-height: 1.6;
  color: #333;
}
</style>
