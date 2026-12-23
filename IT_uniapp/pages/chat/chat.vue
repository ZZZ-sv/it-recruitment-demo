<template>
  <view class="chat-page">
    <scroll-view 
      class="chat-messages" 
      scroll-y="true" 
      :scroll-into-view="scrollIntoView" 
      scroll-with-animation
    >
      <view 
        v-for="(message, index) in messages" 
        :key="index" 
        class="message"
        :class="message.type"
        :id="`msg-${index}`"
      >
        <view class="message-avatar">
          <image 
            :src="message.type === 'self' ? userAvatar : otherAvatar" 
            class="avatar-img"
            mode="aspectFill"
          />
        </view>
        <view class="message-content">
          <view class="message-text">{{ message.content }}</view>
          <view class="message-time">{{ message.time }}</view>
        </view>
      </view>
    </scroll-view>

    <view class="chat-input-area">
      <view class="input-container">
        <textarea 
          v-model="inputText" 
          class="chat-input" 
          placeholder="输入消息..."
          @confirm="sendMessage"
          :auto-height="true"
          :maxlength="500"
        />
        <view class="send-btn" @click="sendMessage" :class="{ disabled: !inputText.trim() }">
          <text>发送</text>
        </view>
      </view>
      <text class="input-hint">按 Enter 发送</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import WebSocketService from '../../utils/websocket.js'

const messages = ref([])
const inputText = ref('')
const scrollIntoView = ref('')
const userAvatar = ref('')
const otherAvatar = ref('/static/gstouxiang.png')
const currentUserId = ref(null)
const currentUserType = ref(null)
const companyId = ref(null)
const positionId = ref(null)

const getUserInfo = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    return
  }

  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    currentUserId.value = payload.userId
    currentUserType.value = payload.userType
  } catch (err) {
  }
}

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

const loadJobInfo = async () => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || {}
  positionId.value = options.jobId || options.positionId
  
  const token = uni.getStorageSync('token')
  if (!token) {
    return
  }
  
  try {
    const response = await uni.request({
      url: `http://localhost:8080/api/job/detail/${positionId.value}`,
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + token
      }
    })
    
    const data = response.data
    
    if (data.code === 200 && data.data) {
      companyId.value = data.data.companyId
      
      if (data.data.companyLogo) {
        otherAvatar.value = data.data.companyLogo.startsWith('http') ? data.data.companyLogo : `http://localhost:8080${data.data.companyLogo}`
      }
    }
  } catch (err) {
  }
}

const isSentByMe = (message) => {
  return message.senderId === currentUserId.value && message.senderType === currentUserType.value
}

const loadMessages = async () => {
  const token = uni.getStorageSync('token')
  if (!token || !companyId.value) {
    return
  }
  
  const jobIdInt = parseInt(positionId.value)
  
  try {
    const response = await uni.request({
      url: `http://localhost:8080/api/chat/conversation`,
      method: 'GET',
      data: {
        otherUserId: companyId.value,
        otherUserType: 'company',
        jobId: jobIdInt
      },
      header: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + token
      }
    })
    
    const data = response.data
    
    if (data.code === 200 && data.data) {
      messages.value = data.data.map(msg => ({
        type: isSentByMe(msg) ? 'self' : 'other',
        content: msg.content,
        time: formatTime(msg.createTime),
        senderId: msg.senderId,
        senderType: msg.senderType
      }))
      
      if (messages.value.length > 0) {
        scrollToBottom()
      }
    }
  } catch (err) {
  }
}

const sendMessage = async () => {
  if (!inputText.value.trim()) {
    return
  }
  
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }
  
  if (!companyId.value) {
    uni.showToast({
      title: '企业信息加载中',
      icon: 'none'
    })
    return
  }
  
  const jobIdInt = parseInt(positionId.value)
  WebSocketService.sendChatMessage(companyId.value, 'company', inputText.value, jobIdInt)
  
  const now = new Date()
  messages.value.push({
    type: 'self',
    content: inputText.value,
    time: formatTime(now),
    senderId: currentUserId.value,
    senderType: currentUserType.value
  })
  
  inputText.value = ''
  scrollToBottom()
}

const formatTime = (time) => {
  if (!time) return ''
  
  let formattedTime = time
  if (typeof time === 'string' && time.includes(' ')) {
    formattedTime = time.replace(' ', 'T')
  }
  
  const date = new Date(formattedTime)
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

const handleWebSocketMessage = (message) => {
  if (message.type === 'message') {
    const currentJobId = parseInt(positionId.value)
    const messageJobId = parseInt(message.jobId)
    
    const isFromOther = message.senderId !== currentUserId.value || message.senderType !== currentUserType.value
    
    if (isFromOther && 
        companyId.value && 
        message.senderId === companyId.value &&
        message.senderType === 'company' &&
        messageJobId === currentJobId) {
      
      messages.value.push({
        type: 'other',
        content: message.content,
        time: formatTime(message.createTime),
        senderId: message.senderId,
        senderType: message.senderType
      })
      
      nextTick(() => scrollToBottom())
      
      if (!isSentByMe(message)) {
        const jobIdInt = parseInt(message.jobId)
        WebSocketService.markAsRead(message.senderId, message.senderType, jobIdInt)
      }
    }
  } else if (message.type === 'history') {
    if (message.messages && message.messages.length > 0) {
      messages.value = message.messages.map(msg => ({
        type: isSentByMe(msg) ? 'self' : 'other',
        content: msg.content,
        time: formatTime(msg.createTime),
        senderId: msg.senderId,
        senderType: msg.senderType
      }))
      
      nextTick(() => scrollToBottom())
    }
  }
}

const handleWebSocketConnect = () => {
}

const handleWebSocketDisconnect = () => {
}

const handleWebSocketError = (error) => {
}

const initWebSocket = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    return
  }

  const websocketUserType = currentUserType.value === 'user' ? 'jobseeker' : currentUserType.value
  
  WebSocketService.connect(token, websocketUserType)
  WebSocketService.onMessage(handleWebSocketMessage)
  WebSocketService.onConnect(handleWebSocketConnect)
  WebSocketService.onDisconnect(handleWebSocketDisconnect)
  WebSocketService.onError(handleWebSocketError)
}

onMounted(async () => {
  getUserInfo()
  getUserAvatar()
  await loadJobInfo()
  loadMessages()
  initWebSocket()
})

onUnmounted(() => {
  WebSocketService.disconnect()
})
</script>

<style scoped>
.chat-page {
  height: 100vh;
  background-color: #f5f5f5;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-messages {
  flex: 1;
  padding: 30rpx 5rpx;
  overflow-y: auto;
  background: #f5f5f5;
}

.message {
  display: flex;
  gap: 20rpx;
  margin-bottom: 30rpx;
  align-items: flex-start;
}

.message.self {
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

.message.self .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.message.other .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.message-text {
  padding: 20rpx 25rpx;
  border-radius: 12rpx;
  font-size: 28rpx;
  line-height: 1.5;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message.other .message-text {
  background: white;
  color: #333;
  border-bottom-left-radius: 4rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.message.self .message-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom-right-radius: 4rpx;
}

.message-time {
  font-size: 22rpx;
  color: #999;
  margin-top: 8rpx;
}

.message.self .message-time {
  text-align: right;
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
