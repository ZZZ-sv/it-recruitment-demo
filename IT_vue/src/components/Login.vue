<template>
  <div class="login-container">
    <div class="login-form">
      <h2>{{ isRegister ? (userType === 'user' ? '用户注册' : '企业注册') : '欢迎登录灵犀智聘' }}</h2>
      
      <!-- 用户类型选择 -->
      <div v-if="!isRegister" class="form-group">
        <label for="userType">角 &nbsp;&nbsp; 色:</label>
        <select
          id="userType"
          v-model="userType"
          class="user-type-select"
        >
          <option value="user">用户</option>
          <option value="company">企业</option>
          <option value="admin">管理员</option>
        </select>
      </div>

      <!-- 登录表单 -->
      <form v-if="!isRegister" @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">用户名:</label>
          <input
            id="username"
            v-model="loginForm.username"
            type="text"
            :placeholder="userType === 'admin' ? '请输入用户名' : userType === 'company' ? '请输入企业用户名' : '请输入用户名'"
            required
          />
        </div>
        <div class="form-group">
          <label for="password">密 &nbsp;&nbsp; 码:</label>
          <input
            id="password"
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            required
          />
        </div>
        <button type="submit" class="login-btn" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>

      <!-- 注册表单 -->
      <form v-if="isRegister" @submit.prevent="handleRegister">
        <!-- 用户注册表单 -->
        <template v-if="userType === 'user'">
          <div class="form-group">
            <label for="realName">真实姓名</label>
            <input
              id="realName"
              v-model="registerForm.realName"
              type="text"
              placeholder="请输入真实姓名"
              required
            />
          </div>
          <div class="form-group">
            <label for="username">用户名</label>
            <input
              id="username"
              v-model="registerForm.username"
              type="text"
              placeholder="请输入用户名"
              required
            />
          </div>
          <div class="form-group">
            <label for="password">密 &nbsp;&nbsp; 码</label>
            <input
              id="password"
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              required
            />
          </div>
          <div class="form-group">
            <label for="confirmPassword">确认密码</label>
            <input
              id="confirmPassword"
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              required
            />
          </div>
          <div class="form-group">
            <label for="phone">手机号</label>
            <input
              id="phone"
              v-model="registerForm.phone"
              type="tel"
              placeholder="请输入手机号"
              required
            />
          </div>
          <div class="form-group">
            <label for="email">邮箱</label>
            <input
              id="email"
              v-model="registerForm.email"
              type="email"
              placeholder="请输入邮箱地址"
              required
            />
          </div>
          <div class="form-group">
            <label for="gender">性 &nbsp;&nbsp; 别</label>
            <select
              id="gender"
              v-model="registerForm.gender"
              class="user-type-select"
            >
              <option :value="1">男</option>
              <option :value="2">女</option>
            </select>
          </div>
        </template>

        <!-- 企业注册表单 -->
        <template v-if="userType === 'company'">
          <div class="form-group">
            <label for="companyName">企业名称</label>
            <input
              id="companyName"
              v-model="registerForm.companyName"
              type="text"
              placeholder="请输入企业名称"
              required
            />
          </div>
          <div class="form-group">
            <label for="username">用户名</label>
            <input
              id="username"
              v-model="registerForm.username"
              type="text"
              placeholder="请输入用户名"
              required
            />
          </div>
          <div class="form-group">
            <label for="password">密 &nbsp;&nbsp; 码</label>
            <input
              id="password"
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              required
            />
          </div>
          <div class="form-group">
            <label for="confirmPassword">确认密码</label>
            <input
              id="confirmPassword"
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              required
            />
          </div>
          <div class="form-group">
            <label for="contactPerson">联系人</label>
            <input
              id="contactPerson"
              v-model="registerForm.contactPerson"
              type="text"
              placeholder="请输入联系人姓名"
              required
            />
          </div>
          <div class="form-group">
            <label for="phone">联系电话</label>
            <input
              id="phone"
              v-model="registerForm.phone"
              type="tel"
              placeholder="请输入联系电话"
              required
            />
          </div>
          <div class="form-group">
            <label for="email">邮箱</label>
            <input
              id="email"
              v-model="registerForm.email"
              type="email"
              placeholder="请输入邮箱地址"
              required
            />
          </div>
        </template>
        <button type="submit" class="login-btn" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>
      
      <!-- 切换链接 -->
      <div v-if="userType === 'user' || userType === 'company'" class="register-link">
        <span>{{ isRegister ? '已有账号？' : '还没有账号？' }}</span>
        <a href="#" @click.prevent="toggleForm">
          {{ isRegister ? '立即登录' : '立即注册' }}
        </a>
      </div>
      
      <!-- 管理员登录时的占位元素 -->
      <div v-if="userType === 'admin'" class="register-link" style="visibility: hidden;">
        <span>&nbsp;</span>
      </div>
      
      <div v-if="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const errorMessage = ref('')
