<template>
  <div class="preview-resume-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="preview-container">
      <div class="page-header">
        <h2>简历预览</h2>
        <button class="btn btn-back" @click="goBack">返回</button>
      </div>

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
        <button class="btn btn-create" @click="goToCreateResume">立即创建</button>
      </div>

      <div v-else class="resume-cards-container">
        <div v-for="resume in resumes" :key="resume.id" class="resume-card">
          <div class="resume-card-body">
            <div class="resume-content-wrapper">
              <div class="basic-info-section">
                <div class="photo-section">
                  <div v-if="resume.photoPath" class="photo-display">
                    <img :src="resume.photoPath" alt="证件照" class="resume-photo" />
                  </div>
                  <div v-else class="photo-placeholder">
                    <span class="placeholder-icon">👤</span>
                  </div>
                </div>
                <div class="info-section">
                  <div class="info-name">{{ resume.name || '未填写' }}</div>
                  <div class="info-summary">
                    <span v-if="resume.gender">{{ resume.gender }}</span>
                    <span v-if="resume.gender && resume.education"> | </span>
                    <span v-if="resume.education">{{ resume.education }}</span>
                    <span v-if="resume.education && resume.workExperienceYears"> | </span>
                    <span v-if="resume.workExperienceYears">{{ resume.workExperienceYears }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">电话：</span>
                    <span class="info-value">{{ resume.phone || '未填写' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">邮箱：</span>
                    <span class="info-value">{{ resume.email || '未填写' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">期望薪资：</span>
                    <span class="info-value">{{ formatSalary(resume) }}</span>
                  </div>
                </div>
              </div>

              <div v-if="resume.schoolName || resume.majorName || resume.educationLevel" class="resume-section">
                <div class="section-header-bar"></div>
                <div class="section-title">教育经历：</div>
                <div class="section-content">
                  <div class="section-row">
                    <span class="section-time">{{ resume.enrollmentDate || '未填写' }} ~ {{ resume.graduationDate || '未填写' }}</span>
                    <span class="section-highlight">{{ resume.schoolName || '未填写' }}</span>
                    <span class="section-highlight">{{ resume.majorName }}（{{ resume.educationLevel }}）</span>
                  </div>
                  <div v-if="resume.majorCourses" class="section-description">
                    主修课程：{{ resume.majorCourses }}
                  </div>
                </div>
              </div>

              <div v-if="resume.workCompanyName || resume.workPositionName" class="resume-section">
                <div class="section-header-bar"></div>
                <div class="section-title">工作经历：</div>
                <div class="section-content">
                  <div class="section-row">
                    <span class="section-time">{{ resume.workEntryDate || '未填写' }} ~ {{ resume.workDepartureDate || '未填写' }}</span>
                    <span class="section-highlight">{{ resume.workCompanyName || '未填写' }}</span>
                    <span class="section-highlight">{{ resume.workPositionName }}</span>
                  </div>
                  <div v-if="resume.workDescription" class="section-description">
                    {{ resume.workDescription }}
                  </div>
                </div>
              </div>

              <div v-if="resume.projectName" class="resume-section">
                <div class="section-header-bar"></div>
                <div class="section-title">项目经验：</div>
                <div class="section-content">
                  <div class="section-row project-row">
                    <span class="section-time">{{ resume.projectStartDate || '未填写' }} ~ {{ resume.projectEndDate || '未填写' }}</span>
                    <span class="section-highlight project-name">{{ resume.projectName || '未填写' }}</span>
                  </div>
                  <div v-if="resume.projectDescription" class="section-description">
                    项目介绍：{{ resume.projectDescription }}
                  </div>
                  <div v-if="resume.myResponsibilities" class="section-description">
                    我的职责：{{ resume.myResponsibilities }}
                  </div>
                  <div v-if="resume.projectAchievements" class="section-description">
                    项目成果：{{ resume.projectAchievements }}
                  </div>
                </div>
              </div>

              <div v-if="resume.skills" class="resume-section">
                <div class="section-header-bar"></div>
                <div class="section-title">技能：</div>
                <div class="section-content">
                  <div class="section-description">
                    {{ resume.skills }}
                  </div>
                </div>
              </div>

              <div v-if="resume.selfEvaluation" class="resume-section">
                <div class="section-header-bar"></div>
                <div class="section-title">自我评价：</div>
                <div class="section-content">
                  <div class="section-description">
                    {{ resume.selfEvaluation }}
                  </div>
                </div>
              </div>

              <div class="resume-section">
                <div class="section-header-bar"></div>
                <div class="section-title">附件简历：</div>
                <div class="section-content">
                  <div v-if="resume.attachmentPath" class="attachment-link">
                    <span class="attachment-icon">📄</span>
                    <span class="attachment-text">{{ getFileName(resume.attachmentPath) }}</span>
                  </div>
                  <div v-else class="attachment-empty">
                    暂无附件简历
                  </div>
                </div>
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
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'PreviewResume',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('my-resume')
    const resumes = ref([])
    const loading = ref(false)
    const errorMessage = ref('')
    const singleResume = ref(null)

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'my-resume') {
        router.push('/my-resume')
      }
    }

    const goBack = () => {
      router.push('/my-resume')
    }

    const goToCreateResume = () => {
      router.push('/create-resume')
    }

    const fetchResumeList = async () => {
      loading.value = true
      errorMessage.value = ''
      try {
        const token = localStorage.getItem('user_token')
        const resumeId = router.currentRoute.value.params.id

        if (resumeId) {
          const response = await fetch(`/api/resume/${resumeId}`, {
            method: 'GET',
            headers: {
              'X-Access-Token': `Bearer ${token}`
            },
            credentials: 'include'
          })
          const data = await response.json()
          
          if (data.code === 200) {
            singleResume.value = data.data
            resumes.value = [data.data]
          } else {
            errorMessage.value = data.message || '获取简历失败'
          }
        } else {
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
        }
      } catch (error) {
        errorMessage.value = '网络错误，请稍后重试'
      } finally {
        loading.value = false
      }
    }

    const formatSalary = (resumeData) => {
      if (resumeData.expectedSalaryMin && resumeData.expectedSalaryMax) {
        return `${resumeData.expectedSalaryMin} - ${resumeData.expectedSalaryMax} 元`
      }
      return resumeData.expectedSalary || '未填写'
    }

    const getFileName = (path) => {
      if (!path) return ''
      const parts = path.split('/')
      return parts[parts.length - 1]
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
      goBack,
      goToCreateResume,
      resumes,
      singleResume,
      loading,
      errorMessage,
      fetchResumeList,
      formatSalary,
      getFileName,
      formatDate
    }
  }
}
</script>

<style scoped>
.preview-resume-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.preview-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 0 auto 0 auto;
  padding: 20px 30px;
  max-width: 900px;
  width: 100%;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  color: white;
  box-sizing: border-box;
}

