<template>
  <view class="login-container">
    <view class="header">
      <image src="/static/logo.png" class="logo" mode="aspectFit"></image>
    </view>

    <view class="form-container">
      <view class="tab-switch">
        <text 
          :class="['tab-item', { active: !isRegister }]"
          @click="switchTab('login')"
        >登录</text>
        <text 
          :class="['tab-item', { active: isRegister }]"
          @click="switchTab('register')"
        >注册</text>
      </view>

      <!-- 登录表单 -->
      <view v-if="!isRegister" class="form-content">
        <view class="input-group">
          <view class="input-item">
            <text class="label">用 &nbsp;户&nbsp; 名：</text>
            <input 
              v-model="loginForm.username"
              type="text" 
              placeholder="请输入用户名"
              class="input"
            />
          </view>
          <view class="input-item">
            <text class="label">密 &nbsp; &nbsp; &nbsp; 码：</text>
            <input 
              v-model="loginForm.password"
              type="password" 
              placeholder="请输入密码"
              class="input"
            />
          </view>
        </view>

        <button 
          class="submit-btn" 
          :loading="loading"
          @click="handleLogin"
        >登录</button>
      </view>

      <!-- 注册表单 -->
      <view v-if="isRegister" class="form-content">
        <view class="input-group">
          <view class="input-item">
            <text class="label">用 &nbsp;户&nbsp; 名：</text>
            <input 
              v-model="registerForm.username"
              type="text" 
              placeholder="请输入用户名"
              class="input"
            />
          </view>
          <view class="input-item">
            <text class="label">密 &nbsp; &nbsp; &nbsp; 码：</text>
            <input 
              v-model="registerForm.password"
              type="password" 
              placeholder="请输入密码"
              class="input"
            />
          </view>
          <view class="input-item">
            <text class="label">确认密码：</text>
            <input 
              v-model="registerForm.confirmPassword"
              type="password" 
              placeholder="请再次输入密码"
              class="input"
            />
          </view>
          <view class="input-item">
            <text class="label">姓 &nbsp; &nbsp; &nbsp; 名：</text>
            <input 
              v-model="registerForm.realName"
              type="text" 
              placeholder="请输入真实姓名"
              class="input"
            />
          </view>
          <view class="input-item">
            <text class="label">性 &nbsp; &nbsp; &nbsp; 别：</text>
            <view class="radio-group">
              <radio-group @change="onGenderChange">
                <label class="radio-item">
                  <radio :checked="registerForm.gender === '0'" value="0" checked-color="#2c7be5" />未知
                </label>
                <label class="radio-item">
                  <radio :checked="registerForm.gender === '1'" value="1" checked-color="#2c7be5" />男
                </label>
                <label class="radio-item">
                  <radio :checked="registerForm.gender === '2'" value="2" checked-color="#2c7be5" />女
                </label>
              </radio-group>
            </view>
          </view>
          <view class="input-item">
            <text class="label">手 &nbsp;机&nbsp; 号：</text>
            <input 
              v-model="registerForm.phone"
              type="number" 
              placeholder="请输入手机号"
              class="input"
            />
          </view>
          <view class="input-item">
            <text class="label">邮 &nbsp; &nbsp; &nbsp; 箱：</text>
            <input 
              v-model="registerForm.email"
              type="text" 
              placeholder="请输入邮箱"
              class="input"
            />
          </view>
        </view>

        <button 
          class="submit-btn" 
          :loading="loading"
          @click="handleRegister"
        >注册</button>
      </view>

      <view class="error-message" v-if="errorMessage">
        {{ errorMessage }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const loading = ref(false)
const errorMessage = ref('')
const isRegister = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: ''
})

const switchTab = (tab) => {
  isRegister.value = tab === 'register'
  errorMessage.value = ''
  // 清空表单数据
  loginForm.value = { username: '', password: '' }
  registerForm.value = { 
    username: '', 
    password: '', 
    confirmPassword: '', 
    realName: '', 
    gender: null, 
    phone: '', 
    email: '' 
  }
}