const userType = ref('user') // 默认选择用户登录

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  companyName: '',
  username: '',
  password: '',
  confirmPassword: '',
  contactPerson: '',
  phone: '',
  email: '',
  realName: '',
  gender: 1
})

const isRegister = ref(false)

const toggleForm = () => {
  isRegister.value = !isRegister.value
  errorMessage.value = ''
  loginForm.value.username = ''
  loginForm.value.password = ''
  registerForm.value = {
    companyName: '',
    username: '',
    password: '',
    confirmPassword: '',
    contactPerson: '',
    phone: '',
    email: '',
    realName: '',
    gender: 1
  }
}

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    errorMessage.value = '请输入用户名和密码'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    let apiUrl = ''
    if (userType.value === 'admin') {
      apiUrl = '/api/auth/admin/login'
    } else if (userType.value === 'company') {
      apiUrl = '/api/auth/company/login'
    } else {
      apiUrl = '/api/auth/jobseeker/login'
    }

    const response = await fetch(apiUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(loginForm.value)
    })

    const data = await response.json()

    if (response.ok && data.code === 200) {
      // 切换账号前清理所有角色的旧登录态，避免多角色凭证残留导致身份串号
      ;['user', 'company', 'admin'].forEach(r => {
        localStorage.removeItem(r + '_token')
        localStorage.removeItem(r + '_info')
      })
      localStorage.removeItem('user_avatar')
      localStorage.removeItem('company_logo')
      localStorage.removeItem('token')
      if (userType.value === 'user') {
        // 保存用户token和信息
        localStorage.setItem('user_token', data.data.token)
        localStorage.setItem('user_info', JSON.stringify(data.data.userInfo))
        localStorage.setItem('user_avatar', data.data.userInfo.avatar || '/gstouxiang.png')
        
        // 跳转到用户页面
        router.push('/user')
      } else if (userType.value === 'company') {
        // 检查企业状态
        if (data.data.userInfo.status === 0) {
          errorMessage.value = '企业账号未审核，请联系管理员'
          return
        }
        if (data.data.userInfo.status === 2) {
          errorMessage.value = '企业账号已禁用，请联系管理员'
          return
        }

        // 保存企业token和信息
        localStorage.setItem('company_token', data.data.token)
        localStorage.setItem('company_info', JSON.stringify(data.data.userInfo))
        localStorage.setItem('company_logo', data.data.userInfo.logo || '/gstouxiang.png')
        
        // 跳转到企业页面
        router.push('/company')
      } else {
        // 保存管理员token和信息
        localStorage.setItem('admin_token', data.data.token)
        localStorage.setItem('admin_info', JSON.stringify(data.data.userInfo))
        
        // 跳转到管理员页面
        router.push('/admin')
      }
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
  if (userType.value === 'user') {
    if (!registerForm.value.realName || !registerForm.value.username || 
        !registerForm.value.password || !registerForm.value.confirmPassword ||
        !registerForm.value.phone || !registerForm.value.email) {
      errorMessage.value = '请填写所有必填字段'
      return
    }
  } else if (userType.value === 'company') {
    if (!registerForm.value.companyName || !registerForm.value.username || 
        !registerForm.value.password || !registerForm.value.confirmPassword ||
        !registerForm.value.contactPerson || !registerForm.value.phone || 
        !registerForm.value.email) {
      errorMessage.value = '请填写所有必填字段'
      return
    }
  }

  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    errorMessage.value = '两次输入的密码不一致'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    let apiUrl = ''
    let requestBody = {}

    if (userType.value === 'user') {
      apiUrl = '/api/auth/jobseeker/register'
      requestBody = {
        username: registerForm.value.username,
        password: registerForm.value.password,
        realName: registerForm.value.realName,
        phone: registerForm.value.phone,
        email: registerForm.value.email,
        gender: registerForm.value.gender
      }
    } else {
      apiUrl = '/api/auth/company/register'
      requestBody = {
        companyName: registerForm.value.companyName,
        username: registerForm.value.username,
        password: registerForm.value.password,
        contactPerson: registerForm.value.contactPerson,
        phone: registerForm.value.phone,
        email: registerForm.value.email
      }
    }

    const response = await fetch(apiUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(requestBody)
    })

    const data = await response.json()

    if (response.ok && data.code === 200) {
      if (userType.value === 'user') {
        errorMessage.value = '注册成功，请登录'
      } else {
        errorMessage.value = '注册成功，请等待管理员审核'
      }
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
  display: flex;
  justify-content: flex-start;
  align-items: center;
  min-height: 100vh;
  height: 100vh;
  width: 100vw;
  margin: 0;
  padding: 0;
  background: url('/bgimage.png') no-repeat center center fixed;
  background-size: cover;
  position: fixed;
  top: 0;
  left: 0;
  overflow: hidden;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.login-form {
  background: rgba(255, 255, 255, 0.02);
  padding: 1.2rem;
  border-radius: 12px;
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.15), 0 6px 12px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 360px;
  min-height: 450px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  display: flex;
  flex-direction: column;
  justify-content: center;
  margin-left: 8%;
}

