<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElCard, ElButton, ElEmpty, ElLoading, ElAlert, ElTag, ElDivider } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'
import { getPaperSimple } from '@/api/exam'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const paperId = ref(route.params.id)
const paper = ref(null)
const questions = ref([])
const loading = ref(false)
const error = ref(null)

// 试卷列表
const paperList = ref([])
const paperLoading = ref(false)

// 获取试卷详情和题目
const getPaperQuestions = async () => {
  if (!paperId.value) {
    error.value = '缺少试卷ID'
    ElMessage.error('缺少试卷ID')
    return
  }

  loading.value = true
  error.value = null
  try {
    const response = await fetch(`http://localhost:9092/exam/paper-question-rel/get-paper-questions/${paperId.value}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      }
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        // 处理题目数据，解析options字段
        questions.value = data.data.map(question => {
          try {
            // 解析options JSON字符串
            question.options = JSON.parse(question.options)
          } catch (e) {
            console.error('解析options失败:', e)
            question.options = []
          }
          return question
        })
        // 按orderNum排序
        questions.value.sort((a, b) => a.orderNum - b.orderNum)
        // 生成试卷信息
        if (questions.value.length > 0) {
          paper.value = {
            id: paperId.value,
            title: getPaperTitle(Number(paperId.value)),
            questionCount: questions.value.length,
            totalScore: questions.value.reduce((sum, q) => sum + q.assignedScore, 0),
            passScore: Math.round(questions.value.reduce((sum, q) => sum + q.assignedScore, 0) * 0.6),
            status: 1,
            createdAt: questions.value[0].createdAt
          }
        }
      } else {
        error.value = '获取试卷详情失败：' + data.message
        ElMessage.error('获取试卷详情失败')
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
    paper.value = mockPaper
    questions.value = mockQuestions
  } finally {
    loading.value = false
  }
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

// 根据paperId获取试卷名称
const getPaperTitle = (paperId) => {
  if (!paperId || paperList.value.length === 0) {
    return '未知试卷'
  }
  const paperItem = paperList.value.find(p => p.id === paperId)
  return paperItem ? paperItem.title : '未知试卷'
}

// 返回试卷列表
const goBack = () => {
  router.push('/paper-list')
}

// 模拟数据，用于后端服务不可用时展示
const mockPaper = {
  id: 1,
  title: '2026年春季综合模拟考',
  subjectId: 2,
  totalScore: 40.00,
  passScore: 24.00,
  durationMinutes: 70,
  questionCount: 4,
  status: 1,
  createdBy: 2,
  createdAt: '2026-03-14'
}

const mockQuestions = [
  {
    relId: 8,
    paperId: 4,
    questionId: 6,
    questionContent: '简述 Java 中 "==" 和 "equals()" 的区别。',
    questionType: 5,
    questionScore: 10.00,
    assignedScore: 0.00,
    orderNum: 2,
    options: [],
    answer: '==比较地址，equals比较内容',
    analysis: '==对于基本类型比较值，引用类型比较内存地址；equals默认比较地址，但常被重写用于比较内容',
    createdAt: '2026-03-14',
    updatedAt: '2026-03-14'
  },
  {
    relId: 9,
    paperId: 4,
    questionId: 5,
    questionContent: 'Java程序的入口方法是 ______ 。',
    questionType: 4,
    questionScore: 5.00,
    assignedScore: 0.00,
    orderNum: 3,
    options: [],
    answer: 'main',
    analysis: 'public static void main(String[] args)',
    createdAt: '2026-03-14',
    updatedAt: '2026-03-14'
  },
  {
    relId: 10,
    paperId: 4,
    questionId: 4,
    questionContent: '以下哪些是Java的基本数据类型？',
    questionType: 2,
    questionScore: 10.00,
    assignedScore: 0.00,
    orderNum: 4,
    options: [
      { key: 'A', val: 'int' },
      { key: 'B', val: 'String' },
      { key: 'C', val: 'boolean' },
      { key: 'D', val: 'Integer' }
    ],
    answer: 'A,C',
    analysis: 'String和Integer是引用类型/包装类，int和boolean是基本类型',
    createdAt: '2026-03-14',
    updatedAt: '2026-03-14'
  },
  {
    relId: 11,
    paperId: 4,
    questionId: 1,
    questionContent: '函数 f(x) = x^2 在 x=2 处的导数是？',
    questionType: 1,
    questionScore: 5.00,
    assignedScore: 0.00,
    orderNum: 5,
    options: [
      { key: 'A', val: '2' },
      { key: 'B', val: '4' },
      { key: 'C', val: '3' },
      { key: 'D', val: '1' }
    ],
    answer: 'B',
    analysis: "f'(x)=2x, f'(2)=4",
    createdAt: '2026-03-14',
    updatedAt: '2026-03-14'
  },
  {
    relId: 12,
    paperId: 4,
    questionId: 2,
    questionContent: '所有的素数都是奇数。',
    questionType: 3,
    questionScore: 5.00,
    assignedScore: 0.00,
    orderNum: 6,
    options: [],
    answer: '错',
    analysis: '2是素数但不是奇数',
    createdAt: '2026-03-14',
    updatedAt: '2026-03-14'
  },
  {
    relId: 13,
    paperId: 4,
    questionId: 3,
    questionContent: 'Java中，哪个关键字用于继承类？',
    questionType: 1,
    questionScore: 5.00,
    assignedScore: 0.00,
    orderNum: 7,
    options: [
      { key: 'A', val: 'implements' },
      { key: 'B', val: 'extends' },
      { key: 'C', val: 'inherits' },
      { key: 'D', val: 'using' }
    ],
    answer: 'B',
    analysis: '类继承使用extends，接口实现使用implements',
    createdAt: '2026-03-14',
    updatedAt: '2026-03-14'
  }
]

// 生命周期钩子，组件挂载后获取数据
onMounted(() => {
  getPaperList()
  getPaperQuestions()
})
</script>

<template>
  <div class="paper-detail-container">
    <el-card class="paper-detail-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>试卷详情</h2>
          <el-button type="primary" @click="goBack">
            返回列表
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
        <!-- 试卷信息 -->
        <div v-if="paper" class="paper-info">
          <h3 class="paper-title">{{ paper.title || getPaperTitle(Number(paperId)) }}</h3>
          <div class="paper-meta">
            <div class="meta-row">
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
                <span class="meta-label">状态：</span>
                <el-tag :type="paper.status === 1 ? 'success' : 'info'">
                  {{ paper.status === 1 ? '已发布' : paper.status === 0 ? '草稿' : '归档' }}
                </el-tag>
              </div>
              <div class="meta-item">
                <span class="meta-label">创建时间：</span>
                <span class="meta-value">{{ paper.createdAt }}</span>
              </div>
            </div>
          </div>
          
          <el-divider />
          
          <!-- 题目列表 -->
          <div class="questions-section">
            <h3>题目列表</h3>
            <div v-if="questions.length > 0" class="questions-list">
              <div
                v-for="(question, index) in questions"
                :key="question.id"
                class="question-item"
              >
                <div class="question-header">
                  <h4 class="question-title">
                    {{ index + 1 }}. 
                    <span v-if="question.questionType === 1">单选题</span>
                    <span v-else-if="question.questionType === 2">多选题</span>
                    <span v-else-if="question.questionType === 3">判断题</span>
                    <span v-else-if="question.questionType === 4">填空题</span>
                    <span v-else-if="question.questionType === 5">简答题</span>
                    <span v-else>其他题型</span>
                    <span class="question-score">({{ question.questionScore }}分)</span>
                  </h4>
                </div>
                
                <div class="question-content">
                  <p class="question-text">{{ question.questionContent }}</p>
                  
                  <!-- 选项 -->
                  <div v-if="question.options && question.options.length > 0" class="question-options">
                    <div
                      v-for="(option, optIndex) in question.options"
                      :key="optIndex"
                      class="option-item"
                    >
                      <span class="option-label">{{ option.key }}.</span>
                      <span class="option-text">{{ option.val }}</span>
                    </div>
                  </div>
                  
                  <!-- 答案和解析 -->
                  <div class="question-answer-analysis">
                    <div class="answer-item">
                      <span class="answer-label">答案：</span>
                      <span class="answer-value">{{ question.answer }}</span>
                    </div>
                    <div class="analysis-item">
                      <span class="analysis-label">解析：</span>
                      <span class="analysis-value">{{ question.analysis }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <el-empty v-else description="暂无题目" />
          </div>
        </div>
        
        <el-empty v-else description="暂无试卷信息" />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.paper-detail-container {
  padding: 20px;
  min-height: 80vh;
}

.paper-detail-card {
  margin: 0 auto;
  max-width: 1000px;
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

.paper-info {
  margin-top: 20px;
}

.paper-title {
  margin: 0 0 20px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  text-align: center;
}

.paper-meta {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.meta-row {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.meta-label {
  color: #909399;
  font-size: 14px;
  min-width: 80px;
}

.meta-value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.questions-section {
  margin-top: 30px;
}

.questions-section h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #303133;
}

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-item {
  background-color: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.question-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.question-header {
  margin-bottom: 15px;
}

.question-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.question-score {
  font-size: 14px;
  color: #67c23a;
  margin-left: 10px;
}

.question-content {
  margin-left: 20px;
}

.question-text {
  margin: 0 0 15px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.question-options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  font-size: 14px;
}

.option-label {
  font-weight: 600;
  color: #303133;
  min-width: 20px;
}

.option-text {
  color: #606266;
  flex: 1;
}

.question-answer-analysis {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #e4e7ed;
}

.answer-item,
.analysis-item {
  margin-bottom: 8px;
  font-size: 14px;
}

.answer-label,
.analysis-label {
  font-weight: 600;
  color: #303133;
  margin-right: 8px;
}

.answer-value {
  color: #67c23a;
  font-weight: 500;
}

.analysis-value {
  color: #409eff;
  line-height: 1.5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .meta-row {
    grid-template-columns: 1fr;
  }
  
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .paper-title {
    font-size: 20px;
  }
  
  .question-content {
    margin-left: 0;
  }
}
</style>