const onGenderChange = (e) => {
  registerForm.value.gender = e.detail.value
}

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    errorMessage.value = '请输入用户名和密码'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    const response = await uni.request({
      url: 'http://localhost:8080/api/auth/jobseeker/login',
      method: 'POST',
      data: loginForm.value,
      header: {
        'Content-Type': 'application/json'
      }
    })

    const data = response.data

    if (data.code === 200) {
        // 登录成功，保存token和用户信息
        uni.setStorageSync('token', data.data.token)
        uni.setStorageSync('userInfo', data.data.userInfo)
        
        // 保存用户头像
        const avatarUrl = data.data.userInfo.avatar ? 
          (data.data.userInfo.avatar.startsWith('http') ? data.data.userInfo.avatar : `http://localhost:8080${data.data.userInfo.avatar}`) : 
          ''
        uni.setStorageSync('user_avatar', avatarUrl)
        
        // 跳转到首页
        uni.switchTab({
          url: '/pages/index/index'
        })
      } else {
        errorMessage.value = data.message || '登录失败'
      }
  } catch (error) {
    errorMessage.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!registerForm.value.username || !registerForm.value.password || 
      !registerForm.value.confirmPassword || !registerForm.value.realName || 
      !registerForm.value.phone || !registerForm.value.email) {
    errorMessage.value = '请填写所有必填字段'
    return
  }

  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    const response = await uni.request({
      url: 'http://localhost:8080/api/auth/jobseeker/register',
      method: 'POST',
      data: {
        username: registerForm.value.username,
        password: registerForm.value.password,
        realName: registerForm.value.realName,
        gender: registerForm.value.gender ? parseInt(registerForm.value.gender) : null,
        phone: registerForm.value.phone,
        email: registerForm.value.email
      },
      header: {
        'Content-Type': 'application/json'
      }
    })

    const data = response.data

    if (data.code === 200) {
      errorMessage.value = '注册成功，请登录'
      // 注册成功后自动切换到登录界面
      setTimeout(() => {
        isRegister.value = false
      }, 2000)
    } else {
      errorMessage.value = data.message || '注册失败'
    }
  } catch (error) {
    errorMessage.value = '网络错误，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  padding: 40rpx;
  min-height: 100vh;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.header {
  text-align: center;
  margin-bottom: 0;
  margin-top: 40rpx;
}

.logo {
  width: 634rpx;
  height: 270rpx;
  margin-bottom: 20rpx;
  border-radius: 20rpx;
  background: #fff;
  padding: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(44, 123, 229, 0.1);
}

.title {
  font-size: 56rpx;
  color: #2c7be5;
  font-weight: 600;
  letter-spacing: 4rpx;
}

.form-container {
  background: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
  width: 100%;
  max-width: 600rpx;
  box-shadow: 0 10rpx 30rpx rgba(0, 0, 0, 0.1);
}

.tab-switch {
  display: flex;
  margin-bottom: 40rpx;
  border-bottom: 2rpx solid #f0f0f0;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 20rpx 0;
  font-size: 32rpx;
  color: #999;
  transition: all 0.3s;
}

.tab-item.active {
  color: #667eea;
  border-bottom: 4rpx solid #667eea;
  margin-bottom: -2rpx;
}

.input-group {
  margin-bottom: 40rpx;
}

.input-item {
  margin-bottom: 30rpx;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
}

.label {
  display: flex;
  margin-right: 10rpx;
  margin-bottom: 0;
  font-size: 26rpx;
  color: #4a5568;
  font-weight: 500;
  white-space: nowrap;
}

.input {
  flex: 1;
  display: block;
  padding: 20rpx;
  border: 2rpx solid #e0e0e0;
  border-radius: 10rpx;
  font-size: 28rpx;
  transition: border-color 0.3s;
}

.input:focus {
  border-color: #667eea;
}

.radio-group {
  margin-top: 10rpx;
}

.radio-item {
  margin-right: 40rpx;
  display: inline-flex;
  align-items: center;
  font-size: 28rpx;
  color: #333;
}

.submit-btn {
  width: 100%;
  background: #2c7be5;
  color: #fff;
  border: none;
  border-radius: 12rpx;
  padding: 0;
  font-size: 36rpx;
  font-weight: 600;
  box-shadow: 0 4rpx 12rpx rgba(44, 123, 229, 0.3);
  line-height: 80rpx;
  height: 80rpx;
  min-height: 80rpx;
}

.submit-btn:active {
  background: #2366c9;
  transform: translateY(1rpx);
}

.error-message {
  margin-top: 24rpx;
  color: #e53e3e;
  font-size: 26rpx;
  text-align: center;
  background: #fff5f5;
  padding: 16rpx;
  border-radius: 8rpx;
}
</style>