<template>
  <view class="bind-phone-container">
    <view class="form-container">
      <view class="form-item">
        <view class="label">当前手机号</view>
        <view class="current-phone">{{ currentPhone || '未绑定' }}</view>
      </view>

      <view class="form-item">
        <view class="label">新手机号</view>
        <input 
          class="input" 
          type="number" 
          v-model="formData.newPhone" 
          placeholder="请输入新手机号"
          placeholder-class="placeholder"
          maxlength="11"
        />
      </view>

      <view class="form-item">
        <view class="label">当前密码</view>
        <input 
          class="input" 
          type="password" 
          v-model="formData.password" 
          placeholder="请输入当前密码以验证身份"
          placeholder-class="placeholder"
        />
      </view>

      <view class="tips">
        <text class="tips-text">• 绑定新手机号需要验证当前密码</text>
        <text class="tips-text">• 绑定后原手机号将无法使用</text>
      </view>

      <button class="submit-btn" @click="handleSubmit" :disabled="loading">
        {{ loading ? '提交中...' : '确认绑定' }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const formData = ref({
  newPhone: '',
  password: ''
})

const currentPhone = ref('')
const loading = ref(false)

const validatePhone = (phone) => {
  const phoneRegex = /^1[3-9]\d{9}$/
  return phoneRegex.test(phone)
}

const validateForm = () => {
  if (!formData.value.newPhone) {
    uni.showToast({
      title: '请输入新手机号',
      icon: 'none'
    })
    return false
  }

  if (!validatePhone(formData.value.newPhone)) {
    uni.showToast({
      title: '请输入正确的手机号',
      icon: 'none'
    })
    return false
  }

  if (formData.value.newPhone === currentPhone.value) {
    uni.showToast({
      title: '新手机号不能与当前手机号相同',
      icon: 'none'
    })
    return false
  }

  if (!formData.value.password) {
    uni.showToast({
      title: '请输入当前密码',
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
      url: 'http://localhost:8080/api/user/bind-phone',
      method: 'POST',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: {
        newPhone: formData.value.newPhone,
        password: formData.value.password
      }
    })

    const data = response.data

    if (data.code === 200) {
      const userInfo = uni.getStorageSync('userInfo')
      if (userInfo) {
        userInfo.phone = formData.value.newPhone
        uni.setStorageSync('userInfo', userInfo)
      }

      uni.showToast({
        title: '手机号绑定成功',
        icon: 'success'
      })

      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({
        title: data.message || '绑定失败',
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

const loadUserInfo = () => {
  const userInfo = uni.getStorageSync('userInfo')
  if (userInfo && userInfo.phone) {
    currentPhone.value = userInfo.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.bind-phone-container {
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

.current-phone {
  padding: 20rpx 25rpx;
  background: #f8f9fa;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #666;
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
