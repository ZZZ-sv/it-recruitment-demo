<template>
  <view class="preview-resume-container">
    <view v-if="loading" class="loading-container">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>

    <view v-else-if="errorMessage" class="error-container">
      <text class="error-message">{{ errorMessage }}</text>
      <view class="btn btn-retry" @click="fetchResumeList">重试</view>
    </view>

    <view v-else-if="resumes.length === 0" class="empty-container">
      <text class="empty-message">您还没有创建任何简历</text>
      <view class="btn btn-create" @click="goToCreateResume">立即创建</view>
    </view>

    <view v-else class="resume-cards-container">
      <view v-for="resume in resumes" :key="resume.id" class="resume-card">
        <view class="resume-card-body">
          <view class="resume-content-wrapper">
            <view class="basic-info-section">
              <view class="info-section">
                <view class="info-name">{{ resume.name || '未填写' }}</view>
                <view class="info-summary">
                  <text v-if="resume.gender">{{ resume.gender }}</text>
                  <text v-if="resume.gender && resume.education"> | </text>
                  <text v-if="resume.education">{{ resume.education }}</text>
                  <text v-if="resume.education && resume.workExperienceYears"> | </text>
                  <text v-if="resume.workExperienceYears">{{ resume.workExperienceYears }}</text>
                </view>
                <view class="info-item">
                  <text class="info-label">电话：</text>
                  <text class="info-value">{{ resume.phone || '未填写' }}</text>
                </view>
                <view class="info-item">
                  <text class="info-label">邮箱：</text>
                  <text class="info-value">{{ resume.email || '未填写' }}</text>
                </view>
                <view class="info-item">
                  <text class="info-label">期望薪资：</text>
                  <text class="info-value">{{ formatSalary(resume) }}</text>
                </view>
              </view>
              <view class="photo-section">
                <view v-if="resume.photoPath" class="photo-display">
                  <image :src="resume.photoPath" mode="aspectFill" class="resume-photo"></image>
                </view>
                <view v-else class="photo-placeholder">
                  <text class="placeholder-icon">👤</text>
                </view>
              </view>
            </view>

            <view v-if="(resume.educationList && resume.educationList.length > 0) || (resume.schoolName || resume.majorName || resume.educationLevel)" class="resume-section">
              <view class="section-header-bar">
                <view class="section-title">教育经历：</view>
              </view>
              <view class="section-content">
                <view v-if="resume.educationList && resume.educationList.length > 0">
                  <view v-for="(edu, index) in resume.educationList" :key="index" class="section-item">
                    <view class="section-row">
                      <text class="section-time">{{ edu.enrollmentDate || '未填写' }} ~ {{ edu.graduationDate || '未填写' }}</text>
                      <text class="section-highlight">{{ edu.schoolName || '未填写' }}</text>
                      <text class="section-highlight">{{ edu.majorName }}（{{ edu.educationLevel }}）</text>
                    </view>
                    <view v-if="edu.majorCourses" class="section-description">
                      主修课程：{{ edu.majorCourses }}
                    </view>
                  </view>
                </view>
                <view v-else>
                  <view class="section-row">
                    <text class="section-time">{{ resume.enrollmentDate || '未填写' }} ~ {{ resume.graduationDate || '未填写' }}</text>
                    <text class="section-highlight">{{ resume.schoolName || '未填写' }}</text>
                    <text class="section-highlight">{{ resume.majorName }}（{{ resume.educationLevel }}）</text>
                  </view>
                  <view v-if="resume.majorCourses" class="section-description">
                    主修课程：{{ resume.majorCourses }}
                  </view>
                </view>
              </view>
            </view>

            <view v-if="(resume.workList && resume.workList.length > 0) || (resume.workCompanyName || resume.workPositionName)" class="resume-section">
              <view class="section-header-bar">
                <view class="section-title">工作经历：</view>
              </view>
              <view class="section-content">
                <view v-if="resume.workList && resume.workList.length > 0">
                  <view v-for="(work, index) in resume.workList" :key="index" class="section-item">
                    <view class="section-row">
                      <text class="section-time">{{ work.workEntryDate || '未填写' }} ~ {{ work.workDepartureDate || '未填写' }}</text>
                      <text class="section-highlight">{{ work.workCompanyName || '未填写' }}</text>
                      <text class="section-highlight">{{ work.workPositionName }}</text>
                    </view>
                    <view v-if="work.workDescription" class="section-description">
                      {{ work.workDescription }}
                    </view>
                  </view>
                </view>
                <view v-else>
                  <view class="section-row">
                    <text class="section-time">{{ resume.workEntryDate || '未填写' }} ~ {{ resume.workDepartureDate || '未填写' }}</text>
                    <text class="section-highlight">{{ resume.workCompanyName || '未填写' }}</text>
                    <text class="section-highlight">{{ resume.workPositionName }}</text>
                  </view>
                  <view v-if="resume.workDescription" class="section-description">
                    {{ resume.workDescription }}
                  </view>
                </view>
              </view>
            </view>

            <view v-if="(resume.projectList && resume.projectList.length > 0) || resume.projectName" class="resume-section">
              <view class="section-header-bar">
                <view class="section-title">项目经验：</view>
              </view>
              <view class="section-content">
                <view v-if="resume.projectList && resume.projectList.length > 0">
                  <view v-for="(project, index) in resume.projectList" :key="index" class="section-item">
                    <view class="section-row project-row">
                      <text class="section-time">{{ project.projectStartDate || '未填写' }} ~ {{ project.projectEndDate || '未填写' }}</text>
                      <text class="section-highlight project-name">{{ project.projectName || '未填写' }}</text>
                    </view>
                    <view v-if="project.projectDescription" class="section-description">
                      项目介绍：{{ project.projectDescription }}
                    </view>
                    <view v-if="project.myResponsibilities" class="section-description">
                      我的职责：{{ project.myResponsibilities }}
                    </view>
                    <view v-if="project.projectAchievements" class="section-description">
                      项目成果：{{ project.projectAchievements }}
                    </view>
                  </view>
                </view>
                <view v-else>
                  <view class="section-row project-row">
                    <text class="section-time">{{ resume.projectStartDate || '未填写' }} ~ {{ resume.projectEndDate || '未填写' }}</text>
                    <text class="section-highlight project-name">{{ resume.projectName || '未填写' }}</text>
                  </view>
                  <view v-if="resume.projectDescription" class="section-description">
                    项目介绍：{{ resume.projectDescription }}
                  </view>
                  <view v-if="resume.myResponsibilities" class="section-description">
                    我的职责：{{ resume.myResponsibilities }}
                  </view>
                  <view v-if="resume.projectAchievements" class="section-description">
                    项目成果：{{ resume.projectAchievements }}
                  </view>
                </view>
              </view>
            </view>

            <view v-if="resume.skills" class="resume-section">
              <view class="section-header-bar">
                <view class="section-title">技能：</view>
              </view>
              <view class="section-content">
                <view class="section-description">
                  {{ resume.skills }}
                </view>
              </view>
            </view>

            <view v-if="resume.selfEvaluation" class="resume-section">
              <view class="section-header-bar">
                <view class="section-title">自我评价：</view>
              </view>
              <view class="section-content">
                <view class="section-description">
                  {{ resume.selfEvaluation }}
                </view>
              </view>
            </view>

            <view class="resume-section">
              <view class="section-header-bar">
                <view class="section-title">附件简历：</view>
              </view>
              <view class="section-content">
                <view v-if="resume.attachmentPath" class="attachment-link" @click="openAttachment(resume.attachmentPath)">
                  <text class="attachment-icon">📄</text>
                  <text class="attachment-text">{{ getFileName(resume.attachmentPath) }}</text>
                </view>
                <view v-else class="attachment-empty">
                  暂无附件简历
                </view>
              </view>
            </view>
          </view>

          <view class="resume-card-footer">
            <text class="update-time">更新时间：{{ formatDate(resume.updateTime) }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

const resumes = ref([])
const loading = ref(false)
const errorMessage = ref('')
const resumeId = ref('')

const goToCreateResume = () => {
  uni.navigateTo({
    url: '/pages/create-resume/create-resume'
  })
}

onLoad((options) => {
  if (options.id) {
    resumeId.value = options.id
  }
})

const fetchResumeList = async () => {
  loading.value = true
  errorMessage.value = ''
  try {
    const token = uni.getStorageSync('token')
    
    if (resumeId.value) {
      const response = await uni.request({
        url: `http://localhost:8080/api/resume/${resumeId.value}`,
        method: 'GET',
        header: {
          'Authorization': `Bearer ${token}`
        }
      })
      
      const data = response.data
      if (data.code === 200) {
        const resumeData = data.data
        let educationList = []
        let workList = []
        let projectList = []
        
        if (resumeData.educationExperience && resumeData.educationExperience.trim() !== '') {
          try {
            educationList = JSON.parse(resumeData.educationExperience)
          } catch (e) {
          }
        }
        
        if (resumeData.workExperience && resumeData.workExperience.trim() !== '') {
          try {
            workList = JSON.parse(resumeData.workExperience)
          } catch (e) {
          }
        }
        
        if (resumeData.projectExperience && resumeData.projectExperience.trim() !== '') {
          try {
            projectList = JSON.parse(resumeData.projectExperience)
          } catch (e) {
          }
        }
        
        resumes.value = [{
          ...resumeData,
          educationList,
          workList,
          projectList
        }]
      } else {
        errorMessage.value = data.message || '获取简历失败'
      }
    } else {
      const response = await uni.request({
        url: 'http://localhost:8080/api/resume/list',
        method: 'GET',
        header: {
          'Authorization': `Bearer ${token}`
        }
      })
      
      const data = response.data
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

const openAttachment = (filePath) => {
  if (!filePath) return
  
  uni.showLoading({
    title: '加载中...'
  })
  
  uni.downloadFile({
    url: filePath,
    success: (res) => {
      if (res.statusCode === 200) {
        uni.openDocument({
          filePath: res.tempFilePath,
          showMenu: true,
          success: () => {
            uni.hideLoading()
          },
          fail: (err) => {
            uni.hideLoading()
            uni.showToast({
              title: '打开文件失败',
              icon: 'none'
            })

          }
        })
      } else {
        uni.hideLoading()
        uni.showToast({
          title: '下载文件失败',
          icon: 'none'
        })
      }
    },
    fail: (err) => {
      uni.hideLoading()
      uni.showToast({
        title: '下载文件失败',
        icon: 'none'
      })

    }
  })
}

const formatDate = (dateString) => {
  if (!dateString) return '未知'
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hour}:${minute}`
}

onMounted(() => {
  fetchResumeList()
})
</script>

<style scoped>
.preview-resume-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 40rpx;
}

.loading-spinner {
  width: 100rpx;
  height: 100rpx;
  border: 4rpx solid #f3f3f3;
  border-top: 4rpx solid #1890ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 40rpx;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  color: #666;
  font-size: 32rpx;
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 40rpx;
}

.error-message {
  color: #ff4d4f;
  font-size: 32rpx;
  margin-bottom: 40rpx;
  text-align: center;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 40rpx;
}

.empty-message {
  color: #999;
  font-size: 32rpx;
  margin-bottom: 40rpx;
}

.resume-cards-container {
  display: flex;
  flex-direction: column;
  gap: 0;
  align-items: center;
  padding: 0 20rpx;
}

.resume-card {
  background: white;
  border-radius: 0 0 16rpx 16rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  width: 100%;
  max-width: 2200rpx;
}

.resume-card-body {
  padding: 0;
}

.resume-content-wrapper {
  padding: 25rpx;
  background-color: white;
}

.basic-info-section {
  display: flex;
  gap: 50rpx;
  margin-bottom: 30rpx;
  padding-bottom: 30rpx;
  border-bottom: 1rpx solid #eeeeee;
}

.photo-section {
  flex-shrink: 0;
}

.photo-display {
  display: flex;
}

.resume-photo {
  width: 190rpx;
  height: 270rpx;
  border: 4rpx solid #eeeeee;
}

.photo-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 190rpx;
  height: 270rpx;
  border: 4rpx dashed #d9d9d9;
  background-color: #fafafa;
}

.placeholder-icon {
  font-size: 80rpx;
  color: #d9d9d9;
}

.info-section {
  flex: 1;
}

.info-name {
  font-size: 40rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 16rpx;
}

.info-summary {
  font-size: 32rpx;
  color: #333;
  margin-bottom: 24rpx;
}

.info-item {
  font-size: 32rpx;
  margin-bottom: 12rpx;
  color: #333;
}

.info-label {
  color: #666;
}

.info-value {
  color: #333;
}

.resume-section {
  margin-bottom: 50rpx;
}

.resume-section:last-child {
  margin-bottom: 0;
}

.section-header-bar {
  height: 60rpx;
  background-color: #bde5f8;
  margin-bottom: 24rpx;
  display: flex;
  align-items: center;
  padding-left: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 0;
}

.section-content {
  padding: 0 20rpx;
}

.section-item {
  margin-bottom: 40rpx;
  padding-bottom: 30rpx;
  border-bottom: 1rpx dashed #e8e8e8;
}

.section-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.section-row {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
  font-size: 28rpx;
  flex-wrap: wrap;
}

.section-time {
  color: #333;
  min-width: 300rpx;
  text-align: left;
  font-size: 26rpx;
}

.section-highlight {
  color: #00a0e9;
  width: auto;
  text-align: left;
  margin-left: 20rpx;
  font-size: 28rpx;
}

.section-highlight:last-child {
  width: auto;
  margin-left: 20rpx;
  text-align: left;
}

.project-row .section-highlight {
  width: auto;
  margin-left: 20rpx;
  text-align: left;
}

.section-description {
  font-size: 30rpx;
  color: #333;
  line-height: 1.8;
  margin-bottom: 20rpx;
}

.section-description:last-child {
  margin-bottom: 0;
}

.attachment-link {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 20rpx 40rpx;
  background-color: #f5f5f5;
  border-radius: 8rpx;
}

.attachment-icon {
  font-size: 48rpx;
}

.attachment-text {
  font-size: 30rpx;
  color: #333;
}

.attachment-empty {
  padding: 40rpx;
  color: #999;
  font-size: 30rpx;
}

.resume-card-footer {
  padding: 30rpx 60rpx;
  background-color: #f5f5f5;
  border-top: 1rpx solid #e8e8e8;
}

.update-time {
  color: #999;
  font-size: 28rpx;
}

.btn {
  padding: 20rpx 40rpx;
  border: none;
  border-radius: 8rpx;
  font-size: 28rpx;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-retry {
  background-color: #1890ff;
  color: white;
}

.btn-create {
  background-color: #52c41a;
  color: white;
  padding: 24rpx 80rpx;
  font-size: 32rpx;
}
</style>
