<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElCard, ElButton, ElEmpty, ElLoading, ElAlert, ElPagination, ElTag, ElInput } from 'element-plus'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'
import { Search } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const router = useRouter()
const materials = ref([])
const loading = ref(false)
const error = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchTitle = ref('')

const cleanImageUrl = (url) => {
  if (!url) return null
  return url.replace(/[`'"\s]/g, '')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ')
}

const getMaterialList = async () => {
  loading.value = true
  error.value = null
  try {
    let url = `http://localhost:9092/material/list?pageNum=${currentPage.value}&pageSize=${pageSize.value}&status=1`
    if (searchTitle.value) {
      url += `&title=${encodeURIComponent(searchTitle.value)}`
    }
    const response = await fetch(url, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`
      }
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        materials.value = (data.data.records || []).map(item => ({
          ...item,
          imageUrl: cleanImageUrl(item.imageUrl),
          createTime: formatDateTime(item.createTime),
          updateTime: formatDateTime(item.updateTime)
        }))
        total.value = data.data.total || materials.value.length
      } else {
        error.value = '获取资料列表失败：' + data.msg
        ElMessage.error('获取资料列表失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.warning('后端服务暂不可用，显示模拟数据')
    materials.value = mockMaterials
    total.value = materials.value.length
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  getMaterialList()
}

const goToMaterialDetail = (materialId) => {
  router.push(`/material-detail/${materialId}`)
}

const handleSearch = () => {
  currentPage.value = 1
  getMaterialList()
}

const mockMaterials = [
  {
    id: 1,
    title: '2026年考试大纲解读',
    imageUrl: '',
    content: '本资料详细解读了2026年考试的最新大纲变化...',
    createTime: '2026-03-10 10:00:00',
    updateTime: '2026-03-12 15:30:00',
    status: 1
  },
  {
    id: 2,
    title: '高等数学复习要点',
    imageUrl: '',
    content: '高等数学复习重点包括：微积分、线性代数、概率统计...',
    createTime: '2026-03-08 09:00:00',
    updateTime: '2026-03-11 14:00:00',
    status: 1
  }
]

onMounted(() => {
  getMaterialList()
})
</script>

<template>
  <div class="material-list-container">
    <el-card class="material-list-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>备考资料</h2>
          <div class="header-actions">
            <el-input
              v-model="searchTitle"
              placeholder="搜索资料标题"
              :prefix-icon="Search"
              style="width: 250px; margin-right: 10px"
              @keyup.enter="handleSearch"
            />
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="getMaterialList">刷新</el-button>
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
        <div v-if="materials.length > 0" class="materials-grid">
          <el-card
            v-for="material in materials"
            :key="material.id"
            shadow="hover"
            class="material-card"
            @click="goToMaterialDetail(material.id)"
            style="cursor: pointer;"
          >
            <template #header>
              <div class="material-card-header">
                <h3 class="material-title">{{ material.title }}</h3>
                <el-tag :type="material.status === 1 ? 'success' : 'info'">
                  {{ material.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </div>
            </template>
            
            <div class="material-info">
              <div v-if="material.imageUrl" class="material-image">
                <img :src="material.imageUrl.split(',')[0]" :alt="material.title" />
              </div>
              <p class="material-content">{{ material.content }}</p>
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
            </div>
          </el-card>
        </div>
        
        <el-empty v-else description="暂无备考资料" />
        
        <div v-if="materials.length > 0" class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="getMaterialList"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.material-list-container {
  padding: 20px;
  min-height: 80vh;
}

.material-list-card {
  margin: 0 auto;
  max-width: 1200px;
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

.header-actions {
  display: flex;
  align-items: center;
}

.materials-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.material-card {
  transition: all 0.3s ease;
}

.material-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 20px rgba(0, 0, 0, 0.1);
}

.material-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.material-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.material-info {
  margin-top: 15px;
}

.material-image {
  margin-bottom: 15px;
}

.material-image img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
}

.material-content {
  margin: 0 0 15px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.material-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.meta-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}

.meta-label {
  color: #909399;
}

.meta-value {
  color: #303133;
  font-weight: 500;
}

.pagination-container {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .materials-grid {
    grid-template-columns: 1fr;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .header-actions {
    width: 100%;
    flex-wrap: wrap;
  }
  
  .material-card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .meta-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 2px;
  }
}
</style>
