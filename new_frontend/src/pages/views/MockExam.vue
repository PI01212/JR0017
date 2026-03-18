<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElCard, ElButton, ElEmpty, ElLoading, ElAlert, ElRadio, ElRadioGroup, ElCheckbox, ElCheckboxGroup, ElProgress, ElDialog, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'

const router = useRouter()
const authStore = useAuthStore()

const papers = ref([])
const selectedPaperId = ref(null)
const loading = ref(false)
const error = ref(null)
const showExamDialog = ref(false)

// 考试相关状态
const examStarted = ref(false)
const examSubmitted = ref(false)
const questions = ref([])
const answers = ref({})
const timeLeft = ref(0)
let countdownTimer = null

// 计算属性：是否可以开始考试
const canStartExam = computed(() => {
  return selectedPaperId.value !== null
})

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
        page: 1,
        pageSize: 100
      })
    })
    
    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        // 过滤状态为1的试卷
        papers.value = data.data.rows.filter(paper => paper.status === 1)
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
    // 使用模拟数据
    papers.value = mockPapers
  } finally {
    loading.value = false
  }
}

// 开始考试
const startExam = async () => {
  if (!selectedPaperId.value) {
    ElMessage.error('请选择试卷')
    return
  }

  loading.value = true
  try {
    // 调用开始考试接口
    const startResponse = await fetch('http://localhost:9092/student/exam/start', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        paperId: selectedPaperId.value
      })
    })
    
    if (startResponse.ok) {
      const startData = await startResponse.json()
      if (startData.code === 200) {
        const recordId = startData.data.recordId
        // 获取试卷题目
        const questionsResponse = await fetch(`http://localhost:9092/exam/paper-question-rel/get-paper-questions/${selectedPaperId.value}`, {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${authStore.userToken}`,
            'Content-Type': 'application/json'
          }
        })
        
        if (questionsResponse.ok) {
          const questionsData = await questionsResponse.json()
          if (questionsData.code === 200) {
            // 处理题目数据
            questions.value = questionsData.data.map(question => {
              try {
                question.options = JSON.parse(question.options)
              } catch (e) {
                console.error('解析options失败:', e)
                question.options = []
              }
              return question
            })
            // 按orderNum排序
            questions.value.sort((a, b) => a.orderNum - b.orderNum)
            // 初始化答案
            answers.value = {}
            questions.value.forEach(question => {
              // 为多选题初始化空数组，其他题型初始化空字符串
              answers.value[question.questionId] = question.questionType === 2 ? [] : ''
            })
            // 设置考试时间（默认90分钟）
            timeLeft.value = 90 * 60
            // 显示考试对话框
            showExamDialog.value = true
            examStarted.value = true
            examSubmitted.value = false
            // 存储考试记录ID
            window.localStorage.setItem('examRecordId', recordId)
            // 启动倒计时
            startCountdown()
          } else {
            ElMessage.error('获取试卷题目失败')
          }
        } else {
          ElMessage.error('网络请求失败')
        }
      } else {
        ElMessage.error('开始考试失败：' + startData.message)
      }
    } else {
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    ElMessage.error('无法连接到服务器')
  } finally {
    loading.value = false
  }
}

// 格式化时间
const formatTime = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 开始倒计时
const startCountdown = () => {
  if (countdownTimer) clearInterval(countdownTimer)
  countdownTimer = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
    } else {
      clearInterval(countdownTimer)
      handleTimeUp()
    }
  }, 1000)
}

// 停止倒计时
const stopCountdown = () => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

// 时间结束处理
const handleTimeUp = () => {
  ElMessage.warning('考试时间结束，自动提交')
  submitExam()
}

// 处理答案变化
const handleAnswerChange = (questionId, value) => {
  answers.value[questionId] = value
}

// 提交考试
const submitExam = async () => {
  const recordId = window.localStorage.getItem('examRecordId')
  if (!recordId) {
    ElMessage.error('缺少考试记录ID')
    return
  }

  loading.value = true
  try {
    // 准备答案数据
    const userAnswers = Object.entries(answers.value).map(([questionId, answer]) => {
      // 找到对应的问题
      const question = questions.value.find(q => q.questionId === parseInt(questionId))
      let formattedAnswer = answer
      // 对于多选题，将数组转换为逗号分隔的字符串
      if (question && question.questionType === 2 && Array.isArray(answer)) {
        formattedAnswer = answer.join(',')
      }
      return {
        questionId: parseInt(questionId),
        answer: formattedAnswer
      }
    })

    // 调用提交试卷接口
    const response = await fetch('http://localhost:9092/student/exam/submit', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        recordId: parseInt(recordId),
        answers: userAnswers
      })
    })

    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        stopCountdown()
        examSubmitted.value = true
        ElMessage.success('考试提交成功')
        // 清除考试记录ID
        window.localStorage.removeItem('examRecordId')
        // 模拟提交结果
        setTimeout(() => {
          showExamDialog.value = false
          ElMessage.info('考试结果已保存')
        }, 2000)
      } else {
        ElMessage.error('提交考试失败：' + data.message)
      }
    } else {
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    ElMessage.error('无法连接到服务器')
  } finally {
    loading.value = false
  }
}

// 取消考试
const cancelExam = () => {
  if (examStarted.value && !examSubmitted.value) {
    ElMessageBox.confirm('确定要取消考试吗？未保存的答案将会丢失。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      stopCountdown()
      showExamDialog.value = false
      examStarted.value = false
      examSubmitted.value = false
      // 清除考试记录ID
      window.localStorage.removeItem('examRecordId')
    }).catch(() => {
      // 取消操作
    })
  } else {
    showExamDialog.value = false
    // 清除考试记录ID
    window.localStorage.removeItem('examRecordId')
  }
}

// 模拟数据
const mockPapers = [
  {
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
  },
  {
    id: 4,
    title: 'bbbbbb',
    subjectId: 1,
    totalScore: 100.00,
    passScore: 60.00,
    durationMinutes: 90,
    questionCount: 7,
    status: 1,
    createdBy: 1,
    createdAt: '2026-03-15'
  }
]

// 生命周期钩子
onMounted(() => {
  getPaperList()
})
</script>

<template>
  <div class="mock-exam-container">
    <el-card class="mock-exam-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>模拟考试</h2>
          <el-button type="primary" @click="getPaperList">
            刷新试卷列表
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
        <!-- 试卷选择 -->
        <div v-if="papers.length > 0" class="paper-selection">
          <h3>选择试卷</h3>
          <el-radio-group v-model="selectedPaperId" class="paper-radio-group">
            <el-card
              v-for="paper in papers"
              :key="paper.id"
              shadow="hover"
              class="paper-card"
            >
              <el-radio :value="paper.id">
                <div class="paper-info">
                  <h4 class="paper-title">{{ paper.title }}</h4>
                  <div class="paper-meta">
                    <span class="meta-item">题目数量：{{ paper.questionCount }}题</span>
                    <span class="meta-item">总分：{{ paper.totalScore }}分</span>
                    <span class="meta-item">考试时长：{{ paper.durationMinutes }}分钟</span>
                    <span class="meta-item">创建时间：{{ paper.createdAt }}</span>
                  </div>
                </div>
              </el-radio>
            </el-card>
          </el-radio-group>
          
          <div class="start-exam-container">
            <el-button type="success" size="large" :disabled="!canStartExam" @click="startExam">
              开始考试
            </el-button>
          </div>
        </div>
        
        <el-empty v-else description="暂无可用试卷" />
      </div>
    </el-card>
    
    <!-- 考试对话框 -->
    <el-dialog
      v-model="showExamDialog"
      title="模拟考试"
      width="90%"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :before-close="cancelExam"
    >
      <!-- 考试头部 -->
      <div class="exam-header">
        <div class="exam-info">
          <h3>考试中</h3>
          <div class="countdown">
            剩余时间：{{ formatTime(timeLeft) }}
          </div>
        </div>
      </div>
      
      <!-- 考试内容 -->
      <div v-if="examStarted && questions.length > 0" class="exam-content">
        <div class="questions-list">
          <div
            v-for="(question, index) in questions"
            :key="question.questionId"
            class="question-item"
          >
            <div class="question-header">
              <h4 class="question-title">
                {{ index + 1 }}. 
                <span v-if="question.questionType === 1">单选题</span>
                <span v-else-if="question.questionType === 2">多选题</span>
                <span v-else-if="question.questionType === 3">简答题</span>
                <span v-else-if="question.questionType === 4">填空题</span>
                <span v-else-if="question.questionType === 5">简述题</span>
                <span class="question-score">({{ question.questionScore }}分)</span>
              </h4>
            </div>
            
            <div class="question-content">
              <p class="question-text">{{ question.questionContent }}</p>
              
              <!-- 单选题 -->
              <div v-if="question.questionType === 1" class="question-options">
                <el-radio-group v-model="answers[question.questionId]" @change="handleAnswerChange(question.questionId, $event)">
                  <el-radio v-for="(option, optIndex) in question.options" :key="optIndex" :value="option.key">
                    {{ option.key }}. {{ option.val }}
                  </el-radio>
                </el-radio-group>
              </div>
              
              <!-- 多选题 -->
              <div v-else-if="question.questionType === 2" class="question-options">
                <el-checkbox-group v-model="answers[question.questionId]" @change="handleAnswerChange(question.questionId, $event)">
                  <el-checkbox v-for="(option, optIndex) in question.options" :key="optIndex" :value="option.key">
                    {{ option.key }}. {{ option.val }}
                  </el-checkbox>
                </el-checkbox-group>
              </div>
              
              <!-- 简答题 -->
              <div v-else-if="question.questionType === 3" class="question-answer">
                <textarea
                  v-model="answers[question.questionId]"
                  rows="4"
                  placeholder="请输入答案"
                  @input="handleAnswerChange(question.questionId, $event.target.value)"
                  class="custom-textarea"
                />
              </div>
              
              <!-- 填空题 -->
              <div v-else-if="question.questionType === 4" class="question-answer">
                <el-input
                  v-model="answers[question.questionId]"
                  placeholder="请输入答案"
                  @input="handleAnswerChange(question.questionId, $event)"
                  class="custom-input"
                />
              </div>
              
              <!-- 简述题 -->
              <div v-else-if="question.questionType === 5" class="question-answer">
                <textarea
                  v-model="answers[question.questionId]"
                  rows="4"
                  placeholder="请输入答案"
                  @input="handleAnswerChange(question.questionId, $event.target.value)"
                  class="custom-textarea"
                />
              </div>
            </div>
          </div>
        </div>
        
        <!-- 考试操作 -->
        <div class="exam-actions" v-if="!examSubmitted">
          <el-button @click="cancelExam">取消考试</el-button>
          <el-button type="primary" @click="submitExam">提交考试</el-button>
        </div>
        
        <!-- 考试完成 -->
        <div v-else class="exam-completed">
          <el-empty description="考试已完成" />
          <el-button type="primary" @click="cancelExam">返回</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.mock-exam-container {
  padding: 20px;
  min-height: 80vh;
}

.mock-exam-card {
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

.paper-selection {
  margin-top: 20px;
}

.paper-selection h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  color: #303133;
}

.paper-radio-group {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 30px;
}

.paper-card {
  transition: all 0.3s ease;
}

.paper-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 20px rgba(0, 0, 0, 0.1);
}

.paper-info {
  width: 100%;
}

.paper-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.paper-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  font-size: 14px;
  color: #606266;
}

.meta-item {
  display: flex;
  align-items: center;
}

.start-exam-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 考试对话框样式 */
.exam-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.exam-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.exam-info h3 {
  margin: 0;
  color: #303133;
}

.countdown {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  background-color: #fef0f0;
  color: #f56c6c;
}

.exam-content {
  max-height: 600px;
  overflow-y: auto;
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

.question-answer {
  margin-top: 10px;
}

.custom-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  resize: vertical;
  transition: border-color 0.3s;
}

.custom-textarea:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.custom-input {
  width: 100%;
  max-width: 400px;
  transition: border-color 0.3s;
}

.custom-input:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.exam-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.exam-completed {
  text-align: center;
  padding: 40px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .paper-meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
  
  .question-content {
    margin-left: 0;
  }
  
  .exam-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
}
</style>