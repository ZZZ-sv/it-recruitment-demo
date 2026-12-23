<template>
  <div class="jobs-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="search-filter-section">
      <div class="search-container">
        <input type="text" class="search-input" v-model="searchKeyword" placeholder="请输入职位名称" @keyup.enter="searchJobs">
        <button class="search-button" @click="searchJobs">搜索</button>
      </div>
      
      <div class="filter-row">
        <select class="filter-select" v-model="filters.workCity">
          <option value="">全部城市</option>
          <option value="北京">北京</option>
          <option value="上海">上海</option>
          <option value="广州">广州</option>
          <option value="深圳">深圳</option>
          <option value="杭州">杭州</option>
          <option value="成都">成都</option>
        </select>
        
        <select class="filter-select" v-model="filters.workType">
          <option value="">全部类型</option>
          <option value="全职">全职</option>
          <option value="兼职">兼职</option>
          <option value="实习">实习</option>
          <option value="远程">远程</option>
        </select>

        <select class="filter-select" v-model="filters.educationRequired">
          <option value="">学历不限</option>
          <option value="大专">大专</option>
          <option value="本科">本科</option>
          <option value="硕士">硕士</option>
          <option value="博士">博士</option>
        </select>

        <select class="filter-select" v-model="filters.experienceRequired">
          <option value="">经验不限</option>
          <option value="应届生">应届生</option>
          <option value="1-3年">1-3年</option>
          <option value="3-5年">3-5年</option>
          <option value="5-10年">5-10年</option>
          <option value="10年以上">10年以上</option>
        </select>
      </div>
    </div>

    <div class="results-section">
      <div class="results-header">
        <h3>职位列表</h3>
        <span class="results-count">共找到 {{ total }} 个职位</span>
      </div>

      <div class="job-list" v-if="jobList.length > 0">
        <div class="job-card" v-for="job in jobList" :key="job.id" @click="goToJobDetail(job.id)">
          <div class="job-header">
            <h4 class="job-title">{{ job.title }}</h4>
            <span class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</span>
          </div>
          <div class="job-company">
            <span class="company-name">{{ job.companyName }}</span>
          </div>
          <div class="job-tags">
            <span class="tag">{{ job.workCity }}</span>
            <span class="tag">{{ job.workType }}</span>
            <span class="tag">{{ job.educationRequired }}</span>
            <span class="tag">{{ formatExperience(job.experienceRequired) }}</span>
          </div>
          <div class="job-footer">
            <div class="job-footer-left">
              <span class="publish-time">{{ formatPublishTime(job.publishTime) }}</span>
            </div>
            <div class="job-footer-right">
              <span class="view-count">{{ job.viewCount || 0 }}人浏览</span>
              <span class="collect-count">{{ job.collectCount || 0 }}人收藏</span>
            </div>
          </div>
        </div>
      </div>

      <div class="no-results" v-else>
        <div class="no-data-icon">🔍</div>
        <p>暂无相关职位</p>
        <p class="hint">试试其他关键词或调整筛选条件</p>
      </div>

      <div class="pagination" v-if="jobList.length > 0">
        <button class="page-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">上一页</button>
        <span class="page-info">第 {{ currentPage }} 页 / 共 {{ totalPages }} 页</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">下一页</button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'JobsPage',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()

    const activeMenu = ref('jobs')
    const searchKeyword = ref('')
    const jobList = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(5)

    const filters = ref({
      workCity: '',
      workType: '',
      educationRequired: '',
      experienceRequired: ''
    })

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'jobs') {
        router.push('/jobs')
      } else if (menuKey === 'profile') {
        router.push('/profile')
      }
    }

    const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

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

    const formatPublishTime = (time) => {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      const days = Math.floor(diff / (1000 * 60 * 60 * 24))

      if (days === 0) return '今天'
      if (days === 1) return '昨天'
      if (days < 7) return `${days}天前`
      return date.toLocaleDateString()
    }

    const searchJobs = async () => {
      try {
        let url = `/api/public/search/jobs?page=${currentPage.value}&pageSize=${pageSize.value}`
        
        if (searchKeyword.value.trim()) {
          url += `&keyword=${encodeURIComponent(searchKeyword.value.trim())}`
        }
        if (filters.value.workCity) {
          url += `&workCity=${encodeURIComponent(filters.value.workCity)}`
        }
        if (filters.value.workType) {
          url += `&workType=${encodeURIComponent(filters.value.workType)}`
        }
        if (filters.value.educationRequired) {
          url += `&educationRequired=${encodeURIComponent(filters.value.educationRequired)}`
        }
        if (filters.value.experienceRequired) {
          url += `&experienceRequired=${encodeURIComponent(filters.value.experienceRequired)}`
        }
        
        const response = await fetch(url)
        const data = await response.json()

        if (data.code === 200 && data.data) {
          jobList.value = data.data.list || []
          total.value = data.data.total || 0
        } else {
          alert(data.message || '获取职位失败')
        }
      } catch (error) {
        alert('获取职位失败，请稍后重试')
      }
    }

    const changePage = (page) => {
      if (page < 1 || page > totalPages.value) return
      currentPage.value = page
      searchJobs()
    }

    const goToJobDetail = (jobId) => {
      router.push(`/job/${jobId}`)
    }

    onMounted(() => {
      searchJobs()
    })

    return {
      activeMenu,
      searchKeyword,
      jobList,
      total,
      currentPage,
      totalPages,
      filters,
      formatSalary,
      formatExperience,
      formatPublishTime,
      searchJobs,
      changePage,
      switchMenu,
      goToJobDetail
    }
  }
}
</script>

