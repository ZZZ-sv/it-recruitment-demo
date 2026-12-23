<template>
  <div class="ai-chat-page">
    <TopNavbar :current-menu="'chat'" @menu-change="switchMenu" />
    
    <div class="chat-container">
      <div class="chat-header">
        <div class="chat-title">
          <img src="/aiChat.jpg" alt="AI客服" class="chat-avatar">
          <div class="chat-info">
            <h2>AI智能客服</h2>
            <p class="chat-status">在线</p>
          </div>
        </div>
        <button class="clear-btn" @click="clearHistory" :disabled="isLoading">
          清空记录
        </button>
      </div>

      <div class="chat-messages" ref="messagesContainer">
        <div v-if="messages.length === 0 && !isLoading" class="empty-state">
          <div class="empty-icon">💬</div>
          <p>开始与AI客服对话吧！</p>
          <p class="empty-hint">我可以帮您解答关于求职、简历、职位等相关问题</p>
        </div>
        
        <div 
          v-for="(message, index) in messages" 
          :key="index" 
          class="message"
          :class="message.role"
        >
          <div class="message-avatar">
            <img 
              :src="message.role === 'user' ? userAvatar : aiAvatar" 
              :alt="message.role === 'user' ? '用户' : 'AI'"
            >
          </div>
          <div class="message-content">
            <div class="message-text">{{ message.content }}</div>
            <div class="message-time">{{ formatTime(message.timestamp) }}</div>
          </div>
        </div>

        <div v-if="isLoading" class="message ai">
          <div class="message-avatar">
            <img :src="aiAvatar" alt="AI">
          </div>
          <div class="message-content">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-input-area">
        <div class="input-container">
          <textarea 
            v-model="inputMessage" 
            class="chat-input" 
            placeholder="输入您的问题..."
            @keydown.enter.prevent="handleEnter"
            rows="1"
            ref="inputRef"
          ></textarea>
          <button 
            class="send-btn" 
            @click="sendMessage" 
            :disabled="!inputMessage.trim() || isLoading"
          >
            <span v-if="!isLoading">发送</span>
            <span v-else>发送中...</span>
          </button>
        </div>
        <p class="input-hint">按 Enter 发送，Shift + Enter 换行</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'
import axios from 'axios'

const router = useRouter()

const messages = ref([])
const inputMessage = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)
const inputRef = ref(null)

const aiAvatar = '/aiChat.jpg'
const userAvatar = ref('')

const activeMenu = ref('chat')

const API_BASE_URL = ''

const getUserAvatar = () => {
  const avatar = localStorage.getItem('user_avatar')
  userAvatar.value = avatar || '/gstouxiang.png'
}

const switchMenu = (menu) => {
  activeMenu.value = menu
  if (menu === 'home') {
    router.push({ name: 'UserDashboard' })
  } else if (menu === 'profile') {
    router.push({ name: 'UserProfile' })
  } else if (menu === 'job-search') {
    router.push({ name: 'JobSearch' })
  } else if (menu === 'my-resume') {
    router.push({ name: 'MyResume' })
  } else if (menu === 'my-favorites') {
    router.push({ name: 'MyFavorites' })
  } else if (menu === 'my-deliveries') {
    router.push({ name: 'MyDeliveries' })
  }
}

const getToken = () => {
  const userToken = localStorage.getItem('user_token')
  return userToken ? `Bearer ${userToken}` : null
}

