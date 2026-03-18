<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElCard, ElButton, ElLoading, ElAlert, ElTag } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const material = ref(null)
const loading = ref(false)
const error = ref(null)

const cleanImageUrl = (url) => {
  if (!url) return null
  return url.replace(/[`'"\s]/g, '')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ')
}

const getMaterialDetail = async () => {
  const id = route.params.id
  if (!id) {
    error.value = '缺少资料ID'
    ElMessage.error('缺少资料ID')
    return
  }
  
  loading.value = true
  error.value = null
  try {
    const response = await fetch(`http://localhost:9092/material/${id}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`
      }
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        const item = data.data
        material.value = {
          ...item,
          imageUrl: cleanImageUrl(item.imageUrl),
          createTime: formatDateTime(item.createTime),
          updateTime: formatDateTime(item.updateTime)
        }
      } else {
        error.value = '获取资料详情失败：' + data.msg
        ElMessage.error('获取资料详情失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.warning('后端服务暂不可用，显示模拟数据')
    material.value = mockMaterial
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const mockMaterial = {
  id: 1,
  userId: 1,
  title: '2026年考试大纲解读',
  imageUrl: '',
  content: `<p><strong>一、考试概述</strong></p>
<p>本资料详细解读了2026年考试的最新大纲变化，帮助考生更好地理解考试要求和重点内容。</p>
<p><strong>二、主要变化</strong></p>
<ol>
  <li>考试科目调整</li>
  <li>考试时间调整</li>
  <li>题型分布调整</li>
  <li>评分标准优化</li>
</ol>
<p><strong>三、备考建议</strong></p>
<p>建议考生根据新大纲制定合理的复习计划，重点关注新增内容和变化较大的部分。</p>`,
  createTime: '2026-03-10 10:00:00',
  updateTime: '2026-03-12 15:30:00',
  status: 1
}

onMounted(() => {
  getMaterialDetail()
})
</script>

<template>
  <div class="material-detail-container">
    <el-card class="material-detail-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button :icon="ArrowLeft" @click="goBack">返回</el-button>
            <h2>资料详情</h2>
          </div>
        </div>
      </template>
      
      <el-alert
        v-if="error"
        :title="error"
        type="warning"
        show-icon
        :closable="false"
        style="margin-bottom: 20px"
      />
      
      <div v-loading="loading" element-loading-text="加载中...">
        <div v-if="material" class="material-content">
          <div class="material-header">
            <h1 class="material-title">{{ material.title }}</h1>
            <div class="material-tags">
              <el-tag :type="material.status === 1 ? 'success' : 'info'">
                {{ material.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </div>
          </div>
          
          <div class="material-meta">
            <div class="meta-item">
              <span class="meta-label">创建时间：</span>
              <span class="meta-value">{{ material.createTime }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">更新时间：</span>
              <span class="meta-value">{{ material.updateTime }}</span>
            </div>
          </div>
          
          <div v-if="material.imageUrl" class="material-images">
            <el-carousel :interval="0" type="card" height="400px">
              <el-carousel-item v-for="(img, index) in material.imageUrl.split(',')" :key="index">
                <img :src="img" class="carousel-image" />
              </el-carousel-item>
            </el-carousel>
          </div>
          
          <div class="material-body">
            <div class="content-html" v-html="material.content"></div>
          </div>
        </div>
        
        <div v-else class="empty-state">
          <el-empty description="资料不存在" />
          <el-button type="primary" @click="goBack" style="margin-top: 20px">返回列表</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.material-detail-container {
  padding: 20px;
  min-height: 80vh;
}

.material-detail-card {
  margin: 0 auto;
  max-width: 1000px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.header-left h2 {
  margin: 0;
  color: #303133;
  font-size: 20px;
}

.material-content {
  margin-top: 20px;
}

.material-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 20px;
}

.material-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #303133;
  flex: 1;
}

.material-tags {
  margin-left: 20px;
}

.material-meta {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
}

.meta-item {
  display: flex;
  gap: 5px;
  font-size: 14px;
}

.meta-label {
  color: #909399;
}

.meta-value {
  color: #303133;
  font-weight: 500;
}

.material-images {
  margin-bottom: 30px;
}

.carousel-image {
  width: 100%;
  height: 400px;
  object-fit: contain;
}

.material-body {
  padding: 20px 0;
}

.content-html {
  line-height: 1.8;
  color: #303133;
  font-size: 15px;
}

.content-html :deep(p) {
  margin: 15px 0;
}

.content-html :deep(h1),
.content-html :deep(h2),
.content-html :deep(h3) {
  margin-top: 25px;
  margin-bottom: 15px;
  font-weight: 600;
}

.content-html :deep(ul),
.content-html :deep(ol) {
  margin: 15px 0;
  padding-left: 30px;
}

.content-html :deep(li) {
  margin: 8px 0;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

@media (max-width: 768px) {
  .material-header {
    flex-direction: column;
    gap: 15px;
  }
  
  .material-title {
    font-size: 20px;
  }
  
  .material-tags {
    margin-left: 0;
  }
  
  .material-meta {
    flex-direction: column;
    gap: 10px;
  }
  
  .carousel-image {
    height: 250px;
  }
}
</style>
