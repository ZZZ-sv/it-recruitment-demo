<template>
  <div class="top-navbar-container">
    <!-- 顶部通知栏 -->
    <div class="top-notice-bar">
      <span class="notice-text" @click="showAnnouncementDetail">🔔公告：{{ currentAnnouncement }}</span>
      <span class="feedback-link" @click="openFeedbackModal">意见反馈</span>
    </div>

    <!-- 公告详情弹窗 -->
    <div v-if="showAnnouncementModal" class="announcement-modal-overlay" @click.self="closeAnnouncementModal">
      <div class="announcement-modal">
        <div class="modal-header">
          <h3>{{ currentAnnouncementDetail.title }}</h3>
          <button class="close-btn" @click="closeAnnouncementModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="announcement-meta">
            <span class="publish-time">发布时间：{{ formatDate(currentAnnouncementDetail.publishTime) }}</span>
          </div>
          <div class="announcement-content" v-html="currentAnnouncementDetail.content"></div>
        </div>
      </div>
    </div>

    <!-- 意见反馈弹窗 -->
    <div v-if="showFeedbackModal" class="modal-overlay" @click.self="closeFeedbackModal">
      <div class="feedback-modal">
        <div class="modal-header">
          <h3>意见反馈</h3>
          <button class="close-btn" @click="closeFeedbackModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label for="feedbackType" class="required">反馈类型</label>
            <select id="feedbackType" v-model="feedbackForm.type" class="form-input">
              <option value="">请选择反馈类型</option>
              <option value="technical">技术问题</option>
              <option value="optimization">优化建议</option>
              <option value="bug">Bug报告</option>
              <option value="other">其他</option>
            </select>
            <div v-if="feedbackErrors.type" class="error-message">{{ feedbackErrors.type }}</div>
          </div>
          <div class="form-group">
            <label for="feedbackContent" class="required">反馈内容</label>
            <textarea id="feedbackContent" v-model="feedbackForm.content" class="form-textarea" rows="5"></textarea>
            <div v-if="feedbackErrors.content" class="error-message">{{ feedbackErrors.content }}</div>
          </div>
          <div class="form-group">
            <label for="feedbackContact">联系方式（选填）</label>
            <input type="text" id="feedbackContact" v-model="feedbackForm.contact" class="form-input" placeholder="请输入您的联系方式">
          </div>
          <div class="form-actions">
            <button @click="submitFeedback" class="submit-btn">提交反馈</button>
            <button @click="closeFeedbackModal" class="cancel-btn">取消</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改密码弹窗 -->
    <div v-if="showChangePasswordModal" class="modal-overlay" @click.self="closeChangePasswordModal">
      <div class="change-password-modal">
        <div class="modal-header">
          <h3>修改密码</h3>
          <button class="close-btn" @click="closeChangePasswordModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label for="oldPassword" class="required">当前密码</label>
            <input type="password" id="oldPassword" v-model="passwordForm.oldPassword" class="form-input" @blur="validatePasswordField('oldPassword', passwordForm.oldPassword)">
            <div v-if="passwordErrors.oldPassword" class="error-message">{{ passwordErrors.oldPassword }}</div>
          </div>
          <div class="form-group">
            <label for="newPassword" class="required">新密码</label>
            <input type="password" id="newPassword" v-model="passwordForm.newPassword" class="form-input" @blur="validatePasswordField('newPassword', passwordForm.newPassword)">
            <div v-if="passwordErrors.newPassword" class="error-message">{{ passwordErrors.newPassword }}</div>
          </div>
          <div class="form-group">
            <label for="confirmPassword" class="required">确认密码</label>
            <input type="password" id="confirmPassword" v-model="passwordForm.confirmPassword" class="form-input" @blur="validatePasswordField('confirmPassword', passwordForm.confirmPassword)">
            <div v-if="passwordErrors.confirmPassword" class="error-message">{{ passwordErrors.confirmPassword }}</div>
          </div>
          <div class="form-actions">
            <button @click="submitChangePassword" class="submit-btn">保存修改</button>
            <button @click="closeChangePasswordModal" class="cancel-btn">取消</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="navbar-content">
        <div class="logo-section">
          <img src="/logo.png" alt="灵犀智聘" class="logo-img">
          <h2>灵犀智聘</h2>
        </div>
        <div class="nav-menu">
          <div class="nav-item" :class="{ active: activeMenu === 'home' }" @click="switchMenu('home')">首页</div>
          <div class="nav-item" :class="{ active: activeMenu === 'my-applications' }" @click="switchMenu('my-applications')">我的投递</div>
          <div class="nav-item" :class="{ active: activeMenu === 'my-favorites' }" @click="switchMenu('my-favorites')">我的收藏</div>
          <div class="nav-item" :class="{ active: activeMenu === 'message-center' }" @click="switchMenu('message-center')">消息中心</div>
          <div class="nav-item" :class="{ active: activeMenu === 'my-feedbacks' }" @click="switchMenu('my-feedbacks')">我的反馈</div>
          <div class="nav-item" :class="{ active: activeMenu === 'my-resume' }" @click="switchMenu('my-resume')">我的简历</div>
          <div class="nav-item" :class="{ active: activeMenu === 'profile' }" @click="switchMenu('profile')">个人中心</div>
        </div>
        <div class="user-section">
          <div class="user-info-dropdown" @mouseenter="handleDropdownMouseEnter" @mouseleave="handleDropdownMouseLeave">
            <div class="user-avatar">
              <img :src="userInfo.avatar || '/yhtouxiang.png'" alt="用户头像" class="avatar-img">
            </div>
            <span class="user-name">{{ userInfo.username || '用户' }}</span>
            <div v-if="showDropdown" class="dropdown-menu">
              <div class="dropdown-item" @click="handlePasswordChangeClick">修改密码</div>
              <div class="dropdown-item" @click="logout">退出登录</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'TopNavbar',
  props: {
    currentMenu: {
      type: String,
      default: 'home'
    }
  },
  emits: ['menu-change'],
  setup(props, { emit }) {
    const router = useRouter()
    
    const showDropdown = ref(false)
    let dropdownTimeout = null
    const activeMenu = ref(props.currentMenu)
    
    const userInfo = ref({
      id: null,
      username: '',
      realName: '',
      phone: '',
      email: '',
      gender: 1,
      avatar: null
    })
    
    const announcements = ref([])
    const currentAnnouncement = ref('')
    const currentIndex = ref(0)
    const showAnnouncementModal = ref(false)
    const currentAnnouncementDetail = ref({})
    let announcementTimer = null
    
    const showChangePasswordModal = ref(false)
    const passwordForm = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    const passwordErrors = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const showFeedbackModal = ref(false)
    const feedbackForm = ref({
      type: '',
      content: '',
      contact: ''
    })
    const feedbackErrors = ref({
      type: '',
      content: ''
    })

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      emit('menu-change', menuKey)
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'my-applications') {
        router.push('/my-deliveries')
      } else if (menuKey === 'my-favorites') {
        router.push('/my-favorites')
      } else if (menuKey === 'message-center') {
        router.push('/chat')
      } else if (menuKey === 'my-feedbacks') {
        router.push('/my-feedbacks')
      } else if (menuKey === 'my-resume') {
        router.push('/my-resume')
      } else if (menuKey === 'profile') {
        router.push('/profile')
      }
    }

    const handlePasswordChangeClick = () => {
      showChangePasswordModal.value = true
    }

    const handleDropdownMouseEnter = () => {
      if (dropdownTimeout) {
        clearTimeout(dropdownTimeout)
        dropdownTimeout = null
      }
      showDropdown.value = true
    }

    const handleDropdownMouseLeave = () => {
      dropdownTimeout = setTimeout(() => {
        showDropdown.value = false
      }, 200)
    }

    const closeChangePasswordModal = () => {
      showChangePasswordModal.value = false
      passwordForm.value = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
      passwordErrors.value = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    }

    const validatePasswordField = (field, value) => {
      passwordErrors.value[field] = ''
      
      if (!value || value.trim() === '') {
        passwordErrors.value[field] = '此项不能为空'
        return false
      }
      
      if (field === 'newPassword') {
        if (value.length < 6) {
          passwordErrors.value[field] = '密码长度不能少于6位'
          return false
        }
      }
      
      if (field === 'confirmPassword') {
        if (value !== passwordForm.value.newPassword) {
          passwordErrors.value[field] = '两次输入的密码不一致'
          return false
        }
      }
      
      return true
    }

    const validatePasswordForm = () => {
      let isValid = true
      
      if (!validatePasswordField('oldPassword', passwordForm.value.oldPassword)) {
        isValid = false
      }
      
      if (!validatePasswordField('newPassword', passwordForm.value.newPassword)) {
        isValid = false
      }
      
      if (!validatePasswordField('confirmPassword', passwordForm.value.confirmPassword)) {
        isValid = false
      }
      
      if (isValid && passwordForm.value.oldPassword === passwordForm.value.newPassword) {
        alert('新密码不能与当前密码相同')
        return false
      }
      
      return isValid
    }

    const submitChangePassword = async () => {
      if (!validatePasswordForm()) {
        return
      }
      
      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch('/api/user/change-password', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            oldPassword: passwordForm.value.oldPassword,
            newPassword: passwordForm.value.newPassword,
            confirmPassword: passwordForm.value.confirmPassword
          })
        })
        
        const data = await response.json()
        
        if (data.code === 200) {
          alert('密码修改成功，请重新登录')
          closeChangePasswordModal()
          ;['user', 'company', 'admin'].forEach(r => {
            localStorage.removeItem(r + '_token')
            localStorage.removeItem(r + '_info')
          })
          localStorage.removeItem('user_avatar')
          localStorage.removeItem('company_logo')
          localStorage.removeItem('token')
          router.push('/login')
        } else {
          alert(data.message || '密码修改失败，请检查当前密码是否正确')
        }
      } catch (error) {
        alert('修改密码失败，请稍后重试')
      }
    }
    
    const logout = () => {
      if (confirm('确定要退出登录吗？')) {
        ;['user', 'company', 'admin'].forEach(r => {
          localStorage.removeItem(r + '_token')
          localStorage.removeItem(r + '_info')
        })
        localStorage.removeItem('user_avatar')
        localStorage.removeItem('company_logo')
        localStorage.removeItem('token')
        router.push('/login')
      }
    }
    
    const openFeedbackModal = () => {
      showFeedbackModal.value = true
    }
    
    const closeFeedbackModal = () => {
      showFeedbackModal.value = false
      feedbackForm.value = {
        type: '',
        content: '',
        contact: ''
      }
      feedbackErrors.value = {
        type: '',
        content: ''
      }
    }
    
    const validateFeedbackForm = () => {
      feedbackErrors.value = {
        type: '',
        content: ''
      }
      
      let isValid = true
      
      if (!feedbackForm.value.type || feedbackForm.value.type.trim() === '') {
        feedbackErrors.value.type = '请选择反馈类型'
        isValid = false
      }
      
      if (!feedbackForm.value.content || feedbackForm.value.content.trim() === '') {
        feedbackErrors.value.content = '请填写反馈内容'
        isValid = false
      } else if (feedbackForm.value.content.length < 10) {
        feedbackErrors.value.content = '反馈内容至少需要10个字符'
        isValid = false
      }
      
      return isValid
    }
    
    const submitFeedback = async () => {
      if (!validateFeedbackForm()) {
        return
      }
      
      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch('/api/feedback/submit', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            type: feedbackForm.value.type,
            content: feedbackForm.value.content,
            contact: feedbackForm.value.contact
          })
        })
        
        const data = await response.json()
        
        if (data.code === 200) {
          alert('反馈提交成功！感谢您的宝贵意见')
          closeFeedbackModal()
        } else {
          alert(data.message || '反馈提交失败，请稍后重试')
        }
      } catch (error) {
        alert('反馈提交失败，请稍后重试')
      }
    }
    
    const showAnnouncementDetail = () => {
      if (announcements.value.length > 0) {
        currentAnnouncementDetail.value = announcements.value[currentIndex.value]
        showAnnouncementModal.value = true
      }
    }
    
    const closeAnnouncementModal = () => {
      showAnnouncementModal.value = false
    }
    
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
    }
    
    const fetchAnnouncements = async () => {
      try {
        const response = await fetch('/api/announcement/published')
        const data = await response.json()
        
        if (data.code === 200 && data.data) {
          announcements.value = data.data
          if (announcements.value.length > 0) {
            currentAnnouncement.value = announcements.value[0].title
            startAnnouncementRotation()
          }
        }
      } catch (error) {
      }
    }
    
    const startAnnouncementRotation = () => {
      if (announcements.value.length <= 1) {
        return
      }
      
      announcementTimer = setInterval(() => {
        currentIndex.value = (currentIndex.value + 1) % announcements.value.length
        currentAnnouncement.value = announcements.value[currentIndex.value].title
      }, 2000)
    }
    
    const stopAnnouncementRotation = () => {
      if (announcementTimer) {
        clearInterval(announcementTimer)
        announcementTimer = null
      }
    }

    const fetchUserInfo = async () => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token) {
          return
        }

        const response = await fetch('/api/user/profile', {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (data.code === 200 && data.data) {
          const avatarUrl = data.data.avatar ? 
            (data.data.avatar.startsWith('http') ? data.data.avatar : `${data.data.avatar}`) : 
            ''
          
          userInfo.value = {
            id: data.data.id,
            username: data.data.username,
            realName: data.data.realName,
            phone: data.data.phone,
            email: data.data.email,
            gender: data.data.gender,
            avatar: avatarUrl
          }
          localStorage.setItem('user_info', JSON.stringify(userInfo.value))
        }
      } catch (error) {
      }
    }

    onMounted(() => {
      const storedUserInfo = localStorage.getItem('user_info')
      if (storedUserInfo) {
        userInfo.value = JSON.parse(storedUserInfo)
      }
      
      fetchUserInfo()
      fetchAnnouncements()
    })
    
    onUnmounted(() => {
      stopAnnouncementRotation()
    })
    
    return {
      showDropdown,
      activeMenu,
      userInfo,
      currentAnnouncement,
      showAnnouncementModal,
      currentAnnouncementDetail,
      showChangePasswordModal,
      passwordForm,
      passwordErrors,
      showFeedbackModal,
      feedbackForm,
      feedbackErrors,
      switchMenu,
      handlePasswordChangeClick,
      handleDropdownMouseEnter,
      handleDropdownMouseLeave,
      logout,
      openFeedbackModal,
      closeFeedbackModal,
      submitFeedback,
      showAnnouncementDetail,
      closeAnnouncementModal,
      closeChangePasswordModal,
      validatePasswordField,
      submitChangePassword,
      formatDate
    }
  }
}
</script>

