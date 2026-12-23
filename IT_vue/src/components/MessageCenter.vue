<template>
  <div class="message-center-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="message-container">
      <div class="message-header">
        <h2>消息中心</h2>
        <p class="header-desc">查看您的所有消息通知</p>
      </div>

      <div class="message-tabs">
        <div class="tab-item" :class="{ active: activeTab === 'all' }" @click="switchTab('all')">
          全部消息
        </div>
        <div class="tab-item" :class="{ active: activeTab === 'delivery' }" @click="switchTab('delivery')">
          投递通知
        </div>
        <div class="tab-item" :class="{ active: activeTab === 'system' }" @click="switchTab('system')">
          系统通知
        </div>
        <div class="tab-item chat-tab" @click="goToChat">
          💬 聊天消息
        </div>
      </div>

      <div class="message-content">
        <div class="empty-state">
          <div class="empty-icon">📬</div>
          <p>暂无消息</p>
          <p class="empty-hint">投递简历后，企业回复会在这里显示</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'MessageCenter',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()

    const activeMenu = ref('message-center')
    const activeTab = ref('all')

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'my-applications') {
        router.push('/my-deliveries')
      } else if (menuKey === 'my-favorites') {
        router.push('/my-favorites')
      } else if (menuKey === 'message-center') {
        router.push('/message-center')
      } else if (menuKey === 'my-resume') {
        router.push('/my-resume')
      } else if (menuKey === 'profile') {
        router.push('/profile')
      }
    }

    const switchTab = (tab) => {
      activeTab.value = tab
    }

    const goToChat = () => {
      router.push('/chat')
    }

    return {
      activeMenu,
      activeTab,
      switchMenu,
      switchTab,
      goToChat
    }
  }
}
</script>

<style scoped>
.message-center-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.message-container {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
  flex: 1;
}

.message-header {
  margin-bottom: 30px;
}

.message-header h2 {
  margin: 0 0 10px 0;
  font-size: 28px;
  color: #333;
  font-weight: bold;
}

.header-desc {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.message-tabs {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  border-bottom: 2px solid #e0e0e0;
  padding-bottom: 10px;
}

.tab-item {
  padding: 10px 20px;
  cursor: pointer;
  font-size: 16px;
  color: #666;
  position: relative;
  transition: color 0.3s;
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
  bottom: -12px;
  left: 0;
  right: 0;
  height: 2px;
  background-color: #1976d2;
}

.message-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  padding: 20px;
  min-height: 400px;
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

.message-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.message-card {
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 4px solid transparent;
}

.message-card:hover {
  background-color: #f0f0f0;
  transform: translateX(5px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-card.unread {
  background-color: #e3f2fd;
  border-left-color: #1976d2;
}

.message-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 12px;
}

.message-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.icon-delivery {
  background-color: #e3f2fd;
}

.icon-system {
  background-color: #fff3e0;
}

.icon-default {
  background-color: #f3e5f5;
}

.message-info {
  flex: 1;
}

.message-title {
  font-size: 16px;
  color: #333;
  font-weight: 600;
  margin-bottom: 5px;
}

.message-time {
  font-size: 13px;
  color: #999;
}

.unread-dot {
  width: 10px;
  height: 10px;
  background-color: #f44336;
  border-radius: 50%;
  flex-shrink: 0;
}

.message-body {
  padding-left: 55px;
  margin-bottom: 10px;
}

.message-body p {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.message-footer {
  padding-left: 55px;
}

.related-job {
  font-size: 13px;
  color: #1976d2;
  font-weight: 500;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 60px;
  margin-bottom: 20px;
}

.empty-state p {
  margin: 5px 0;
  color: #666;
  font-size: 16px;
}

.empty-hint {
  font-size: 14px;
  color: #999;
}
</style>