.page-header h2 {
  margin: 0;
  font-size: 28px;
  color: white;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  background: white;
  border-radius: 8px;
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
  padding: 100px 20px;
  background: white;
  border-radius: 8px;
}

.error-message {
  color: #ff4d4f;
  font-size: 16px;
  margin-bottom: 20px;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  background: white;
  border-radius: 8px;
}

.empty-message {
  color: #999;
  font-size: 16px;
  margin-bottom: 20px;
}

.resume-cards-container {
  display: flex;
  flex-direction: column;
  gap: 0;
  align-items: center;
}

.resume-card {
  background: white;
  border-radius: 0 0 8px 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  max-width: 900px;
  width: 100%;
}

.resume-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.resume-card-header {
  display: none;
}

.resume-card-body {
  padding: 0;
}

.resume-content-wrapper {
  padding: 30px;
  background-color: white;
}

.basic-info-section {
  display: flex;
  gap: 25px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eeeeee;
}

.photo-section {
  flex-shrink: 0;
}

.photo-display {
  display: flex;
}

.resume-photo {
  width: 120px;
  height: 155px;
  object-fit: cover;
  border: 2px solid #eeeeee;
}

.photo-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 120px;
  height: 155px;
  border: 2px dashed #d9d9d9;
  background-color: #fafafa;
}

.placeholder-icon {
  font-size: 40px;
  color: #d9d9d9;
}

.info-section {
  flex: 1;
}

.info-name {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.info-summary {
  font-size: 16px;
  color: #333;
  margin-bottom: 12px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.info-item {
  font-size: 16px;
  margin-bottom: 6px;
  color: #333;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.info-label {
  color: #666;
}

.info-value {
  color: #333;
}

.resume-section {
  margin-bottom: 25px;
}

.resume-section:last-child {
  margin-bottom: 0;
}

.section-header-bar {
  height: 30px;
  background-color: #bde5f8;
  margin-bottom: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.section-content {
  padding: 0 10px;
}

.section-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 15px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.section-time {
  color: #333;
  min-width: 200px;
  text-align: left;
}

.section-highlight {
  color: #00a0e9;
  width: 250px;
  text-align: left;
  margin-left: 150px;
}

.section-highlight:last-child {
  width: auto;
  margin-left: 10px;
  text-align: right;
}

.project-row .section-highlight {
  width: auto;
  margin-left: 412px;
  text-align: left;
}

.section-description {
  font-size: 15px;
  color: #333;
  line-height: 1.8;
  margin-bottom: 10px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.section-description:last-child {
  margin-bottom: 0;
}

.attachment-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.attachment-link:hover {
  background-color: #e8e8e8;
}

.attachment-icon {
  font-size: 24px;
}

.attachment-text {
  font-size: 15px;
  color: #333;
}

.attachment-empty {
  padding: 20px;
  color: #999;
  font-size: 15px;
}

.resume-card-footer {
  padding: 15px 30px;
  background-color: #f5f5f5;
  border-top: 1px solid #e8e8e8;
}

.update-time {
  color: #999;
  font-size: 14px;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-back {
  background-color: #1890ff;
  color: white;
}

.btn-back:hover {
  background-color: #40a9ff;
}

.btn-retry {
  background-color: #1890ff;
  color: white;
}

.btn-retry:hover {
  background-color: #40a9ff;
}

.btn-create {
  background-color: #52c41a;
  color: white;
  padding: 12px 40px;
  font-size: 16px;
}

.btn-create:hover {
  background-color: #73d13d;
}
</style>
