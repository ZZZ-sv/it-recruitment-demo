<template>
  <div class="my-favorites-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="favorites-container">
      <div class="favorites-header">
        <h2>我的收藏</h2>
        <p class="header-desc">收藏的职位和企业</p>
      </div>

      <div class="favorites-tabs">
        <div class="tab-item" :class="{ active: activeTab === 'jobs' }" @click="switchTab('jobs')">
          职位收藏
        </div>
        <div class="tab-item" :class="{ active: activeTab === 'companies' }" @click="switchTab('companies')">
          企业收藏
        </div>
      </div>

      <div class="favorites-content">
        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="activeTab === 'jobs'" class="jobs-section">
          <div v-if="favoriteJobs.length > 0" class="jobs-list">
            <div v-for="job in favoriteJobs" :key="job.id" class="job-card">
              <div class="job-header">
                <div class="job-title" @click="goToJobDetail(job.id)">{{ job.title }}</div>
                <div class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</div>
              </div>
              <div class="job-tags">
                <span class="job-tag">{{ job.workCity }}</span>
                <span class="job-tag">{{ formatExperience(job.experienceRequired) }}</span>
                <span class="job-tag">{{ job.educationRequired }}</span>
                <span class="job-tag">{{ job.workType }}</span>
              </div>
              <div class="job-footer">
                <span class="job-company">{{ job.companyName }}</span>
                <button class="unfavorite-btn" @click="unfavoriteJob(job.id)">取消收藏</button>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <div class="empty-icon">⭐</div>
            <p>暂无收藏的职位</p>
            <p class="empty-hint">浏览职位时点击收藏按钮即可添加</p>
          </div>
        </div>

        <div v-else class="companies-section">
          <div v-if="favoriteCompanies.length > 0" class="companies-list">
            <div v-for="company in favoriteCompanies" :key="company.id" class="company-card">
              <div class="company-header">
                <div class="company-logo">
                  <img :src="company.logo || '/gstouxiang.png'" alt="公司Logo" class="logo-img">
                </div>
                <div class="company-info">
                  <div class="company-name" @click="goToCompanyDetail(company.id)">{{ company.companyName }}</div>
                  <div class="company-details">
                    <span class="company-detail">{{ company.industry }}</span>
                    <span class="company-detail">{{ company.scale }}</span>
                    <span class="company-detail">{{ company.city }}</span>
                  </div>
                </div>
                <button class="unfavorite-btn" @click="unfavoriteCompany(company.id)">取消收藏</button>
              </div>
            </div>
          </div>
          <div v-else class="empty-state">
            <div class="empty-icon">🏢</div>
            <p>暂无收藏的企业</p>
            <p class="empty-hint">浏览企业时点击收藏按钮即可添加</p>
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
  name: 'MyFavorites',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()

    const activeMenu = ref('my-favorites')
    const activeTab = ref('jobs')
    const loading = ref(true)
    const favoriteJobs = ref([])
    const favoriteCompanies = ref([])

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      }
    }

    const switchTab = (tab) => {
      activeTab.value = tab
      fetchFavorites()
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

    const fetchFavorites = async () => {
      try {
        loading.value = true
        const token = localStorage.getItem('user_token')
        if (!token) {
          alert('请先登录')
          router.push('/login')
          return
        }

        let apiUrl = ''
        if (activeTab.value === 'jobs') {
          apiUrl = '/api/job-collect/list'
        } else {
          apiUrl = '/api/company-collect/list'
        }

        const response = await fetch(apiUrl, {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (data.code === 200 && data.data) {
          if (activeTab.value === 'jobs') {
            favoriteJobs.value = data.data || []
          } else {
            favoriteCompanies.value = data.data || []
          }
        }
      } catch (error) {
      } finally {
        loading.value = false
      }
    }

    const unfavoriteJob = async (jobId) => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token) return

        const response = await fetch('/api/job-collect/remove', {
          method: 'DELETE',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            positionId: jobId
          })
        })

        const data = await response.json()
        if (data.code === 200) {
          alert('取消收藏成功')
          fetchFavorites()
        } else {
          alert(data.message || '取消收藏失败')
        }
      } catch (error) {
        alert('取消收藏失败，请重试')
      }
    }

    const unfavoriteCompany = async (companyId) => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token) return

        const response = await fetch('/api/company-collect/remove', {
          method: 'DELETE',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            companyId: companyId
          })
        })

        const data = await response.json()
        if (data.code === 200) {
          alert('取消收藏成功')
          fetchFavorites()
        } else {
          alert(data.message || '取消收藏失败')
        }
      } catch (error) {
        alert('取消收藏失败，请重试')
      }
    }

    const goToJobDetail = (jobId) => {
      router.push(`/job/${jobId}`)
    }

    const goToCompanyDetail = (companyId) => {
      router.push(`/company/${companyId}`)
    }

    onMounted(() => {
      fetchFavorites()
    })

    return {
      activeMenu,
      activeTab,
      loading,
      favoriteJobs,
      favoriteCompanies,
      switchMenu,
      switchTab,
      formatSalary,
      formatExperience,
      unfavoriteJob,
      unfavoriteCompany,
      goToJobDetail,
      goToCompanyDetail
    }
  }
}
</script>

<style scoped>
.my-favorites-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.favorites-container {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 30px 20px;
}

.favorites-header {
  margin-bottom: 30px;
}

.favorites-header h2 {
  margin: 0 0 10px 0;
  font-size: 28px;
  color: #333;
  font-weight: 600;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  color: #999;
}

.favorites-tabs {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  border-bottom: 2px solid #e0e0e0;
}

.tab-item {
  padding: 12px 24px;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  position: relative;
  transition: all 0.3s;
}

.tab-item:hover {
  color: #1976d2;
}

.tab-item.active {
  color: #1976d2;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #1976d2;
}

.favorites-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  padding: 30px 20px;
  min-height: 400px;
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

.jobs-list,
.companies-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.job-card {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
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
  cursor: pointer;
  transition: color 0.3s;
}

.job-title:hover {
  color: #1976d2;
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
}

.job-company {
  font-size: 14px;
  color: #666;
}

.unfavorite-btn {
  padding: 6px 16px;
  background-color: #ff9800;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
}

.unfavorite-btn:hover {
  background-color: #f57c00;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(255, 152, 0, 0.3);
}

.company-card {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
}

.company-card:hover {
  background-color: #f0f0f0;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.company-header {
  display: flex;
  gap: 15px;
  align-items: center;
}

.company-logo {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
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
  font-size: 18px;
  color: #333;
  font-weight: 600;
  margin-bottom: 8px;
  cursor: pointer;
  transition: color 0.3s;
}

.company-name:hover {
  color: #1976d2;
}

.company-details {
  display: flex;
  gap: 15px;
  font-size: 14px;
  color: #666;
}

.company-detail {
  padding: 4px 10px;
  background-color: #e0e0e0;
  border-radius: 4px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-state p {
  margin: 8px 0;
  color: #666;
  font-size: 16px;
}

.empty-state .empty-hint {
  font-size: 14px;
  color: #999;
}
</style>
