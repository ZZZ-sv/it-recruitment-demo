<template>
  <view class="ai-chat-page">
    <!-- 聊天头部 -->
    <view class="chat-header">
      <view class="chat-title">
        <image src="/static/aiChat.jpg" class="chat-avatar" mode="aspectFill" />
        <view class="chat-info">
          <text class="chat-name">AI智能客服</text>
          <text class="chat-status">在线</text>
        </view>
      </view>
      <view class="clear-btn" @click="clearHistory" :class="{ disabled: isLoading }">
        <text>清空记录</text>
      </view>
    </view>

    <!-- 消息列表 -->
    <scroll-view 
      class="chat-messages" 
      scroll-y="true" 
      :scroll-into-view="scrollIntoView" 
      scroll-with-animation
    >
      <view v-if="messages.length === 0 && !isLoading" class="empty-state">
        <text class="empty-icon">💬</text>
        <text class="empty-text">开始与AI客服对话吧！</text>
        <text class="empty-hint">我可以帮您解答关于求职、简历、职位等相关问题</text>
      </view>

      <view 
        v-for="(message, index) in messages" 
        :key="index" 
        class="message"
        :class="message.role"
        :id="`msg-${index}`"
      >
        <view class="message-avatar">
          <image 
            :src="message.role === 'user' ? userAvatar : aiAvatar" 
            class="avatar-img"
            mode="aspectFill"
          />
        </view>
        <view class="message-content">
          <view class="message-text">{{ message.content }}</view>
          <view class="message-time">{{ formatTime(message.timestamp) }}</view>
        </view>
      </view>

      <view v-if="isLoading" class="message ai">
        <view class="message-avatar">
          <image :src="aiAvatar" class="avatar-img" mode="aspectFill" />
        </view>
        <view class="message-content">
          <view class="typing-indicator">
            <view class="typing-dot"></view>
            <view class="typing-dot"></view>
            <view class="typing-dot"></view>
          </view>
        </view>
      </view>
    </scroll-view>

    <!-- 输入区域 -->
    <view class="chat-input-area">
      <view class="input-container">
        <textarea 
          v-model="inputMessage" 
          class="chat-input" 
          placeholder="输入您的问题..."
          @confirm="sendMessage"
          :auto-height="true"
          :maxlength="500"
        />
        <view class="send-btn" @click="sendMessage" :class="{ disabled: !inputMessage.trim() || isLoading }">
          <text>{{ isLoading ? '发送中...' : '发送' }}</text>
        </view>
      </view>
      <text class="input-hint">按 Enter 发送</text>
    </view>
  </view>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'

const messages = ref([])
const inputMessage = ref('')
const isLoading = ref(false)
const scrollIntoView = ref('')
const userAvatar = ref('')
const aiAvatar = '/static/aiChat.jpg'

const API_BASE_URL = 'http://localhost:8080'

const getUserAvatar = () => {
  let avatar = uni.getStorageSync('user_avatar')
  
  if (!avatar) {
    const userInfo = uni.getStorageSync('userInfo')
    if (userInfo && userInfo.avatar) {
      avatar = userInfo.avatar.startsWith('http') ? userInfo.avatar : `http://localhost:8080${userInfo.avatar}`
      uni.setStorageSync('user_avatar', avatar)
    }
  }
  
  userAvatar.value = avatar || '/static/yhtouxiang.png'
}

const getToken = () => {
  const userToken = uni.getStorageSync('token')
  return userToken ? `Bearer ${userToken}` : null
}

const formatTime = (timestamp) => {
  if (!timestamp) return ''
  
  let formattedTimestamp = timestamp
  if (typeof timestamp === 'string' && timestamp.includes(' ')) {
    formattedTimestamp = timestamp.replace(' ', 'T')
  }
  
  const date = new Date(formattedTimestamp)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messages.value.length > 0) {
      scrollIntoView.value = `msg-${messages.value.length - 1}`
    }
  })
}

