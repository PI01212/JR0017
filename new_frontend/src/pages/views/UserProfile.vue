<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElCard, ElButton, ElTabs, ElTabPane, ElForm, ElFormItem, ElInput, ElAvatar, ElUpload, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'
import { User, Message, Location, Lock, Key, Check, Edit, Camera, Refresh } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const activeTab = ref('info')
const loading = ref(false)

const userForm = ref({
  id: null,
  username: '',
  avatar: '',
  email: '',
  address: ''
})

const passwordForm = ref({
  id: null,
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const userFormRef = ref(null)
const passwordFormRef = ref(null)

const userFormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  email: [
    { pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const passwordFormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loadUserInfo = () => {
  if (authStore.userInfo) {
    userForm.value = {
      id: authStore.userInfo.id,
      username: authStore.userInfo.username || '',
      avatar: authStore.userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      email: authStore.userInfo.email || '',
      address: authStore.userInfo.address || ''
    }
    passwordForm.value.id = authStore.userInfo.id
  }
}

const handleAvatarUpload = async (file) => {
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const response = await fetch('http://localhost:9092/common/file/upload', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`
      },
      body: formData
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        userForm.value.avatar = data.data
        ElMessage.success('头像上传成功')
      } else {
        ElMessage.error('头像上传失败：' + data.msg)
      }
    } else {
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    ElMessage.error('头像上传失败')
  }
  
  return false
}

const handleUpdateInfo = async () => {
  try {
    await userFormRef.value.validate()
    loading.value = true
    
    const response = await fetch('http://localhost:9092/user/updateInfo', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(userForm.value)
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        ElMessage.success('更新成功')
        authStore.updateUserInfo(userForm.value)
      } else {
        ElMessage.error('更新失败：' + data.msg)
      }
    } else {
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    ElMessage.error('更新失败')
  } finally {
    loading.value = false
  }
}

const handleChangePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    
    ElMessageBox.confirm('确定要修改密码吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      loading.value = true
      
      const response = await fetch('http://localhost:9092/user/changePassword', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${authStore.userToken}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          id: passwordForm.value.id,
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword
        })
      })
      
      if (response.ok) {
        const data = await response.json()
        if (data.code === 200) {
          ElMessage.success('密码修改成功')
          passwordFormRef.value.resetFields()
        } else {
          ElMessage.error('密码修改失败：' + data.msg)
        }
      } else {
        ElMessage.error('网络请求失败')
      }
    }).catch(() => {
    })
  } catch (err) {
    console.error('Error:', err)
  } finally {
    loading.value = false
  }
}

const handleResetUserForm = () => {
  loadUserInfo()
  userFormRef.value?.clearValidate()
}

const handleResetPasswordForm = () => {
  passwordFormRef.value?.resetFields()
}

onMounted(() => {
  loadUserInfo()
})
</script>

<template>
  <div class="user-profile-container">
    <el-card class="profile-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>个人中心</h2>
        </div>
      </template>
      
      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="个人信息" name="info">
          <div class="profile-content">
            <div class="avatar-section">
              <div class="avatar-wrapper">
                <el-avatar :size="120" :src="userForm.avatar" class="user-avatar" />
                <ElUpload
                  class="avatar-uploader"
                  :show-file-list="false"
                  :before-upload="handleAvatarUpload"
                >
                  <el-button type="primary" :icon="Camera" circle size="small" />
                </ElUpload>
              </div>
            </div>
            
            <ElForm
              ref="userFormRef"
              :model="userForm"
              :rules="userFormRules"
              label-width="100px"
              class="user-form"
            >
              <ElFormItem label="用户ID" prop="id">
                <ElInput v-model="userForm.id" disabled />
              </ElFormItem>
              
              <ElFormItem label="用户名" prop="username">
                <ElInput v-model="userForm.username" :prefix-icon="User" />
              </ElFormItem>
              
              <ElFormItem label="邮箱" prop="email">
                <ElInput v-model="userForm.email" :prefix-icon="Message" />
              </ElFormItem>
              
              <ElFormItem label="地址" prop="address">
                <ElInput v-model="userForm.address" :prefix-icon="Location" />
              </ElFormItem>
              
              <ElFormItem>
                <ElButton type="primary" @click="handleUpdateInfo" :loading="loading" :icon="Edit">
                  保存修改
                </ElButton>
                <ElButton @click="handleResetUserForm" :icon="Refresh">
                  重置
                </ElButton>
              </ElFormItem>
            </ElForm>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="修改密码" name="password">
          <div class="password-content">
            <ElForm
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordFormRules"
              label-width="100px"
              class="password-form"
            >
              <ElFormItem label="原密码" prop="oldPassword">
                <ElInput
                  v-model="passwordForm.oldPassword"
                  type="password"
                  show-password
                  :prefix-icon="Lock"
                  placeholder="请输入原密码"
                />
              </ElFormItem>
              
              <ElFormItem label="新密码" prop="newPassword">
                <ElInput
                  v-model="passwordForm.newPassword"
                  type="password"
                  show-password
                  :prefix-icon="Key"
                  placeholder="请输入新密码"
                />
              </ElFormItem>
              
              <ElFormItem label="确认密码" prop="confirmPassword">
                <ElInput
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  show-password
                  :prefix-icon="Check"
                  placeholder="请再次输入新密码"
                />
              </ElFormItem>
              
              <ElFormItem>
                <ElButton type="primary" @click="handleChangePassword" :loading="loading" :icon="Lock">
                  修改密码
                </ElButton>
                <ElButton @click="handleResetPasswordForm" :icon="Refresh">
                  重置
                </ElButton>
              </ElFormItem>
            </ElForm>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.user-profile-container {
  padding: 20px;
  min-height: 80vh;
}

.profile-card {
  margin: 0 auto;
  max-width: 800px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h2 {
  margin: 0;
  color: #303133;
  font-size: 20px;
}

.profile-content,
.password-content {
  padding: 20px 0;
}

.avatar-section {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.avatar-wrapper {
  position: relative;
}

.user-avatar {
  border: 3px solid #e4e7ed;
}

.avatar-uploader {
  position: absolute;
  bottom: 0;
  right: 0;
}

.user-form,
.password-form {
  max-width: 500px;
  margin: 0 auto;
}

@media (max-width: 768px) {
  .user-profile-container {
    padding: 10px;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>
