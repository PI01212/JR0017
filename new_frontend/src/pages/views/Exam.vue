<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElButton, ElCard, ElAlert, ElRadio, ElRadioGroup, ElCheckbox, ElCheckboxGroup, ElProgress } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const sessionId = ref(route.query.sessionId)
const recordId = ref(null)
const questions = ref([])
const answers = ref({})
const loading = ref(false)
const error = ref(null)
const timeLeft = ref(0) // 剩余时间（秒）
const examStarted = ref(false)
const examSubmitted = ref(false)
let countdownTimer = null

// 计算属性：考试状态
const examStatus = computed(() => {
  if (!examStarted.value) return '未开始'
  if (examSubmitted.value) return '已提交'
  return '进行中'
})

// 格式化时间（秒）为时分秒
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

// 开始考试
const startExam = async () => {
  if (!sessionId.value) {
    ElMessage.error('缺少考试场次ID')
    return
  }

  loading.value = true
  try {
    const response = await fetch(`http://localhost:9092/exam/student/start?sessionId=${sessionId.value}`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        recordId.value = data.data.recordId
        timeLeft.value = data.data.durationMinutes * 60 // 转换为秒
        ElMessage.success('考试开始')
        examStarted.value = true
        // 启动倒计时
        startCountdown()
        // 获取试题
        await getQuestions()
      } else {
        error.value = '开始考试失败：' + data.message
        ElMessage.error('开始考试失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.error('无法连接到服务器')
  } finally {
    loading.value = false
  }
}

// 获取试题
const getQuestions = async () => {
  if (!recordId.value) {
    ElMessage.error('缺少考试记录ID')
    return
  }

  loading.value = true
  try {
    const response = await fetch(`http://localhost:9092/exam/student/questions?recordId=${recordId.value}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        questions.value = data.data
        // 初始化答案对象
        questions.value.forEach(question => {
          answers.value[question.id] = ''
        })
      } else {
        error.value = '获取试题失败：' + data.message
        ElMessage.error('获取试题失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.error('无法连接到服务器')
  } finally {
    loading.value = false
  }
}

// 保存答案
const saveAnswers = async () => {
  if (!recordId.value) {
    ElMessage.error('缺少考试记录ID')
    return
  }

  loading.value = true
  try {
    // 准备答案数据
    const answerItems = Object.entries(answers.value).map(([questionId, answer]) => ({
      questionId: parseInt(questionId),
      answer: answer,
      timeSpent: 0 // 简化处理，实际应该计算每题花费的时间
    }))

    const response = await fetch(`http://localhost:9092/exam/student/saveAnswers/${recordId.value}`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ answers: answerItems })
    })

    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        ElMessage.success('答案保存成功')
      } else {
        error.value = '保存答案失败：' + data.message
        ElMessage.error('保存答案失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.error('无法连接到服务器')
  } finally {
    loading.value = false
  }
}

// 提交考试
const submitExam = async () => {
  if (!recordId.value) {
    ElMessage.error('缺少考试记录ID')
    return
  }

  loading.value = true
  try {
    const response = await fetch(`http://localhost:9092/exam/student/submit/${recordId.value}`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${authStore.userToken}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.ok) {
      const data = await response.json()
      if (data.code === 200) {
        ElMessage.success('考试提交成功')
        examSubmitted.value = true
        // 停止倒计时
        stopCountdown()
        // 跳转到考试结果页面或返回考试场次列表
        setTimeout(() => {
          router.push('/exam-sessions')
        }, 2000)
      } else {
        error.value = '提交考试失败：' + data.message
        ElMessage.error('提交考试失败')
      }
    } else {
      error.value = '网络请求失败：' + response.status
      ElMessage.error('网络请求失败')
    }
  } catch (err) {
    console.error('Error:', err)
    error.value = '无法连接到服务器，请检查网络或稍后重试'
    ElMessage.error('无法连接到服务器')
  } finally {
    loading.value = false
  }
}

// 处理答案变化
const handleAnswerChange = (questionId, value) => {
  answers.value[questionId] = value
}

// 处理时间结束
const handleTimeUp = () => {
  ElMessage.warning('考试时间结束，自动提交')
  submitExam()
}

// 生命周期钩子，组件挂载后检查参数
onMounted(() => {
  if (sessionId.value) {
    startExam()
  } else {
    error.value = '缺少考试场次ID'
    ElMessage.error('缺少考试场次ID')
  }
})

// 生命周期钩子，组件卸载时停止倒计时
onUnmounted(() => {
  stopCountdown()
})
</script>

<template>
  <div class="exam-container">
    <el-card class="exam-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>考试页面</h2>
          <div class="exam-info">
            <span class="status">{{ examStatus }}</span>
            <div v-if="examStarted && !examSubmitted" class="countdown">
              剩余时间：{{ formatTime(timeLeft) }}
            </div>
          </div>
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
        <!-- 考试内容 -->
        <div v-if="examStarted && questions.length > 0" class="exam-content">
          <!-- 题目列表 -->
          <div class="questions-list">
            <div v-for="(question, index) in questions" :key="question.id" class="question-item">
              <h3 class="question-title">
                {{ index + 1 }}. {{ question.title }}
                <span class="question-score">({{ question.score }}分)</span>
              </h3>
              
              <!-- 单选题 -->
              <div v-if="question.type === 1" class="question-options">
                <el-radio-group v-model="answers[question.id]" @change="handleAnswerChange(question.id, $event)">
                  <el-radio v-for="(option, optIndex) in question.options" :key="optIndex" :value="option.value">
                    {{ option.label }}. {{ option.text }}
                  </el-radio>
                </el-radio-group>
              </div>
              
              <!-- 多选题 -->
              <div v-else-if="question.type === 2" class="question-options">
                <el-checkbox-group v-model="answers[question.id]" @change="handleAnswerChange(question.id, $event)">
                  <el-checkbox v-for="(option, optIndex) in question.options" :key="optIndex" :label="option.value">
                    {{ option.label }}. {{ option.text }}
                  </el-checkbox>
                </el-checkbox-group>
              </div>
              
              <!-- 简答题 -->
              <div v-else-if="question.type === 3" class="question-answer">
                <textarea
                  v-model="answers[question.id]"
                  rows="4"
                  placeholder="请输入答案"
                  @input="handleAnswerChange(question.id, $event)"
                  class="custom-textarea"
                />
              </div>
            </div>
          </div>
          
          <!-- 操作按钮 -->
          <div class="exam-actions" v-if="!examSubmitted">
            <el-button type="primary" @click="saveAnswers">保存答案</el-button>
            <el-button type="success" @click="submitExam">提交考试</el-button>
          </div>
        </div>
        
        <!-- 未开始状态 -->
        <div v-else-if="!examStarted" class="exam-status">
          <el-empty description="考试准备中..." />
        </div>
        
        <!-- 已提交状态 -->
        <div v-else-if="examSubmitted" class="exam-status">
          <el-empty description="考试已提交" />
          <el-button type="primary" @click="router.push('/exam-sessions')">返回考试列表</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.exam-container {
  padding: 20px;
  min-height: 80vh;
}

.exam-card {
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

.exam-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.status {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  background-color: #ecf5ff;
  color: #409eff;
}

.countdown {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  background-color: #fef0f0;
  color: #f56c6c;
  min-width: 120px;
  text-align: center;
}

.exam-content {
  margin-top: 20px;
}

.questions-list {
  margin-bottom: 30px;
}

.question-item {
  margin-bottom: 25px;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.question-title {
  margin: 0 0 15px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.question-score {
  font-size: 14px;
  color: #67c23a;
  margin-left: 10px;
}

.question-options {
  margin-left: 20px;
}

.question-options .el-radio,
.question-options .el-checkbox {
  display: block;
  margin-bottom: 10px;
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

.exam-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.exam-status {
  text-align: center;
  padding: 60px 0;
}

.exam-status .el-button {
  margin-top: 20px;
}
</style>