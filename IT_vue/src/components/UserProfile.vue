<template>
  <div class="profile-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="profile-container">
      <div class="profile-card">
        <div class="card-header">
          <h2>个人中心</h2>
        </div>
        <div class="card-body">
          <div v-if="loading" class="loading-container">
            <div class="loading-spinner"></div>
            <p>加载中...</p>
          </div>
          <form v-else @submit.prevent="handleSubmit" class="profile-form">
            <div class="avatar-section">
              <div class="avatar-label">个人头像</div>
              <div class="avatar-upload-container">
                <img :src="formData.avatar || '/yhtouxiang.png'" alt="个人头像" class="avatar-img">
                <div class="avatar-upload-overlay">
                  <input type="file" id="avatar-upload" accept="image/*" @change="handleAvatarUpload" style="display: none;">
                  <label for="avatar-upload" class="upload-btn">更换头像</label>
                </div>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">用户名</label>
              <input type="text" class="form-input" v-model="formData.username" disabled>
              <span class="input-hint">用户名不可修改</span>
            </div>

            <div class="form-group">
              <label class="form-label">真实姓名</label>
              <input type="text" class="form-input" v-model="formData.realName" placeholder="请输入真实姓名">
            </div>

            <div class="form-group">
              <label class="form-label">电话</label>
              <input type="text" class="form-input" v-model="formData.phone" placeholder="请输入电话号码">
            </div>

            <div class="form-group">
              <label class="form-label">邮箱</label>
              <input type="email" class="form-input" v-model="formData.email" placeholder="请输入邮箱地址">
            </div>

            <div class="form-group">
              <label class="form-label">性别</label>
              <select class="form-select" v-model="formData.gender">
                <option value="">请选择性别</option>
                <option :value="1">男</option>
                <option :value="2">女</option>
              </select>
            </div>

            <div class="form-actions">
              <button type="button" class="btn btn-cancel" @click="handleCancel">取消</button>
              <button type="submit" class="btn btn-save" :disabled="saving">
                {{ saving ? '保存中...' : '保存' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'UserProfile',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('profile')
    const loading = ref(true)
    const saving = ref(false)
    
    const formData = ref({
      username: '',
      realName: '',
      phone: '',
      email: '',
      gender: null,
      avatar: null
    })

    const originalData = ref({
      realName: '',
      phone: '',
      email: '',
      gender: null,
      avatar: null
    })

    const avatarFile = ref(null)
    const avatarPreview = ref(null)

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      }
    }

    const fetchUserProfile = async () => {
      try {
        const token = localStorage.getItem('user_token')
        if (!token) {
          alert('请先登录')
          router.push('/login')
          return
        }

        const response = await fetch('/api/user/profile', {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (data.code === 200 && data.data) {
          const avatarUrl = data.data.avatar ? 
            (data.data.avatar.startsWith('http') ? data.data.avatar : `${data.data.avatar}`) : 
            ''
          
          formData.value = {
            username: data.data.username,
            realName: data.data.realName || '',
            phone: data.data.phone || '',
            email: data.data.email || '',
            gender: data.data.gender,
            avatar: avatarUrl
          }
          originalData.value = {
            realName: data.data.realName || '',
            phone: data.data.phone || '',
            email: data.data.email || '',
            gender: data.data.gender,
            avatar: avatarUrl
          }
        } else {
          alert(data.message || '获取用户信息失败')
        }
      } catch (error) {
        alert('获取用户信息失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    const handleAvatarUpload = (event) => {
      const file = event.target.files[0]
      if (!file) return

      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
      if (!allowedTypes.includes(file.type)) {
        alert('请上传jpg、jpeg、png、gif或webp格式的图片')
        return
      }

      const maxSize = 5 * 1024 * 1024
      if (file.size > maxSize) {
        alert('图片大小不能超过5MB')
        return
      }

      avatarFile.value = file
      avatarPreview.value = URL.createObjectURL(file)
      formData.value.avatar = avatarPreview.value
    }

    const handleSubmit = async () => {
      if (!formData.value.realName || !formData.value.realName.trim()) {
        alert('请输入真实姓名')
        return
      }
      if (!formData.value.phone || !formData.value.phone.trim()) {
        alert('请输入电话号码')
        return
      }
      if (!formData.value.email || !formData.value.email.trim()) {
        alert('请输入邮箱地址')
        return
      }
      if (!formData.value.gender) {
        alert('请选择性别')
        return
      }

      saving.value = true

      try {
        const token = localStorage.getItem('user_token')

        if (avatarFile.value) {
          const avatarFormData = new FormData()
          avatarFormData.append('file', avatarFile.value)

          const avatarResponse = await fetch('/api/user/avatar', {
            method: 'POST',
            headers: {
              'X-Access-Token': `Bearer ${token}`
            },
            body: avatarFormData
          })

          const avatarData = await avatarResponse.json()

          if (avatarData.code !== 200) {
            alert(avatarData.message || '头像上传失败')
            saving.value = false
            return
          }

          formData.value.avatar = avatarData.data
        }

        const response = await fetch('/api/user/profile', {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            realName: formData.value.realName.trim(),
            phone: formData.value.phone.trim(),
            email: formData.value.email.trim(),
            gender: formData.value.gender
          })
        })

        const data = await response.json()

        if (data.code === 200) {
          alert('保存成功')
          avatarFile.value = null
          avatarPreview.value = null
          
          await fetchUserProfile()
          
          const storedUserInfo = localStorage.getItem('user_info')
          if (storedUserInfo) {
            const userInfo = JSON.parse(storedUserInfo)
            const avatarUrl = formData.value.avatar ? 
              (formData.value.avatar.startsWith('http') ? formData.value.avatar : `${formData.value.avatar}`) : 
              ''
            userInfo.avatar = avatarUrl
            localStorage.setItem('user_info', JSON.stringify(userInfo))
          }
          
          router.push('/user')
        } else {
          alert(data.message || '保存失败')
        }
      } catch (error) {
        alert('保存失败，请稍后重试')
      } finally {
        saving.value = false
      }
    }

    const handleCancel = () => {
      formData.value.realName = originalData.value.realName
      formData.value.phone = originalData.value.phone
      formData.value.email = originalData.value.email
      formData.value.gender = originalData.value.gender
    }

    onMounted(() => {
      fetchUserProfile()
    })

    return {
      activeMenu,
      loading,
      saving,
      formData,
      switchMenu,
      handleAvatarUpload,
      handleSubmit,
      handleCancel
    }
  }
}
</script>

