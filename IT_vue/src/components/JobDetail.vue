<template>
  <div class="job-detail-page">
    <!-- 顶部导航栏组件 -->
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="jobDetail" class="main-content">
      <div class="job-header-banner">
        <div class="banner-left">
          <h1 class="job-title">{{ jobDetail.title }}</h1>
          <div class="job-salary">{{ formatSalary(jobDetail.salaryMin, jobDetail.salaryMax, jobDetail.salaryUnit) }}</div>
          <div class="job-basic-info">
            <span>{{ jobDetail.workCity }}</span>
            <span>/</span>
            <span>{{ formatExperience(jobDetail.experienceRequired) }}</span>
            <span>/</span>
            <span>{{ jobDetail.educationRequired }}</span>
            <span>/</span>
            <span>{{ jobDetail.workType }}</span>
          </div>
        </div>
        <div class="banner-right">
          <button class="action-btn favorite-btn" :class="{ 'favorited': isFavorited }" @click="handleFavorite">
            <span class="btn-icon">{{ isFavorited ? '★' : '☆' }}</span>
            <span>{{ isFavorited ? '已收藏' : '收藏岗位' }}</span>
          </button>
          <button class="action-btn chat-btn" @click="handleChat">
            <span class="btn-icon">💬</span>
            <span>在线沟通</span>
          </button>
          <button class="action-btn apply-btn" :class="{ 'delivered': hasDelivered }" @click="handleApply">
            <span class="btn-icon">{{ hasDelivered ? '✓' : '📤' }}</span>
            <span>{{ hasDelivered ? '已投递' : '投递简历' }}</span>
          </button>
        </div>
      </div>

      <div class="content-wrapper">
        <div class="left-content">
          <div class="content-section">
            <h2 class="section-title">职位描述</h2>
            <div class="section-content">
              <div class="description-block">
                <h3 class="block-title">关于我们</h3>
                <p class="block-text">{{ jobDetail.companyDescription || '暂无公司介绍' }}</p>
              </div>
              <div class="description-block">
                <h3 class="block-title">岗位职责</h3>
                <ul class="duty-list">
                  <li v-for="(item, index) in parseDescription(jobDetail.description)" :key="index">{{ item }}</li>
                  <li v-if="!jobDetail.description">暂无岗位职责描述</li>
                </ul>
              </div>
              <div class="description-block">
                <h3 class="block-title">岗位要求</h3>
                <ul class="requirement-list">
                  <li v-for="(item, index) in parseDescription(jobDetail.requirements)" :key="index">{{ item }}</li>
                  <li v-if="!jobDetail.requirements">暂无岗位要求描述</li>
                </ul>
              </div>
            </div>
          </div>
        </div>

        <div class="right-sidebar">
          <div class="sidebar-card company-card">
            <div class="card-header">
              <h3>公司基本信息</h3>
            </div>
            <div class="card-body">
              <div class="company-header">
                <div class="company-logo">
                  <img :src="jobDetail.companyLogo || '/gstouxiang.png'" alt="公司Logo" class="logo-img">
                </div>
                <div class="company-info">
                  <div class="company-name">{{ jobDetail.companyName }}</div>
                  <div class="company-status">状态：{{ jobDetail.status === 1 ? '正常' : '异常' }}</div>
                </div>
              </div>
              <div class="company-details">
                <div class="detail-item">
                  <span class="detail-label">行业：</span>
                  <span class="detail-value">{{ jobDetail.industry }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">规模：</span>
                  <span class="detail-value">{{ jobDetail.companySize || '暂无' }}</span>
                </div>
                <div class="detail-item">
                  <span class="detail-label">地址：</span>
                  <span class="detail-value">{{ jobDetail.companyAddress || '暂无' }}</span>
                </div>
              </div>
              <button class="view-all-jobs-btn" @click="viewCompanyJobs">查看全部职位</button>
            </div>
          </div>

          <div class="sidebar-card recommend-card">
            <div class="card-header">
              <h3>你可能对这些职位感兴趣</h3>
            </div>
            <div class="card-body">
              <div v-if="recommendedJobs.length > 0" class="recommend-list">
                <div v-for="job in recommendedJobs" :key="job.id" class="recommend-item" @click="goToJobDetail(job.id)">
                  <div class="recommend-job-title">{{ job.title }}</div>
                  <div class="recommend-job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</div>
                  <div class="recommend-tags">
                    <span v-for="(tag, index) in job.tags" :key="index" class="recommend-tag">{{ tag }}</span>
                  </div>
                  <div class="recommend-company">{{ job.companyName }}</div>
                  <div v-if="job.similarityScore" class="recommend-match">
                    <span class="match-label">匹配度：</span>
                    <span class="match-score">{{ (job.similarityScore * 100).toFixed(0) }}%</span>
                  </div>
                  <div v-if="job.recommendReason" class="recommend-reason">{{ job.recommendReason }}</div>
                </div>
              </div>
              <div v-else class="no-recommend">
                <p>暂无推荐职位</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="error-container">
      <div class="error-icon">❌</div>
      <p>职位不存在或已被删除</p>
      <button class="back-btn" @click="goBack">返回</button>
    </div>

    <DeliveryResume 
      :visible="deliveryVisible" 
      :position-id="jobDetail?.id"
      @close="handleDeliveryClose"
      @success="handleDeliverySuccess"
    />

    <div v-if="chatVisible" class="chat-modal-overlay" @click="handleChatClose">
      <div class="chat-modal" @click.stop>
        <div class="chat-modal-header">
          <div class="chat-modal-title">
            <img :src="jobDetail?.companyLogo || '/gstouxiang.png'" class="chat-company-logo">
            <span>{{ jobDetail?.companyName || '企业客服' }}</span>
          </div>
          <button class="chat-modal-close" @click="handleChatClose">×</button>
        </div>
        <div class="chat-modal-body">
          <div v-if="chatMessages.length === 0" class="chat-empty">
            <div class="chat-empty-icon">💬</div>
            <p>开始与{{ jobDetail?.companyName || '企业' }}沟通吧</p>
          </div>
          <div v-else class="chat-messages" ref="chatMessagesRef">
            <div v-for="(message, index) in chatMessages" :key="index" class="message-item" :class="{ 'message-sent': isSentByMe(message), 'message-received': !isSentByMe(message) }">
              <div class="message-avatar">
                <img :src="isSentByMe(message) ? currentUserAvatar : (message.senderAvatar || jobDetail?.companyLogo || '/gstouxiang.png')" alt="头像">
              </div>
              <div class="message-bubble">
                <div class="message-content">{{ message.content }}</div>
                <div class="message-time">{{ formatMessageTime(message.createTime) }}</div>
              </div>
            </div>
          </div>
        </div>
        <div class="chat-modal-footer">
          <div class="chat-input-wrapper">
            <textarea
              v-model="chatInput"
              class="chat-input"
              placeholder="输入消息..."
              @keydown.enter.prevent="handleChatSend"
              rows="1"
            ></textarea>
            <button class="chat-send-btn" @click="handleChatSend" :disabled="!chatInput.trim() || chatSending">
              {{ chatSending ? '发送中...' : '发送' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import TopNavbar from './TopNavbar.vue'
import DeliveryResume from './DeliveryResume.vue'
import WebSocketService from '../utils/websocket.js'
import axios from 'axios'

export default {
  name: 'JobDetail',
  components: {
    TopNavbar,
    DeliveryResume
  },
  setup() {
    const router = useRouter()
    const route = useRoute()

    const activeMenu = ref('home')
    const jobDetail = ref(null)
    const loading = ref(true)
    const recommendedJobs = ref([])
    const isFavorited = ref(false)
    const hasDelivered = ref(false)
    const deliveryVisible = ref(false)
    const chatVisible = ref(false)
    const chatMessages = ref([])
    const chatInput = ref('')
    const chatSending = ref(false)
    const chatMessagesRef = ref(null)
    const currentUserId = ref(null)
    const currentUserType = ref(null)
    const currentUserAvatar = ref(null)

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      }
    }

    const formatSalary = (min, max, unit) => {
      if (!min && !max) return '薪资面议'
      if (!unit) unit = '元/月'
      if (min && max) {
        return `${min}-${max} ${unit}`
      }
      return min ? `${min}+ ${unit}` : `${max} ${unit}`
    }

    const formatExperience = (exp) => {
      if (!exp) return '经验不限'
      return exp
    }

    const parseDescription = (desc) => {
      if (!desc) return []
      return desc.split('\n').filter(item => item.trim())
    }

    const formatMessageTime = (timeStr) => {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      const now = new Date()
      const diff = now - date
      
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
      if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
      if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
      
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${hours}:${minutes}`
    }

    const isSentByMe = (message) => {
      return message.senderId === currentUserId.value && message.senderType === currentUserType.value
    }

    const scrollToBottom = () => {
      nextTick(() => {
        if (chatMessagesRef.value) {
          chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
        }
      })
    }

    const handleFavorite = async () => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token) {
          alert('请先登录')
          router.push('/login')
          return
        }

        let apiUrl = ''
        let method = ''
        let successMessage = ''

        if (isFavorited.value) {
          apiUrl = '/api/job-collect/remove'
          method = 'DELETE'
          successMessage = '取消收藏成功'
        } else {
          apiUrl = '/api/job-collect/add'
          method = 'POST'
          successMessage = '收藏成功'
        }

        const response = await fetch(apiUrl, {
          method: method,
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            positionId: jobDetail.value.id
          })
        })

        const data = await response.json()
        if (data.code === 200) {
          isFavorited.value = !isFavorited.value
          alert(successMessage)
        } else {
          alert(data.message || '操作失败')
        }
      } catch (error) {
        alert('操作失败，请重试')
      }
    }

    const handleApply = () => {
      const token = localStorage.getItem('user_token')
      if (!token) {
        alert('请先登录')
        router.push('/login')
        return
      }
      if (hasDelivered.value) {
        alert('您已投递过该职位')
        return
      }
      deliveryVisible.value = true
    }

    const handleChat = async () => {
      const token = localStorage.getItem('user_token')
      if (!token) {
        alert('请先登录')
        router.push('/login')
        return
      }
      
      chatVisible.value = true
      
      try {
        const response = await axios.get('/api/chat/conversation', {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          params: {
            otherUserId: jobDetail.value.companyId,
            otherUserType: 'company',
            jobId: jobDetail.value.id
          }
        })

        if (response.data.code === 200 && response.data.data) {
          chatMessages.value = response.data.data
          await nextTick()
          scrollToBottom()
        }
      } catch (error) {
      }
    }

    const handleChatClose = () => {
      chatVisible.value = false
    }

    const handleChatSend = () => {
      if (!chatInput.value.trim() || chatSending.value || !jobDetail.value) return

      const userMessage = chatInput.value.trim()
      
      const message = {
        type: 'message',
        receiverId: jobDetail.value.companyId,
        receiverType: 'company',
        content: userMessage,
        jobId: jobDetail.value.id
      }

      WebSocketService.sendMessage(message)
      
      chatMessages.value.push({
        senderId: currentUserId.value,
        senderType: currentUserType.value,
        senderAvatar: currentUserAvatar.value,
        receiverId: jobDetail.value.companyId,
        receiverType: 'company',
        content: userMessage,
        jobId: jobDetail.value.id,
        createTime: new Date().toISOString()
      })
      
      chatInput.value = ''
      chatSending.value = false
      scrollToBottom()
    }

    const handleWebSocketMessage = (message) => {
      if (message.type === 'message') {
        if (message.senderId === jobDetail.value?.companyId && 
            message.senderType === 'company' &&
            message.jobId === jobDetail.value?.id) {
          chatMessages.value.push(message)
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

    const handleDeliveryClose = () => {
      deliveryVisible.value = false
    }

    const handleDeliverySuccess = () => {
      deliveryVisible.value = false
      hasDelivered.value = true
    }

    const viewCompanyJobs = () => {
      if (jobDetail.value && jobDetail.value.companyId) {
        router.push(`/company/${jobDetail.value.companyId}`)
      }
    }

    const goToJobDetail = (jobId) => {
      router.push(`/job/${jobId}`)
    }

    const goBack = () => {
      router.back()
    }

    const checkFavoriteStatus = async () => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token || !jobDetail.value) return

        const response = await fetch(`/api/job-collect/check?positionId=${jobDetail.value.id}`, {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (data.code === 200) {
          isFavorited.value = data.data
        }
      } catch (error) {
      }
    }

    const checkDeliveryStatus = async () => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token || !jobDetail.value) return

        const response = await fetch(`/api/delivery/check?positionId=${jobDetail.value.id}`, {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (data.code === 200 && data.data) {
          hasDelivered.value = data.data.hasDelivered
        }
      } catch (error) {
      }
    }

    const fetchJobDetail = async () => {
      try {
        const jobId = route.params.id
        const response = await fetch(`/api/job/detail/${jobId}`)
        const data = await response.json()

        if (data.code === 200 && data.data) {
          jobDetail.value = data.data
          await checkFavoriteStatus()
          await checkDeliveryStatus()
          await fetchRecommendedJobs(data.data.industry)
        } else {
          jobDetail.value = null
        }
      } catch (error) {
        jobDetail.value = null
      } finally {
        loading.value = false
      }
    }

    const fetchRecommendedJobs = async (industry) => {
      try {
        const token = localStorage.getItem('user_token')
        
        if (token) {
          const response = await fetch('/api/recommendation/hybrid/jobs?topN=3', {
            method: 'GET',
            headers: {
              'X-Access-Token': `Bearer ${token}`
            }
          })

          const data = await response.json()
          
          if (data.code === 200 && data.data && data.data.length > 0) {
            recommendedJobs.value = data.data
              .filter(job => job.positionId !== jobDetail.value?.id)
              .slice(0, 3)
              .map(job => ({
                ...job.jobPosition,
                id: job.positionId,
                similarityScore: job.similarityScore,
                recommendReason: job.recommendReason,
                tags: [job.jobPosition.workType, job.jobPosition.educationRequired].filter(Boolean)
              }))
            return
          }
        }

        const response = await fetch(`/api/job/by-category?category=${encodeURIComponent(industry)}&page=1&pageSize=5`)
        const data = await response.json()

        if (data.code === 200 && data.data && data.data.list) {
          recommendedJobs.value = data.data.list
            .filter(job => job.id !== jobDetail.value?.id)
            .slice(0, 3)
            .map(job => ({
              ...job,
              similarityScore: 0.5,
              recommendReason: '同类推荐',
              tags: [job.workType, job.educationRequired].filter(Boolean)
            }))
        }
      } catch (error) {
        recommendedJobs.value = []
      }
    }

    onMounted(async () => {
      fetchJobDetail()
      
      try {
        await getUserInfo()
        initWebSocket()
      } catch (error) {
      }
    })

    watch(() => route.params.id, (newId, oldId) => {
      if (newId && newId !== oldId) {
        fetchJobDetail()
      }
    })

    onUnmounted(() => {
      WebSocketService.disconnect()
    })

    return {
      activeMenu,
      jobDetail,
      loading,
      recommendedJobs,
      isFavorited,
      hasDelivered,
      deliveryVisible,
      chatVisible,
      chatMessages,
      chatInput,
      chatSending,
      chatMessagesRef,
      currentUserId,
      currentUserType,
      currentUserAvatar,
      formatSalary,
      formatExperience,
      parseDescription,
      formatMessageTime,
      isSentByMe,
      handleFavorite,
      handleApply,
      handleChat,
      handleChatClose,
      handleChatSend,
      handleDeliveryClose,
      handleDeliverySuccess,
      viewCompanyJobs,
      goToJobDetail,
      goBack,
      switchMenu
    }
  }
}
</script>

<style scoped>
.job-detail-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #1976d2;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-container p {
  color: #666;
  font-size: 16px;
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
}

.error-icon {
  font-size: 60px;
  margin-bottom: 20px;
}

.error-container p {
  color: #666;
  font-size: 16px;
  margin-bottom: 20px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 10px 20px;
  background-color: white;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
}

.back-btn:hover {
  background-color: #f5f5f5;
  border-color: #d0d0d0;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.job-header-banner {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  padding: 40px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  margin: 0 auto;
}

.banner-left {
  margin-left:10px;
  flex: 1;
}

.job-title {
  margin: 0 0 15px 0;
  font-size: 32px;
  color: white;
  font-weight: bold;
}

.job-salary {
  font-size: 28px;
  color: #ff9800;
  font-weight: bold;
  margin-bottom: 15px;
}

.job-basic-info {
  display: flex;
  gap: 10px;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.9);
}

.banner-right {
  display: flex;
  gap: 15px;
  margin-right: 40px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.favorite-btn {
  background-color: #4caf50;
  color: white;
}

.favorite-btn:hover {
  background-color: #45a049;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.favorite-btn.favorited {
  background-color: #ff9800;
}

.favorite-btn.favorited:hover {
  background-color: #f57c00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 152, 0, 0.3);
}

.chat-btn {
  background-color: #9c27b0;
  color: white;
}

.chat-btn:hover {
  background-color: #7b1fa2;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(156, 39, 176, 0.3);
}

.apply-btn {
  background-color: #2196f3;
  color: white;
}

.apply-btn:hover {
  background-color: #1976d2;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(33, 150, 243, 0.3);
}

.apply-btn.delivered {
  background-color: #4caf50;
  cursor: default;
}

.apply-btn.delivered:hover {
  background-color: #4caf50;
  transform: none;
  box-shadow: none;
}

.btn-icon {
  font-size: 18px;
}

.content-wrapper {
  display: flex;
  gap: 20px;
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  padding: 0 20px;
  flex: 1;
}

.left-content {
  flex: 1;
  min-width: 0;
}

.right-sidebar {
  width: 320px;
  flex-shrink: 0;
}

.content-section {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.section-title {
  margin: 0 0 25px 0;
  font-size: 24px;
  color: #333;
  font-weight: bold;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
}

.section-content {
  line-height: 1.8;
}

.description-block {
  margin-bottom: 30px;
}

.block-title {
  margin: 0 0 15px 0;
  font-size: 18px;
  color: #333;
  font-weight: 600;
}

.block-text {
  color: #666;
  font-size: 15px;
  line-height: 1.8;
  margin: 0;
}

.duty-list,
.requirement-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.duty-list li,
.requirement-list li {
  position: relative;
  padding-left: 20px;
  margin-bottom: 10px;
  color: #666;
  font-size: 15px;
  line-height: 1.8;
}

.duty-list li::before,
.requirement-list li::before {
  content: '●';
  position: absolute;
  left: 0;
  color: #333;
  font-size: 16px;
  top: 3px;
}

.sidebar-card {
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  margin-bottom: 20px;
  overflow: hidden;
}

.card-header {
  background-color: #f5f5f5;
  padding: 15px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.card-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.card-body {
  padding: 20px;
}

.company-header {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.company-logo {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.company-logo .logo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.company-info {
  flex: 1;
}

.company-name {
  font-size: 18px;
  color: #333;
  font-weight: 600;
  margin-bottom: 8px;
}

.company-status {
  font-size: 14px;
  color: #666;
}

.company-details {
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  margin-bottom: 12px;
  font-size: 14px;
}

.detail-label {
  color: #999;
  min-width: 60px;
}

.detail-value {
  color: #333;
  flex: 1;
}

.view-all-jobs-btn {
  width: 100%;
  padding: 10px;
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.view-all-jobs-btn:hover {
  background-color: #45a049;
}

.recommend-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.recommend-item {
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.recommend-item:hover {
  background-color: #f0f0f0;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.recommend-job-title {
  font-size: 16px;
  color: #333;
  font-weight: 500;
  margin-bottom: 8px;
}

.recommend-job-salary {
  font-size: 16px;
  color: #f44336;
  font-weight: bold;
  margin-bottom: 10px;
}

.recommend-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.recommend-tag {
  padding: 4px 12px;
  background-color: #e0e0e0;
  color: #666;
  border-radius: 4px;
  font-size: 12px;
}

.recommend-company {
  font-size: 14px;
  color: #999;
}

.recommend-match {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #e0e0e0;
}

.match-label {
  font-size: 13px;
  color: #666;
}

.match-score {
  font-size: 14px;
  color: #4caf50;
  font-weight: bold;
}

.recommend-reason {
  font-size: 13px;
  color: #666;
  margin-top: 8px;
  line-height: 1.5;
}

.no-recommend {
  text-align: center;
  padding: 30px 20px;
  color: #999;
  font-size: 14px;
}

.chat-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.chat-modal {
  width: 800px;
  max-width: 90vw;
  height: 600px;
  max-height: 90vh;
  background: white;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.chat-modal-header {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e0e0e0;
}

.chat-modal-title {
  display: flex;
  align-items: center;
  gap: 12px;
  color: white;
  font-size: 18px;
  font-weight: 600;
}

.chat-company-logo {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid white;
}

.chat-modal-close {
  background: none;
  border: none;
  color: white;
  font-size: 28px;
  cursor: pointer;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background-color 0.3s;
}

.chat-modal-close:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.chat-modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f5f5;
}

.chat-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
}

.chat-empty-icon {
  font-size: 60px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.chat-empty p {
  font-size: 16px;
  margin: 0;
}

.chat-messages {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-item {
  display: flex;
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
  background: linear-gradient(135deg, #64b5f6 0%, #42a5f5 100%);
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

.chat-modal-footer {
  padding: 20px;
  border-top: 1px solid #e0e0e0;
  background-color: white;
}

.chat-input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  resize: none;
  min-height: 44px;
  max-height: 120px;
  font-family: inherit;
}

.chat-input:focus {
  outline: none;
  border-color: #1976d2;
}

.chat-send-btn {
  padding: 12px 24px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s;
  white-space: nowrap;
}

.chat-send-btn:hover:not(:disabled) {
  background-color: #1565c0;
}

.chat-send-btn:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
</style>
