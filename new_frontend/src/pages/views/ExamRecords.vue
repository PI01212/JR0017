<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElCard, ElButton, ElEmpty, ElLoading, ElAlert, ElTable, ElTableColumn, ElPagination, ElDialog, ElDescriptions, ElDescriptionsItem, ElTag } from 'element-plus'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'
import { getPaperSimple } from '@/api/exam'

const router = useRouter()
const authStore = useAuthStore()

const records = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const error = ref(null)

const showDetailDialog = ref(false)
const currentRecord = ref(null)
const recordDetail = ref(null)
const detailLoading = ref(false)

// 试卷列表
const paperList = ref([])
const paperLoading = ref(false)

// 获取考试记录列表
const getRecords = async () => {
  loading.value = true
  error.value = null
  try {
    const response = await fetch(`http://localhost:9092/student/exam/records?pageNum=${currentPage.value}&pageSize=${pageSize.value}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      }
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        records.value = data.data.rows
        total.value = data.data.total
      } else {
        error.value = '获取考试记录失败：' + data.message
        ElMessage.error('获取考试记录失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.warning('后端服务暂不可用，显示模拟数据')
    // 使用模拟数据
    records.value = mockRecords
    total.value = mockRecords.length
  } finally {
    loading.value = false
  }
}

// 查看考试详情
const viewRecordDetail = async (record) => {
  currentRecord.value = record
  detailLoading.value = true
  try {
    const response = await fetch(`http://localhost:9092/student/exam/record/${record.id}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      }
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        recordDetail.value = data.data
        showDetailDialog.value = true
      } else {
        ElMessage.error('获取考试详情失败：' + data.message)
      }
    } else {
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    ElMessage.error('无法连接到服务器')
  } finally {
    detailLoading.value = false
  }
}

// 处理页码变化
const handlePageChange = (page) => {
  currentPage.value = page
  getRecords()
}

// 处理每页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  getRecords()
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 根据paperId获取试卷名称
const getPaperTitle = (paperId) => {
  if (!paperId || paperList.value.length === 0) {
    return '未知试卷'
  }
  const paper = paperList.value.find(p => p.id === paperId)
  return paper ? paper.title : '未知试卷'
}

// 格式化状态
const formatStatus = (status) => {
  switch (status) {
    case 0:
      return { label: '进行中', type: 'warning' }
    case 1:
      return { label: '已完成', type: 'success' }
    case 2:
      return { label: '已超时', type: 'danger' }
    case 3:
      return { label: '已完成', type: 'success' }
    default:
      return { label: '未知', type: 'info' }
  }
}

// 模拟数据
const mockRecords = [
  {
    id: 1,
    paperId: 1,
    paperTitle: '2026年春季综合模拟考',
    startTime: '2026-03-14 14:00:00',
    endTime: '2026-03-14 15:30:00',
    durationMinutes: 90,
    score: 85.00,
    status: 1,
    createdAt: '2026-03-14 14:00:00'
  },
  {
    id: 2,
    paperId: 4,
    paperTitle: 'bbbbbb',
    startTime: '2026-03-15 09:00:00',
    endTime: '2026-03-15 10:30:00',
    durationMinutes: 90,
    score: 78.50,
    status: 1,
    createdAt: '2026-03-15 09:00:00'
  }
]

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

// 生命周期钩子
onMounted(() => {
  getRecords()
  getPaperList()
})
</script>

