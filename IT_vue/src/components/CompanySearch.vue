<template>
  <div class="company-search-page">
    <div class="top-notice-bar">
      <span class="notice-text" @click="showAnnouncementDetail">🔔公告：{{ currentAnnouncement }}</span>
    </div>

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
          <div class="nav-item" :class="{ active: activeMenu === 'my-resume' }" @click="switchMenu('my-resume')">我的简历</div>
          <div class="nav-item" :class="{ active: activeMenu === 'profile' }" @click="switchMenu('profile')">个人中心</div>
        </div>
        <div class="user-section">
          <div class="user-info-dropdown" @mouseenter="handleDropdownMouseEnter" @mouseleave="handleDropdownMouseLeave">
            <div class="user-avatar">
              <img src="/yhtouxiang.png" alt="用户头像" class="avatar-img">
            </div>
            <span class="user-name">{{ userInfo.realName || '用户' }}</span>
            <div v-if="showDropdown" class="dropdown-menu">
              <div class="dropdown-item" @click="handlePasswordChangeClick">修改密码</div>
              <div class="dropdown-item" @click="logout">退出登录</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="search-section">
      <div class="search-container">
        <input type="text" class="search-input" v-model="searchKeyword" placeholder="请输入企业名称" @keyup.enter="searchCompanies">
        <button class="search-button" @click="searchCompanies">搜索</button>
      </div>
    </div>

    <div class="results-section">
      <div class="results-header">
        <h3>搜索结果</h3>
        <span class="results-count">共找到 {{ total }} 家企业</span>
      </div>

      <div class="company-list" v-if="companyList.length > 0">
        <div class="company-card" v-for="company in companyList" :key="company.id" @click="goToCompanyDetail(company.id)">
          <div class="company-header">
            <div class="company-logo">
              <img v-if="company.logo" :src="company.logo" :alt="company.companyName" class="company-logo-img">
              <div v-else class="default-logo">{{ company.companyName.charAt(0) }}</div>
            </div>
            <div class="company-info">
              <h4 class="company-name">{{ company.companyName }}</h4>
              <div class="company-tags">
                <span class="tag">{{ company.industry }}</span>
                <span class="tag">{{ company.scale }}</span>
                <span class="tag">{{ company.financingStage }}</span>
              </div>
            </div>
          </div>
          <div class="company-location">
            <span class="location-icon">📍</span>
            <span>{{ company.city }}</span>
            <span v-if="company.address" class="address">{{ company.address }}</span>
          </div>
          <div class="company-description">
            {{ company.description || '暂无企业介绍' }}
          </div>
          <div class="company-footer">
            <span class="create-time">入驻时间：{{ formatCreateTime(company.createTime) }}</span>
            <span class="view-jobs-btn">查看职位</span>
          </div>
        </div>
      </div>

      <div class="no-results" v-else>
        <div class="no-data-icon">🏢</div>
        <p>暂无相关企业</p>
        <p class="hint">试试其他关键词或调整筛选条件</p>
      </div>

      <div class="pagination" v-if="companyList.length > 0">
        <button class="page-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">上一页</button>
        <span class="page-info">第 {{ currentPage }} 页 / 共 {{ totalPages }} 页</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">下一页</button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

export default {
  name: 'CompanySearch',
  setup() {
    const router = useRouter()
    const route = useRoute()

    const showDropdown = ref(false)
    let dropdownTimeout = null
    const activeMenu = ref('home')
    const searchKeyword = ref('')
    const companyList = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const userInfo = ref({
      id: null,
      username: '',
      realName: '',
      phone: '',
      email: '',
      gender: 1
    })

    const filters = ref({
      scale: '',
      financingStage: '',
      city: ''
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

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'change-password') {
        showChangePasswordModal.value = true
      }
    }

    const handlePasswordChangeClick = () => {
      switchMenu('change-password')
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

    const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

    const formatCreateTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }

    const searchCompanies = async () => {
      if (!searchKeyword.value || !searchKeyword.value.trim()) {
        alert('请输入搜索关键词')
        return
      }

      try {
        const url = `/api/public/search/companies?keyword=${encodeURIComponent(searchKeyword.value.trim())}&page=${currentPage.value}&pageSize=${pageSize.value}`
        
        const response = await fetch(url)
        const data = await response.json()

        if (data.code === 200 && data.data) {
          companyList.value = data.data.list || []
          total.value = data.data.total || 0
        } else {
          alert(data.message || '搜索失败')
        }
      } catch (error) {
        alert('搜索失败，请稍后重试')
      }
    }

    const changePage = (page) => {
      if (page < 1 || page > totalPages.value) return
      currentPage.value = page
      searchCompanies()
    }

    const goBack = () => {
      router.push('/user')
    }

    const goToJobSearch = () => {
      router.push({ name: 'JobSearch', query: { keyword: searchKeyword.value } })
    }

    const goToProfile = () => {
      router.push('/user')
    }

    const goToCompanyDetail = (companyId) => {
      router.push({ name: 'CompanyDetail', params: { id: companyId } })
    }

    const logout = () => {
      if (confirm('确定要退出登录吗？')) {
        localStorage.removeItem('user_token')
        localStorage.removeItem('user_info')
        router.push('/login')
      }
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
      }, 3000)
    }

    const stopAnnouncementRotation = () => {
      if (announcementTimer) {
        clearInterval(announcementTimer)
        announcementTimer = null
      }
    }

    const validatePasswordField = (field, value) => {
      if (!value || value.trim() === '') {
        passwordErrors.value[field] = '此字段不能为空'
        return false
      }
      passwordErrors.value[field] = ''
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

      if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
        passwordErrors.value.confirmPassword = '两次输入的密码不一致'
        isValid = false
      }

      if (passwordForm.value.oldPassword === passwordForm.value.newPassword) {
        passwordErrors.value.newPassword = '新密码不能与当前密码相同'
        isValid = false
      }

      return isValid
    }

    const submitChangePassword = async () => {
      if (!validatePasswordForm()) {
        return
      }

      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch('/api/company/change-password', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify(passwordForm.value)
        })

        const data = await response.json()

        if (data.code === 200) {
          alert('密码修改成功')
          closeChangePasswordModal()
        } else {
          alert(data.message || '密码修改失败')
        }
      } catch (error) {
        alert('密码修改失败，请稍后重试')
      }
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

    onMounted(() => {
      const storedUserInfo = localStorage.getItem('user_info')
      if (storedUserInfo) {
        userInfo.value = JSON.parse(storedUserInfo)
      }

      const keyword = route.query.keyword
      if (keyword) {
        searchKeyword.value = keyword
        searchCompanies()
      }

      fetchAnnouncements()
    })

    return {
      showDropdown,
      activeMenu,
      searchKeyword,
      companyList,
      total,
      currentPage,
      totalPages,
      userInfo,
      currentAnnouncement,
      showAnnouncementModal,
      currentAnnouncementDetail,
      showChangePasswordModal,
      passwordForm,
      passwordErrors,
      formatCreateTime,
      searchCompanies,
      changePage,
      switchMenu,
      handlePasswordChangeClick,
      handleDropdownMouseEnter,
      handleDropdownMouseLeave,
      showAnnouncementDetail,
      closeAnnouncementModal,
      validatePasswordField,
      submitChangePassword,
      closeChangePasswordModal,
      formatDate,
      goToCompanyDetail,
      logout
    }
  }
}
</script>