h2 {
  text-align: center;
  margin-bottom: 1.2rem;
  color: #1e3a8a;
  font-size: 1.3rem;
  font-weight: 600;
}

.user-type-select {
  flex: 1;
  padding: 0.7rem;
  border: 2px solid #e2e8f0;
  border-radius: 6px;
  font-size: 0.85rem;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #fff;
  cursor: pointer;
  /* 自定义下拉箭头样式 */
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 16 16'%3E%3Cpath fill='%23999' d='M4 6L8 10L12 6H4Z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 0.7rem center;
  background-size: 16px;
  padding-right: 2rem;
}

.user-type-select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
}

.form-group {
  margin-bottom: 1rem;
  display: flex;
  align-items: center;
  gap: 0.05rem;
}

label {
  display: inline-block;
  color: #4a5568;
  font-weight: 600;
  font-size: 0.8rem;
  text-align: left;
  min-width: 55px;
  width: 55px;
  flex-shrink: 0;
}

input {
  flex: 1;
  padding: 0.7rem;
  border: 2px solid #e2e8f0;
  border-radius: 6px;
  font-size: 0.85rem;
  box-sizing: border-box;
  transition: all 0.3s ease;
  background: #fff;
}

input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
}

.login-btn {
  width: 100%;
  padding: 0.7rem;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 3px 10px rgba(37, 99, 235, 0.3);
  margin: 0 auto;
  display: block;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(37, 99, 235, 0.4);
}

.login-btn:disabled {
  background: #a0aec0;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.register-link {
  margin-top: 1rem;
  text-align: center;
  font-size: 0.8rem;
}

.register-link a {
  color: #667eea;
  text-decoration: none;
  font-weight: 600;
  transition: color 0.3s ease;
}

.register-link a:hover {
  color: #764ba2;
  text-decoration: underline;
}

.error-message {
  margin-top: 0.7rem;
  padding: 0.5rem;
  background: #fed7d7;
  border: 1px solid #feb2b2;
  border-radius: 6px;
  color: #c53030;
  text-align: center;
  font-size: 0.8rem;
  font-weight: 500;
}
</style>