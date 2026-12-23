<template>
  <div class="chat-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="chat-container">
      <div class="chat-sidebar">
        <div class="sidebar-header">
          <h3>消息列表</h3>
        </div>
        <div v-if="loadingConversations" class="loading-container">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>
        <div v-else-if="conversations.length > 0" class="conversation-list">
          <div 
            v-for="conv in conversations" 
            :key="conv.id" 
            class="conversation-item" 
            :class="{ active: selectedConversation && selectedConversation.id === conv.id }"
            @click="selectConversation(conv)"
          >
            <div class="conversation-avatar">
              <img v-if="conv.avatar" :src="conv.avatar" :alt="conv.otherUserName" style="width: 100%; height: 100%; border-radius: 50%; object-fit: cover;">
              <span v-else>{{ conv.otherUserName ? conv.otherUserName.charAt(0) : '?' }}</span>
            </div>
            <div class="conversation-info">
              <div class="conversation-name">{{ conv.otherUserName || '未知用户' }}</div>
              <div class="conversation-preview">{{ conv.lastMessage || '暂无消息' }}</div>
            </div>
            <div v-if="conv.unreadCount > 0" class="unread-badge">
              {{ conv.unreadCount }}
            </div>
          </div>
        </div>
        <div v-else class="empty-state">
          <div class="empty-icon">💬</div>
          <p>暂无消息</p>
        </div>
      </div>

      <div class="chat-main">
        <div v-if="selectedConversation" class="chat-content">
          <div class="chat-header">
            <div class="chat-title">
              <span>{{ selectedConversation.otherUserName || '未知用户' }}</span>
              <span class="job-title">{{ selectedConversation.jobTitle || '' }}</span>
            </div>
          </div>

          <div class="messages-container" ref="messagesContainer">
            <div v-if="loadingMessages" class="loading-container">
              <div class="loading-spinner"></div>
              <p>加载中...</p>
            </div>
            <div v-else-if="messages.length > 0" class="messages-list">
              <div 
                v-for="message in messages" 
                :key="message.id" 
                class="message-item"
                :class="{ 'message-sent': isSentByMe(message), 'message-received': !isSentByMe(message) }"
              >
                <div class="message-avatar">
                  <img :src="isSentByMe(message) ? currentUserAvatar : (message.senderAvatar || '/gstouxiang.png')" alt="头像">
                </div>
                <div class="message-bubble">
                  <div class="message-content">{{ message.content }}</div>
                  <div class="message-time">{{ formatTime(message.createTime) }}</div>
                </div>
              </div>
            </div>
            <div v-else class="empty-messages">
              <p>暂无消息，开始聊天吧！</p>
            </div>
          </div>

          <div class="chat-input-area">
            <textarea 
              v-model="inputMessage" 
              class="chat-input" 
              placeholder="输入消息..."
              @keydown.enter.prevent="sendMessage"
              rows="3"
            ></textarea>
            <button class="send-button" @click="sendMessage" :disabled="!inputMessage.trim()">
              发送
            </button>
          </div>
        </div>
        <div v-else class="no-conversation">
          <div class="empty-icon">💬</div>
          <p>选择一个对话开始聊天</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'
import WebSocketService from '../utils/websocket.js'
import axios from 'axios'

