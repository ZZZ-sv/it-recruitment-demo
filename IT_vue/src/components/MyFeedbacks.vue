<template>
  <div class="my-feedbacks-container">
    <!-- 顶部导航栏组件 -->
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />
    
    <!-- 页面主体 -->
    <div class="page-content">
      <div class="content-header">
        <h2>我的意见反馈</h2>
        <p class="subtitle">查看您提交的反馈及管理员回复</p>
      </div>
      
      <!-- 反馈列表 -->
      <div class="feedback-list" v-if="feedbacks.length > 0">
        <div 
          v-for="feedback in feedbacks" 
          :key="feedback.id" 
          class="feedback-card"
          :class="{ 'unread': feedback.isRead === 0 && feedback.status === 2 }"
        >
          <div class="feedback-header">
            <div class="feedback-type">
              <span class="type-badge" :class="getTypeClass(feedback.type)">
                {{ getTypeText(feedback.type) }}
              </span>
            </div>
            <div class="feedback-status">
              <span :class="getStatusClass(feedback.status)">
                {{ getStatusText(feedback.status) }}
              </span>
            </div>
            <div class="feedback-read" v-if="feedback.isRead === 0 && feedback.status === 2">
              <span class="unread-dot"></span>
              <span class="unread-text">未读</span>
            </div>
          </div>
          
          <div class="feedback-content">
            <p>{{ feedback.content }}</p>
          </div>
          
          <div class="feedback-meta">
            <span class="create-time">提交时间：{{ formatDateTime(feedback.createTime) }}</span>
            <span v-if="feedback.contact" class="contact">联系方式：{{ feedback.contact }}</span>
          </div>
          
          <!-- 回复内容 -->
          <div v-if="feedback.replyContent" class="reply-section">
            <div class="reply-header">
              <span class="reply-label">管理员回复</span>
              <span class="reply-time">{{ formatDateTime(feedback.replyTime) }}</span>
            </div>
            <div class="reply-content">
              <p>{{ feedback.replyContent }}</p>
            </div>
          </div>
          
          <!-- 操作按钮 -->
          <div class="feedback-actions">
            <button 
              v-if="feedback.isRead === 0 && feedback.status === 2" 
              @click="markAsRead(feedback.id)" 
              class="mark-read-btn"
            >
              标记已读
            </button>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">📝</div>
        <h3>暂无反馈记录</h3>
        <p>您还没有提交过意见反馈</p>
        <button @click="goToFeedback" class="submit-feedback-btn">提交反馈</button>
      </div>
      
      <!-- 分页区域 -->
      <div v-if="total > 0" class="pagination-section">
        <div class="pagination-info">
          <span>共 {{ total }} 条记录，第 {{ currentPage }}/{{ Math.ceil(total/pageSize) }} 页</span>
        </div>
        <div class="pagination-controls">
          <button 
            @click="handlePageChange(1)" 
            :disabled="currentPage === 1"
            class="page-btn"
          >
            首页
          </button>
          <button 
            @click="handlePageChange(currentPage - 1)" 
            :disabled="currentPage === 1"
            class="page-btn"
          >
            上一页
          </button>
          <button 
            @click="handlePageChange(currentPage + 1)" 
            :disabled="currentPage === Math.ceil(total/pageSize)"
            class="page-btn"
          >
            下一页
          </button>
          <button 
            @click="handlePageChange(Math.ceil(total/pageSize))" 
            :disabled="currentPage === Math.ceil(total/pageSize)"
            class="page-btn"
          >
            末页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'
import Footer from './Footer.vue'

