<template>
  <view class="feedback-container">
    <view class="feedback-header">
      <view class="header-tabs">
        <view 
          class="tab-item" 
          :class="{ active: activeTab === 'submit' }"
          @click="handleTabChange('submit')"
        >
          提交反馈
        </view>
        <view 
          class="tab-item" 
          :class="{ active: activeTab === 'history' }"
          @click="handleTabChange('history')"
        >
          反馈记录
        </view>
      </view>
    </view>

    <!-- 提交反馈表单 -->
    <view v-if="activeTab === 'submit'" class="submit-section">
      <view class="form-item">
        <view class="form-label">反馈类型</view>
        <view class="type-options">
          <view 
            v-for="type in feedbackTypes" 
            :key="type.value"
            class="type-option"
            :class="{ active: selectedType === type.value }"
            @click="selectedType = type.value"
          >
            {{ type.label }}
          </view>
        </view>
      </view>

      <view class="form-item">
        <view class="form-label">联系方式（选填）</view>
        <input 
          class="form-input" 
          v-model="contact" 
          placeholder="请输入您的联系方式"
        />
      </view>

      <view class="form-item">
        <view class="form-label">反馈内容</view>
        <textarea 
          class="form-textarea" 
          v-model="content" 
          placeholder="请详细描述您的问题或建议..."
          :maxlength="500"
        />
        <view class="textarea-count">{{ content.length }}/500</view>
      </view>

      <view class="submit-btn-container">
        <button class="submit-btn" @click="submitFeedback">提交反馈</button>
      </view>
    </view>

    <!-- 反馈记录列表 -->
    <view v-if="activeTab === 'history'" class="history-section">
      <view v-if="feedbackList.length > 0" class="feedback-list">
        <view 
          v-for="feedback in feedbackList" 
          :key="feedback.id" 
          class="feedback-item"
        >
          <view class="feedback-header-row">
            <view class="feedback-type-tag" :class="getTypeClass(feedback.type)">
              {{ getTypeText(feedback.type) }}
            </view>
            <view class="feedback-status" :class="getStatusClass(feedback.status)">
              {{ getStatusText(feedback.status) }}
            </view>
          </view>
          
          <view class="feedback-content">{{ feedback.content }}</view>
          
          <view class="feedback-meta">
            <text>提交时间：{{ formatDateTime(feedback.createTime) }}</text>
          </view>

          <!-- 回复内容 -->
          <view v-if="feedback.replyContent" class="reply-section">
            <view class="reply-header">
              <text class="reply-label">管理员回复</text>
              <text class="reply-time">{{ formatDateTime(feedback.replyTime) }}</text>
            </view>
            <view class="reply-content">{{ feedback.replyContent }}</view>
          </view>
        </view>
      </view>

      <view v-else class="empty-state">
        <view class="empty-icon">📝</view>
        <view class="empty-text">暂无反馈记录</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const activeTab = ref('submit')
const selectedType = ref('other')
const contact = ref('')
const content = ref('')
const feedbackList = ref([])
const loading = ref(false)

const feedbackTypes = [
  { value: 'technical', label: '技术问题' },
  { value: 'optimization', label: '优化建议' },
  { value: 'bug', label: 'Bug报告' },
  { value: 'other', label: '其他' }
]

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
    2: 'status-completed'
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

const submitFeedback = async () => {
  if (!selectedType.value) {
    uni.showToast({
      title: '请选择反馈类型',
      icon: 'none'
    })
    return
  }

  if (!content.value.trim()) {
    uni.showToast({
      title: '请输入反馈内容',
      icon: 'none'
    })
    return
  }

  uni.showLoading({
    title: '提交中...'
  })

  try {
    const token = uni.getStorageSync('token')
    const response = await uni.request({
      url: 'http://localhost:8080/api/feedback/submit',
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: {
        type: selectedType.value,
        content: content.value,
        contact: contact.value
      }
    })

    const data = response.data
    if (data.code === 200) {
      uni.showToast({
        title: '提交成功',
        icon: 'success'
      })
      selectedType.value = 'other'
      contact.value = ''
      content.value = ''
    } else {
      uni.showToast({
        title: data.message || '提交失败',
        icon: 'none'
      })
    }
  } catch (error) {
    uni.showToast({
      title: '提交失败',
      icon: 'none'
    })
  } finally {
    uni.hideLoading()
  }
}

