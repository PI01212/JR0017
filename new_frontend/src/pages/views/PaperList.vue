<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElCard, ElButton, ElEmpty, ElLoading, ElAlert, ElPagination, ElTag } from 'element-plus'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'

const authStore = useAuthStore()
const router = useRouter()
const papers = ref([])
const loading = ref(false)
const error = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 获取试卷列表
const getPaperList = async () => {
  loading.value = true
  error.value = null
  try {
    const response = await fetch('http://localhost:9092/exam/teacher/paper/list', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        page: currentPage.value,
        pageSize: pageSize.value
      })
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        // 过滤状态为1的试卷
        papers.value = data.data.rows.filter(paper => paper.status === 1)
        total.value = papers.value.length
      } else {
        error.value = '获取试卷列表失败：' + data.message
        ElMessage.error('获取试卷列表失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.warning('后端服务暂不可用，显示模拟数据')
    // 使用模拟数据并过滤状态为1的试卷
    papers.value = mockPapers.filter(paper => paper.status === 1)
    total.value = papers.value.length
  } finally {
    loading.value = false
  }
}

// 分页变化处理
const handlePageChange = (page) => {
  currentPage.value = page
  getPaperList()
}

// 跳转到试卷详情页
const goToPaperDetail = (paperId) => {
  router.push(`/paper-detail/${paperId}`)
}

// 模拟数据，用于后端服务不可用时展示
const mockPapers = [
  {
    id: 1,
    title: '2026年春季综合模拟考',
    description: '包含语文、数学、英语三个科目',
    subjectId: 2,
    totalScore: 40.00,
    passScore: 24.00,
    durationMinutes: 70,
    questionCount: 4,
    status: 1,
    createdBy: 2,
    createdAt: '2026-03-14'
  },
  {
    id: 4,
    title: 'bbbbbb',
    description: '模拟考试试卷',
    subjectId: 1,
    totalScore: 100.00,
    passScore: 60.00,
    durationMinutes: 90,
    questionCount: 7,
    status: 1,
    createdBy: 1,
    createdAt: '2026-03-15'
  },
  {
    id: 2,
    title: '高等数学A卷',
    description: '微积分、线性代数等内容',
    subjectId: 3,
    totalScore: 100.00,
    passScore: 60.00,
    durationMinutes: 120,
    questionCount: 25,
    status: 0,
    createdBy: 1,
    createdAt: '2026-03-05'
  }
]

// 生命周期钩子，组件挂载后获取数据
onMounted(() => {
  getPaperList()
})
</script>

<template>
  <div class="paper-list-container">
    <el-card class="paper-list-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>试卷列表</h2>
          <el-button type="primary" @click="getPaperList">
            刷新
          </el-button>
        </div>
      </template>
      
      <!-- 错误提示 -->
      <el-alert
        v-if="error"
        :title="error"
        type="warning"
        show-icon
        :closable="false"
        style="margin-bottom: 20px"
      />
      
      <div v-loading="loading" element-loading-text="加载中...">
        <!-- 试卷列表 -->
        <div v-if="papers.length > 0" class="papers-grid">
          <el-card
            v-for="paper in papers"
            :key="paper.id"
            shadow="hover"
            class="paper-card"
            @click="goToPaperDetail(paper.id)"
            style="cursor: pointer;"
          >
            <template #header>
              <div class="paper-card-header">
                <h3 class="paper-title">{{ paper.title }}</h3>
                <el-tag :type="paper.status === 1 ? 'success' : 'info'">
                  {{ paper.status === 1 ? '已发布' : '未发布' }}
                </el-tag>
              </div>
            </template>
            
            <div class="paper-info">
              <p class="paper-description">{{ paper.description }}</p>
              <div class="paper-meta">
                <div class="meta-item">
                  <span class="meta-label">题目数量：</span>
                  <span class="meta-value">{{ paper.questionCount }}题</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">总分：</span>
                  <span class="meta-value">{{ paper.totalScore }}分</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">及格分：</span>
                  <span class="meta-value">{{ paper.passScore }}分</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">考试时长：</span>
                  <span class="meta-value">{{ paper.durationMinutes }}分钟</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label">创建时间：</span>
                  <span class="meta-value">{{ paper.createdAt }}</span>
                </div>
              </div>
            </div>
          </el-card>
        </div>
        
        <el-empty v-else description="暂无试卷" />
        
        <!-- 分页 -->
        <div v-if="papers.length > 0" class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="getPaperList"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.paper-list-container {
  padding: 20px;
  min-height: 80vh;
}

.paper-list-card {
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

.papers-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.paper-card {
  transition: all 0.3s ease;
}

.paper-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 20px rgba(0, 0, 0, 0.1);
}

.paper-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.paper-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.paper-info {
  margin-top: 15px;
}

.paper-description {
  margin: 0 0 15px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.paper-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.meta-item {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .papers-grid {
    grid-template-columns: 1fr;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .paper-card-header {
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