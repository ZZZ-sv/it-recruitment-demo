<template>
  <view class="change-password-container">
    <view class="form-container">
      <view class="form-item">
        <view class="label">当前密码</view>
        <input 
          class="input" 
          type="password" 
          v-model="formData.oldPassword" 
          placeholder="请输入当前密码"
          placeholder-class="placeholder"
        />
      </view>

      <view class="form-item">
        <view class="label">新密码</view>
        <input 
          class="input" 
          type="password" 
          v-model="formData.newPassword" 
          placeholder="请输入新密码（6-20位）"
          placeholder-class="placeholder"
        />
      </view>

      <view class="form-item">
        <view class="label">确认新密码</view>
        <input 
          class="input" 
          type="password" 
          v-model="formData.confirmPassword" 
          placeholder="请再次输入新密码"
          placeholder-class="placeholder"
        />
      </view>

      <view class="tips">
        <text class="tips-text">• 密码长度为6-20位</text>
        <text class="tips-text">• 建议使用字母、数字和符号组合</text>
      </view>

      <button class="submit-btn" @click="handleSubmit" :disabled="loading">
        {{ loading ? '提交中...' : '确认修改' }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const formData = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const loading = ref(false)

const validateForm = () => {
  if (!formData.value.oldPassword) {
    uni.showToast({
      title: '请输入当前密码',
      icon: 'none'
    })
    return false
  }

  if (!formData.value.newPassword) {
    uni.showToast({
      title: '请输入新密码',
      icon: 'none'
    })
    return false
  }

  if (formData.value.newPassword.length < 6 || formData.value.newPassword.length > 20) {
    uni.showToast({
      title: '密码长度为6-20位',
      icon: 'none'
    })
    return false
  }

  if (!formData.value.confirmPassword) {
    uni.showToast({
      title: '请确认新密码',
      icon: 'none'
    })
    return false
  }

  if (formData.value.newPassword !== formData.value.confirmPassword) {
    uni.showToast({
      title: '两次输入的密码不一致',
      icon: 'none'
    })
    return false
  }

  if (formData.value.oldPassword === formData.value.newPassword) {
    uni.showToast({
      title: '新密码不能与当前密码相同',
      icon: 'none'
    })
    return false
  }

  return true
}

const handleSubmit = async () => {
  if (!validateForm()) {
    return
  }

  loading.value = true

  try {
    const token = uni.getStorageSync('token')

    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        uni.navigateTo({
          url: '/pages/login/login'
        })
      }, 1500)
      return
    }

    const response = await uni.request({
      url: 'http://localhost:8080/api/user/change-password',
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: {
        oldPassword: formData.value.oldPassword,
        newPassword: formData.value.newPassword,
        confirmPassword: formData.value.confirmPassword
      }
    })

    const data = response.data

    if (data.code === 200) {
      uni.removeStorageSync('token')
      uni.removeStorageSync('userInfo')

      uni.showToast({
        title: '密码修改成功，请重新登录',
        icon: 'success'
      })

      setTimeout(() => {
        uni.reLaunch({
          url: '/pages/login/login'
        })
      }, 1500)
    } else {
      uni.showToast({
        title: data.message || '密码修改失败',
        icon: 'none'
      })
    }
  } catch (error) {
    uni.showToast({
      title: '网络错误，请重试',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.change-password-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 30rpx;
}

.form-container {
  background: #fff;
  border-radius: 16rpx;
  padding: 40rpx 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
}

.form-item {
  margin-bottom: 40rpx;
}

.label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 15rpx;
  font-weight: 500;
}

.input {
  width: 100%;
  height: 90rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
  padding: 0 25rpx;
  font-size: 28rpx;
  color: #333;
  border: 2rpx solid transparent;
  transition: all 0.3s;
}

.input:focus {
  border-color: #2c7be5;
  background: #fff;
}

.placeholder {
  color: #999;
}

.tips {
  background: #f0f7ff;
  border-radius: 12rpx;
  padding: 25rpx;
  margin-bottom: 40rpx;
}

.tips-text {
  display: block;
  font-size: 24rpx;
  color: #666;
  line-height: 1.8;
}

.submit-btn {
  width: 100%;
  height: 90rpx;
  background: linear-gradient(135deg, #2c7be5 0%, #1a5dc2 100%);
  color: #fff;
  border: none;
  border-radius: 45rpx;
  font-size: 32rpx;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
}

.submit-btn[disabled] {
  opacity: 0.6;
}
</style>
