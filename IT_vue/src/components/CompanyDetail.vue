<template>
  <div class="company-detail-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>加载中...</p>
    </div>

    <div v-else-if="company" class="main-content">
      <div class="content-wrapper">
        <div class="left-content">
          <div class="content-section company-info-section">
            <div class="section-header">
              <h2 class="section-title">企业基本信息</h2>
              <button class="favorite-btn" :class="{ 'favorited': isFavorited }" @click="handleFavorite">
                <span class="btn-icon">{{ isFavorited ? '★' : '☆' }}</span>
                <span>{{ isFavorited ? '已收藏' : '收藏企业' }}</span>
              </button>
            </div>
            <div class="company-header">
              <div class="company-logo">
                <img :src="company.logo || '/gstouxiang.png'" alt="公司Logo" class="logo-img">
              </div>
              <div class="company-info">
                <div class="company-name">{{ company.companyName }}</div>
                <div class="company-status">状态：{{ company.status === 1 ? '正常' : '异常' }}</div>
              </div>
            </div>
            <div class="company-details">
              <div class="detail-item">
                <span class="detail-label">行业：</span>
                <span class="detail-value">{{ company.industry || '暂无' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">规模：</span>
                <span class="detail-value">{{ company.scale || '暂无' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">融资阶段：</span>
                <span class="detail-value">{{ company.financingStage || '暂无' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">城市：</span>
                <span class="detail-value">{{ company.city || '暂无' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">地址：</span>
                <span class="detail-value">{{ company.address || '暂无' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">联系电话：</span>
                <span class="detail-value">{{ company.contactPhone || '暂无' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">联系邮箱：</span>
                <span class="detail-value">{{ company.contactEmail || '暂无' }}</span>
              </div>
            </div>
            <div class="company-description">
              <h3 class="block-title">企业介绍</h3>
              <p class="block-text">{{ company.description || '暂无企业介绍' }}</p>
            </div>
          </div>

          <div class="content-section jobs-section">
            <h2 class="section-title">企业职位</h2>
            <div v-if="jobs.length > 0" class="jobs-list">
              <div v-for="job in jobs" :key="job.id" class="job-card" @click="goToJobDetail(job.id)">
                <div class="job-header">
                  <div class="job-title">{{ job.title }}</div>
                  <div class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</div>
                </div>
                <div class="job-tags">
                  <span class="job-tag">{{ job.workCity }}</span>
                  <span class="job-tag">{{ formatExperience(job.experienceRequired) }}</span>
                  <span class="job-tag">{{ job.educationRequired }}</span>
                  <span class="job-tag">{{ job.workType }}</span>
                </div>
                <div class="job-footer">
                  <span class="job-time">{{ formatTime(job.publishTime) }}</span>
                  <span class="job-views">{{ job.viewCount }} 次浏览</span>
                </div>
              </div>
            </div>
            <div v-else class="no-jobs">
              <p>该企业暂无已发布的职位</p>
            </div>
            <div v-if="total > pageSize" class="pagination">
              <button class="pagination-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">上一页</button>
              <span class="pagination-info">{{ currentPage }} / {{ totalPages }}</span>
              <button class="pagination-btn" :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">下一页</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="error-container">
      <div class="error-icon">❌</div>
      <p>企业不存在或已被删除</p>
      <button class="back-btn" @click="goBack">返回</button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'CompanyDetail',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const route = useRoute()

    const activeMenu = ref('home')
    const company = ref(null)
    const jobs = ref([])
    const loading = ref(true)
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const isFavorited = ref(false)

    const totalPages = computed(() => {
      return Math.ceil(total.value / pageSize.value)
    })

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

    const formatExperience = (exp) => {
      if (!exp) return '经验不限'
      return exp
    }

    const formatTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))

      if (days === 0) return '今天发布'
      if (days === 1) return '昨天发布'
      if (days < 7) return `${days}天前发布`
      return date.toLocaleDateString('zh-CN')
    }

    const goToJobDetail = (jobId) => {
      router.push(`/job/${jobId}`)
    }

    const goBack = () => {
      router.back()
    }

    const changePage = (page) => {
      if (page < 1 || page > totalPages.value) return
      currentPage.value = page
      fetchJobs()
    }

    const handleFavorite = async () => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token) {
          alert('请先登录')
          router.push('/login')
          return
        }

        let apiUrl = ''
        let method = ''
        let successMessage = ''

        if (isFavorited.value) {
          apiUrl = '/api/company-collect/remove'
          method = 'DELETE'
          successMessage = '取消收藏成功'
        } else {
          apiUrl = '/api/company-collect/add'
          method = 'POST'
          successMessage = '收藏成功'
        }

        const response = await fetch(apiUrl, {
          method: method,
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            companyId: company.value.id
          })
        })

        const data = await response.json()
        if (data.code === 200) {
          isFavorited.value = !isFavorited.value
          alert(successMessage)
        } else {
          alert(data.message || '操作失败')
        }
      } catch (error) {
        alert('操作失败，请重试')
      }
    }

    const checkFavoriteStatus = async () => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token || !company.value) return

        const response = await fetch(`/api/company-collect/check?companyId=${company.value.id}`, {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (data.code === 200) {
          isFavorited.value = data.data
        }
      } catch (error) {
      }
    }

    const fetchCompanyDetail = async () => {
      try {
        const companyId = route.params.id
        const response = await fetch(`/api/company/detail/${companyId}`)
        const data = await response.json()

        if (data.code === 200 && data.data) {
          company.value = data.data
          await checkFavoriteStatus()
        } else {
          company.value = null
        }
      } catch (error) {
        company.value = null
      }
    }

    const fetchJobs = async () => {
      try {
        const companyId = route.params.id
        const response = await fetch(`/api/job/company/${companyId}?page=${currentPage.value}&pageSize=${pageSize.value}`)
        const data = await response.json()

        if (data.code === 200 && data.data) {
          jobs.value = data.data.list || []
          total.value = data.data.total || 0
        } else {
          jobs.value = []
          total.value = 0
        }
      } catch (error) {
        jobs.value = []
        total.value = 0
      }
    }

    onMounted(async () => {
      await fetchCompanyDetail()
      await fetchJobs()
      loading.value = false
    })

    return {
      activeMenu,
      company,
      jobs,
      loading,
      currentPage,
      pageSize,
      total,
      totalPages,
      isFavorited,
      formatSalary,
      formatExperience,
      formatTime,
      goToJobDetail,
      goBack,
      changePage,
      handleFavorite,
      switchMenu
    }
  }
}
</script>

<style scoped>
.company-detail-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #1976d2;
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
}

