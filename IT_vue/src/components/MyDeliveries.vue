<template>
  <div class="my-deliveries-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="deliveries-container">
      <div class="deliveries-wrapper">
        <div class="deliveries-header">
          <h2>我的投递</h2>
        </div>

        <div class="deliveries-content">
          <div v-if="loading" class="loading-container">
            <div class="loading-spinner"></div>
            <p>加载中...</p>
          </div>

          <div v-else-if="errorMessage" class="error-container">
            <p class="error-message">{{ errorMessage }}</p>
            <button class="btn btn-retry" @click="fetchDeliveryRecords">重试</button>
          </div>

          <div v-else-if="deliveryRecords.length === 0" class="empty-container">
            <p class="empty-message">您还没有投递任何职位</p>
            <button class="btn btn-browse" @click="goToBrowse">去浏览职位</button>
          </div>

          <div v-else class="deliveries-list">
            <div v-for="record in deliveryRecords" :key="record.id" class="delivery-card">
              <div class="delivery-card-header">
                <div class="job-info">
                  <h3 class="job-title">{{ record.jobPosition?.title }}</h3>
                  <div class="company-name">{{ record.jobPosition?.companyName }}</div>
                </div>
                <div class="delivery-status" :class="getStatusClass(record.status)">
                  {{ getStatusText(record.status) }}
                </div>
              </div>

              <div class="delivery-card-body">
                <div class="delivery-detail">
                  <span class="detail-label">职位薪资：</span>
                  <span class="detail-value">{{ formatSalary(record.jobPosition?.salaryMin, record.jobPosition?.salaryMax, record.jobPosition?.salaryUnit) }}</span>
                </div>
                <div class="delivery-detail">
                  <span class="detail-label">工作地点：</span>
                  <span class="detail-value">{{ record.jobPosition?.workCity }}</span>
                </div>
                <div class="delivery-detail">
                  <span class="detail-label">投递简历：</span>
                  <span class="detail-value">{{ record.resume?.resumeName }}</span>
                </div>
                <div class="delivery-detail">
                  <span class="detail-label">投递时间：</span>
                  <span class="detail-value">{{ formatDate(record.deliveryTime) }}</span>
                </div>
              </div>

              <div class="delivery-card-footer">
                <button class="btn btn-view" @click="viewJobDetail(record.positionId)">查看职位</button>
                <button v-if="record.status === 0" class="btn btn-cancel" @click="cancelDelivery(record.positionId)">取消投递</button>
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
  name: 'MyDeliveries',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('my-applications')
    const deliveryRecords = ref([])
    const loading = ref(false)
    const errorMessage = ref('')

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

    const getStatusText = (status) => {
      const statusMap = {
        0: '待查看',
        1: '已查看',
        2: '通过初筛',
        3: '面试中',
        4: '已录用',
        5: '不合适'
      }
      return statusMap[status] || '未知'
    }

    const getStatusClass = (status) => {
      const classMap = {
        0: 'status-pending',
        1: 'status-viewed',
        2: 'status-screened',
        3: 'status-interview',
        4: 'status-hired',
        5: 'status-rejected'
      }
      return classMap[status] || ''
    }

    const fetchDeliveryRecords = async () => {
      loading.value = true
      errorMessage.value = ''
      try {
        const token = localStorage.getItem('user_token')
        
        const response = await fetch('/api/delivery/my-deliveries', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200) {
          deliveryRecords.value = data.data || []
        } else {
          errorMessage.value = data.message || '获取投递记录失败'
        }
      } catch (error) {
        errorMessage.value = '网络错误，请稍后重试'
      } finally {
        loading.value = false
      }
    }

    const viewJobDetail = (positionId) => {
      router.push(`/job/${positionId}`)
    }

    const cancelDelivery = async (positionId) => {
      if (!confirm('确定要取消投递这个职位吗？')) {
        return
      }

      try {
        const token = localStorage.getItem('user_token')
        
        const response = await fetch('/api/delivery/cancel', {
          method: 'DELETE',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include',
          body: JSON.stringify({
            positionId: positionId
          })
        })

        const data = await response.json()
        
        if (data.code === 200) {
          alert('取消投递成功')
          await fetchDeliveryRecords()
        } else {
          alert(data.message || '取消投递失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }

    const goToBrowse = () => {
      router.push('/user')
    }

    onMounted(() => {
      fetchDeliveryRecords()
    })

    return {
      activeMenu,
      switchMenu,
      deliveryRecords,
      loading,
      errorMessage,
      fetchDeliveryRecords,
      formatSalary,
      formatDate,
      getStatusText,
      getStatusClass,
      viewJobDetail,
      cancelDelivery,
      goToBrowse
    }
  }
}
</script>

<style scoped>
.my-deliveries-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.deliveries-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.deliveries-wrapper {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.deliveries-header {
  padding: 30px;
  border-bottom: 1px solid #e8e8e8;
}

.deliveries-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.deliveries-content {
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

.btn-browse {
  background-color: #52c41a;
  color: white;
  padding: 12px 40px;
  font-size: 16px;
}

.btn-browse:hover {
  background-color: #73d13d;
}

.deliveries-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.delivery-card {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  background: white;
  display: flex;
  flex-direction: column;
}

.delivery-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.delivery-card-header {
  padding: 20px;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.job-info {
  flex: 1;
}

.job-title {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
}

.company-name {
  font-size: 14px;
  opacity: 0.9;
}

.delivery-status {
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  min-width: 80px;
  text-align: center;
}

.status-pending {
  background-color: rgba(24, 144, 255, 0.9);
}

.status-viewed {
  background-color: rgba(114, 46, 209, 0.9);
}

.status-screened {
  background-color: rgba(250, 84, 28, 0.9);
}

.status-interview {
  background-color: rgba(19, 194, 194, 0.9);
}

.status-hired {
  background-color: rgba(82, 196, 26, 0.9);
}

.status-rejected {
  background-color: rgba(255, 77, 79, 0.9);
}

.delivery-card-body {
  padding: 20px;
  padding-bottom: 0;
  flex-grow: 1;
}

.delivery-detail {
  display: flex;
  margin-bottom: 12px;
  font-size: 14px;
}

.delivery-detail:last-child {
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

.delivery-card-footer {
  padding: 15px 20px;
  background-color: #f5f5f5;
  border-top: 1px solid #e8e8e8;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s;
}

.btn-view {
  background-color: #1890ff;
  color: white;
}

.btn-view:hover {
  background-color: #40a9ff;
}

.btn-cancel {
  background-color: #ff4d4f;
  color: white;
}

.btn-cancel:hover {
  background-color: #ff7875;
}
</style>
