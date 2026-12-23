<template>
  <view class="edit-profile-container">
    <view class="form-card">
      <view class="form-header">
        <text class="form-title">编辑个人资料</text>
      </view>
      
      <view class="form-body">
        <view class="form-item">
          <view class="item-label">
            <text class="label-icon">👤</text>
            <text class="label-text">真实姓名</text>
          </view>
          <input class="form-input" v-model="form.realName" placeholder="请输入真实姓名" />
        </view>
        
        <view class="form-item">
          <view class="item-label">
            <text class="label-icon">📱</text>
            <text class="label-text">手机号码</text>
          </view>
          <input class="form-input" v-model="form.phone" placeholder="请输入手机号码" />
        </view>
        
        <view class="form-item">
          <view class="item-label">
            <text class="label-icon">📧</text>
            <text class="label-text">邮箱地址</text>
          </view>
          <input class="form-input" v-model="form.email" placeholder="请输入邮箱" />
        </view>
        
        <view class="form-item">
          <view class="item-label">
            <text class="label-icon">⚧️</text>
            <text class="label-text">性别</text>
          </view>
          <picker mode="selector" :range="genderOptions" :value="genderIndex" @change="onGenderChange">
            <view class="picker-input">
              <text>{{ genderOptions[genderIndex] }}</text>
              <text class="picker-arrow">›</text>
            </view>
          </picker>
        </view>
      </view>
    </view>

    <view class="button-section">
      <button class="save-btn" @click="handleSave">保存修改</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'

const form = ref({
  realName: '',
  phone: '',
  email: '',
  gender: 1
})

const genderOptions = ['男', '女']
const genderIndex = ref(0)

const onGenderChange = (e) => {
  genderIndex.value = e.detail.value
  form.value.gender = parseInt(e.detail.value) + 1
}

const fetchUserInfo = async () => {
  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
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
      form.value = {
        realName: data.data.realName || '',
        phone: data.data.phone || '',
        email: data.data.email || '',
        gender: data.data.gender || 1
      }
      genderIndex.value = (data.data.gender || 1) - 1
    }
  } catch (error) {
    uni.showToast({
      title: '获取用户信息失败',
      icon: 'none'
    })
  }
}

const handleSave = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({
      title: '请先登录',
      icon: 'none'
    })
    return
  }

  if (!form.value.realName || !form.value.realName.trim()) {
    uni.showToast({
      title: '真实姓名不能为空',
      icon: 'none'
    })
    return
  }

  if (!form.value.phone || !form.value.phone.trim()) {
    uni.showToast({
      title: '手机号码不能为空',
      icon: 'none'
    })
    return
  }

  if (!form.value.email || !form.value.email.trim()) {
    uni.showToast({
      title: '邮箱不能为空',
      icon: 'none'
    })
    return
  }

  uni.showLoading({
    title: '保存中...'
  })

  try {
    const response = await uni.request({
      url: 'http://localhost:8080/api/user/profile',
      method: 'PUT',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: {
        realName: form.value.realName,
        phone: form.value.phone,
        email: form.value.email,
        gender: form.value.gender
      }
    })

    uni.hideLoading()
    const data = response.data

    if (data.code === 200) {
      uni.showToast({
        title: '保存成功',
        icon: 'success'
      })
      
      uni.$emit('refreshProfile')
      
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({
        title: data.message || '保存失败',
        icon: 'none'
      })
    }
  } catch (error) {
    uni.hideLoading()
    uni.showToast({
      title: '保存失败',
      icon: 'none'
    })
  }
}

onMounted(() => {
  fetchUserInfo()
})

onShow(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.edit-profile-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 30rpx;
  display: flex;
  flex-direction: column;
}

.form-card {
  background: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
  box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.08);
  margin-bottom: 30rpx;
}

.form-header {
  margin-bottom: 40rpx;
  text-align: center;
}

.form-title {
  font-size: 40rpx;
  color: #2c7be5;
  font-weight: 600;
  letter-spacing: 2rpx;
}

.form-body {
  
}

.form-item {
  margin-bottom: 60rpx;
}

.form-item:last-child {
  margin-bottom: 0;
}

.item-label {
  display: flex;
  align-items: center;
  margin-bottom: 15rpx;
}

.label-icon {
  font-size: 32rpx;
  margin-right: 10rpx;
}

.label-text {
  font-size: 28rpx;
  color: #4a5568;
  font-weight: 500;
}

.form-input {
  width: 100%;
  height: 96rpx;
  padding: 0 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #333;
  background: #f8f9fa;
  transition: all 0.3s;
  box-sizing: border-box;
  display: flex;
  align-items: center;
}

.form-input:focus {
  border-color: #667eea;
  background: #fff;
}

.picker-input {
  width: 100%;
  height: 80rpx;
  padding: 0 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #333;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
  transition: all 0.3s;
}

.picker-input text {
  line-height: 1;
  display: flex;
  align-items: center;
}

.picker-input:active {
  border-color: #667eea;
  background: #fff;
}

.picker-arrow {
  font-size: 40rpx;
  color: #999;
  font-weight: 300;
  transform: rotate(-90deg);
}

.button-section {
  margin-top: 20rpx;
}

.save-btn {
  width: 100%;
  background: #2c7be5;
  color: #fff;
  border: none;
  border-radius: 12rpx;
  padding: 0;
  font-size: 32rpx;
  font-weight: 600;
  box-shadow: 0 4rpx 12rpx rgba(44, 123, 229, 0.3);
  line-height: 88rpx;
  height: 88rpx;
  min-height: 88rpx;
}

.save-btn:active {
  background: #2366c9;
  transform: translateY(2rpx);
}
</style>
