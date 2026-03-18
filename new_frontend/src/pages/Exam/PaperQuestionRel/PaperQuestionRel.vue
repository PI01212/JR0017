<template>
  <div class="paper-question-rel-container">
    <h2>试卷题目管理</h2>
    
    <!-- 操作区 -->
    <div class="operation-bar">
      <el-select v-model="selectedPaperId" placeholder="选择试卷" style="width: 300px; margin-right: 10px" @change="loadPaperQuestions">
        <el-option label="请选择试卷" value="" />
        <el-option v-for="paper in paperList" :key="paper.id" :label="paper.title" :value="paper.id" />
      </el-select>
      <el-button type="success" @click="openAddQuestionDialog" :disabled="!selectedPaperId">添加题目</el-button>
    </div>
    
    <!-- 题目列表 -->
    <div v-if="paperQuestions.length > 0" class="questions-section">
      <h3>{{ currentPaperTitle }} - 题目列表</h3>
      <el-table :data="paperQuestions" style="width: 100%">
        <el-table-column prop="orderNum" label="序号" width="80" />
        <el-table-column prop="questionId" label="题目ID" width="100" />
        <el-table-column label="题目类型" width="120">
          <template #default="scope">
            {{ getQuestionTypeName(scope.row.questionType) }}
          </template>
        </el-table-column>
        <el-table-column prop="questionContent" label="题目内容" />
        <el-table-column prop="questionScore" label="分值" width="100" />
        <el-table-column prop="assignedScore" label="分配分数" width="120" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="removeQuestion(scope.row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div v-else-if="selectedPaperId" class="empty-state">
      <el-empty description="该试卷暂无题目" />
    </div>
    
    <!-- 添加题目对话框 -->
    <el-dialog
      v-model="addQuestionVisible"
      title="添加题目到试卷"
      width="900px"
    >
      <div class="question-select-search">
        <el-select v-model="questionSelectForm.type" placeholder="题目类型" style="width: 120px; margin-right: 10px">
          <el-option label="全部类型" value="" />
          <el-option label="单选题" value="1" />
          <el-option label="多选题" value="2" />
          <el-option label="判断题" value="3" />
          <el-option label="填空题" value="4" />
          <el-option label="简答题" value="5" />
        </el-select>
        <el-input
          v-model="questionSelectForm.keyword"
          placeholder="题目内容"
          style="width: 300px; margin-right: 10px"
          clearable
        />
        <el-button type="primary" @click="getSelectableQuestions">搜索</el-button>
      </div>
      <el-table
        :data="selectableQuestions"
        style="width: 100%"
        @selection-change="handleQuestionSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="类型" width="100">
          <template #default="scope">
            {{ getQuestionTypeName(scope.row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="content" label="题目内容" />
        <el-table-column prop="score" label="默认分值" width="100" />
      </el-table>
      <div class="question-select-footer">
        <el-button @click="addQuestionVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddQuestions">确认添加</el-button>
      </div>
    </el-dialog>

    <!-- 编辑题目对话框 -->
    <el-dialog
      v-model="editQuestionVisible"
      title="编辑试卷题目"
      width="500px"
    >
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="序号">
          <el-input-number v-model="editForm.orderNum" :min="1" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分数">
          <el-input-number v-model="editForm.score" :min="0" :step="0.5" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editQuestionVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEditForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getPaperList } from '@/api/exam'
import { getQuestionSimple } from '@/api/exam'
import { addQuestionsToPaper, removeQuestionsFromPaper, updateQuestionInPaper, getPaperQuestions } from '@/api/exam'

export default {
  name: 'PaperQuestionRel',
  data() {
    return {
      paperList: [],
      selectedPaperId: '',
      currentPaperTitle: '',
      paperQuestions: [],
      addQuestionVisible: false,
      editQuestionVisible: false,
      questionSelectForm: {
        type: '',
        keyword: ''
      },
      selectableQuestions: [],
      selectedQuestions: [],
      editForm: {
        id: null, // 关联表ID
        paperId: null,
        questionId: null,
        score: 0, // 分数
        orderNum: 1
      },
      loading: false
    }
  },
  mounted() {
    this.getPaperList()
  },
  methods: {
    async getPaperList() {
      try {
        const response = await getPaperList({ pageNum: 1, pageSize: 100 })
        this.paperList = response.data?.rows || []
      } catch (error) {
        console.error('获取试卷列表失败', error)
        this.$message.error('获取试卷列表失败')
      }
    },
    async loadPaperQuestions() {
      if (!this.selectedPaperId) {
        this.paperQuestions = []
        this.currentPaperTitle = ''
        return
      }
      
      this.loading = true
      try {
        const paper = this.paperList.find(p => p.id === Number(this.selectedPaperId))
        this.currentPaperTitle = paper ? paper.title : '未知试卷'
        
        const response = await getPaperQuestions(this.selectedPaperId)
        this.paperQuestions = response.data || []
      } catch (error) {
        console.error('获取试卷题目失败', error)
        this.$message.error('获取试卷题目失败')
      } finally {
        this.loading = false
      }
    },
    getQuestionTypeName(type) {
      const typeMap = {
        1: '单选题',
        2: '多选题',
        3: '判断题',
        4: '填空题',
        5: '简答题'
      }
      return typeMap[type] || '未知类型'
    },
    openAddQuestionDialog() {
      this.addQuestionVisible = true
      this.getSelectableQuestions()
    },
    async getSelectableQuestions() {
      this.loading = true
      try {
        const response = await getQuestionSimple()
        let questions = response.data || []
        
        if (this.questionSelectForm.type) {
          questions = questions.filter(q => q.type === Number(this.questionSelectForm.type))
        }
        
        if (this.questionSelectForm.keyword) {
          const keyword = this.questionSelectForm.keyword.toLowerCase()
          questions = questions.filter(q => q.content.toLowerCase().includes(keyword))
        }
        
        const existingQuestionIds = new Set(this.paperQuestions.map(q => q.questionId))
        this.selectableQuestions = questions.filter(q => !existingQuestionIds.has(q.id))
      } catch (error) {
        console.error('获取可选题目失败', error)
        this.$message.error('获取可选题目失败')
      } finally {
        this.loading = false
      }
    },
    handleQuestionSelectionChange(selection) {
      this.selectedQuestions = selection
    },
    async confirmAddQuestions() {
      if (this.selectedQuestions.length === 0) {
        this.$message.warning('请选择要添加的题目')
        return
      }
      
      const questionsToAdd = this.selectedQuestions.map(q => ({
        questionId: q.id,
        score: q.score
      }))
      
      this.loading = true
      try {
        await addQuestionsToPaper(this.selectedPaperId, questionsToAdd)
        this.$message.success('添加题目成功')
        this.addQuestionVisible = false
        this.loadPaperQuestions()
      } catch (error) {
        console.error('添加题目失败', error)
        this.$message.error('添加题目失败')
      } finally {
        this.loading = false
      }
    },
    openEditDialog(row) {
      this.editForm = {
        id: row.relId, // 关联表ID
        paperId: row.paperId,
        questionId: row.questionId,
        score: row.assignedScore, // 分数
        orderNum: row.orderNum
      }
      this.editQuestionVisible = true
    },
    async submitEditForm() {
      this.loading = true
      try {
        await updateQuestionInPaper(this.editForm)
        this.$message.success('更新题目成功')
        this.editQuestionVisible = false
        this.loadPaperQuestions()
      } catch (error) {
        console.error('更新题目失败', error)
        this.$message.error('更新题目失败')
      } finally {
        this.loading = false
      }
    },
    async removeQuestion(question) {
      this.$confirm('确定要从试卷中移除该题目吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        this.loading = true
        try {
          await removeQuestionsFromPaper(this.selectedPaperId, [question.questionId])
          this.$message.success('移除题目成功')
          this.loadPaperQuestions()
        } catch (error) {
          console.error('移除题目失败', error)
          this.$message.error('移除题目失败')
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.paper-question-rel-container {
  padding: 20px;
}

.operation-bar {
  margin-bottom: 20px;
}

.questions-section {
  margin-top: 20px;
}

.questions-section h3 {
  margin-bottom: 15px;
  color: #303133;
}

.empty-state {
  margin-top: 40px;
  text-align: center;
}

.question-select-search {
  margin-bottom: 20px;
}

.question-select-footer {
  margin-top: 20px;
  text-align: right;
}
</style>
