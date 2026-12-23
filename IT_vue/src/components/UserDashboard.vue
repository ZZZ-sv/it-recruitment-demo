<template>
  <div class="user-dashboard">
    <!-- 顶部导航栏组件 -->
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <!-- 头部横幅广告区 -->
    <div class="banner-section">
      <div class="banner-content">
        <div class="logo-container">
          <div class="logo-3d">灵犀智聘</div>
          <div class="slogan-cn">灵犀智聘</div>
          <div class="slogan-en">SparkHire - 心有灵犀一点通</div>
        </div>
        <div class="touch-scene">
          <div class="brain-left-text">找工作</div>
          <div class="machine-brain">
            <div class="brain-core">
              <div class="brain-inner"></div>
              <div class="brain-pulse"></div>
            </div>
            <div class="brain-circuit circuit-1"></div>
            <div class="brain-circuit circuit-2"></div>
            <div class="brain-circuit circuit-3"></div>
            <div class="brain-circuit circuit-4"></div>
            <div class="brain-node node-1"></div>
            <div class="brain-node node-2"></div>
            <div class="brain-node node-3"></div>
            <div class="brain-node node-4"></div>
            <div class="brain-data-stream"></div>
          </div>
          <div class="brain-right-text">上灵犀</div>
          <div class="ai-glow"></div>
        </div>
        <div class="signature-section">
          <div class="signature">小张</div>
          <div class="endorsement">灵犀智聘网站代言人小张</div>
        </div>
      </div>
      <div class="network-lines"></div>
      <div class="stars"></div>
    </div>

    <!-- 轮播图区域 -->
    <div class="carousel-section">
      <div class="carousel-container">
        <div v-if="carousels.length > 0" class="carousel-wrapper">
          <div class="carousel-track">
            <div 
              v-for="(carousel, index) in carousels" 
              :key="carousel.id" 
              class="carousel-slide"
              :class="{ 
                'active': index === currentIndex,
                'prev': index === (currentIndex - 1 + carousels.length) % carousels.length,
                'next': index === (currentIndex + 1) % carousels.length
              }"
              :style="getSlideStyle(index)"
            >
              <img :src="carousel.imageUrl.startsWith('http') ? carousel.imageUrl : `${carousel.imageUrl}`" :alt="carousel.title" class="carousel-image">
              <div class="carousel-caption">
                <h3>{{ carousel.title }}</h3>
              </div>
            </div>
          </div>
          <button v-if="carousels.length > 1" class="carousel-btn carousel-prev" @click="prevSlide">
            <span>&#10094;</span>
          </button>
          <button v-if="carousels.length > 1" class="carousel-btn carousel-next" @click="nextSlide">
            <span>&#10095;</span>
          </button>
          <div v-if="carousels.length > 1" class="carousel-indicators">
            <button 
              v-for="(carousel, index) in carousels" 
              :key="index" 
              class="carousel-indicator"
              :class="{ active: currentIndex === index }"
              @click="goToSlide(index)"
            ></button>
          </div>
        </div>
        <div v-else class="carousel-empty">
          <p>暂无轮播图</p>
        </div>
      </div>
    </div>

    <!-- 搜索栏区域 -->
    <div class="search-section">
      <div class="search-container">
        <input type="text" class="search-input" v-model="searchKeyword" placeholder="请输入你感兴趣的职位或企业" @keyup.enter="handleSearch">
        <button class="search-button" @click="handleSearch">搜索</button>
      </div>
    </div>

    <!-- 行业标签和岗位卡片区域 -->
    <div class="industry-jobs-section">
      <div class="industry-tabs-container">
        <button class="scroll-btn scroll-left" @click="scrollTabs(-1)" :disabled="!canScrollLeft">
          <img src="/zuo.png" alt="左箭头" class="scroll-icon">
        </button>
        <div class="industry-tabs" ref="tabsContainer">
          <div 
            v-for="industry in industries" 
            :key="industry.id"
            class="industry-tab"
            :class="{ active: selectedIndustry === industry.industryName }"
            @click="selectIndustry(industry.industryName)"
          >
            {{ industry.industryName }}
          </div>
        </div>
        <button class="scroll-btn scroll-right" @click="scrollTabs(1)" :disabled="!canScrollRight">
          <img src="/you.png" alt="右箭头" class="scroll-icon">
        </button>
      </div>
      <div class="jobs-container">
        <div v-if="loading" class="loading">加载中...</div>
        <div v-else-if="jobs.length === 0" class="no-jobs">暂无该行业的职位</div>
        <div v-else class="jobs-grid">
          <div v-for="job in jobs" :key="job.id" class="job-card" @click="goToJobDetail(job.id)">
            <div class="job-title">{{ job.title }}</div>
            <div class="job-company">{{ job.companyName }}</div>
            <div class="job-salary">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</div>
            <div class="job-location">{{ job.workCity }}</div>
            <div class="job-requirements">{{ job.requirements }}</div>
          </div>
        </div>
      </div>
    </div>

    <div 
      class="ai-chat-float-button"
      :style="{ left: buttonPosition.x + 'px', top: buttonPosition.y + 'px' }"
      @mousedown="startDrag"
      @click="goToChat"
      title="AI客服"
    >
      <img src="/aiChat.jpg" alt="AI客服" class="ai-chat-icon">
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'UserDashboard',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    
    const activeMenu = ref('home')
    const searchKeyword = ref('')
    
    const industries = ref([])
    const selectedIndustry = ref('')
    const jobs = ref([])
    const loading = ref(false)
    const tabsContainer = ref(null)
    const canScrollLeft = ref(false)
    const canScrollRight = ref(false)
    
    const carousels = ref([])
    const currentIndex = ref(0)
    let carouselInterval = null
    
    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
    }
    
    const fetchIndustries = async () => {
      try {
        const response = await fetch('/api/industry/all')
        const data = await response.json()
        
        if (data.code === 200 && data.data) {
          industries.value = data.data
          if (industries.value.length > 0) {
            selectedIndustry.value = industries.value[0].industryName
            await fetchJobsByCategory(industries.value[0].industryName)
          }
        }
      } catch (error) {
      }
    }
    
    const handleSearch = async () => {
      if (!searchKeyword.value || !searchKeyword.value.trim()) {
        alert('请输入搜索关键词')
        return
      }
      
      const keyword = searchKeyword.value.trim()
      
      try {
        const [companyResponse, jobResponse] = await Promise.all([
          fetch(`/api/public/search/companies?keyword=${encodeURIComponent(keyword)}&page=1&pageSize=1`),
          fetch(`/api/public/search/jobs?keyword=${encodeURIComponent(keyword)}&page=1&pageSize=1`)
        ])
        
        const companyData = await companyResponse.json()
        const jobData = await jobResponse.json()
        
        const hasCompanies = companyData.code === 200 && companyData.data && companyData.data.total > 0
        const hasJobs = jobData.code === 200 && jobData.data && jobData.data.total > 0
        
        if (hasCompanies && hasJobs) {
          if (confirm(`找到 ${companyData.data.total} 家企业和 ${jobData.data.total} 个职位\n点击"确定"查看企业，点击"取消"查看职位`)) {
            router.push({ name: 'CompanySearch', query: { keyword } })
          } else {
            router.push({ name: 'JobSearch', query: { keyword } })
          }
        } else if (hasCompanies) {
          router.push({ name: 'CompanySearch', query: { keyword } })
        } else if (hasJobs) {
          router.push({ name: 'JobSearch', query: { keyword } })
        } else {
          alert('未找到相关企业或职位，请尝试其他关键词')
        }
      } catch (error) {
        alert('搜索失败，请稍后重试')
      }
    }

    const selectIndustry = async (industryName) => {
      selectedIndustry.value = industryName
      await fetchJobsByCategory(industryName)
    }

    const fetchJobsByCategory = async (category) => {
      loading.value = true
      try {
        const response = await fetch(`/api/job/by-category?category=${encodeURIComponent(category)}&page=1&pageSize=10`)
        const data = await response.json()
        
        if (data.code === 200 && data.data) {
          jobs.value = data.data.list || []
        } else {
          jobs.value = []
        }
      } catch (error) {
        jobs.value = []
      } finally {
        loading.value = false
      }
    }

    const fetchCarousels = async () => {
      try {
        const response = await fetch('/api/carousel/enabled')
        const data = await response.json()
        
        if (data.code === 200 && data.data) {
          carousels.value = data.data
          if (carousels.value.length > 1) {
            startAutoPlay()
          }
        }
      } catch (error) {
      }
    }

    const nextSlide = () => {
      if (carousels.value.length === 0) return
      currentIndex.value = (currentIndex.value + 1) % carousels.value.length
    }

    const prevSlide = () => {
      if (carousels.value.length === 0) return
      currentIndex.value = (currentIndex.value - 1 + carousels.value.length) % carousels.value.length
    }

    const goToSlide = (index) => {
      currentIndex.value = index
    }

    const getSlideStyle = (index) => {
      const total = carousels.value.length
      const current = currentIndex.value
      
      let offset = index - current
      
      if (offset > total / 2) {
        offset -= total
      } else if (offset < -total / 2) {
        offset += total
      }
      
      const translateX = offset * 70
      const scale = offset === 0 ? 1 : 0.8
      const opacity = offset === 0 ? 1 : 0.6
      const zIndex = offset === 0 ? 10 : 5 - Math.abs(offset)
      const rotateY = offset * 25
      
      return {
        transform: `translateX(${translateX}%) scale(${scale}) rotateY(${rotateY}deg)`,
        opacity: opacity,
        zIndex: zIndex
      }
    }

    const startAutoPlay = () => {
      stopAutoPlay()
      carouselInterval = setInterval(() => {
        nextSlide()
      }, 5000)
    }

    const stopAutoPlay = () => {
      if (carouselInterval) {
        clearInterval(carouselInterval)
        carouselInterval = null
      }
    }

    const formatSalary = (min, max, unit) => {
      if (!min && !max) return '面议'
      if (!min) return `${max} ${unit || '元/月'}`
      if (!max) return `${min} ${unit || '元/月'}起`
      return `${min}-${max} ${unit || '元/月'}`
    }

    const goToJobDetail = (jobId) => {
      router.push(`/job/${jobId}`)
    }

    const scrollTabs = (direction) => {
      if (!tabsContainer.value) return
      
      const scrollAmount = 200
      tabsContainer.value.scrollBy({
        left: direction * scrollAmount,
        behavior: 'smooth'
      })
      
      setTimeout(updateScrollButtons, 300)
    }

    const updateScrollButtons = () => {
      if (!tabsContainer.value) return
      
      const container = tabsContainer.value
      canScrollLeft.value = container.scrollLeft > 0
      canScrollRight.value = container.scrollLeft < container.scrollWidth - container.clientWidth
    }

    onMounted(() => {
      fetchIndustries()
      fetchCarousels()
      
      setTimeout(updateScrollButtons, 100)
    })
    
    onUnmounted(() => {
      stopAutoPlay()
      document.removeEventListener('mousemove', handleDrag)
      document.removeEventListener('mouseup', stopDrag)
    })

    const buttonPosition = ref({ x: window.innerWidth - 100, y: window.innerHeight - 100 })
    const isDragging = ref(false)
    const dragOffset = ref({ x: 0, y: 0 })
    const hasMoved = ref(false)

    const startDrag = (event) => {
      isDragging.value = true
      hasMoved.value = false
      dragOffset.value = {
        x: event.clientX - buttonPosition.value.x,
        y: event.clientY - buttonPosition.value.y
      }
      document.addEventListener('mousemove', handleDrag)
      document.addEventListener('mouseup', stopDrag)
    }

    const handleDrag = (event) => {
      if (!isDragging.value) return
      
      hasMoved.value = true
      const newX = event.clientX - dragOffset.value.x
      const newY = event.clientY - dragOffset.value.y
      
      buttonPosition.value = {
        x: Math.max(0, Math.min(window.innerWidth - 60, newX)),
        y: Math.max(0, Math.min(window.innerHeight - 60, newY))
      }
    }

    const stopDrag = () => {
      isDragging.value = false
      document.removeEventListener('mousemove', handleDrag)
      document.removeEventListener('mouseup', stopDrag)
    }

    const goToChat = (event) => {
      if (hasMoved.value) {
        event.preventDefault()
        return
      }
      router.push({ name: 'AIChat' })
    }

    return {
      activeMenu,
      searchKeyword,
      industries,
      selectedIndustry,
      jobs,
      loading,
      tabsContainer,
      canScrollLeft,
      canScrollRight,
      carousels,
      currentIndex,
      switchMenu,
      handleSearch,
      selectIndustry,
      fetchJobsByCategory,
      formatSalary,
      goToJobDetail,
      scrollTabs,
      updateScrollButtons,
      nextSlide,
      prevSlide,
      goToSlide,
      getSlideStyle,
      buttonPosition,
      goToChat,
      startDrag
    }
  }
}
</script>