<style scoped>
.top-navbar-container {
  width: 100%;
}

/* 顶部通知栏 */
.top-notice-bar {
  background-color: #f0f0f0;
  padding: 8px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  box-sizing: border-box;
}

.notice-text {
  font-size: 14px;
  color: #666;
  cursor: pointer;
  flex: 1;
  text-align: left;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-right: 20px;
}

.notice-text:hover {
  color: #1976d2;
}

.feedback-link {
  font-size: 14px;
  color: #333333;
  cursor: pointer;
  flex-shrink: 0;
  text-align: right;
}

.feedback-link:hover {
  color: #1976d2;
  text-decoration: underline;
}

/* 公告详情弹窗 */
.announcement-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
}

.announcement-modal {
  background-color: white;
  border-radius: 8px;
  max-width: 600px;
  width: 90%;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
}

.announcement-meta {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e0e0e0;
}

.publish-time {
  font-size: 14px;
  color: #666;
}

.announcement-content {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}

/* 修改密码弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
}

.change-password-modal {
  background-color: white;
  border-radius: 8px;
  width: 400px;
  max-width: 90%;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #333;
}

.form-group label.required::before {
  content: '*';
  color: red;
  margin-right: 4px;
}

.form-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #1976d2;
}

.error-message {
  color: red;
  font-size: 12px;
  margin-top: 5px;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 25px;
}

.submit-btn,
.cancel-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.submit-btn {
  background-color: #1976d2;
  color: white;
}

.submit-btn:hover {
  background-color: #1565c0;
}

.cancel-btn {
  background-color: #f5f5f5;
  color: #333;
}

.cancel-btn:hover {
  background-color: #e0e0e0;
}

/* 意见反馈弹窗 */
.feedback-modal {
  background-color: white;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.form-textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  box-sizing: border-box;
  resize: vertical;
}

