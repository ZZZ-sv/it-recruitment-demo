<template>
  <div class="contact-page">
    <TopNavbar :activeMenu="'contact'" @switchMenu="switchMenu" />
    
    <div class="hero-section">
      <div class="network-lines"></div>
      <div class="stars"></div>
      <div class="hero-content">
        <div class="logo-text">灵犀智聘</div>
        <div class="slogan">SparkHire - 心有灵犀一点通</div>
        <h1>联系我们</h1>
        <p>期待您的来信</p>
      </div>
    </div>

    <div class="content-section">
      <div class="container">
        <div class="section contact-info-section">
          <h2>联系方式</h2>
          <div class="contact-grid">
            <div class="contact-card">
              <div class="contact-icon">📧</div>
              <div class="contact-detail">
                <h3>邮箱地址</h3>
                <p>company@lingxizhipin.com</p>
                <p>hr@lingxizhipin.com</p>
              </div>
            </div>
            <div class="contact-card">
              <div class="contact-icon">📞</div>
              <div class="contact-detail">
                <h3>联系电话</h3>
                <p>0471-1234567</p>
                <p>0471-7654321</p>
              </div>
            </div>
            <div class="contact-card">
              <div class="contact-icon">📍</div>
              <div class="contact-detail">
                <h3>公司地址</h3>
                <p>内蒙古自治区呼和浩特市</p>
                <p>新城区科技园区88号</p>
              </div>
            </div>
            <div class="contact-card">
              <div class="contact-icon">⏰</div>
              <div class="contact-detail">
                <h3>工作时间</h3>
                <p>周一至周五 9:00-18:00</p>
                <p>周六至周日 10:00-16:00</p>
              </div>
            </div>
            <div class="contact-card">
              <div class="contact-icon">💬</div>
              <div class="contact-detail">
                <h3>微信公众号</h3>
                <p>灵犀智聘招聘平台</p>
                <p>扫描二维码关注</p>
              </div>
            </div>
            <div class="contact-card">
              <div class="contact-icon">💻</div>
              <div class="contact-detail">
                <h3>客服QQ</h3>
                <p>2320428173</p>
                <p>在线客服咨询</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'
import Footer from './Footer.vue'

export default {
  name: 'ContactPage',
  components: {
    TopNavbar,
    Footer
  },
  setup() {
    const router = useRouter()

    const switchMenu = (menuKey) => {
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

    return {
      switchMenu
    }
  }
}
</script>

<style scoped>
.contact-page {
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

.contact-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
}

.contact-card {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
}

.contact-icon {
  font-size: 32px;
}

.contact-detail h3 {
  margin: 0 0 8px;
  font-size: 15px;
  color: #333;
  font-weight: 600;
}

.contact-detail p {
  margin: 4px 0;
  font-size: 13px;
  color: #666;
}
</style>