<template>
  <div class="about-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="hero-section">
      <div class="hero-content">
        <div class="logo-text">灵犀智聘</div>
        <div class="slogan">SparkHire - 心有灵犀一点通</div>
        <h1>关于我们</h1>
        <p>找工作，上灵犀</p>
      </div>
      <div class="network-lines"></div>
      <div class="stars"></div>
    </div>

    <div class="content-section">
      <div class="container">
        <div class="section about-intro">
          <h2>公司简介</h2>
          <p>
            灵犀智聘是一家专注于顶尖专业人才招聘平台，致力于为企业和求职者搭建高效、精准的人才匹配桥梁。
            我们深知人才对于企业发展的重要性，也理解求职者对理想工作的渴望。
          </p>
          <p>
            凭借先进的智能匹配算法和专业的服务团队，我们已成功帮助数万家企业找到合适的人才，
            同时为数十万求职者提供了优质的职业发展机会。
          </p>
        </div>

        <div class="section features">
          <h2>我们的优势</h2>
          <div class="features-grid">
            <div class="feature-card">
              <div class="feature-icon">🎯</div>
              <h3>智能匹配</h3>
              <p>基于多维度数据分析，精准匹配人才与岗位需求</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">⚡</div>
              <h3>高效便捷</h3>
              <p>简化招聘流程，快速响应需求，提升招聘效率</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">🔒</div>
              <h3>安全可靠</h3>
              <p>严格的企业认证和信息审核机制，保障信息安全</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">💼</div>
              <h3>专业服务</h3>
              <p>资深招聘顾问团队，提供一对一专业服务</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">📊</div>
              <h3>数据驱动</h3>
              <p>基于大数据分析，提供精准的人才推荐和市场洞察</p>
            </div>
            <div class="feature-card">
              <div class="feature-icon">🚀</div>
              <h3>快速响应</h3>
              <p>7x24小时在线支持，及时解决用户问题</p>
            </div>
          </div>
        </div>

        <div class="section stats">
          <h2>平台数据</h2>
          <div class="stats-cards">
            <div class="stat-card">
              <div class="stat-icon">
                <img src="/gangweishuliang.png" alt="岗位数量" class="stat-icon-img">
              </div>
              <div class="stat-info">
                <h3>岗位数量</h3>
                <p class="stat-number">{{ stats.jobCount || 0 }}</p>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon">
                <img src="/qiyeshuliang.png" alt="企业数量" class="stat-icon-img">
              </div>
              <div class="stat-info">
                <h3>企业数量</h3>
                <p class="stat-number">{{ stats.companyCount || 0 }}</p>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon">
                <img src="/yonghushuliang.png" alt="用户数量" class="stat-icon-img">
              </div>
              <div class="stat-info">
                <h3>用户数量</h3>
                <p class="stat-number">{{ stats.userCount || 0 }}</p>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon">
                <img src="/mianshizhuanhualv.png" alt="面试转化率" class="stat-icon-img">
              </div>
              <div class="stat-info">
                <h3>面试转化率</h3>
                <p class="stat-number">{{ (stats.interviewConversionRate || 0).toFixed(2) }}%</p>
              </div>
            </div>
          </div>
        </div>

        <div class="section contact">
          <h2>联系我们</h2>
          <div class="contact-info">
            <div class="contact-item">
              <span class="contact-icon">📧</span>
              <span>邮箱：company@lingxizhipin.com</span>
            </div>
            <div class="contact-item">
              <span class="contact-icon">📞</span>
              <span>电话：0471-4567</span>
            </div>
            <div class="contact-item">
              <span class="contact-icon">📍</span>
              <span>地址：内蒙古自治区呼和浩特市</span>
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
import Footer from './Footer.vue'

export default {
  name: 'AboutPage',
  components: {
    TopNavbar,
    Footer
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('about')
    const stats = ref({
      jobCount: 0,
      companyCount: 0,
      userCount: 0,
      interviewConversionRate: 0
    })

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'jobs') {
        router.push('/jobs')
      } else if (menuKey === 'profile') {
        router.push('/profile')
      } else if (menuKey === 'about') {
        router.push('/about')
      }
    }

    const fetchStats = async () => {
      try {
        const response = await fetch('/api/public/statistics')
        const data = await response.json()
        if (data.code === 200) {
          stats.value = {
            jobCount: data.data.jobCount || 0,
            companyCount: data.data.companyCount || 0,
            userCount: data.data.userCount || 0,
            interviewConversionRate: data.data.interviewConversionRate || 0
          }
        }
      } catch (error) {
        console.error('获取统计数据失败:', error)
      }
    }

    onMounted(() => {
      fetchStats()
    })

    return {
      activeMenu,
      switchMenu,
      stats
    }
  }
}
</script>

