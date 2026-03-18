<template>
  <div class="questions-container">
    <h2>题目管理</h2>
    
    <!-- 操作区 -->
    <div class="operation-bar">
      <el-button type="primary" @click="openCreateDialog">新增题目</el-button>
    </div>
    
    <!-- 搜索区 -->
    <div class="search-bar">
      <el-select v-model="searchForm.subjectId" placeholder="选择科目" style="width: 150px; margin-right: 10px">
        <el-option label="全部科目" value="" />
        <el-option v-for="subject in subjectList" :key="subject.id" :label="subject.name" :value="subject.id" />
      </el-select>
      <el-select v-model="searchForm.type" placeholder="题目类型" style="width: 150px; margin-right: 10px">
        <el-option label="全部类型" value="" />
        <el-option label="单选题" value="1" />
        <el-option label="多选题" value="2" />
        <el-option label="判断题" value="3" />
        <el-option label="填空题" value="4" />
        <el-option label="简答题" value="5" />
      </el-select>
      <el-input
        v-model="searchForm.keyword"
        placeholder="题目内容"
        style="width: 300px; margin-right: 10px"
        clearable
      />
      <el-button type="primary" @click="getQuestionList">搜索</el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="questionList" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="科目" width="120">
        <template #default="scope">
          {{ getSubjectName(scope.row.subjectId) }}
        </template>
      </el-table-column>
      <el-table-column label="类型" width="100">
        <template #default="scope">
          {{ getTypeName(scope.row.type) }}
        </template>
      </el-table-column>
      <el-table-column prop="content" label="题目内容" />
      <el-table-column label="选项" width="200">
        <template #default="scope">
          <div v-if="scope.row.options && scope.row.options !== '[]'" style="font-size: 12px; color: #606266;">
            {{ formatOptions(scope.row.options) }}
          </div>
          <div v-else style="font-size: 12px; color: #909399;">-</div>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="分值" width="80" />
      <el-table-column prop="difficulty" label="难度" width="80">
        <template #default="scope">
          <el-tag :type="getDifficultyType(scope.row.difficulty)">{{ getDifficultyText(scope.row.difficulty) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteQuestion(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="pageQuery.pageNum"
        v-model:page-size="pageQuery.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="所属科目">
          <el-select v-model="formData.subjectId" placeholder="选择科目" style="width: 100%">
            <el-option v-for="subject in subjectList" :key="subject.id" :label="subject.name" :value="subject.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目类型">
          <el-select v-model="formData.type" placeholder="选择类型" style="width: 100%" @change="handleTypeChange">
            <el-option label="单选题" value="1" />
            <el-option label="多选题" value="2" />
            <el-option label="判断题" value="3" />
            <el-option label="填空题" value="4" />
            <el-option label="简答题" value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="3"
            placeholder="请输入题目内容"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item v-if="formData.type && [1, 2, 3].includes(Number(formData.type))" label="选项">
          <div v-for="(option, index) in formData.optionsList" :key="index" class="option-item">
            <el-input
              v-model="option.key"
              placeholder="选项字母（如A、B、C）"
              style="width: 80px; margin-right: 10px"
            />
            <el-input
              v-model="option.val"
              placeholder="选项内容"
              style="flex: 1; margin-right: 10px"
            />
            <el-button
              type="danger"
              size="small"
              @click="removeOption(index)"
              :disabled="formData.optionsList.length <= 2"
            >
              删除
            </el-button>
          </div>
          <el-button
            type="primary"
            size="small"
            @click="addOption"
            style="margin-top: 10px"
          >
            添加选项
          </el-button>
        </el-form-item>
        <el-form-item label="答案">
          <el-input v-model="formData.answer" placeholder="请输入答案" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分值">
          <el-input-number v-model="formData.score" :min="0.5" :max="100" :step="0.5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="formData.difficulty" placeholder="选择难度" style="width: 100%">
            <el-option label="简单" value="1" />
            <el-option label="中等" value="2" />
            <el-option label="困难" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="解析">
          <el-input
            v-model="formData.analysis"
            type="textarea"
            :rows="2"
            placeholder="请输入解析"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { createQuestion, getQuestionList, updateQuestion, deleteQuestion as deleteQuestionApi } from '@/api/exam'
import { getSubjectSimple } from '@/api/exam'

export default {
  name: 'Questions',
  data() {
    return {
      questionList: [],
      subjectList: [],
      total: 0,
      pageQuery: {
        pageNum: 1,
        pageSize: 10
      },
      searchForm: {
        subjectId: '',
        type: '',
        keyword: ''
      },
      dialogVisible: false,
      dialogTitle: '新增题目',
      formData: {
        id: null,
        subjectId: '',
        type: '',
        content: '',
        options: '',
        optionsList: [],
        answer: '',
        score: 1,
        difficulty: 1,
        analysis: ''
      },
      loading: false
    }
  },
  mounted() {
    this.getSubjectList()
    this.getQuestionList()
  },
  methods: {
    async getSubjectList() {
      try {
        const response = await getSubjectSimple()
        this.subjectList = response.data || []
      } catch (error) {
        console.error('获取科目列表失败', error)
      }
    },
    async getQuestionList() {
      this.loading = true
      try {
        const dto = {
          ...this.pageQuery,
          ...this.searchForm
        }
        const response = await getQuestionList(dto)
        this.questionList = response.data?.rows || []
        this.total = response.data?.total || 0
      } catch (error) {
        console.error('获取题目列表失败', error)
        this.$message.error('获取题目列表失败')
      } finally {
        this.loading = false
      }
    },
    getDifficultyType(difficulty) {
      const types = { 1: 'success', 2: 'warning', 3: 'danger' }
      return types[difficulty] || 'info'
    },
    getDifficultyText(difficulty) {
      const texts = { 1: '简单', 2: '中等', 3: '困难' }
      return texts[difficulty] || '未知'
    },
    formatOptions(options) {
      try {
        const optionsArray = JSON.parse(options)
        if (Array.isArray(optionsArray)) {
          return optionsArray.map(opt => `${opt.key}: ${opt.val}`).join('; ')
        }
        return options
      } catch (error) {
        return options
      }
    },
    getSubjectName(subjectId) {
      const subject = this.subjectList.find(s => s.id === subjectId)
      return subject ? subject.name : '未知科目'
    },
    getTypeName(type) {
      const typeMap = {
        1: '单选题',
        2: '多选题',
        3: '判断题',
        4: '填空题',
        5: '简答题'
      }
      return typeMap[type] || '未知类型'
    },
    addOption() {
      this.formData.optionsList.push({ key: '', val: '' })
    },
    removeOption(index) {
      this.formData.optionsList.splice(index, 1)
    },
    parseOptionsToJson() {
      if (this.formData.optionsList && this.formData.optionsList.length > 0) {
        this.formData.options = JSON.stringify(this.formData.optionsList)
      } else {
        this.formData.options = '[]'
      }
    },
    parseJsonToOptions() {
      if (this.formData.options) {
        try {
          const options = JSON.parse(this.formData.options)
          if (Array.isArray(options)) {
            this.formData.optionsList = options
          } else {
            this.formData.optionsList = []
          }
        } catch (error) {
          this.formData.optionsList = []
        }
      } else {
        this.formData.optionsList = []
      }
    },
    handleTypeChange(type) {
      this.formData.optionsList = []
      this.formData.options = '[]'
      
      if (type === '1') { // 单选题
        this.formData.optionsList = [
          { key: 'A', val: '' },
          { key: 'B', val: '' },
          { key: 'C', val: '' },
          { key: 'D', val: '' }
        ]
      } else if (type === '2') { // 多选题
        this.formData.optionsList = [
          { key: 'A', val: '' },
          { key: 'B', val: '' },
          { key: 'C', val: '' },
          { key: 'D', val: '' }
        ]
      } else if (type === '3') { // 判断题
        this.formData.optionsList = [
          { key: 'A', val: '正确' },
          { key: 'B', val: '错误' }
        ]
      }
    },
    openCreateDialog() {
      this.dialogTitle = '新增题目'
      this.formData = {
        id: null,
        subjectId: '',
        type: '',
        content: '',
        options: '[]',
        optionsList: [],
        answer: '',
        score: 1,
        difficulty: 1,
        analysis: ''
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑题目'
      this.formData = { ...row, optionsList: [] }
      this.parseJsonToOptions()
      this.dialogVisible = true
    },
    async submitForm() {
      if (!this.formData.subjectId) {
        this.$message.warning('请选择科目')
        return
      }
      if (!this.formData.type) {
        this.$message.warning('请选择题目类型')
        return
      }
      if (!this.formData.content) {
        this.$message.warning('请输入题目内容')
        return
      }
      if (!this.formData.answer) {
        this.$message.warning('请输入答案')
        return
      }
      if ([1, 2, 3].includes(Number(this.formData.type)) && this.formData.optionsList.length < 2) {
        this.$message.warning('请至少添加2个选项')
        return
      }
      
      // 将选项列表转换为JSON字符串
      this.parseOptionsToJson()
      
      this.loading = true
      try {
        // 严格按照 QuestionDTO 结构构建数据
        const dto = {
          subjectId: Number(this.formData.subjectId),
          type: Number(this.formData.type),
          content: this.formData.content,
          options: this.formData.options, // JSON string
          answer: this.formData.answer,
          score: this.formData.score,
          difficulty: Number(this.formData.difficulty),
          analysis: this.formData.analysis
        }
        
        console.log('提交的题目数据:', dto)
        
        if (this.formData.id) {
          dto.id = Number(this.formData.id)
          await updateQuestion(dto)
          this.$message.success('更新题目成功')
        } else {
          await createQuestion(dto)
          this.$message.success('新增题目成功')
        }
        this.dialogVisible = false
        this.getQuestionList()
      } catch (error) {
        console.error('提交题目失败', error)
        this.$message.error('提交题目失败')
      } finally {
        this.loading = false
      }
    },
    async deleteQuestion(id) {
      this.$confirm('确定要删除该题目吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        this.loading = true
        try {
          await deleteQuestionApi(id)
          this.$message.success('删除题目成功')
          this.getQuestionList()
        } catch (error) {
          console.error('删除题目失败', error)
          this.$message.error('删除题目失败')
        } finally {
          this.loading = false
        }
      })
    },
    handleSizeChange(size) {
      this.pageQuery.pageSize = size
      this.getQuestionList()
    },
    handleCurrentChange(current) {
      this.pageQuery.pageNum = current
      this.getQuestionList()
    }
  }
}
</script>

<style scoped>
.questions-container {
  padding: 20px;
}

.operation-bar {
  margin-bottom: 20px;
}

.search-bar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.option-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  background-color: #f9f9f9;
}

.option-item:hover {
  background-color: #f0f2f5;
}
</style>