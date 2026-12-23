<template>
  <div v-if="visible" class="delivery-modal-overlay" @click="handleOverlayClick">
    <div class="delivery-modal" @click.stop>
      <div class="modal-header">
        <h3>投递简历</h3>
        <button class="close-btn" @click="handleClose">×</button>
      </div>

      <div class="modal-body">
        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="errorMessage" class="error-container">
          <p class="error-message">{{ errorMessage }}</p>
          <button class="btn btn-retry" @click="fetchResumes">重试</button>
        </div>

        <div v-else-if="resumes.length === 0" class="empty-container">
          <p class="empty-message">您还没有创建任何简历</p>
          <button class="btn btn-create" @click="goToCreateResume">立即创建</button>
        </div>

        <div v-else class="resume-list">
          <div v-for="resume in resumes" :key="resume.id" 
               class="resume-item" 
               :class="{ 'selected': selectedResumeId === resume.id }"
               @click="selectResume(resume.id)">
            <div class="resume-item-header">
              <div class="resume-info">
                <h4 class="resume-name">{{ resume.resumeName }}</h4>
                <span class="resume-name-label">{{ resume.name || '未填写姓名' }}</span>
              </div>
              <div v-if="selectedResumeId === resume.id" class="selected-icon">✓</div>
            </div>
            <div class="resume-item-body">
              <div class="resume-detail">
                <span class="detail-label">电话：</span>
                <span class="detail-value">{{ resume.phone || '未填写' }}</span>
              </div>
              <div class="resume-detail">
                <span class="detail-label">邮箱：</span>
                <span class="detail-value">{{ resume.email || '未填写' }}</span>
              </div>
              <div v-if="resume.isDefault" class="default-badge">默认简历</div>
            </div>
          </div>
        </div>
      </div>

      <div class="modal-footer">
        <button class="btn btn-cancel" @click="handleClose">取消</button>
        <button class="btn btn-confirm" 
                :disabled="!selectedResumeId || submitting" 
                @click="handleConfirm">
          {{ submitting ? '投递中...' : '确认投递' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'DeliveryResume',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    positionId: {
      type: Number,
      default: null
    }
  },
  emits: ['close', 'success'],
  setup(props, { emit }) {
    const router = useRouter()
    const resumes = ref([])
    const loading = ref(false)
    const errorMessage = ref('')
    const selectedResumeId = ref(null)
    const submitting = ref(false)

    const fetchResumes = async () => {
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
          const defaultResume = resumes.value.find(r => r.isDefault)
          if (defaultResume) {
            selectedResumeId.value = defaultResume.id
          } else if (resumes.value.length > 0) {
            selectedResumeId.value = resumes.value[0].id
          }
        } else {
          errorMessage.value = data.message || '获取简历列表失败'
        }
      } catch (error) {
        errorMessage.value = '网络错误，请稍后重试'
      } finally {
        loading.value = false
      }
    }

    const selectResume = (resumeId) => {
      selectedResumeId.value = resumeId
    }

    const handleConfirm = async () => {
      if (!selectedResumeId.value) {
        alert('请选择简历')
        return
      }

      submitting.value = true
      try {
        const token = localStorage.getItem('user_token')
        
        const response = await fetch('/api/delivery/deliver', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include',
          body: JSON.stringify({
            positionId: props.positionId,
            resumeId: selectedResumeId.value
          })
        })

        const data = await response.json()
        
        if (data.code === 200) {
          alert('投递成功')
          emit('success')
          handleClose()
        } else {
          alert(data.message || '投递失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      } finally {
        submitting.value = false
      }
    }

    const handleClose = () => {
      emit('close')
    }

    const handleOverlayClick = () => {
      handleClose()
    }

    const goToCreateResume = () => {
      handleClose()
      router.push('/create-resume')
    }

    watch(() => props.visible, (newVal) => {
      if (newVal) {
        fetchResumes()
      }
    })

    return {
      resumes,
      loading,
      errorMessage,
      selectedResumeId,
      submitting,
      selectResume,
      handleConfirm,
      handleClose,
      handleOverlayClick,
      goToCreateResume,
      fetchResumes
    }
  }
}
</script>

<style scoped>
.delivery-modal-overlay {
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

.delivery-modal {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  padding: 20px 25px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
  font-weight: 600;
}

.close-btn {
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
  transition: color 0.3s;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 25px;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #1890ff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-container p {
  color: #666;
  font-size: 14px;
}

.error-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.error-message {
  color: #ff4d4f;
  font-size: 14px;
  margin-bottom: 15px;
}

.btn-retry {
  background-color: #1890ff;
  color: white;
  padding: 8px 20px;
}

.btn-retry:hover {
  background-color: #40a9ff;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.empty-message {
  color: #999;
  font-size: 14px;
  margin-bottom: 15px;
}

.btn-create {
  background-color: #52c41a;
  color: white;
  padding: 8px 20px;
}

.btn-create:hover {
  background-color: #73d13d;
}

.resume-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.resume-item {
  border: 2px solid #e8e8e8;
  border-radius: 6px;
  padding: 15px;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.resume-item:hover {
  border-color: #40a9ff;
  background-color: #f0f7ff;
}

.resume-item.selected {
  border-color: #1890ff;
  background-color: #e6f7ff;
}

.resume-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.resume-info {
  flex: 1;
}

.resume-name {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.resume-name-label {
  font-size: 14px;
  color: #666;
}

.selected-icon {
  width: 24px;
  height: 24px;
  background-color: #1890ff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
}

.resume-item-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.resume-detail {
  display: flex;
  font-size: 13px;
}

.detail-label {
  color: #999;
  min-width: 50px;
}

.detail-value {
  color: #666;
  flex: 1;
}

.default-badge {
  display: inline-block;
  padding: 2px 8px;
  background-color: #52c41a;
  color: white;
  border-radius: 4px;
  font-size: 12px;
  align-self: flex-start;
}

.modal-footer {
  padding: 20px 25px;
  border-top: 1px solid #e8e8e8;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.btn {
  padding: 10px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #666;
}

.btn-cancel:hover {
  background-color: #e8e8e8;
  color: #333;
}

.btn-confirm {
  background-color: #1890ff;
  color: white;
}

.btn-confirm:hover:not(:disabled) {
  background-color: #40a9ff;
}

.btn-confirm:disabled {
  background-color: #d9d9d9;
  cursor: not-allowed;
}
</style>
