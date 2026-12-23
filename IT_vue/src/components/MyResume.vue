<template>
  <div class="my-resume-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="resume-container">
      <div class="resume-wrapper">
        <div class="resume-header">
          <h2>我的简历</h2>
          <div class="header-actions">
            <button class="btn btn-create" @click="goToCreateResume">创建简历</button>
          </div>
        </div>

        <div class="resume-content">
          <div v-if="loading" class="loading-container">
            <div class="loading-spinner"></div>
            <p>加载中...</p>
          </div>

          <div v-else-if="errorMessage" class="error-container">
            <p class="error-message">{{ errorMessage }}</p>
            <button class="btn btn-retry" @click="fetchResumeList">重试</button>
          </div>

          <div v-else-if="resumes.length === 0" class="empty-container">
            <p class="empty-message">您还没有创建任何简历</p>
            <button class="btn btn-create-first" @click="goToCreateResume">立即创建</button>
          </div>

          <div v-else class="resume-list">
            <div v-for="resume in resumes" :key="resume.id" class="resume-card" @click="previewResume(resume.id)">
              <div class="resume-card-header">
                <button v-if="!resume.isDefault" class="btn-action btn-set-default-left" @click.stop="setDefaultResume(resume.id)" title="设为默认">
                  设为默认
                </button>
                <button v-if="resume.isDefault" class="btn-action btn-cancel-default" @click.stop="cancelDefaultResume(resume.id)" title="取消默认">
                  取消默认
                </button>
                <h3 class="resume-name">{{ resume.resumeName }}</h3>
                <button class="btn-action btn-edit" @click.stop="editResume(resume.id)" title="编辑">
                  编辑
                </button>
                <button class="btn-action btn-delete" @click.stop="deleteResume(resume.id)" title="删除">
                  删除
                </button>
              </div>

              <div class="resume-card-body">
                <div class="resume-photo-section">
                  <div v-if="resume.photoPath" class="photo-display">
                    <img :src="resume.photoPath" alt="证件照" class="resume-photo" />
                  </div>
                  <div v-else class="photo-placeholder">
                    <span class="placeholder-icon">👤</span>
                    <span class="placeholder-text">暂无照片</span>
                  </div>
                </div>

                <div class="resume-detail-row">
                  <span class="detail-label">姓名：</span>
                  <span class="detail-value">{{ resume.name || '未填写' }}</span>
                </div>
                <div class="resume-detail-row">
                  <span class="detail-label">电话：</span>
                  <span class="detail-value">{{ resume.phone || '未填写' }}</span>
                </div>
                <div class="resume-detail-row">
                  <span class="detail-label">邮箱：</span>
                  <span class="detail-value">{{ resume.email || '未填写' }}</span>
                </div>
                <div v-if="resume.attachmentPath" class="resume-detail-row">
                  <span class="detail-label">附件：</span>
                  <a :href="resume.attachmentPath" target="_blank" class="detail-link">
                    <span class="link-icon">📄</span>
                    <span>查看附件</span>
                  </a>
                </div>
              </div>

              <div class="resume-card-footer">
                <span class="update-time">更新时间：{{ formatDate(resume.updateTime) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'MyResume',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('my-resume')
    const resumes = ref([])
    const loading = ref(false)
    const errorMessage = ref('')

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      }
    }

    const goToCreateResume = () => {
      router.push('/create-resume')
    }

    const previewResume = (resumeId) => {
      router.push(`/preview-resume/${resumeId}`)
    }

    const fetchResumeList = async () => {
      loading.value = true
      errorMessage.value = ''
      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch('/api/resume/list', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200) {
          resumes.value = data.data || []
        } else {
          errorMessage.value = data.message || '获取简历列表失败'
        }
      } catch (error) {
        errorMessage.value = '网络错误，请稍后重试'
      } finally {
        loading.value = false
      }
    }

    const editResume = (resumeId) => {
      router.push(`/edit-resume/${resumeId}`)
    }

    const deleteResume = async (resumeId) => {
      if (!confirm('确定要删除这份简历吗？此操作不可恢复。')) {
        return
      }

      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch(`/api/resume/${resumeId}`, {
          method: 'DELETE',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200) {
          alert('删除成功')
          await fetchResumeList()
        } else {
          alert(data.message || '删除失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }

    const setDefaultResume = async (resumeId) => {
      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch(`/api/resume/set-default/${resumeId}`, {
          method: 'POST',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200) {
          alert('设置成功')
          await fetchResumeList()
        } else {
          alert(data.message || '设置失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }

    const cancelDefaultResume = async (resumeId) => {
      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch(`/api/resume/cancel-default/${resumeId}`, {
          method: 'POST',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200) {
          alert('取消成功')
          await fetchResumeList()
        } else {
          alert(data.message || '取消失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }

    const formatDate = (dateString) => {
      if (!dateString) return '未知'
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    }

    onMounted(() => {
      fetchResumeList()
    })

    return {
      activeMenu,
      switchMenu,
      goToCreateResume,
      previewResume,
      resumes,
      loading,
      errorMessage,
      fetchResumeList,
      editResume,
      deleteResume,
      setDefaultResume,
      cancelDefaultResume,
      formatDate
    }
  }
}
</script>

<style scoped>
.my-resume-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.resume-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.resume-wrapper {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.resume-header {
  padding: 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e8e8e8;
}

.resume-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-create {
  background-color: #1890ff;
  color: white;
}

.btn-create:hover {
  background-color: #40a9ff;
}

.resume-content {
  min-height: 400px;
  padding: 40px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #1890ff;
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
  padding: 60px 20px;
}

.error-message {
  color: #ff4d4f;
  font-size: 16px;
  margin-bottom: 20px;
}

.btn-retry {
  background-color: #1890ff;
  color: white;
  padding: 10px 30px;
}

.btn-retry:hover {
  background-color: #40a9ff;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
}

.empty-message {
  color: #999;
  font-size: 16px;
  margin-bottom: 20px;
}

.btn-create-first {
  background-color: #52c41a;
  color: white;
  padding: 12px 40px;
  font-size: 16px;
}

.btn-create-first:hover {
  background-color: #73d13d;
}

.resume-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.resume-card {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  background: white;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.resume-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.resume-card-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  color: white;
  gap: 15px;
}

.resume-name {
  margin: 0;
  margin-left: -30px;
  font-size: 20px;
  font-weight: 600;
  flex: 1;
  text-align: center;
}

.btn-action {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
  color: white;
  min-width: 60px;
}

.btn-set-default-left {
  position: absolute;
  left: 10px;
  background-color: rgba(255, 255, 255, 0.25);
  color: white;
  width: 80px;
}

.btn-cancel-default {
  position: absolute;
  left: 10px;
  background-color: rgba(255, 255, 255, 0.25);
  color: white;
  width: 80px;
}

.btn-cancel-default:hover {
  background-color: rgba(255, 255, 255, 0.4);
}

.btn-set-default-left:hover {
  background-color: rgba(255, 255, 255, 0.4);
}

.btn-edit {
  position: absolute;
  right: 75px;
  background-color: #1890ff;
  padding: 6px 8px;
  font-size: 12px;
}

.btn-edit:hover {
  background-color: #40a9ff;
}

.btn-delete {
  position: absolute;
  right: 10px;
  background-color: #ff4d4f;
  padding: 6px 8px;
  font-size: 12px;
}

.btn-delete:hover {
  background-color: #ff7875;
}

.resume-card-body {
  padding: 20px;
  padding-bottom: 0;
  flex-grow: 1;
}

.resume-photo-section {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.photo-display {
  display: flex;
  justify-content: center;
}

.resume-photo {
  width: 120px;
  height: 160px;
  object-fit: cover;
  border: 2px solid #e8e8e8;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.photo-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 120px;
  height: 160px;
  border: 2px dashed #d9d9d9;
  border-radius: 4px;
  background-color: #fafafa;
}

.placeholder-icon {
  font-size: 40px;
  color: #d9d9d9;
  margin-bottom: 8px;
}

.placeholder-text {
  font-size: 12px;
  color: #999;
}

.resume-detail-row {
  display: flex;
  margin-bottom: 12px;
  font-size: 14px;
}

.resume-detail-row:last-child {
  margin-bottom: 0;
}

.detail-label {
  color: #666;
  min-width: 80px;
  font-weight: 500;
}

.detail-value {
  color: #333;
  flex: 1;
}

.detail-link {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #1890ff;
  text-decoration: none;
  transition: all 0.3s;
}

.detail-link:hover {
  color: #40a9ff;
  text-decoration: underline;
}

.link-icon {
  font-size: 16px;
}

.resume-card-footer {
  padding: 15px 20px;
  background-color: #f5f5f5;
  border-top: 1px solid #e8e8e8;
}

.update-time {
  color: #999;
  font-size: 12px;
}

.page-title {
  text-align: center;
  font-size: 32px;
  font-weight: bold;
  color: #000;
  margin-bottom: 40px;
}

.form-section {
  margin-bottom: 30px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  margin-bottom: 20px;
}

.form-item {
  display: flex;
  flex-direction: column;
}

.form-input,
.form-select {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  color: #333;
  outline: none;
  transition: all 0.3s;
  background-color: white;
}

.form-input::placeholder {
  color: #999;
}

.form-input:focus,
.form-select:focus {
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.form-select {
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23999' d='M6 9L1 4h10z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 15px center;
  padding-right: 40px;
}

.form-select option {
  color: #333;
}

.function-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 30px;
}

.btn-green {
  background-color: #52c41a;
  color: white;
  padding: 12px 24px;
  font-size: 15px;
  align-self: flex-start;
}

.btn-green:hover {
  background-color: #73d13d;
}

.save-section {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.btn-save {
  background-color: #1890ff;
  color: white;
  padding: 12px 40px;
  font-size: 16px;
  font-weight: 500;
}

.btn-save:hover {
  background-color: #40a9ff;
}
</style>
