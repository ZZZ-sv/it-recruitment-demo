<template>
  <view class="resume-container">
    <announcement-bar />
    
    <!-- 简历状态卡片 -->
    <view class="resume-status">
      <view class="status-card">
        <view class="status-icon">📄</view>
        <view class="status-content">
          <view class="status-title">简历完整度</view>
          <view class="status-value">{{ resumeCompleteness }}%</view>
        </view>
        <view class="status-action">
          <text class="action-text">{{ getCompletenessText() }}</text>
        </view>
      </view>
    </view>

    <!-- 功能按钮 -->
    <view class="function-buttons">
      <view class="function-button" @click="createNewResume">
        <text class="button-icon">➕</text>
        <text class="button-text">新建简历</text>
      </view>
      <view class="function-button" @click="exportResume">
        <text class="button-icon">📤</text>
        <text class="button-text">导出简历</text>
      </view>
    </view>

    <!-- 简历列表 -->
    <view class="resume-list">
      <view v-for="resume in resumeList" :key="resume.id" class="resume-card">
        <view class="resume-header" @click="toggleResumeExpand(resume.id)">
          <view class="resume-title-section">
            <view class="resume-name">{{ resume.resumeName || '未命名简历' }}</view>
            <view v-if="resume.isDefault === 1" class="default-badge">默认</view>
            <view class="resume-actions">
              <text class="action-btn edit-btn" @click.stop="editResume(resume)">编辑</text>
              <text class="action-btn delete-btn" @click.stop="deleteResume(resume.id)">删除</text>
            </view>
          </view>
          <view class="resume-header-right">
            <view class="expand-icon" :class="{ expanded: expandedResumes[resume.id] }">
              <text>{{ expandedResumes[resume.id] ? '▼' : '▶' }}</text>
            </view>
          </view>
        </view>

        <view v-show="expandedResumes[resume.id]" class="resume-body" @click="previewResume(resume)">
          <view class="resume-info-grid">
            <view class="info-column">
              <view class="info-item">
                <text class="info-label">姓名：</text>
                <text class="info-value">{{ resume.name || '未填写姓名' }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">性别：</text>
                <text class="info-value">{{ resume.gender || '未填写' }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">手机：</text>
                <text class="info-value">{{ resume.phone || '未填写' }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">邮箱：</text>
                <text class="info-value">{{ resume.email || '未填写' }}</text>
              </view>
            </view>
            <view class="info-column">
              <view class="info-item">
                <text class="info-label">学历：</text>
                <text class="info-value">{{ resume.education || '未填写' }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">专业：</text>
                <text class="info-value">{{ resume.major || '未填写' }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">学校：</text>
                <text class="info-value">{{ resume.schoolName || '未填写' }}</text>
              </view>
              <view class="info-item">
                <text class="info-label">工作年限：</text>
                <text class="info-value">{{ resume.workExperienceYears || '未填写' }}</text>
              </view>
            </view>
          </view>

          <view class="resume-info-row">
            <view class="info-item">
              <text class="info-label">期望薪资：</text>
              <text class="info-value">{{ resume.expectedSalary || '未填写' }}</text>
            </view>
          </view>

          <view v-if="resume.skills" class="resume-section">
            <view class="section-title">技能</view>
            <view class="section-content">{{ resume.skills }}</view>
          </view>

          <view v-if="resume.selfEvaluation" class="resume-section">
            <view class="section-title">自我评价</view>
            <view class="section-content">{{ resume.selfEvaluation }}</view>
          </view>

          <view class="resume-footer">
            <view class="footer-info">
              <text class="update-time">更新时间：{{ formatDate(resume.updateTime) }}</text>
            </view>
            <view class="footer-actions">
              <text v-if="resume.isDefault !== 1" class="set-default-btn" @click.stop="setDefaultResume(resume.id)">设为默认</text>
              <text v-else class="default-text">当前默认简历</text>
            </view>
          </view>
        </view>
      </view>
      <view v-if="resumeList.length === 0 && !loading" class="no-data">
        <text>暂无简历，点击上方按钮创建新简历</text>
      </view>
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>
    </view>


  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const resumeCompleteness = ref(0)
const resumeList = ref([])
const loading = ref(false)
const expandedResumes = ref({})

const toggleResumeExpand = (resumeId) => {
  expandedResumes.value[resumeId] = !expandedResumes.value[resumeId]
}

const fetchResumeData = async () => {
  try {
    loading.value = true
    const token = uni.getStorageSync('token')
    
    if (!token) {
      resumeList.value = []
      resumeCompleteness.value = 0
      return
    }
    
    const response = await uni.request({
      url: 'http://localhost:8080/api/resume/list',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })
    
    const data = response.data
    if (data.code === 200 && data.data) {
      resumeList.value = data.data || []
      if (resumeList.value.length > 0) {
        const defaultResume = resumeList.value.find(r => r.isDefault === 1)
        if (defaultResume) {
          resumeCompleteness.value = calculateCompleteness(defaultResume)
        } else {
          resumeCompleteness.value = calculateCompleteness(resumeList.value[0])
        }
      } else {
        resumeCompleteness.value = 0
      }
    } else {
      resumeList.value = []
      resumeCompleteness.value = 0
    }
  } catch (error) {
    resumeList.value = []
    resumeCompleteness.value = 0
  } finally {
    loading.value = false
  }
}

const calculateCompleteness = (resume) => {
  if (!resume) return 0
  const fields = [
    resume.name,
    resume.gender,
    resume.phone,
    resume.email,
    resume.expectedSalary,
    resume.workExperienceYears,
    resume.education,
    resume.major,
    resume.schoolName,
    resume.skills,
    resume.selfEvaluation
  ]
  const filledFields = fields.filter(field => field && field.trim() !== '').length
  return Math.round((filledFields / fields.length) * 100)
}

const getCompletenessText = () => {
  if (resumeCompleteness.value === 0) {
    return '待创建'
  } else if (resumeCompleteness.value < 100) {
    return '待完善'
  } else {
    return '已完善'
  }
}

const formatDate = (time) => {
  if (!time) return ''
  
  let formattedTime = time
  if (typeof time === 'string' && time.includes(' ')) {
    formattedTime = time.replace(' ', 'T')
  }
  
  const date = new Date(formattedTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const editResume = (resume) => {
  uni.navigateTo({
    url: `/pages/edit-resume/edit-resume?id=${resume.id}`
  })
}

const deleteResume = async (resumeId) => {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除这份简历吗？删除后无法恢复。',
    success: async (res) => {
      if (res.confirm) {
        try {
          const token = uni.getStorageSync('token')
          if (!token) {
            uni.showToast({
              title: '请先登录',
              icon: 'none'
            })
            return
          }
          
          const response = await uni.request({
            url: `http://localhost:8080/api/resume/${resumeId}`,
            method: 'DELETE',
            header: {
              'Content-Type': 'application/json',
              'Authorization': `Bearer ${token}`
            }
          })
          
          const data = response.data
          if (data.code === 200) {
            uni.showToast({
              title: '删除成功',
              icon: 'success'
            })
            await fetchResumeData()
          } else {
            uni.showToast({
              title: data.message || '删除失败',
              icon: 'none'
            })
          }
        } catch (error) {
          uni.showToast({
            title: '删除失败',
            icon: 'none'
          })
        }
      }
    }
  })
}

const setDefaultResume = async (resumeId) => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }
    
    const response = await uni.request({
      url: `http://localhost:8080/api/resume/set-default/${resumeId}`,
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })
    
    const data = response.data
    if (data.code === 200) {
      uni.showToast({
        title: '设置成功',
        icon: 'success'
      })
      await fetchResumeData()
    } else {
      uni.showToast({
        title: data.message || '设置失败',
        icon: 'none'
      })
    }
  } catch (error) {
    uni.showToast({
      title: '设置失败',
      icon: 'none'
    })
  }
}

const createNewResume = () => {
  uni.navigateTo({
    url: '/pages/create-resume/create-resume'
  })
}

const exportResume = () => {
  const resumesWithAttachment = resumeList.value.filter(resume => resume.attachmentPath && resume.attachmentPath.trim() !== '')
  
  if (resumesWithAttachment.length === 0) {
    uni.showToast({
      title: '暂无附件简历可导出',
      icon: 'none'
    })
    return
  }
  
  const items = resumesWithAttachment.map(resume => resume.resumeName || '未命名简历')
  
  uni.showActionSheet({
    itemList: items,
    success: (res) => {
      const selectedResume = resumesWithAttachment[res.tapIndex]
      downloadAndSaveAttachment(selectedResume)
    },
    fail: (err) => {
    }
  })
}

const downloadAndSaveAttachment = (resume) => {
  if (!resume.attachmentPath) {
    uni.showToast({
      title: '该简历无附件',
      icon: 'none'
    })
    return
  }
  
  uni.showLoading({
    title: '下载中...'
  })
  
  uni.downloadFile({
    url: resume.attachmentPath,
    success: (res) => {
      if (res.statusCode === 200) {
        const fileSystemManager = uni.getFileSystemManager()
        fileSystemManager.saveFile({
          tempFilePath: res.tempFilePath,
          success: (saveRes) => {
            uni.hideLoading()
            uni.showToast({
              title: '导出成功',
              icon: 'success'
            })
            uni.openDocument({
              filePath: saveRes.savedFilePath,
              showMenu: true,
              success: () => {
              },
              fail: (err) => {
              }
            })
          },
          fail: (err) => {
            uni.hideLoading()
            uni.showToast({
              title: '保存失败',
              icon: 'none'
            })

          }
        })
      } else {
        uni.hideLoading()
        uni.showToast({
          title: '下载失败',
          icon: 'none'
        })
      }
    },
    fail: (err) => {
      uni.hideLoading()
      uni.showToast({
        title: '下载失败',
        icon: 'none'
      })

    }
  })
}

const previewResume = (resume) => {
  uni.navigateTo({
    url: `/pages/preview-resume/preview-resume?id=${resume.id}`
  })
}

onMounted(() => {
  fetchResumeData()
})

onShow(() => {
  fetchResumeData()
})
</script>

<style scoped>
.resume-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

/* 简历状态卡片 */
.resume-status {
  padding: 20rpx;
}

.status-card {
  display: flex;
  align-items: center;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.status-icon {
  font-size: 80rpx;
  margin-right: 30rpx;
}

.status-content {
  flex: 1;
}

.status-title {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 10rpx;
}

.status-value {
  font-size: 48rpx;
  font-weight: bold;
  color: #667eea;
}

.status-action {
  background-color: #667eea;
  color: #fff;
  padding: 15rpx 30rpx;
  border-radius: 60rpx;
  font-size: 28rpx;
}

/* 简历列表 */
.resume-list {
  padding: 20rpx;
}

/* 简历卡片 */
.resume-card {
  background-color: #fff;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.resume-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f0f0f0;
  cursor: pointer;
}

.resume-title-section {
  display: flex;
  align-items: center;
  gap: 20rpx;
  flex: 1;
}

.resume-name {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.default-badge {
  background-color: #667eea;
  color: #fff;
  font-size: 20rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
}

.resume-actions {
  display: flex;
  gap: 20rpx;
  margin-left: auto;
}

.resume-header-right {
  display: flex;
  align-items: center;
}

.expand-icon {
  font-size: 28rpx;
  color: #999;
  transition: transform 0.3s ease;
}

.expand-icon.expanded {
  transform: rotate(90deg);
}

.action-btn {
  font-size: 26rpx;
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
}

.edit-btn {
  color: #667eea;
  background-color: #e8ecff;
}

.delete-btn {
  color: #ff4757;
  background-color: #ffe8ea;
}

.resume-body {
  padding: 30rpx;
}

.resume-info-grid {
  display: flex;
  gap: 30rpx;
  margin-bottom: 20rpx;
}

.info-column {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.resume-info-row {
  display: flex;
  gap: 30rpx;
  margin-bottom: 20rpx;
  flex-wrap: wrap;
}

.info-item {
  flex: 1;
  min-width: 200rpx;
}

.info-label {
  font-size: 26rpx;
  color: #999;
  margin-right: 10rpx;
}

.info-value {
  font-size: 28rpx;
  color: #333;
}

.resume-section {
  margin-top: 30rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.section-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 15rpx;
}

.section-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
}

.resume-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background-color: #fafafa;
  border-top: 1rpx solid #f0f0f0;
}

.footer-info {
  flex: 1;
}

.update-time {
  font-size: 24rpx;
  color: #999;
}

.footer-actions {
  display: flex;
  align-items: center;
}

.set-default-btn {
  font-size: 26rpx;
  color: #667eea;
  padding: 8rpx 20rpx;
  border-radius: 8rpx;
  background-color: #e8ecff;
}

.default-text {
  font-size: 24rpx;
  color: #999;
}

.resume-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.resume-info {
  flex: 1;
}

.resume-update {
  font-size: 24rpx;
  color: #999;
}

.resume-options {
  display: flex;
  flex-direction: column;
  gap: 15rpx;
}

.option-text {
  font-size: 26rpx;
  color: #667eea;
}

/* 功能按钮 */
.function-buttons {
  display: flex;
  gap: 20rpx;
  padding: 20rpx;
}

.function-button {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 40rpx 0;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.button-icon {
  font-size: 60rpx;
  margin-bottom: 15rpx;
}

.button-text {
  font-size: 28rpx;
  color: #333;
}

.no-data {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 120rpx 20rpx;
  color: #999;
  font-size: 28rpx;
}

.loading {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 120rpx 20rpx;
  color: #667eea;
  font-size: 28rpx;
}

/* 底部导航栏 */
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-around;
  align-items: center;
  background-color: #fff;
  padding: 15rpx 0;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
  height: 100rpx;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  color: #666;
}

.nav-item.active {
  color: #667eea;
}

.nav-icon {
  font-size: 44rpx;
  margin-bottom: 5rpx;
}

.nav-text {
  font-size: 24rpx;
}
</style>