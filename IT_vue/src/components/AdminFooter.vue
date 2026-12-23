<template>
  <footer class="admin-footer">
    <div class="footer-content">
      <div class="footer-simple">
        <p>&copy; 2025 灵犀智聘 版权所有 | 京ICP备12345678号 | 地址：内蒙古自治区呼和浩特市</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
// 管理员页脚组件逻辑
</script>

<style scoped>
.admin-footer {
  background-color: #e8e8e8;
  color: #333333;
  padding: 20px 0;
  margin-top: auto;
  flex-shrink: 0;
}

.footer-content {
  display: flex;
  justify-content: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-simple {
  text-align: center;
  font-size: 0.9rem;
  color: #9ca3af;
}

.footer-simple p {
  margin: 0;
  line-height: 1.4;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .footer-simple {
    font-size: 0.8rem;
  }
}
</style>