<template>
  <div class="exam-records-container">
    <el-card class="exam-records-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>考试记录</h2>
          <el-button type="primary" @click="getRecords">
            刷新记录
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
        <!-- 考试记录列表 -->
        <el-table
          v-if="records.length > 0"
          :data="records"
          style="width: 100%"
          border
        >
          <el-table-column
            label="试卷名称"
            width="300"
          >
            <template #default="scope">
              {{ scope.row.paperTitle || getPaperTitle(scope.row.paperId) }}
            </template>
          </el-table-column>
          <el-table-column
            prop="startTime"
            label="开始时间"
            width="180"
          >
            <template #default="scope">
              {{ formatDate(scope.row.startTime) }}
            </template>
          </el-table-column>
          <el-table-column
            prop="score"
            label="得分"
            width="100"
          >
            <template #default="scope">
              {{ scope.row.score }}分
            </template>
          </el-table-column>
          <el-table-column
            prop="status"
            label="状态"
            width="100"
          >
            <template #default="scope">
              <el-tag :type="formatStatus(scope.row.status).type">
                {{ formatStatus(scope.row.status).label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column
            label="操作"
            width="120"
            fixed="right"
          >
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                @click="viewRecordDetail(scope.row)"
              >
                查看详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <el-empty v-else description="暂无考试记录" />
        
        <!-- 分页 -->
        <div v-if="records.length > 0" class="pagination-container">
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
      </div>
    </el-card>
    
    <!-- 考试详情对话框 -->
    <el-dialog
      v-model="showDetailDialog"
      :title="`考试详情 - ${currentRecord?.paperTitle || getPaperTitle(currentRecord?.paperId)}`"
      width="80%"
      :close-on-click-modal="false"
    >
      <div v-loading="detailLoading" element-loading-text="加载中...">
        <el-descriptions v-if="recordDetail" :column="2" border>
          <el-descriptions-item label="试卷名称">
            {{ recordDetail.paperName || currentRecord?.paperTitle || getPaperTitle(currentRecord?.paperId) || '未知' }}
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">
            {{ formatDate(recordDetail.startTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">
            {{ formatDate(recordDetail.submitTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="用时">
            {{ Math.floor(recordDetail.usedSeconds / 60) }}分{{ recordDetail.usedSeconds % 60 }}秒
          </el-descriptions-item>
          <el-descriptions-item label="得分">
            {{ recordDetail.score }}分
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="formatStatus(recordDetail.status).type">
              {{ formatStatus(recordDetail.status).label }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="是否通过">
            <el-tag :type="recordDetail.isPassed === 1 ? 'success' : 'danger'">
              {{ recordDetail.isPassed === 1 ? '通过' : '未通过' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="尝试次数">
            {{ recordDetail.attemptNumber || 0 }}
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 试卷详情 -->
        <div v-if="currentRecord" class="paper-detail-section">
          <h3 style="margin: 20px 0 15px 0;">试卷详情</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="试卷ID">
              {{ currentRecord.paperId }}
            </el-descriptions-item>
            <el-descriptions-item label="试卷标题">
              {{ currentRecord.paperTitle || getPaperTitle(currentRecord.paperId) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 答题情况 -->
        <div v-if="recordDetail && recordDetail.answerDetails && recordDetail.answerDetails.length > 0" class="answers-section">
          <h3 style="margin: 20px 0 15px 0;">答题情况</h3>
          <el-table
            :data="recordDetail.answerDetails"
            style="width: 100%"
            border
          >
            <el-table-column
              prop="questionId"
              label="题目ID"
              width="100"
            />
            <el-table-column
              prop="questionContent"
              label="题目内容"
              min-width="300"
            />
            <el-table-column
              prop="userAnswer"
              label="我的答案"
              min-width="200"
            />
            <el-table-column
              prop="correctAnswer"
              label="正确答案"
              min-width="200"
            />
            <el-table-column
              prop="isCorrect"
              label="是否正确"
              width="100"
            >
              <template #default="scope">
                <el-tag :type="scope.row.isCorrect === 1 ? 'success' : 'danger'">
                  {{ scope.row.isCorrect === 1 ? '正确' : '错误' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column
              prop="scoreObtained"
              label="得分"
              width="100"
            />
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.exam-records-container {
  padding: 20px;
  min-height: 80vh;
}

.exam-records-card {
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

.answers-section {
  margin-top: 20px;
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