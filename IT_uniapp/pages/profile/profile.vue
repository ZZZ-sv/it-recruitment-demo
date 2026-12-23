<template>
  <view class="profile-container">
    <announcement-bar />
    
    <!-- 个人信息头部 -->
    <view class="profile-header">
      <view class="avatar-section">
        <view class="avatar" @click="handleAvatarUpload">
          <image :src="userInfo.avatar || '/static/yhtouxiang.png'" class="avatar-image" mode="aspectFill"></image>
        </view>
        <view class="user-info">
          <view class="user-name">{{ userInfo.realName || '未登录' }}</view>
          <view class="user-email">{{ userInfo.email || '' }}</view>
        </view>
      </view>
      <view class="edit-btn" @click="navigateToEdit">
        <text>编辑资料</text>
      </view>
    </view>

    <!-- 统计信息 -->
    <view class="stats-section">
      <view class="stat-item">
        <view class="stat-number">{{ stats.applications || 0 }}</view>
        <view class="stat-label">投递记录</view>
      </view>
      <view class="stat-item">
        <view class="stat-number">{{ stats.interviews || 0 }}</view>
        <view class="stat-label">面试邀请</view>
      </view>
      <view class="stat-item">
        <view class="stat-number">{{ stats.offers || 0 }}</view>
        <view class="stat-label">已获offer</view>
      </view>
      <view class="stat-item">
        <view class="stat-number">{{ stats.favorites || 0 }}</view>
        <view class="stat-label">收藏职位</view>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="menu-group">
        <view class="menu-item" @click="navigateToJobManagement">
          <text class="menu-icon">💼</text>
          <text class="menu-text">求职管理</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="navigateToResumeManagement">
          <text class="menu-icon">📋</text>
          <text class="menu-text">简历管理</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="navigateToFavorites">
          <text class="menu-icon">⭐</text>
          <text class="menu-text">我的收藏</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>
      
      <view class="menu-group">
        <view class="menu-item" @click="navigateToFeedback">
          <text class="menu-icon">📝</text>
          <text class="menu-text">意见反馈</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="contactUs">
          <text class="menu-icon">📞</text>
          <text class="menu-text">联系客服</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="aboutUs">
          <text class="menu-icon">ℹ️</text>
          <text class="menu-text">关于我们</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="navigateToSettings">
          <text class="menu-icon">⚙️</text>
          <text class="menu-text">设置</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 退出登录按钮 -->
    <view class="logout-section">
      <button class="logout-btn" @click="handleLogout">退出登录</button>
    </view>


  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const userInfo = ref({})
const stats = ref({
  applications: 0,
  interviews: 0,
  offers: 0,
  favorites: 0
})

const navigateToEdit = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }
  
  uni.navigateTo({
    url: '/pages/edit-profile/edit-profile'
  })
}

const navigateToJobManagement = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }
  
  uni.navigateTo({
    url: '/pages/job-management/job-management'
  })
}

const navigateToResumeManagement = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }
  
  uni.navigateTo({
    url: '/pages/resume-management/resume-management'
  })
}

const navigateToFavorites = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }
  
  uni.navigateTo({
    url: '/pages/favorites/favorites'
  })
}

const navigateToFeedback = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }
  
  uni.navigateTo({
    url: '/pages/feedback/feedback'
  })
}

const navigateToSettings = () => {
  uni.navigateTo({
    url: '/pages/settings/settings'
  })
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

const fetchUserInfo = async () => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      userInfo.value = {}
      return
    }

    const response = await uni.request({
      url: 'http://localhost:8080/api/user/profile',
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      const avatarUrl = data.data.avatar ? 
        (data.data.avatar.startsWith('http') ? data.data.avatar : `http://localhost:8080${data.data.avatar}`) : 
        ''
      
      userInfo.value = {
        ...data.data,
        avatar: avatarUrl
      }
    }
  } catch (error) {
  }
}

const fetchUserStats = async () => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      stats.value = {
        applications: 0,
        interviews: 0,
        offers: 0,
        favorites: 0
      }
      return
    }

    const [deliveryResponse, collectResponse] = await Promise.all([
      uni.request({
        url: 'http://localhost:8080/api/delivery/my-deliveries',
        method: 'GET',
        header: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        }
      }),
      uni.request({
        url: 'http://localhost:8080/api/job-collect/list',
        method: 'GET',
        header: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        }
      })
    ])

    const deliveryData = deliveryResponse.data
    const collectData = collectResponse.data

    let applications = 0
    let interviews = 0
    let offers = 0
    let favorites = 0

    if (deliveryData.code === 200 && deliveryData.data) {
      applications = deliveryData.data.length || 0
      interviews = deliveryData.data.filter(item => item.status === 3).length || 0
      offers = deliveryData.data.filter(item => item.status === 4).length || 0
    }

    if (collectData.code === 200 && collectData.data) {
      favorites = collectData.data.length || 0
    }

    stats.value = {
      applications,
      interviews,
      offers,
      favorites
    }
  } catch (error) {
  }
}