.error-icon {
  font-size: 60px;
  margin-bottom: 20px;
}

.error-container p {
  color: #666;
  font-size: 16px;
  margin-bottom: 20px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 10px 20px;
  background-color: white;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
}

.back-btn:hover {
  background-color: #f5f5f5;
  border-color: #d0d0d0;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.content-wrapper {
  display: flex;
  gap: 20px;
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  padding: 0 20px;
  flex: 1;
}

.left-content {
  flex: 1;
  min-width: 0;
}

.content-section {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.section-title {
  margin: 0 0 25px 0;
  font-size: 24px;
  color: #333;
  font-weight: bold;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.favorite-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.favorite-btn:hover {
  background-color: #45a049;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.favorite-btn.favorited {
  background-color: #ff9800;
}

.favorite-btn.favorited:hover {
  background-color: #f57c00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 152, 0, 0.3);
}

.company-header {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
}

.company-logo {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.company-logo .logo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.company-info {
  flex: 1;
}

.company-name {
  font-size: 24px;
  color: #333;
  font-weight: 600;
  margin-bottom: 10px;
}

.company-status {
  font-size: 14px;
  color: #666;
}

.company-details {
  margin-bottom: 25px;
}

.detail-item {
  display: flex;
  margin-bottom: 15px;
  font-size: 15px;
}

.detail-label {
  color: #999;
  min-width: 100px;
  font-weight: 500;
}

.detail-value {
  color: #333;
  flex: 1;
}

.company-description {
  margin-top: 30px;
}

.block-title {
  margin: 0 0 15px 0;
  font-size: 18px;
  color: #333;
  font-weight: 600;
}

.block-text {
  color: #666;
  font-size: 15px;
  line-height: 1.8;
  margin: 0;
}

.jobs-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.job-card {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e0e0e0;
}

.job-card:hover {
  background-color: #f0f0f0;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.job-title {
  font-size: 18px;
  color: #333;
  font-weight: 600;
}

.job-salary {
  font-size: 18px;
  color: #f44336;
  font-weight: bold;
}

.job-tags {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.job-tag {
  padding: 6px 12px;
  background-color: #e3f2fd;
  color: #1976d2;
  border-radius: 4px;
  font-size: 13px;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #999;
}

.no-jobs {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  font-size: 15px;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  margin-top: 20px;
}

.pagination-btn {
  padding: 8px 16px;
  background-color: white;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #f5f5f5;
  border-color: #d0d0d0;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-info {
  font-size: 14px;
  color: #666;
}
</style>
