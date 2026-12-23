<template>
  <view class="settings-container">
    <view class="settings-group">
      <view class="group-title">账号设置</view>
      
      <view class="setting-item" @click="navigateToEditProfile">
        <view class="item-left">
          <text class="item-icon">👤</text>
          <text class="item-text">个人资料</text>
        </view>
        <text class="item-arrow">›</text>
      </view>
      
      <view class="setting-item" @click="changePassword">
        <view class="item-left">
          <text class="item-icon">🔒</text>
          <text class="item-text">修改密码</text>
        </view>
        <text class="item-arrow">›</text>
      </view>
      
      <view class="setting-item" @click="managePhone">
        <view class="item-left">
          <text class="item-icon">📱</text>
          <text class="item-text">手机绑定</text>
        </view>
        <text class="item-arrow">›</text>
      </view>
    </view>

    <view class="settings-group">
      <view class="group-title">通知设置</view>
      
      <view class="setting-item">
        <view class="item-left">
          <text class="item-icon">🔔</text>
          <text class="item-text">消息通知</text>
        </view>
        <switch 
          :checked="settings.messageNotification" 
          @change="onMessageNotificationChange"
          color="#2c7be5"
        />
      </view>
      
      <view class="setting-item">
        <view class="item-left">
          <text class="item-icon">📧</text>
          <text class="item-text">邮件通知</text>
        </view>
        <switch 
          :checked="settings.emailNotification" 
          @change="onEmailNotificationChange"
          color="#2c7be5"
        />
      </view>
    </view>

    <view class="settings-group">
      <view class="group-title">其他设置</view>
      
      <view class="setting-item" @click="clearCache">
        <view class="item-left">
          <text class="item-icon">🧹</text>
          <text class="item-text">清除缓存</text>
        </view>
        <text class="cache-size">{{ cacheSize }}</text>
      </view>
      
      <view class="setting-item" @click="checkUpdate">
        <view class="item-left">
          <text class="item-icon">🔄</text>
          <text class="item-text">检查更新</text>
        </view>
        <text class="version-text">v1.0.0</text>
      </view>
      
      <view class="setting-item" @click="aboutUs">
        <view class="item-left">
          <text class="item-icon">ℹ️</text>
          <text class="item-text">关于我们</text>
        </view>
        <text class="item-arrow">›</text>
      </view>
      
      <view class="setting-item" @click="contactUs">
        <view class="item-left">
          <text class="item-icon">📞</text>
          <text class="item-text">联系客服</text>
        </view>
        <text class="item-arrow">›</text>
      </view>
    </view>

    <view class="logout-section">
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const settings = ref({
  messageNotification: true,
  emailNotification: false
})

const cacheSize = ref('0 MB')

const navigateToEditProfile = () => {
  uni.navigateTo({
    url: '/pages/edit-profile/edit-profile'
  })
}

const changePassword = () => {
  uni.navigateTo({
    url: '/pages/change-password/change-password'
  })
}

const managePhone = () => {
  uni.navigateTo({
    url: '/pages/bind-phone/bind-phone'
  })
}

const onMessageNotificationChange = (e) => {
  settings.value.messageNotification = e.detail.value
  saveSettings()
}

const onEmailNotificationChange = (e) => {
  settings.value.emailNotification = e.detail.value
  saveSettings()
}

const saveSettings = () => {
  uni.setStorageSync('userSettings', settings.value)
}

const clearCache = () => {
  uni.showModal({
    title: '确认清除',
    content: '确定要清除缓存吗？',
    success: (res) => {
      if (res.confirm) {
        uni.showLoading({
          title: '清除中...'
        })
        
        setTimeout(() => {
          uni.hideLoading()
          cacheSize.value = '0 MB'
          uni.showToast({
            title: '清除成功',
            icon: 'success'
          })
        }, 1000)
      }
    }
  })
}

const checkUpdate = () => {
  uni.showLoading({
    title: '检查中...'
  })
  
  setTimeout(() => {
    uni.hideLoading()
    uni.showToast({
      title: '已是最新版本',
      icon: 'success'
    })
  }, 1500)
}

const aboutUs = () => {
  uni.showModal({
    title: '关于我们',
    content: '灵犀智聘 - 专业的人才招聘平台\n\n致力于为企业和求职者提供高效、精准的招聘服务',
    showCancel: false
  })
}

const contactUs = () => {
  uni.showModal({
    title: '联系客服',
    content: '客服电话：0471-4567\n客服邮箱：company@lingxizhipin.com',
    showCancel: false
  })
}

const handleLogout = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        uni.removeStorageSync('token')
        uni.removeStorageSync('userInfo')
        uni.showToast({
          title: '已退出登录',
          icon: 'success'
        })
        
        setTimeout(() => {
          uni.switchTab({
            url: '/pages/index/index'
          })
        }, 1500)
      }
    }
  })
}

const loadSettings = () => {
  const savedSettings = uni.getStorageSync('userSettings')
  if (savedSettings) {
    settings.value = savedSettings
  }
}

const calculateCacheSize = () => {
  const storageInfo = uni.getStorageInfoSync()
  const sizeInMB = (storageInfo.currentSize / 1024).toFixed(2)
  cacheSize.value = `${sizeInMB} MB`
}

onMounted(() => {
  loadSettings()
  calculateCacheSize()
})
</script>

<style scoped>
.settings-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20rpx;
}

.settings-group {
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
}

.group-title {
  padding: 25rpx 30rpx;
  font-size: 26rpx;
  color: #999;
  background: #fafafa;
  border-bottom: 1rpx solid #f0f0f0;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.setting-item:last-child {
  border-bottom: none;
}

.item-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.item-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}

.item-text {
  font-size: 30rpx;
  color: #333;
}

.item-arrow {
  font-size: 36rpx;
  color: #ccc;
  font-weight: 300;
}

.cache-size {
  font-size: 26rpx;
  color: #999;
}

.version-text {
  font-size: 26rpx;
  color: #999;
}

.logout-section {
  padding: 30rpx;
}

.logout-btn {
  width: 100%;
  background-color: #fff;
  color: #ff6b6b;
  border: 2rpx solid #ff6b6b;
  border-radius: 20rpx;
  padding: 15rpx 0;
  font-size: 30rpx;
}
</style>
