<template>
  <footer class="site-footer">
    <div class="footer-content">
      <div class="footer-section">
        <h3>关于我们</h3>
        <p>灵犀智聘 - 专业的人才招聘平台</p>
        <p>致力于为企业和求职者提供高效、精准的招聘服务</p>
      </div>
      
      <div class="footer-section">
        <h3>联系方式</h3>
        <p>电话：0471-4567</p>
        <p>邮箱：company@lingxizhipin.com</p>
        <p>地址：内蒙古自治区呼和浩特市</p>
      </div>
      
      <div class="footer-section">
        <h3>快速链接</h3>
        <ul>
          <li><a href="http://localhost:5173/user">首页</a></li>
          <li><a href="/jobs">职位搜索</a></li>
          <li><a href="/about">关于我们</a></li>
          <li><a href="/contact">联系我们</a></li>
        </ul>
      </div>
      
      <div class="footer-section">
        <h3>关注我们</h3>
        <div class="social-links">
          <div class="social-item">
            <a href="#" class="social-link" @mouseenter="activeSocial = 'wechat'" @mouseleave="activeSocial = ''">微信</a>
            <img v-show="activeSocial === 'wechat'" src="/wx.png" alt="微信" class="social-img">
          </div>
          <div class="social-item">
            <a href="#" class="social-link" @mouseenter="activeSocial = 'weibo'" @mouseleave="activeSocial = ''">微博</a>
            <img v-show="activeSocial === 'weibo'" src="/wb.jpg" alt="微博" class="social-img">
          </div>
          <div class="social-item">
            <a href="#" class="social-link" @mouseenter="activeSocial = 'qq'" @mouseleave="activeSocial = ''">Q Q</a>
            <img v-show="activeSocial === 'qq'" src="/qq.png" alt="QQ" class="social-img">
          </div>
        </div>
      </div>
    </div>
    
    <div class="footer-bottom">
      <div class="copyright">
        <p>&copy; 2025 灵犀智聘 版权所有 | 京ICP备12345678号</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ref } from 'vue'

const activeSocial = ref('')
</script>

<style scoped>
.site-footer {
  background-color: #eeeeee;
  color: #000000;
  padding: 20px 0 0;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  padding: 0 10px 0 65px;
}

.footer-section h3 {
  color: #000000;
  margin-bottom: 15px;
  font-size: 1.2rem;
  font-weight: 600;
}

.footer-section p {
  margin: 8px 0;
  line-height: 1.6;
  color: #000000;
}

.footer-section ul {
  list-style: none;
  padding: 0;
}

.footer-section ul li {
  margin: 8px 0;
}

.footer-section ul li a {
  color: #000000;
  text-decoration: none;
  transition: color 0.3s ease;
}

.footer-section ul li a:hover {
  color: #1976d2;
}

.social-links {
  display: flex;
  gap: 15px;
}

.social-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.social-link {
  color: #000000;
  text-decoration: none;
  padding: 8px 12px;
  border: 1px solid #000000;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.social-link:hover {
  color: #1976d2;
  border-color: #1976d2;
  background-color: rgba(25, 118, 210, 0.1);
}

.social-img {
  width: 80px;
  height: 80px;
  margin-top: 8px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.footer-bottom {
  background-color: #e0e0e0;
  border-top: 1px solid #000000;
  margin-top: 20px;
  padding: 15px 0;
}

.copyright {
  text-align: center;
  color: #000000;
  font-size: 0.9rem;
}

.copyright p {
  margin: 0;
}

@media (max-width: 768px) {
  .footer-content {
    grid-template-columns: 1fr;
    gap: 20px;
    text-align: center;
  }
  
  .social-links {
    justify-content: center;
  }
}
</style>