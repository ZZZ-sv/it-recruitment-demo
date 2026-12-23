<template>
  <div class="job-search-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="search-section">
      <div class="search-container">
        <input type="text" class="search-input" v-model="searchKeyword" placeholder="请输入职位名称" @keyup.enter="searchJobs">
        <button class="search-button" @click="searchJobs">搜索</button>
      </div>
    </div>

    <div class="results-section">
      <div class="results-header">
        <h3>搜索结果</h3>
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
            <span class="publish-time">{{ formatPublishTime(job.publishTime) }}</span>
            <span class="view-count">{{ job.viewCount || 0 }}人浏览</span>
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
import { useRouter, useRoute } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'JobSearch',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const route = useRoute()

    const activeMenu = ref('home')
    const searchKeyword = ref('')
    const jobList = ref([])
    const total = ref(0)
    const currentPage = ref(1)
    const pageSize = ref(10)

    const filters = ref({
      workCity: '',
      workType: '',
      educationRequired: ''
    })

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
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
      if (!searchKeyword.value || !searchKeyword.value.trim()) {
        alert('请输入搜索关键词')
        return
      }

      try {
        const url = `/api/public/search/jobs?keyword=${encodeURIComponent(searchKeyword.value.trim())}&page=${currentPage.value}&pageSize=${pageSize.value}`
        
        const response = await fetch(url)
        const data = await response.json()

        if (data.code === 200 && data.data) {
          jobList.value = data.data.list || []
          total.value = data.data.total || 0
        } else {
          alert(data.message || '搜索失败')
        }
      } catch (error) {
        alert('搜索失败，请稍后重试')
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
      const keyword = route.query.keyword
      if (keyword) {
        searchKeyword.value = keyword
        searchJobs()
      }
    })

    return {
      activeMenu,
      searchKeyword,
      jobList,
      total,
      currentPage,
      totalPages,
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
.job-search-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.search-section {
  padding: 30px 20px;
  background-color: #fff;
}

.search-container {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  gap: 10px;
}

.search-input {
  flex: 1;
  padding: 12px 20px;
  border: 2px solid #e0e0e0;
  border-radius: 5px;
  font-size: 16px;
  outline: none;
  transition: border-color 0.3s;
}

.search-input:focus {
  border-color: #1976d2;
}

.search-button {
  padding: 12px 30px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-button:hover {
  background-color: #1565c0;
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
  font-size: 20px;
  color: #333;
}

.results-count {
  color: #666;
  font-size: 14px;
}

.job-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.job-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
}

.job-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.job-title {
  margin: 0;
  font-size: 18px;
  color: #333;
  font-weight: bold;
}

.job-salary {
  font-size: 18px;
  color: #ff6b6b;
  font-weight: bold;
}

.job-company {
  margin-bottom: 12px;
}

.company-name {
  font-size: 14px;
  color: #666;
}

.job-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.tag {
  padding: 4px 12px;
  background: #f5f5f5;
  color: #666;
  border-radius: 4px;
  font-size: 12px;
}

.job-footer {
  display: flex;
  justify-content: space-between;
  color: #999;
  font-size: 12px;
}

.no-results {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 8px;
}

.no-data-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.no-results p {
  margin: 8px 0;
  color: #666;
}

.hint {
  font-size: 14px;
  color: #999;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 30px;
  padding: 20px;
  background: white;
  border-radius: 8px;
}

.page-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.page-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
}
</style>