<style scoped>
.user-dashboard {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

/* 头部横幅广告区 */
.banner-section {
  position: relative;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1f3a 50%, #0d1b2a 100%);
  padding: 0;
  height: 180px;
  overflow: hidden;
}

.carousel-section {
  position: relative;
  background: #f5f7fa;
  padding: 20px 0;
}

.carousel-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 40px;
  height: 280px;
  position: relative;
  overflow: hidden;
}

.carousel-wrapper {
  width: 100%;
  height: 100%;
  position: relative;
  border-radius: 8px;
  overflow: visible;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  perspective: 1000px;
}

.carousel-track {
  display: flex;
  width: 100%;
  height: 100%;
  position: relative;
  transform-style: preserve-3d;
}

.carousel-slide {
  position: absolute;
  width: 60%;
  height: 100%;
  left: 20%;
  transition: all 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  transform-style: preserve-3d;
  border-radius: 8px;
  overflow: hidden;
}

.carousel-slide.active {
  z-index: 10;
}

.carousel-slide.prev,
.carousel-slide.next {
  z-index: 5;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  background: #fff;
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.3));
  padding: 20px;
  color: #666;
}

.carousel-caption h3 {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
}

.carousel-btn {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: transparent;
  color: white;
  border: none;
  width: auto;
  height: auto;
  border-radius: 0;
  cursor: pointer;
  font-size: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.3s;
  z-index: 10;
  padding: 10px;
  outline: none;
}