<style scoped>
.about-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.hero-section {
  position: relative;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1f3a 50%, #0d1b2a 100%);
  padding: 0;
  height: 220px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hero-content {
  position: relative;
  z-index: 10;
  text-align: center;
  color: white;
}

.logo-text {
  font-size: 36px;
  font-weight: 700;
  color: #667eea;
  text-shadow: 0 0 20px rgba(102, 126, 234, 0.6);
  margin-bottom: 6px;
  letter-spacing: 6px;
}

.slogan {
  font-size: 14px;
  color: #718096;
  margin-bottom: 20px;
  font-style: italic;
}

.hero-content h1 {
  font-size: 36px;
  margin: 0 0 16px;
  font-weight: 600;
  color: #e2e8f0;
  text-shadow: 0 0 15px rgba(226, 232, 240, 0.3);
}

.hero-content p {
  font-size: 20px;
  margin: 0;
  opacity: 0.9;
  color: #667eea;
  font-weight: 500;
}

.network-lines {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    linear-gradient(rgba(102, 126, 234, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(102, 126, 234, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  opacity: 0.5;
}

.stars {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(2px 2px at 20px 30px, #fff, transparent),
    radial-gradient(2px 2px at 40px 70px, rgba(255,255,255,0.8), transparent),
    radial-gradient(1px 1px at 90px 40px, #fff, transparent),
    radial-gradient(2px 2px at 160px 120px, rgba(255,255,255,0.9), transparent),
    radial-gradient(1px 1px at 230px 80px, #fff, transparent),
    radial-gradient(2px 2px at 300px 150px, rgba(255,255,255,0.7), transparent),
    radial-gradient(1px 1px at 380px 60px, #fff, transparent),
    radial-gradient(2px 2px at 450px 100px, rgba(255,255,255,0.8), transparent),
    radial-gradient(1px 1px at 520px 140px, #fff, transparent),
    radial-gradient(2px 2px at 600px 50px, rgba(255,255,255,0.6), transparent);
  background-repeat: repeat;
  background-size: 650px 200px;
  animation: twinkle 3s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 0.8; }
}

.content-section {
  padding: 40px 20px;
}

.container {
  max-width: 1000px;
  margin: 0 auto;
}

.section {
  background: white;
  border-radius: 16px;
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 2px 16px rgba(0, 0, 0, 0.06);
}

.section h2 {
  font-size: 24px;
  color: #1a1a1a;
  margin: 0 0 20px;
  font-weight: 600;
  padding-bottom: 12px;
  border-bottom: 2px solid #e0e0e0;
}

.about-intro p {
  font-size: 15px;
  color: #555;
  line-height: 1.8;
  margin: 0 0 16px;
}

.about-intro p:last-child {
  margin-bottom: 0;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
}

.feature-card {
  padding: 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  text-align: center;
  transition: all 0.3s;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  font-size: 40px;
  margin-bottom: 12px;
}

.feature-card h3 {
  font-size: 16px;
  color: #1a1a1a;
  margin: 0 0 8px;
  font-weight: 600;
}

.feature-card p {
  font-size: 13px;
  color: #666;
  margin: 0;
  line-height: 1.6;
}

.stats-cards {
  display: flex;
  flex-wrap: nowrap;
  gap: 16px;
}

.stat-card {
  flex: 1;
  min-width: 0;
  background: white;
  border-radius: 8px;
  padding: 20px 14px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e3f2fd;
}

.stat-icon-img {
  width: 30px;
  height: 30px;
  object-fit: contain;
}

.stat-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.stat-card .stat-info h3 {
  margin: 0;
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.stat-card .stat-number {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  color: #555;
}

.contact-icon {
  font-size: 20px;
}

@media (max-width: 768px) {
  .hero-content h1 {
    font-size: 32px;
  }
  
  .section {
    padding: 20px;
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .stat-number {
    font-size: 28px;
  }
}
</style>