const formatTime = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const loadHistory = async () => {
  try {
    const token = getToken()
    if (!token) {
      return
    }

    const response = await axios.get(`${API_BASE_URL}/api/ai-chat/history`, {
      headers: {
        'X-Access-Token': token
      }
    })

    if (response.data.code === 200 && response.data.data) {
      messages.value = response.data.data.map(msg => ({
        role: msg.role,
        content: msg.content,
        timestamp: msg.createTime
      }))
    }
  } catch (error) {
    if (error.response?.status === 401) {
      alert('登录已过期，请重新登录')
      router.push({ name: 'Login' })
    }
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

    const response = await axios.post(`${API_BASE_URL}/api/ai-chat/chat`, 
      {
        message: userMessage
      },
      {
        headers: {
          'X-Access-Token': token,
          'Content-Type': 'application/json'
        }
      }
    )

    if (response.data.code === 200 && response.data.data) {
      const aiReply = response.data.data.reply || '抱歉，AI客服暂时无法响应。'
      messages.value.push({
        role: 'assistant',
        content: aiReply,
        timestamp: new Date().toISOString()
      })
    } else {
      throw new Error(response.data.message || 'AI响应失败')
    }
  } catch (error) {
    messages.value.push({
      role: 'assistant',
      content: '抱歉，AI客服暂时无法响应，请稍后再试。',
      timestamp: new Date().toISOString()
    })

    if (error.response?.status === 401) {
      alert('登录已过期，请重新登录')
      router.push({ name: 'Login' })
    } else if (error.response?.status === 403) {
      alert('权限不足，只有求职者可以使用AI客服')
    }
  } finally {
    isLoading.value = false
    scrollToBottom()
    nextTick(() => {
      if (inputRef.value) {
        inputRef.value.focus()
      }
    })
  }
}

const handleEnter = (event) => {
  if (event.shiftKey) {
    return
  }
  sendMessage()
}

const clearHistory = async () => {
  if (!confirm('确定要清空所有聊天记录吗？')) return

  try {
    const token = getToken()
    if (!token) {
      throw new Error('未登录')
    }

    const response = await axios.delete(`${API_BASE_URL}/api/ai-chat/history`, {
      headers: {
        'X-Access-Token': token
      }
    })

    if (response.data.code === 200) {
      messages.value = []
    } else {
      throw new Error(response.data.message || '清除失败')
    }
  } catch (error) {
    alert('清除聊天记录失败: ' + (error.response?.data?.message || error.message))

    if (error.response?.status === 401) {
      router.push({ name: 'Login' })
    }
  }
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
}

.chat-container {
  max-width: 900px;
  margin: 20px auto;
  background: white;
  min-height: calc(100vh - 110px);
  display: flex;
  flex-direction: column;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chat-header {
  padding: 20px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 8px 8px 0 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 15px;
}

.chat-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  border: 3px solid white;
  object-fit: cover;
}

.chat-info h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.chat-status {
  margin: 2px 0 0 0;
  font-size: 14px;
  opacity: 0.9;
}

.chat-status::before {
  content: '●';
  color: #4ade80;
  margin-right: 5px;
}

.clear-btn {
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 20px;
  color: white;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.clear-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-1px);
}

.clear-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.chat-messages {
  height: 500px;
  padding: 20px 30px;
  overflow-y: auto;
  background: #f5f5f5;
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
  font-size: 60px;
  margin-bottom: 20px;
}

.empty-state p {
  margin: 5px 0;
  font-size: 16px;
}

.empty-hint {
  font-size: 14px;
  color: #94a3b8;
  margin-top: 10px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-avatar img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.message-content {
  max-width: 70%;
}

.message.user .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.message-text {
  padding: 10px 14px;
  border-radius: 6px;
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message.ai .message-text {
  background: white;
  color: #333;
  border-bottom-left-radius: 2px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.08);
}

.message.user .message-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom-right-radius: 2px;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.message.user .message-time {
  text-align: right;
}

.typing-indicator {
  display: flex;
  gap: 5px;
  padding: 10px 14px;
  background: white;
  border-radius: 6px;
  border-bottom-left-radius: 2px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.08);
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #667eea;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(1) {
  animation-delay: 0s;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

.chat-input-area {
  padding: 20px 30px;
  background: white;
  border-top: 1px solid #e0e0e0;
  border-radius: 0 0 8px 8px;
}

.input-container {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  resize: none;
  outline: none;
  transition: all 0.3s ease;
  font-family: inherit;
  max-height: 120px;
  overflow-y: auto;
}

.chat-input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.send-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 6px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.send-btn:active:not(:disabled) {
  transform: translateY(0);
}

.send-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.input-hint {
  margin: 8px 0 0 0;
  font-size: 12px;
  color: #94a3b8;
  text-align: center;
}

.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f0f0f0;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #999;
}
</style>