<style scoped>
.profile-page {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.profile-container {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding: 20px 20px;
}

.profile-card {
  width: 100%;
  max-width: 500px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.card-header {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  padding: 18px 24px;
}

.card-header h2 {
  margin: 0;
  color: white;
  font-size: 20px;
  font-weight: 600;
}

.card-body {
  padding: 20px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.avatar-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  width: 80px;
}

.avatar-upload-container {
  position: relative;
  display: inline-block;
}

.avatar-img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: contain;
  border: 2px solid #e0e0e0;
}

.avatar-upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.avatar-upload-container:hover .avatar-upload-overlay {
  opacity: 1;
}

.upload-btn {
  color: white;
  font-size: 12px;
  cursor: pointer;
  text-align: center;
  user-select: none;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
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

.profile-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.form-input,
.form-select {
  padding: 10px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  color: #333;
  outline: none;
  transition: all 0.3s;
  background-color: white;
}

.form-input:focus,
.form-select:focus {
  border-color: #1976d2;
  box-shadow: 0 0 0 3px rgba(25, 118, 210, 0.1);
}

.form-input:disabled {
  background-color: #f5f5f5;
  color: #999;
  cursor: not-allowed;
}

.form-select {
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23666' d='M6 9L1 4h10z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  padding-right: 40px;
}

.input-hint {
  font-size: 12px;
  color: #999;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.btn {
  flex: 1;
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #666;
}

.btn-cancel:hover {
  background-color: #e0e0e0;
}

.btn-save {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  color: white;
}

.btn-save:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(25, 118, 210, 0.3);
}

.btn-save:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