const handleLogout = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        uni.removeStorageSync('token')
        uni.removeStorageSync('userInfo')
        userInfo.value = {}
        stats.value = {
          applications: 0,
          interviews: 0,
          offers: 0,
          favorites: 0
        }
        uni.showToast({
          title: '已退出登录',
          icon: 'success'
        })
        uni.reLaunch({
          url: '/pages/login/login'
        })
      }
    }
  })
}

const handleAvatarUpload = () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }

  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0]
      
      uni.getFileInfo({
        filePath: tempFilePath,
        success: (fileInfo) => {
          const maxSize = 5 * 1024 * 1024
          if (fileInfo.size > maxSize) {
            uni.showToast({
              title: '图片大小不能超过5MB',
              icon: 'none'
            })
            return
          }

          uni.showLoading({
            title: '上传中...'
          })

          uni.uploadFile({
            url: 'http://localhost:8080/api/user/avatar',
            filePath: tempFilePath,
            name: 'file',
            header: {
              'Authorization': `Bearer ${token}`
            },
            success: (uploadRes) => {
              uni.hideLoading()
              const data = JSON.parse(uploadRes.data)
              
              if (data.code === 200 && data.data) {
                const avatarUrl = data.data.startsWith('http') ? data.data : `http://localhost:8080${data.data}`
                userInfo.value.avatar = avatarUrl
                
                // 保存到 localStorage
                uni.setStorageSync('user_avatar', avatarUrl)
                
                uni.showToast({
                  title: '头像上传成功',
                  icon: 'success'
                })
              } else {
                uni.showToast({
                  title: data.message || '头像上传失败',
                  icon: 'none'
                })
              }
            },
            fail: () => {
              uni.hideLoading()
              uni.showToast({
                title: '头像上传失败',
                icon: 'none'
              })
            }
          })
        },
        fail: () => {
          uni.showToast({
            title: '图片信息获取失败',
            icon: 'none'
          })
        }
      })
    },
    fail: () => {
      uni.showToast({
        title: '选择图片失败',
        icon: 'none'
      })
    }
  })
}

onMounted(() => {
  fetchUserInfo()
  fetchUserStats()
  
  uni.$on('refreshProfile', () => {
    fetchUserInfo()
  })
})

onShow(() => {
  fetchUserInfo()
  fetchUserStats()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

/* 个人信息头部 */
.profile-header {
  background-color: #fff;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.avatar-section {
  display: flex;
  align-items: center;
  margin-bottom: 25rpx;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 30rpx;
  overflow: hidden;
  position: relative;
  cursor: pointer;
}

.avatar::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0);
  border-radius: 50%;
  transition: background-color 0.3s;
}

.avatar:active::after {
  background-color: rgba(0, 0, 0, 0.1);
}

.avatar-image {
  width: 100%;
  height: 100%;
}

.user-info {
  flex: 1;
}

.user-name {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 10rpx;
}

.user-email {
  font-size: 28rpx;
  color: #666;
}

.edit-btn {
  background-color: #667eea;
  color: #fff;
  padding: 15rpx 30rpx;
  border-radius: 60rpx;
  font-size: 28rpx;
  text-align: center;
}

/* 统计信息 */
.stats-section {
  display: flex;
  background-color: #fff;
  padding: 30rpx 0;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.stat-number {
  font-size: 40rpx;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 10rpx;
}

.stat-label {
  font-size: 26rpx;
  color: #666;
}

/* 功能菜单 */
.menu-section {
  background-color: #fff;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.1);
}

.menu-group {
  border-bottom: 2rpx solid #f0f0f0;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 40rpx;
  margin-right: 30rpx;
  color: #667eea;
}

.menu-text {
  flex: 1;
  font-size: 30rpx;
  color: #333;
}

.menu-arrow {
  font-size: 36rpx;
  color: #999;
}

/* 退出登录按钮 */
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

/* 底部导航栏 */
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-around;
  align-items: center;
  background-color: #fff;
  padding: 15rpx 0;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.1);
  height: 100rpx;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex: 1;
  color: #666;
}

.nav-item.active {
  color: #667eea;
}

.nav-icon {
  font-size: 44rpx;
  margin-bottom: 5rpx;
}

.nav-text {
  font-size: 24rpx;
}
</style>