export default {
  name: 'MyFeedbacks',
  components: {
    TopNavbar,
    Footer
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('my-feedbacks')
    const feedbacks = ref([])
    const loading = ref(true)
    const currentPage = ref(1)
    const pageSize = ref(5)
    const total = ref(0)
    
    const switchMenu = (menu) => {
      activeMenu.value = menu
      const menuMap = {
        'home': '/user',
        'my-applications': '/my-deliveries',
        'my-favorites': '/my-favorites',
        'message-center': '/message-center',
        'my-resume': '/my-resume',
        'profile': '/user-profile',
        'my-feedbacks': '/my-feedbacks'
      }
      if (menuMap[menu] && menuMap[menu] !== router.currentRoute.path) {
        router.push(menuMap[menu])
      }
    }
    
    const getTypeText = (type) => {
      const typeMap = {
        'technical': '技术问题',
        'optimization': '优化建议',
        'bug': 'Bug报告',
        'other': '其他'
      }
      return typeMap[type] || type
    }
    
    const getTypeClass = (type) => {
      const classMap = {
        'technical': 'type-technical',
        'optimization': 'type-optimization',
        'bug': 'type-bug',
        'other': 'type-other'
      }
      return classMap[type] || 'type-other'
    }
    
    const getStatusText = (status) => {
      const statusMap = {
        0: '待处理',
        1: '处理中',
        2: '已完成'
      }
      return statusMap[status] || '未知'
    }
    
    const getStatusClass = (status) => {
      const classMap = {
        0: 'status-pending',
        1: 'status-processing',
        2: 'status-replied'
      }
      return classMap[status] || 'status-pending'
    }
    
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }
    
    const fetchFeedbacks = async () => {
      loading.value = true
      const token = localStorage.getItem('user_token')
      try {
        const params = new URLSearchParams()
        params.append('page', currentPage.value)
        params.append('pageSize', pageSize.value)
        
        const response = await fetch(`/api/feedback/my?${params.toString()}`, {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200 && data.data) {
          feedbacks.value = data.data.list || []
          total.value = data.data.total || 0
        } else {
          feedbacks.value = []
          total.value = 0
        }
      } catch (error) {
        feedbacks.value = []
        total.value = 0
        console.error('获取反馈列表失败:', error)
      } finally {
        loading.value = false
      }
    }
    
    const handlePageChange = (page) => {
      if (page < 1 || page > Math.ceil(total.value / pageSize.value)) {
        return
      }
      currentPage.value = page
      fetchFeedbacks()
    }
    
    const markAsRead = async (id) => {
      const token = localStorage.getItem('user_token')
      try {
        const response = await fetch(`/api/feedback/${id}/read`, {
          method: 'PUT',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200) {
          const feedback = feedbacks.value.find(f => f.id === id)
          if (feedback) {
            feedback.isRead = 1
          }
        } else {
          alert('标记已读失败')
        }
      } catch (error) {
        console.error('标记已读失败:', error)
        alert('标记已读失败')
      }
    }
    
    const goToFeedback = () => {
      // 触发顶部导航栏的反馈弹窗
      window.dispatchEvent(new CustomEvent('openFeedbackModal'))
    }
    
    onMounted(() => {
      fetchFeedbacks()
    })
    
    return {
      activeMenu,
      feedbacks,
      loading,
      currentPage,
      pageSize,
      total,
      switchMenu,
      getTypeText,
      getTypeClass,
      getStatusText,
      getStatusClass,
      formatDateTime,
      markAsRead,
      goToFeedback,
      handlePageChange
    }
  }
}
</script>

<style scoped>
.my-feedbacks-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.page-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 30px 20px;
}

.content-header {
  margin-bottom: 30px;
}

.content-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.content-header .subtitle {
  font-size: 14px;
  color: #909399;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feedback-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.feedback-card:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.12);
}

.feedback-card.unread {
  border-left: 4px solid #409eff;
}

.feedback-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.type-badge {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.type-technical {
  background-color: #e6f7ff;
  color: #1890ff;
}

.type-optimization {
  background-color: #f6ffed;
  color: #52c41a;
}

.type-bug {
  background-color: #fff2e8;
  color: #fa8c16;
}

.type-other {
  background-color: #f5f5f5;
  color: #666666;
}

.feedback-status span {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 4px;
}

.status-pending {
  background-color: #fff7e6;
  color: #fa8c16;
}

.status-processing {
  background-color: #e6f7ff;
  color: #1890ff;
}

.status-replied {
  background-color: #f6ffed;
  color: #52c41a;
}

.feedback-read {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-left: auto;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background-color: #409eff;
  border-radius: 50%;
}

.unread-text {
  font-size: 12px;
  color: #409eff;
}

.feedback-content {
  margin-bottom: 12px;
}

.feedback-content p {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  margin: 0;
}

.feedback-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
}

.feedback-meta span {
  font-size: 12px;
  color: #909399;
}

.reply-section {
  background-color: #fafafa;
  border-radius: 6px;
  padding: 16px;
  margin-bottom: 16px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.reply-label {
  font-size: 12px;
  font-weight: 500;
  color: #409eff;
}

.reply-time {
  font-size: 12px;
  color: #909399;
}

.reply-content p {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  margin: 0;
}

.feedback-actions {
  display: flex;
  justify-content: flex-end;
}

.mark-read-btn {
  padding: 6px 16px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.mark-read-btn:hover {
  background-color: #66b1ff;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h3 {
  font-size: 18px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

.empty-state p {
  font-size: 14px;
  color: #909399;
  margin-bottom: 24px;
}

.submit-feedback-btn {
  padding: 10px 24px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.submit-feedback-btn:hover {
  background-color: #66b1ff;
}

.pagination-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.pagination-info {
  font-size: 14px;
  color: #606266;
}

.pagination-controls {
  display: flex;
  gap: 8px;
}

.page-btn {
  padding: 6px 12px;
  background-color: white;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
  transition: all 0.3s ease;
}

.page-btn:hover:not(:disabled) {
  background-color: #f5f7fa;
  border-color: #409eff;
  color: #409eff;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>