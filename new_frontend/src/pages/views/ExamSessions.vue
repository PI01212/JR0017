<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElTable, ElTableColumn, ElButton, ElCard, ElEmpty, ElAlert, ElTag, ElPagination } from 'element-plus'
import { useAuthStore } from '@/utils/auth'
import { getSessionList, getPaperSimple } from '@/api/exam'

const authStore = useAuthStore()
const examSessions = ref([])
const loading = ref(false)
const error = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 试卷列表
const paperList = ref([])
const paperLoading = ref(false)

// 搜索参数
const searchParams = ref({
  subjectId: null,
  status: null,
  keyword: ''
})

// 获取考试场次列表
const getSessions = async () => {
  loading.value = true
  error.value = null
  try {
    const response = await getSessionList({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      ...searchParams.value
    })
    
    if (response.code === 200) {
      examSessions.value = response.data?.rows || []
      total.value = response.data?.total || 0
    } else {
      error.value = '获取考试场次失败：' + response.message
      ElMessage.error('获取考试场次失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.warning('后端服务暂不可用，显示模拟数据')
    // 使用模拟数据
    examSessions.value = mockSessions
    total.value = mockSessions.length
  } finally {
    loading.value = false
  }
}

// 处理页码变化
const handlePageChange = (page) => {
  currentPage.value = page
  getSessions()
}

// 处理每页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  getSessions()
}

// 格式化状态
const formatStatus = (status) => {
  switch (status) {
    case 0:
      return { label: '未开始', type: 'info' }
    case 1:
      return { label: '进行中', type: 'success' }
    case 2:
      return { label: '已结束', type: 'warning' }
    default:
      return { label: '未知', type: 'info' }
  }
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '未设置'
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取试卷列表
const getPaperList = async () => {
  paperLoading.value = true
  try {
    const response = await getPaperSimple()
    if (response.code === 200) {
      paperList.value = response.data || []
    } else {
      ElMessage.error('获取试卷列表失败')
    }
  } catch (error) {
    console.error('获取试卷列表失败:', error)
    ElMessage.error('获取试卷列表失败')
  } finally {
    paperLoading.value = false
  }
}

// 根据paperId获取试卷标题
const getPaperTitle = (paperId) => {
  if (!paperId || paperList.value.length === 0) {
    return '未知试卷'
  }
  const paper = paperList.value.find(p => p.id === paperId)
  return paper ? paper.title : '未知试卷'
}

// 模拟数据，用于后端服务不可用时展示
const mockSessions = [
  {
    id: 1,
    title: '2026年春季学期数学期末考试',
    paperTitle: '高等数学A卷',
    startTime: '2026-06-15 09:00:00',
    endTime: '2026-06-15 11:00:00',
    durationMinutes: 120,
    status: 1,
    statusDesc: '进行中'
  },
  {
    id: 2,
    title: '2026年春季学期英语期中考试',
    paperTitle: '大学英语四级模拟卷',
    startTime: '2026-04-20 14:00:00',
    endTime: '2026-04-20 16:00:00',
    durationMinutes: 120,
    status: 2,
    statusDesc: '已结束'
  },
  {
    id: 3,
    title: '2026年春季学期计算机基础考试',
    paperTitle: '计算机基础理论卷',
    startTime: null,
    endTime: null,
    durationMinutes: 90,
    status: 0,
    statusDesc: '未开始'
  }
]

// 生命周期钩子，组件挂载后获取数据
onMounted(() => {
  getPaperList()
  getSessions()
})
</script>

<template>
  <div class="exam-sessions-container">
    <el-card class="exam-sessions-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>考试场次管理</h2>
          <el-button type="primary" @click="getSessions">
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
      
      <el-loading v-loading="loading" element-loading-text="加载中...">
        <el-table v-if="examSessions.length > 0" :data="examSessions" style="width: 100%" stripe>
          <el-table-column prop="id" label="场次ID" width="100" />
          <el-table-column prop="title" label="考试名称" min-width="200" />
          <el-table-column label="试卷名称" width="180">
            <template #default="scope">
              {{ scope.row.paperTitle || getPaperTitle(scope.row.paperId) }}
            </template>
          </el-table-column>
          <el-table-column prop="startTime" label="开始时间" width="180">
            <template #default="scope">
              {{ formatDate(scope.row.startTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="endTime" label="结束时间" width="180">
            <template #default="scope">
              {{ formatDate(scope.row.endTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="durationMinutes" label="考试时长(分钟)" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="formatStatus(scope.row.status).type">
                {{ formatStatus(scope.row.status).label }}
              </el-tag>
            </template>
          </el-table-column>

        </el-table>
        
        <el-empty v-else description="暂无可用的考试场次" />
        
        <!-- 分页 -->
        <div v-if="examSessions.length > 0" class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </el-loading>
    </el-card>
  </div>
</template>

<style scoped>
.exam-sessions-container {
  padding: 20px;
  min-height: 80vh;
}

.exam-sessions-card {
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

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .pagination-container {
    justify-content: center;
  }
}
</style>