<style scoped>
.company-search-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.top-notice-bar {
  background-color: #f0f0f0;
  padding: 8px 20px;
  text-align: left;
}

.notice-text {
  font-size: 14px;
  color: #666;
  cursor: pointer;
}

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

.search-section {
  padding: 30px 20px;
  background-color: #fff;
}

.search-container {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  gap: 10px;
}

.search-input {
  flex: 1;
  padding: 12px 20px;
  border: 2px solid #e0e0e0;
  border-radius: 5px;
  font-size: 16px;
  outline: none;
  transition: border-color 0.3s;
}

.search-input:focus {
  border-color: #1976d2;
}

.search-button {
  padding: 12px 30px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-button:hover {
  background-color: #1565c0;
}

.results-section {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  padding: 0 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.results-header h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.results-count {
  color: #666;
  font-size: 14px;
}

.company-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.company-card {
  background: white;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
}

.company-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.company-header {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
}

.company-logo {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.company-logo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.default-logo {
  color: white;
  font-size: 28px;
  font-weight: bold;
}

.company-info {
  flex: 1;
}

.company-name {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333;
  font-weight: bold;
}

.company-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  padding: 4px 12px;
  background: #f5f5f5;
  color: #666;
  border-radius: 4px;
  font-size: 12px;
}

.company-location {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
  color: #666;
  font-size: 14px;
}

.location-icon {
  font-size: 16px;
}

.address {
  color: #999;
  margin-left: 8px;
}

.company-description {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 16px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.company-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.create-time {
  color: #999;
  font-size: 12px;
}

.view-jobs-btn {
  padding: 6px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
  transition: all 0.2s;
}

.company-card:hover .view-jobs-btn {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(102, 126, 234, 0.3);
}

.no-results {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 8px;
}

.no-data-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.no-results p {
  margin: 8px 0;
  color: #666;
}

.hint {
  font-size: 14px;
  color: #999;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 30px;
  padding: 20px;
  background: white;
  border-radius: 8px;
}

.page-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.page-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
}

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
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.change-password-modal .modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e0e0e0;
}

.change-password-modal .modal-header h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.change-password-modal .close-btn {
  background: none;
  border: none;
  font-size: 28px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.change-password-modal .close-btn:hover {
  color: #666;
}

.change-password-modal .modal-body {
  padding: 24px;
}

.change-password-modal .form-group {
  margin-bottom: 20px;
}

.change-password-modal .form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.change-password-modal .form-group label.required::before {
  content: '*';
  color: #ff4d4f;
  margin-right: 4px;
}

.change-password-modal .form-input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
  box-sizing: border-box;
}

.change-password-modal .form-input:focus {
  outline: none;
  border-color: #1976d2;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.1);
}

.change-password-modal .error-message {
  color: #ff4d4f;
  font-size: 12px;
  margin-top: 4px;
}

.change-password-modal .form-actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}

.change-password-modal .submit-btn {
  flex: 1;
  padding: 10px 20px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.change-password-modal .submit-btn:hover {
  background-color: #1565c0;
}

.change-password-modal .cancel-btn {
  flex: 1;
  padding: 10px 20px;
  background-color: #f5f5f5;
  color: #666;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.change-password-modal .cancel-btn:hover {
  background-color: #e0e0e0;
  border-color: #b0b0b0;
}
</style>