export default {
  name: 'Chat',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('message-center')
    const loadingConversations = ref(true)
    const loadingMessages = ref(false)
    const conversations = ref([])
    const messages = ref([])
    const selectedConversation = ref(null)
    const inputMessage = ref('')
    const messagesContainer = ref(null)
    const currentUserId = ref(null)
    const currentUserType = ref(null)

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'my-applications') {
        router.push('/my-deliveries')
      } else if (menuKey === 'my-favorites') {
        router.push('/my-favorites')
      } else if (menuKey === 'message-center') {
        router.push('/chat')
      } else if (menuKey === 'my-resume') {
        router.push('/my-resume')
      } else if (menuKey === 'profile') {
        router.push('/profile')
      }
    }

    const isSentByMe = (message) => {
      return message.senderId === currentUserId.value && message.senderType === currentUserType.value
    }

    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      const now = new Date()
      const diff = now - date
      
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
      if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
      if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
      
      return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
    }

    const loadConversations = async () => {
      try {
        loadingConversations.value = true
        const token = localStorage.getItem('user_token')
        if (!token) {
          return
        }

        const response = await axios.get('/api/chat/conversations', {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        if (response.data.code === 200 && response.data.data) {
          conversations.value = response.data.data.map(conv => ({
            id: `${conv.userId}_${conv.jobId}`,
            otherUserId: conv.userId,
            otherUserType: 'company',
            jobId: conv.jobId,
            otherUserName: conv.name,
            avatar: conv.avatar,
            lastMessage: conv.lastMessage,
            lastTime: conv.lastMessageTime,
            unreadCount: conv.unreadCount
          }))
        }
      } catch (error) {
      } finally {
        loadingConversations.value = false
      }
    }

    const loadMessages = async () => {
      if (!selectedConversation.value) return

      try {
        loadingMessages.value = true
        const token = localStorage.getItem('user_token')
        if (!token) {
          return
        }

        const response = await axios.get('/api/chat/conversation', {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          params: {
            otherUserId: selectedConversation.value.otherUserId,
            otherUserType: selectedConversation.value.otherUserType,
            jobId: selectedConversation.value.jobId
          }
        })

        if (response.data.code === 200 && response.data.data) {
          messages.value = response.data.data
          await nextTick()
          scrollToBottom()
        }
      } catch (error) {
      } finally {
        loadingMessages.value = false
      }
    }

    const selectConversation = (conv) => {
      selectedConversation.value = conv
      loadMessages()
      
      if (conv.unreadCount > 0) {
        markAsRead(conv)
      }
    }

    const markAsRead = async (conv) => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token) return

        await axios.post('/api/chat/mark-read', {
          senderId: conv.otherUserId,
          senderType: conv.otherUserType,
          jobId: conv.jobId
        }, {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        conv.unreadCount = 0
      } catch (error) {
      }
    }

    const sendMessage = () => {
      if (!inputMessage.value.trim() || !selectedConversation.value) {
        return
      }

      const message = {
        type: 'message',
        receiverId: selectedConversation.value.otherUserId,
        receiverType: selectedConversation.value.otherUserType,
        content: inputMessage.value.trim(),
        jobId: selectedConversation.value.jobId
      }

      WebSocketService.sendMessage(message)
      inputMessage.value = ''
    }

    const scrollToBottom = () => {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }

    const handleWebSocketMessage = (message) => {
      if (message.type === 'message') {
        const convKey = `${message.senderId}_${message.senderType}_${message.jobId}`
        
        if (selectedConversation.value && 
            selectedConversation.value.otherUserId === message.senderId &&
            selectedConversation.value.otherUserType === message.senderType &&
            selectedConversation.value.jobId === message.jobId) {
          
          messages.value.push(message)
          nextTick(() => scrollToBottom())
          
          if (!isSentByMe(message)) {
            WebSocketService.markAsRead(message.senderId, message.senderType, message.jobId)
          }
        } else {
          loadConversations()
        }
      } else if (message.type === 'history') {
        if (message.messages && message.messages.length > 0) {
          messages.value = message.messages
          nextTick(() => scrollToBottom())
        }
      }
    }

    const initWebSocket = () => {
      const token = localStorage.getItem('user_token')
      if (!token) {
        return
      }

      const websocketUserType = currentUserType.value === 'user' ? 'jobseeker' : currentUserType.value
      
      WebSocketService.connect(token, websocketUserType)
      WebSocketService.onMessage(handleWebSocketMessage)
    }

    const currentUserAvatar = ref(null)

    const getUserInfo = () => {
      return new Promise((resolve, reject) => {
        const token = localStorage.getItem('user_token')
        if (!token) {
          reject(new Error('No token found'))
          return
        }

        try {
          const payload = JSON.parse(atob(token.split('.')[1]))
          currentUserId.value = payload.userId
          currentUserType.value = payload.userType
          
          currentUserAvatar.value = localStorage.getItem('user_avatar') || '/gstouxiang.png'
          
          resolve()
        } catch (error) {
          reject(error)
        }
      })
    }

    onMounted(async () => {
      try {
        await getUserInfo()
        initWebSocket()
        loadConversations()
      } catch (error) {
      }
    })

    onUnmounted(() => {
      WebSocketService.disconnect()
    })

    return {
      activeMenu,
      loadingConversations,
      loadingMessages,
      conversations,
      messages,
      selectedConversation,
      inputMessage,
      messagesContainer,
      currentUserAvatar,
      switchMenu,
      isSentByMe,
      formatTime,
      selectConversation,
      sendMessage
    }
  }
}
</script>

<style scoped>
.chat-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.chat-container {
  display: flex;
  max-width: 1200px;
  margin: 20px auto;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  height: calc(100vh - 100px);
}

.chat-sidebar {
  width: 320px;
  border-right: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid #e5e7eb;
  background: #f9fafb;
}

.sidebar-header h3 {
  margin: 0;
  font-size: 18px;
  color: #111827;
  font-weight: 600;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  cursor: pointer;
  border-bottom: 1px solid #f3f4f6;
  transition: all 0.2s;
}

.conversation-item:hover {
  background: #f9fafb;
}

.conversation-item.active {
  background: #eff6ff;
  border-left: 3px solid #3b82f6;
}

.conversation-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 600;
  margin-right: 12px;
  flex-shrink: 0;
  overflow: hidden;
}

.conversation-avatar span {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.conversation-info {
  flex: 1;
  min-width: 0;
}

.conversation-name {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.conversation-preview {
  font-size: 13px;
  color: #6b7280;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.unread-badge {
  background: #ef4444;
  color: white;
  border-radius: 10px;
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 600;
  min-width: 20px;
  text-align: center;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.chat-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chat-header {
  padding: 20px;
  border-bottom: 1px solid #e5e7eb;
  background: #f9fafb;
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-title span:first-child {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.job-title {
  font-size: 14px;
  color: #6b7280;
  background: #f3f4f6;
  padding: 4px 12px;
  border-radius: 12px;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f9fafb;
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  max-width: 70%;
}

.message-item.message-sent {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-bubble {
  background: white;
  border-radius: 12px;
  padding: 12px 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.message-item.message-sent .message-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-content {
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
}

.message-time {
  font-size: 11px;
  margin-top: 4px;
  opacity: 0.7;
}

.message-buttons {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.offer-button {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.offer-button.accept {
  background: #10b981;
  color: white;
}

.offer-button.accept:hover {
  background: #059669;
}

.offer-button.reject {
  background: #ef4444;
  color: white;
}

.offer-button.reject:hover {
  background: #dc2626;
}

.chat-input-area {
  padding: 20px;
  border-top: 1px solid #e5e7eb;
  background: white;
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
  font-size: 14px;
  resize: none;
  font-family: inherit;
  outline: none;
  transition: border-color 0.2s;
}

.chat-input:focus {
  border-color: #667eea;
}

.send-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  padding: 12px 24px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.send-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.send-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #6b7280;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #e5e7eb;
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 12px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state,
.no-conversation,
.empty-messages {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #6b7280;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-state p,
.no-conversation p,
.empty-messages p {
  margin: 0;
  font-size: 14px;
}
</style>
