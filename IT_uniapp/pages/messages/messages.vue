<template>
  <view class="messages-container">
    <announcement-bar />
    
    <view class="tabs">
      <view 
        :class="['tab-item', { active: activeTab === 'all' }]"
        @click="switchTab('all')"
      >
        全部消息
      </view>
      <view 
        :class="['tab-item', { active: activeTab === 'unread' }]"
        @click="switchTab('unread')"
      >
        未读消息
        <text v-if="totalUnreadCount > 0" class="badge">{{ totalUnreadCount }}</text>
      </view>
    </view>

    <view class="conversation-list">
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>

      <view v-else-if="filteredConversations.length === 0" class="empty">
        <text class="empty-icon">�</text>
        <text class="empty-text">暂无消息</text>
        <text class="empty-hint">投递简历后，企业回复会在这里显示</text>
      </view>

      <view 
        v-else
        v-for="conv in filteredConversations" 
        :key="conv.id" 
        :class="['conversation-item', { unread: conv.unreadCount > 0 }]"
        @click="handleConversationClick(conv)"
      >
        <view class="conversation-avatar">
          <image 
            v-if="conv.avatar" 
            :src="conv.avatar.startsWith('http') ? conv.avatar : `http://localhost:8080${conv.avatar}`" 
            class="avatar-image"
            mode="aspectFill"
          ></image>
          <view v-else class="avatar-placeholder">
            <text class="placeholder-text">{{ conv.name ? conv.name.charAt(0) : '?' }}</text>
          </view>
        </view>

        <view class="conversation-info">
          <view class="conversation-header">
            <text class="conversation-name">{{ conv.name || '未知企业' }}</text>
            <text class="conversation-time">{{ formatTime(conv.lastMessageTime) }}</text>
          </view>
          <view class="conversation-body">
            <text class="last-message">{{ conv.lastMessage || '暂无消息' }}</text>
            <text v-if="conv.jobTitle" class="job-title">{{ conv.jobTitle }}</text>
          </view>
        </view>

        <view v-if="conv.unreadCount > 0" class="unread-badge">
          {{ conv.unreadCount > 99 ? '99+' : conv.unreadCount }}
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const activeTab = ref('all')
const conversations = ref([])
const loading = ref(false)
const totalUnreadCount = ref(0)

const filteredConversations = computed(() => {
  if (activeTab.value === 'unread') {
    return conversations.value.filter(conv => conv.unreadCount > 0)
  }
  return conversations.value
})

const switchTab = (tab) => {
  activeTab.value = tab
}

const formatTime = (time) => {
  if (!time) return ''
  
  const now = new Date()
  const msgTime = new Date(time.replace(' ', 'T'))
  const diff = now - msgTime
  
  const oneMinute = 60 * 1000
  const oneHour = 60 * oneMinute
  const oneDay = 24 * oneHour
  
  if (diff < oneMinute) {
    return '刚刚'
  } else if (diff < oneHour) {
    return `${Math.floor(diff / oneMinute)}分钟前`
  } else if (diff < oneDay) {
    return `${Math.floor(diff / oneHour)}小时前`
  } else if (diff < 7 * oneDay) {
    return `${Math.floor(diff / oneDay)}天前`
  } else {
    return msgTime.toLocaleDateString('zh-CN')
  }
}

const handleConversationClick = async (conv) => {
  if (conv.unreadCount > 0) {
    try {
      const token = uni.getStorageSync('token')
      
      await uni.request({
        url: 'http://localhost:8080/api/chat/mark-read',
        method: 'POST',
        header: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        data: {
          senderId: conv.userId,
          senderType: 'company',
          jobId: conv.jobId
        }
      })
      
      conv.unreadCount = 0
      totalUnreadCount.value = Math.max(0, totalUnreadCount.value - conv.unreadCount)
    } catch (error) {
    }
  }
  
  uni.navigateTo({
    url: `/pages/chat/chat?otherUserId=${conv.userId}&otherUserType=company&jobId=${conv.jobId}`
  })
}

const fetchConversations = async () => {
  try {
    loading.value = true
    const token = uni.getStorageSync('token')
    
    if (!token) {
      conversations.value = []
      return
    }
    
    const response = await uni.request({
      url: 'http://localhost:8080/api/chat/conversations',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })
    
    const data = response.data
    
    if (data.code === 200 && data.data) {
      conversations.value = data.data.map(conv => ({
        id: `${conv.userId}_${conv.jobId}`,
        userId: conv.userId,
        name: conv.name,
        avatar: conv.avatar,
        jobId: conv.jobId,
        jobTitle: conv.jobTitle,
        lastMessage: conv.lastMessage,
        lastMessageTime: conv.lastMessageTime,
        unreadCount: conv.unreadCount || 0
      }))
      totalUnreadCount.value = conversations.value.reduce((sum, conv) => sum + (conv.unreadCount || 0), 0)
    } else {
      conversations.value = []
      totalUnreadCount.value = 0
    }
  } catch (error) {
    conversations.value = []
    totalUnreadCount.value = 0
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchConversations()
})
</script>

<style scoped>
.messages-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.tabs {
  display: flex;
  background: #fff;
  padding: 20rpx 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 15rpx 0;
  font-size: 28rpx;
  color: #666;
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
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60rpx;
  height: 4rpx;
  background: #2c7be5;
  border-radius: 2rpx;
}

.badge {
  position: absolute;
  top: -10rpx;
  right: 30%;
  background: #ff4757;
  color: #fff;
  font-size: 20rpx;
  padding: 2rpx 10rpx;
  border-radius: 20rpx;
  min-width: 32rpx;
  text-align: center;
}

.conversation-list {
  padding: 20rpx;
}

.loading {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 28rpx;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 150rpx 0;
}

.empty-icon {
  font-size: 120rpx;
  margin-bottom: 20rpx;
  opacity: 0.3;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
  margin-bottom: 10rpx;
}

.empty-hint {
  font-size: 24rpx;
  color: #ccc;
}

.conversation-item {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 16rpx;
  padding: 25rpx;
  margin-bottom: 20rpx;
  position: relative;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.conversation-item:active {
  transform: scale(0.98);
}

.conversation-item.unread {
  background: #f8fbff;
}

.conversation-avatar {
  width: 100rpx;
  height: 100rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-text {
  color: #fff;
  font-size: 36rpx;
  font-weight: 600;
}

.conversation-info {
  flex: 1;
  min-width: 0;
}

.conversation-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10rpx;
}

.conversation-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  flex-shrink: 0;
}

.conversation-time {
  font-size: 24rpx;
  color: #999;
  flex-shrink: 0;
}

.conversation-body {
  display: flex;
  flex-direction: column;
}

.last-message {
  font-size: 26rpx;
  color: #666;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 6rpx;
}

.job-title {
  font-size: 24rpx;
  color: #2c7be5;
  background: #f0f7ff;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
  align-self: flex-start;
}

.unread-badge {
  position: absolute;
  top: 20rpx;
  right: 20rpx;
  background: #ff4757;
  color: #fff;
  border-radius: 20rpx;
  padding: 4rpx 12rpx;
  font-size: 22rpx;
  font-weight: 600;
  min-width: 36rpx;
  text-align: center;
}
</style>