<style scoped>
.jobs-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.search-filter-section {
  padding: 30px 20px;
  background: white;
  border-bottom: 1px solid #e0e0e0;
}

.search-container {
  max-width: 800px;
  margin: 0 auto 12px;
  display: flex;
  gap: 10px;
}

.search-input {
  flex: 1;
  padding: 14px 20px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  outline: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.search-button {
  padding: 14px 40px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(25, 118, 210, 0.3);
}

.search-button:hover {
  background-color: #1565c0;
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(25, 118, 210, 0.4);
}

.filter-row {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
  justify-content: flex-start;
}

.filter-select {
  padding: 8px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  cursor: pointer;
  background-color: #fff;
  transition: border-color 0.3s;
}

.filter-select:focus {
  border-color: #1976d2;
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
  font-size: 22px;
  color: #333;
  font-weight: bold;
}

.results-count {
  color: #666;
  font-size: 14px;
}

.job-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.job-card {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #f0f0f0;
  position: relative;
  overflow: hidden;
}

.job-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 3px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
}

.job-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.12);
  border-color: #e8e8e8;
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.job-title {
  margin: 0;
  font-size: 18px;
  color: #1a1a1a;
  font-weight: 600;
  letter-spacing: 0.2px;
  transition: color 0.3s;
}

.job-card:hover .job-title {
  color: #667eea;
}

.job-salary {
  font-size: 19px;
  color: #ff6b6b;
  font-weight: 700;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.job-company {
  margin-bottom: 10px;
  padding-left: 12px;
}

.company-name {
  font-size: 14px;
  color: #555;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.company-name::before {
  content: '';
  width: 6px;
  height: 6px;
  background: #10b981;
  border-radius: 50%;
}

.job-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 10px;
  padding-left: 12px;
  flex-wrap: wrap;
}

.tag {
  padding: 4px 12px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  color: #475569;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
  border: 1px solid #e2e8f0;
  transition: all 0.3s;
}

.job-card:hover .tag {
  background: linear-gradient(135deg, #e0e7ff 0%, #ddd6fe 100%);
  border-color: #c7d2fe;
  color: #4338ca;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #94a3b8;
  font-size: 12px;
  padding-left: 12px;
  padding-top: 8px;
  border-top: 1px solid #f5f5f5;
}

.job-footer-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.view-count, .collect-count {
  margin-left: 12px;
  display: flex;
  align-items: center;
  gap: 3px;
}

.view-count::before, .collect-count::before {
  content: '';
  width: 12px;
  height: 12px;
  background-size: 12px 12px;
  background-repeat: no-repeat;
}

.view-count::before {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%2394a3b8' stroke-width='2.5' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z'/%3E%3Ccircle cx='12' cy='12' r='3'/%3E%3C/svg%3E");
}

.collect-count::before {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%2394a3b8' stroke-width='2.5' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z'/%3E%3C/svg%3E");
}

.job-footer-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.no-results {
  text-align: center;
  padding: 100px 20px;
  background: white;
  border-radius: 12px;
}

.no-data-icon {
  font-size: 72px;
  margin-bottom: 24px;
}

.no-results p {
  margin: 10px 0;
  color: #666;
  font-size: 16px;
}

.hint {
  font-size: 14px;
  color: #999;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  padding: 16px 24px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  border: 1px solid #f0f0f0;
}

.page-btn {
  padding: 8px 20px;
  background: white;
  color: #667eea;
  border: 1px solid #e0e7ff;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 13px;
  font-weight: 500;
}

.page-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  color: white;
  border-color: transparent;
  transform: translateY(-1px);
  box-shadow: 0 4px 14px rgba(25, 118, 210, 0.3);
}

.page-btn:disabled {
  background: #f8fafc;
  color: #cbd5e1;
  border-color: #e2e8f0;
  cursor: not-allowed;
}

.page-info {
  color: #64748b;
  font-size: 13px;
  padding: 0 8px;
}

@media (max-width: 768px) {
  .filter-row {
    flex-direction: column;
  }
  
  .filter-select {
    width: 100%;
  }
  
  .job-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .job-footer {
    flex-wrap: wrap;
    gap: 10px;
  }
}
</style>