.form-textarea:focus {
  outline: none;
  border-color: #1976d2;
}

/* 顶部导航栏 */
.top-navbar {
  height: 60px;
  background-color: #1976d2;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  color: white;
  z-index: 1000;
  flex-shrink: 0;
}

.navbar-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 20px;
  max-width: 100%;
  margin: 0 auto;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo-img {
  height: 40px;
  width: auto;
}

.logo-section h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.nav-menu {
  display: flex;
  gap: 30px;
}

.nav-item {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  padding: 8px 12px;
  position: relative;
  transition: color 0.3s;
}

.nav-item:hover {
  color: white;
}

.nav-item.active {
  color: white;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 12px;
  right: 12px;
  height: 2px;
  background-color: white;
}

.user-section {
  position: relative;
}

.user-info-dropdown {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s ease;
  width: 100px;
}

.user-info-dropdown:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #ecf0f1;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-name {
  font-size: 0.9rem;
  color: white;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  background-color: white;
  min-width: 120px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  overflow: hidden;
  z-index: 1001;
  animation: dropdownFadeIn 0.3s ease;
}

@keyframes dropdownFadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.dropdown-item {
  padding: 12px 16px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: background-color 0.3s;
}

.dropdown-item:hover {
  background-color: #f5f5f5;
}
</style>