const fetchFeedbackList = async () => {
  loading.value = true
  try {
    const token = uni.getStorageSync('token')
    const response = await uni.request({
      url: 'http://localhost:8080/api/feedback/my',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      feedbackList.value = data.data.list || data.data || []
    } else {
      feedbackList.value = []
    }
  } catch (error) {
    feedbackList.value = []
  } finally {
    loading.value = false
  }
}

const handleTabChange = (tab) => {
  activeTab.value = tab
  if (tab === 'history') {
    fetchFeedbackList()
  }
}

onMounted(() => {
  activeTab.value = 'submit'
})
</script>

<style scoped>
.feedback-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 30rpx;
}

.feedback-header {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
}

.header-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 30rpx;
}

.header-tabs {
  display: flex;
  background-color: #f5f5f5;
  border-radius: 10rpx;
  padding: 10rpx;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx;
  font-size: 28rpx;
  color: #666;
  border-radius: 8rpx;
  transition: all 0.3s;
}

.tab-item.active {
  background-color: #667eea;
  color: #fff;
}

/* 提交反馈部分 */
.submit-section {
  padding: 0 30rpx;
}

.form-item {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
  border-radius: 10rpx;
}

.form-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 20rpx;
  font-weight: 500;
}

.type-options {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.type-option {
  padding: 15rpx 30rpx;
  background-color: #f5f5f5;
  border-radius: 60rpx;
  font-size: 26rpx;
  color: #666;
  transition: all 0.3s;
}

.type-option.active {
  background-color: #667eea;
  color: #fff;
}

.form-input {
  width: 100%;
  padding: 20rpx;
  background-color: #f5f5f5;
  border-radius: 8rpx;
  font-size: 28rpx;
}

.form-textarea {
  width: 100%;
  height: 200rpx;
  padding: 20rpx;
  background-color: #f5f5f5;
  border-radius: 8rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.textarea-count {
  text-align: right;
  font-size: 24rpx;
  color: #999;
  margin-top: 10rpx;
}

.submit-btn-container {
  padding: 30rpx 0;
}

.submit-btn {
  width: 100%;
  background-color: #667eea;
  color: #fff;
  border: none;
  border-radius: 10rpx;
  padding: 25rpx;
  font-size: 30rpx;
}

/* 反馈记录部分 */
.history-section {
  padding: 0 30rpx;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.feedback-item {
  background-color: #fff;
  padding: 30rpx;
  border-radius: 10rpx;
}

.feedback-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.feedback-type-tag {
  padding: 8rpx 20rpx;
  border-radius: 60rpx;
  font-size: 24rpx;
}

.type-technical {
  background-color: #e3f2fd;
  color: #1976d2;
}

.type-optimization {
  background-color: #e8f5e9;
  color: #388e3c;
}

.type-bug {
  background-color: #ffebee;
  color: #c62828;
}

.type-other {
  background-color: #f5f5f5;
  color: #666;
}

.feedback-status {
  font-size: 26rpx;
  padding: 8rpx 20rpx;
  border-radius: 60rpx;
}

.status-pending {
  background-color: #fff3e0;
  color: #f57c00;
}

.status-processing {
  background-color: #e3f2fd;
  color: #1976d2;
}

.status-completed {
  background-color: #e8f5e9;
  color: #388e3c;
}

.feedback-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 15rpx;
}

.feedback-meta {
  font-size: 24rpx;
  color: #999;
}

.reply-section {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 2rpx solid #f0f0f0;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15rpx;
}

.reply-label {
  font-size: 26rpx;
  font-weight: 500;
  color: #667eea;
}

.reply-time {
  font-size: 24rpx;
  color: #999;
}

.reply-content {
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 100rpx 0;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 20rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #999;
}
</style>