.carousel-btn:hover {
  color: rgba(255, 255, 255, 0.8);
}

.carousel-btn:focus {
  outline: none;
  box-shadow: none;
}

.carousel-prev {
  left: 20px;
}

.carousel-next {
  right: 20px;
}

.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 10px;
  z-index: 10;
}

.carousel-indicator {
  width: 20px;
  height: 3px;
  border-radius: 0;
  border: none;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s;
  outline: none;
  appearance: none;
  -webkit-appearance: none;
  -moz-appearance: none;
  padding: 0;
  margin: 0;
}

.carousel-indicator:hover {
  background: rgba(255, 255, 255, 0.8);
}

.carousel-indicator:focus {
  outline: none;
  box-shadow: none;
  border: none;
}

.carousel-indicator.active {
  background: white;
  width: 20px;
}

.carousel-empty {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e0e0e0;
  border-radius: 8px;
}

.carousel-empty p {
  color: #999;
  font-size: 16px;
}

.banner-content {
  position: relative;
  z-index: 2;
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 40px;
}

.logo-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-left: 20px;
  margin-top: -10px;
}

.logo-3d {
  font-size: 42px;
  font-weight: 900;
  color: #ffffff;
  text-shadow: 
    0 0 8px #74b9ff,
    0 0 16px #0984e3,
    2px 2px 4px rgba(0, 0, 0, 0.8);
  letter-spacing: 12px;
  transform: perspective(600px) rotateX(8deg) rotateY(-5deg);
  background: linear-gradient(135deg, #ffffff 0%, #74b9ff 50%, #0984e3 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: logoGlow 3s ease-in-out infinite;
}

.slogan-cn {
  font-size: 28px;
  font-weight: 700;
  color: #e0f2ff;
  text-shadow: 
    0 0 8px #74b9ff,
    0 0 16px #0984e3,
    2px 2px 4px rgba(0, 0, 0, 0.6);
  letter-spacing: 6px;
  margin-left: 20px;
  position: relative;
}

.slogan-cn::before {
  content: '';
  position: absolute;
  left: -15px;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 24px;
  background: linear-gradient(180deg, #74b9ff, #0984e3);
  box-shadow: 0 0 10px #74b9ff;
}

.slogan-en {
  font-size: 16px;
  font-weight: 500;
  color: #a8d4ff;
  text-shadow: 
    0 0 6px #74b9ff,
    0 0 12px #0984e3;
  font-style: italic;
  letter-spacing: 3px;
  margin-left: 25px;
  background: linear-gradient(90deg, #a8d4ff, #74b9ff, #a8d4ff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: textShimmer 4s linear infinite;
}

@keyframes logoGlow {
  0%, 100% {
    filter: brightness(1);
  }
  50% {
    filter: brightness(1.2);
  }
}

@keyframes textShimmer {
  0% {
    background-position: -200% center;
  }
  100% {
    background-position: 200% center;
  }
}

.touch-scene {
  position: relative;
  width: 200px;
  height: 150px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.brain-left-text {
  position: absolute;
  left: -90px;
  font-size: 32px;
  font-weight: 700;
  color: #ffffff;
  text-shadow: 
    0 0 10px #74b9ff,
    0 0 20px #0984e3,
    2px 2px 4px rgba(0, 0, 0, 0.6);
  letter-spacing: 4px;
  animation: textFloat 2s ease-in-out infinite;
}

.brain-right-text {
  position: absolute;
  right: -90px;
  top: 30px;
  font-size: 32px;
  font-weight: 700;
  color: #ffffff;
  text-shadow: 
    0 0 10px #74b9ff,
    0 0 20px #0984e3,
    2px 2px 4px rgba(0, 0, 0, 0.6);
  letter-spacing: 4px;
  animation: textFloat 2s ease-in-out infinite 1s;
}

@keyframes textFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}

.machine-brain {
  position: relative;
  width: 120px;
  height: 120px;
}

.brain-core {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  background: radial-gradient(circle, #74b9ff 0%, #0984e3 50%, #0a0e27 100%);
  border-radius: 50%;
  box-shadow: 
    0 0 30px #74b9ff,
    0 0 60px #0984e3,
    inset 0 0 20px rgba(116, 185, 255, 0.5);
  animation: brainPulse 2s ease-in-out infinite;
}

.brain-inner {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 40px;
  height: 40px;
  background: radial-gradient(circle, #ffffff 0%, #74b9ff 100%);
  border-radius: 50%;
  box-shadow: 0 0 20px #ffffff;
  animation: innerPulse 1.5s ease-in-out infinite;
}

.brain-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  border: 2px solid #74b9ff;
  animation: pulseRing 2s ease-out infinite;
}

.brain-circuit {
  position: absolute;
  background: linear-gradient(90deg, #74b9ff, #0984e3);
  box-shadow: 0 0 10px #74b9ff;
}

.circuit-1 {
  width: 60px;
  height: 3px;
  top: 20px;
  left: 30px;
  transform: rotate(0deg);
  animation: circuitFlow 3s linear infinite;
}

.circuit-2 {
  width: 60px;
  height: 3px;
  top: 50px;
  left: 30px;
  transform: rotate(45deg);
  animation: circuitFlow 3s linear infinite 0.5s;
}

.circuit-3 {
  width: 60px;
  height: 3px;
  top: 50px;
  left: 30px;
  transform: rotate(-45deg);
  animation: circuitFlow 3s linear infinite 1s;
}

.circuit-4 {
  width: 60px;
  height: 3px;
  top: 80px;
  left: 30px;
  transform: rotate(0deg);
  animation: circuitFlow 3s linear infinite 1.5s;
}

.brain-node {
  position: absolute;
  width: 8px;
  height: 8px;
  background: #ffffff;
  border-radius: 50%;
  box-shadow: 0 0 10px #ffffff, 0 0 20px #74b9ff;
  animation: nodeBlink 2s ease-in-out infinite;
}

.node-1 {
  top: 15px;
  left: 25px;
  animation-delay: 0s;
}

.node-2 {
  top: 15px;
  right: 25px;
  animation-delay: 0.3s;
}

.node-3 {
  bottom: 15px;
  left: 25px;
  animation-delay: 0.6s;
}

.node-4 {
  bottom: 15px;
  right: 25px;
  animation-delay: 0.9s;
}

.brain-data-stream {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100px;
  height: 100px;
  border: 2px solid transparent;
  border-top-color: #74b9ff;
  border-radius: 50%;
  animation: dataSpin 4s linear infinite;
}

.ai-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 150px;
  height: 150px;
  background: radial-gradient(circle, rgba(116, 185, 255, 0.2) 0%, transparent 70%);
  border-radius: 50%;
  animation: glowPulse 3s ease-in-out infinite;
}

@keyframes brainPulse {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    transform: translate(-50%, -50%) scale(1.05);
  }
}

@keyframes innerPulse {
  0%, 100% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 0.8;
    transform: translate(-50%, -50%) scale(1.2);
  }
}

@keyframes pulseRing {
  0% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -50%) scale(2);
    opacity: 0;
  }
}