const loadHistory = async () => {
  try {
    const token = getToken()
    if (!token) {
      return
    }

    const response = await uni.request({
      url: `${API_BASE_URL}/api/ai-chat/history`,
      method: 'GET',
      header: {
        'Authorization': token
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      messages.value = data.data.map(msg => ({
        role: msg.role,
        content: msg.content,
        timestamp: msg.createTime
      }))
    }
  } catch (error) {
  }
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) return

  const userMessage = inputMessage.value.trim()
  messages.value.push({
    role: 'user',
    content: userMessage,
    timestamp: new Date().toISOString()
  })

  inputMessage.value = ''
  isLoading.value = true
  scrollToBottom()

  try {
    const token = getToken()
    if (!token) {
      throw new Error('未登录')
    }

    const response = await uni.request({
      url: `${API_BASE_URL}/api/ai-chat/chat`,
      method: 'POST',
      data: {
        message: userMessage
      },
      header: {
        'Authorization': token,
        'Content-Type': 'application/json'
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      const aiReply = data.data.reply || '抱歉，AI客服暂时无法响应。'
      messages.value.push({
        role: 'assistant',
        content: aiReply,
        timestamp: new Date().toISOString()
      })
    } else {
      throw new Error(data.message || 'AI响应失败')
    }
  } catch (error) {
    messages.value.push({
      role: 'assistant',
      content: '抱歉，AI客服暂时无法响应，请稍后再试。',
      timestamp: new Date().toISOString()
    })

    if (error.statusCode === 401) {
      uni.showToast({
        title: '登录已过期，请重新登录',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateTo({
          url: '/pages/login/login'
        })
      }, 1500)
    } else if (error.statusCode === 403) {
      uni.showToast({
        title: '权限不足，只有求职者可以使用AI客服',
        icon: 'none'
      })
    }
  } finally {
    isLoading.value = false
    scrollToBottom()
  }
}

const clearHistory = async () => {
  if (isLoading.value) return

  uni.showModal({
    title: '确认',
    content: '确定要清空所有聊天记录吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          const token = getToken()
          if (!token) {
            throw new Error('未登录')
          }

          const response = await uni.request({
            url: `${API_BASE_URL}/api/ai-chat/history`,
            method: 'DELETE',
            header: {
              'Authorization': token
            }
          })

          const data = response.data
          if (data.code === 200) {
            messages.value = []
            uni.showToast({
              title: '清空成功',
              icon: 'success'
            })
          } else {
            throw new Error(data.message || '清除失败')
          }
        } catch (error) {
          uni.showToast({
            title: '清除失败',
            icon: 'none'
          })

          if (error.statusCode === 401) {
            setTimeout(() => {
              uni.navigateTo({
                url: '/pages/login/login'
              })
            }, 1500)
          }
        }
      }
    }
  })
}

onMounted(() => {
  getUserAvatar()
  loadHistory()
})
</script>

<style scoped>
.ai-chat-page {
  min-height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
}

.chat-header {
  padding: 30rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4rpx 10rpx rgba(0, 0, 0, 0.1);
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.chat-avatar {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  border: 4rpx solid white;
}

.chat-info {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
}

.chat-name {
  font-size: 32rpx;
  font-weight: 600;
  color: white;
}

.chat-status {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.9);
}

.chat-status::before {
  content: '●';
  color: #4ade80;
  margin-right: 5rpx;
}

.clear-btn {
  padding: 15rpx 30rpx;
  background: rgba(255, 255, 255, 0.2);
  border: 2rpx solid rgba(255, 255, 255, 0.3);
  border-radius: 40rpx;
  color: white;
  font-size: 26rpx;
}

.clear-btn.disabled {
  opacity: 0.5;
}

.chat-messages {
  flex: 1;
  padding: 30rpx 5rpx;
  overflow-y: auto;
  background: #f5f5f5;
  height: calc(100vh - 400rpx);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #64748b;
  text-align: center;
}

.empty-icon {
  font-size: 120rpx;
  margin-bottom: 40rpx;
}

.empty-text {
  font-size: 32rpx;
  margin-bottom: 10rpx;
}

.empty-hint {
  font-size: 26rpx;
  color: #94a3b8;
  margin-top: 20rpx;
}

.message {
  display: flex;
  gap: 20rpx;
  margin-bottom: 30rpx;
  align-items: flex-start;
}

.message.user {
  flex-direction: row-reverse;
  align-items: flex-start;
}

.message-avatar {
  flex-shrink: 0;
  width: 70rpx;
  height: 70rpx;
}

.avatar-img {
  width: 70rpx;
  height: 70rpx;
  border-radius: 50%;
  display: block;
}

.message-content {
  max-width: 60%;
  flex: 1;
}

.message.user .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.message-text {
  padding: 20rpx 25rpx;
  border-radius: 12rpx;
  font-size: 28rpx;
  line-height: 1.5;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message.ai .message-text {
  background: white;
  color: #333;
  border-bottom-left-radius: 4rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.message.user .message-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom-right-radius: 4rpx;
}

.message-time {
  font-size: 22rpx;
  color: #999;
  margin-top: 8rpx;
}

.message.user .message-time {
  text-align: right;
}

.typing-indicator {
  display: flex;
  gap: 10rpx;
  padding: 20rpx 25rpx;
  background: white;
  border-radius: 12rpx;
  border-bottom-left-radius: 4rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.typing-dot {
  width: 16rpx;
  height: 16rpx;
  background: #667eea;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-dot:nth-child(1) {
  animation-delay: 0s;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-20rpx);
  }
}

.chat-input-area {
  padding: 30rpx;
  background: white;
  border-top: 2rpx solid #e0e0e0;
}

.input-container {
  display: flex;
  gap: 15rpx;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  padding: 20rpx 25rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  min-height: 80rpx;
  max-height: 200rpx;
  background: #f9f9f9;
}

.send-btn {
  padding: 20rpx 40rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12rpx;
  color: white;
  font-size: 28rpx;
  font-weight: 500;
}

.send-btn.disabled {
  opacity: 0.6;
}

.input-hint {
  margin: 15rpx 0 0 0;
  font-size: 22rpx;
  color: #94a3b8;
  text-align: center;
}
</style>