@keyframes circuitFlow {
  0% {
    opacity: 0.3;
  }
  50% {
    opacity: 1;
  }
  100% {
    opacity: 0.3;
  }
}

@keyframes nodeBlink {
  0%, 100% {
    opacity: 1;
    box-shadow: 0 0 10px #ffffff, 0 0 20px #74b9ff;
  }
  50% {
    opacity: 0.5;
    box-shadow: 0 0 5px #ffffff, 0 0 10px #74b9ff;
  }
}

@keyframes dataSpin {
  0% {
    transform: translate(-50%, -50%) rotate(0deg);
  }
  100% {
    transform: translate(-50%, -50%) rotate(360deg);
  }
}

@keyframes glowPulse {
  0%, 100% {
    opacity: 0.5;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 0.8;
    transform: translate(-50%, -50%) scale(1.2);
  }
}

.signature-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end;
}

.signature {
  font-size: 36px;
  font-family: 'Brush Script MT', cursive;
  color: #ffffff;
  text-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

.endorsement {
  font-size: 14px;
  color: #a8d4ff;
  text-align: right;
}

.network-lines {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  opacity: 0.3;
  background-image: 
    linear-gradient(90deg, rgba(116, 185, 255, 0.1) 1px, transparent 1px),
    linear-gradient(rgba(116, 185, 255, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: networkMove 20s linear infinite;
}

@keyframes networkMove {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(50px, 50px);
  }
}

.stars {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  background-image: 
    radial-gradient(2px 2px at 20px 30px, #ffffff, transparent),
    radial-gradient(2px 2px at 40px 70px, #ffffff, transparent),
    radial-gradient(1px 1px at 90px 40px, #ffffff, transparent),
    radial-gradient(2px 2px at 130px 80px, #ffffff, transparent),
    radial-gradient(1px 1px at 160px 120px, #ffffff, transparent),
    radial-gradient(2px 2px at 200px 50px, #ffffff, transparent),
    radial-gradient(1px 1px at 250px 90px, #ffffff, transparent),
    radial-gradient(2px 2px at 300px 30px, #ffffff, transparent),
    radial-gradient(1px 1px at 350px 70px, #ffffff, transparent),
    radial-gradient(2px 2px at 400px 110px, #ffffff, transparent),
    radial-gradient(1px 1px at 450px 40px, #ffffff, transparent),
    radial-gradient(2px 2px at 500px 80px, #ffffff, transparent),
    radial-gradient(1px 1px at 550px 120px, #ffffff, transparent),
    radial-gradient(2px 2px at 600px 60px, #ffffff, transparent),
    radial-gradient(1px 1px at 650px 100px, #ffffff, transparent);
  background-size: 700px 150px;
  animation: twinkle 3s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% {
    opacity: 0.8;
  }
  50% {
    opacity: 0.4;
  }
}

/* 搜索栏区域 */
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

/* 行业标签和岗位卡片区域 */
.industry-jobs-section {
  padding: 30px 20px;
  background-color: #fff;
}

.industry-tabs-container {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 30px;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.scroll-btn {
  flex-shrink: 0;
  width: 30px;
  height: 30px;
  border: none;
  background-color: transparent;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  outline: none;
}

.scroll-icon {
  width: 12px;
  height: 12px;
  object-fit: contain;
}

.scroll-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.industry-tabs {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  scroll-behavior: smooth;
  scrollbar-width: none;
  -ms-overflow-style: none;
  flex: 1;
}

.industry-tabs::-webkit-scrollbar {
  display: none;
}

.industry-tab {
  flex-shrink: 0;
  width: 100px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
  color: #333;
  transition: all 0.3s;
}

.industry-tab.active {
  color: #1976d2;
  border-bottom: 2px solid #1976d2;
}

.jobs-container {
  max-width: 1200px;
  margin: 0 auto;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #666;
  font-size: 16px;
}

.no-jobs {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 16px;
}

.jobs-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.job-card {
  background-color: white;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 18px;
  transition: all 0.3s;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.job-card:hover {
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-3px);
  border-color: #1976d2;
}

.job-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 0;
  line-height: 1.4;
}

.job-company {
  font-size: 13px;
  color: #666;
  margin-bottom: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.job-company::before {
  content: '🏢';
  font-size: 12px;
}

.job-salary {
  font-size: 15px;
  font-weight: 700;
  color: #ff6b6b;
  margin-bottom: 0;
}

.job-location {
  font-size: 13px;
  color: #666;
  margin-bottom: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.job-location::before {
  content: '📍';
  font-size: 12px;
}

.job-requirements {
  font-size: 12px;
  color: #888;
  margin-bottom: 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  background-color: #f8f9fa;
  padding: 8px 10px;
  border-radius: 4px;
}

.ai-chat-float-button {
  position: fixed;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  cursor: move;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: box-shadow 0.3s ease, transform 0.2s ease;
  user-select: none;
}

.ai-chat-float-button:hover {
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);
  transform: scale(1.05);
}

.ai-chat-float-button:active {
  transform: scale(0.95);
}

.ai-chat-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  pointer-events: none;
}
</style>
