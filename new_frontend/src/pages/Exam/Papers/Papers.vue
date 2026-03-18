<template>
  <div class="papers-container">
    <h2>试卷管理</h2>
    
    <!-- 操作区 -->
    <div class="operation-bar">
      <el-button type="primary" @click="openCreateDialog">新增试卷</el-button>
    </div>
    
    <!-- 搜索区 -->
    <div class="search-bar">
      <el-select v-model="searchForm.subjectId" placeholder="选择科目" style="width: 150px; margin-right: 10px">
        <el-option label="全部科目" value="" />
        <el-option v-for="subject in subjectList" :key="subject.id" :label="subject.name" :value="subject.id" />
      </el-select>
      <el-select v-model="searchForm.status" placeholder="状态" style="width: 120px; margin-right: 10px">
        <el-option label="全部状态" value="" />
        <el-option label="草稿" value="0" />
        <el-option label="发布" value="1" />
        <el-option label="归档" value="2" />
      </el-select>
      <el-input
        v-model="searchForm.keyword"
        placeholder="试卷标题"
        style="width: 300px; margin-right: 10px"
        clearable
      />
      <el-button type="primary" @click="getPaperList">搜索</el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="paperList" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="试卷标题" />
      <el-table-column label="科目" width="120">
        <template #default="scope">
          {{ getSubjectName(scope.row.subjectId) }}
        </template>
      </el-table-column>
      <el-table-column prop="passScore" label="及格分" width="100" />
      <el-table-column prop="durationMinutes" label="考试时长(分钟)" width="150" />
      <el-table-column prop="questionCount" label="题目数量" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="viewPaperDetail(scope.row.id)">详情</el-button>
          <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deletePaper(scope.row.id)">删除</el-button>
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
      <el-form :model="formData" label-width="120px">
        <el-form-item label="试卷标题">
          <el-input v-model="formData.title" placeholder="请输入试卷标题" style="width: 100%" />
        </el-form-item>
        <el-form-item label="所属科目">
          <el-select v-model="formData.subjectId" placeholder="选择科目" style="width: 100%">
            <el-option v-for="subject in subjectList" :key="subject.id" :label="subject.name" :value="subject.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="总分数">
          <el-input-number v-model="formData.totalScore" :min="0" :max="100" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="及格分数">
          <el-input-number v-model="formData.passScore" :min="0" :max="100" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="考试时长(分钟)">
          <el-input-number v-model="formData.durationMinutes" :min="5" :max="300" :step="5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="formData.status" style="width: 100%">
            <el-option label="草稿" value="0" />
            <el-option label="发布" value="1" />
            <el-option label="归档" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目配置" v-if="!formData.id">
          <el-button type="primary" @click="openQuestionSelectDialog">选择题目</el-button>
          <div v-if="formData.selectedQuestions && formData.selectedQuestions.length > 0" style="margin-top: 10px">
            <el-table :data="formData.selectedQuestions" style="width: 100%">
              <el-table-column prop="id" label="题目ID" width="80" />
              <el-table-column label="类型" width="100">
                <template #default="scope">
                  {{ getQuestionTypeName(scope.row.type) }}
                </template>
              </el-table-column>
              <el-table-column prop="content" label="题目内容" />
              <el-table-column prop="score" label="默认分值" width="100" />
              <el-table-column label="操作" width="80">
                <template #default="scope">
                  <el-button size="small" type="danger" @click="removeQuestion(scope.$index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 题目选择对话框 -->
    <el-dialog
      v-model="questionSelectVisible"
      title="选择题目"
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
        <el-button @click="questionSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmQuestionSelection">确认选择</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { createPaper, updatePaper, deletePaper as deletePaperApi, getPaperList, getPaperDetail } from '@/api/exam'
import { getSubjectSimple, getQuestionSimple } from '@/api/exam'

export default {
  name: 'Papers',
  data() {
    return {
      paperList: [],
      subjectList: [],
      total: 0,
      pageQuery: {
        pageNum: 1,
        pageSize: 10
      },
      searchForm: {
        subjectId: '',
        status: '',
        keyword: ''
      },
      dialogVisible: false,
      dialogTitle: '新增试卷',
      formData: {
        id: null,
        title: '',
        subjectId: '',
        totalScore: 100,
        passScore: 60,
        durationMinutes: 90,
        status: 0,
        selectedQuestions: []
      },
      questionSelectVisible: false,
      questionSelectForm: {
        type: '',
        keyword: ''
      },
      selectableQuestions: [],
      selectedQuestions: [],
      loading: false
    }
  },
  mounted() {
    this.getSubjectList()
    this.getPaperList()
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
    async getPaperList() {
      this.loading = true
      try {
        const params = {
          ...this.pageQuery,
          ...this.searchForm
        }
        const response = await getPaperList(params)
        this.paperList = response.data?.rows || []
        this.total = response.data?.total || 0
      } catch (error) {
        console.error('获取试卷列表失败', error)
        this.$message.error('获取试卷列表失败')
      } finally {
        this.loading = false
      }
    },
    getStatusType(status) {
      const types = { 0: 'info', 1: 'success', 2: 'warning' }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = { 0: '草稿', 1: '发布', 2: '归档' }
      return texts[status] || '未知'
    },
    getSubjectName(subjectId) {
      const subject = this.subjectList.find(s => s.id === subjectId)
      return subject ? subject.name : '未知科目'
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
    openCreateDialog() {
      this.dialogTitle = '新增试卷'
      this.formData = {
        id: null,
        title: '',
        subjectId: '',
        totalScore: 100,
        passScore: 60,
        durationMinutes: 90,
        status: 0,
        selectedQuestions: []
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑试卷'
      this.formData = { ...row }
      this.dialogVisible = true
    },
    async submitForm() {
      if (!this.formData.title) {
        this.$message.warning('请输入试卷标题')
        return
      }
      if (!this.formData.subjectId) {
        this.$message.warning('请选择科目')
        return
      }
      if (!this.formData.id && this.formData.selectedQuestions.length === 0) {
        this.$message.warning('请选择题目')
        return
      }
      
      this.loading = true
      try {
        if (this.formData.id) {
          // 更新试卷时只发送基本信息
          const updateData = {
            id: this.formData.id,
            title: this.formData.title,
            passScore: this.formData.passScore,
            durationMinutes: this.formData.durationMinutes,
            status: this.formData.status
          }
          await updatePaper(updateData)
          this.$message.success('更新试卷成功')
        } else {
          // 创建试卷时需要发送题目信息
          const createData = {
            title: this.formData.title,
            subjectId: this.formData.subjectId,
            totalScore: this.formData.totalScore,
            passScore: this.formData.passScore,
            durationMinutes: this.formData.durationMinutes,
            status: this.formData.status,
            questionIds: this.formData.selectedQuestions.map(q => q.id)
          }
          await createPaper(createData)
          this.$message.success('新增试卷成功')
        }
        this.dialogVisible = false
        this.getPaperList()
      } catch (error) {
        console.error('提交试卷失败', error)
        this.$message.error('提交试卷失败')
      } finally {
        this.loading = false
      }
    },
    async deletePaper(id) {
      this.$confirm('确定要删除该试卷吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        this.loading = true
        try {
          await deletePaperApi(id)
          this.$message.success('删除试卷成功')
          this.getPaperList()
        } catch (error) {
          console.error('删除试卷失败', error)
          this.$message.error('删除试卷失败')
        } finally {
          this.loading = false
        }
      })
    },
    async viewPaperDetail(id) {
      this.loading = true
      try {
        const response = await getPaperDetail(id)
        console.log('试卷详情', response.data)
        // 实际项目中应跳转到详情页或打开详情对话框
      } catch (error) {
        console.error('获取试卷详情失败', error)
        this.$message.error('获取试卷详情失败')
      } finally {
        this.loading = false
      }
    },
    openQuestionSelectDialog() {
      this.questionSelectVisible = true
      this.getSelectableQuestions()
    },
    async getSelectableQuestions() {
      this.loading = true
      try {
        const response = await getQuestionSimple()
        // 不根据科目ID过滤题目，允许添加所有科目的题目
        let questions = response.data || []
        // 根据类型过滤题目
        if (this.questionSelectForm.type) {
          questions = questions.filter(q => q.type === Number(this.questionSelectForm.type))
        }
        // 根据关键词过滤题目
        if (this.questionSelectForm.keyword) {
          const keyword = this.questionSelectForm.keyword.toLowerCase()
          questions = questions.filter(q => q.content.toLowerCase().includes(keyword))
        }
        this.selectableQuestions = questions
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
    confirmQuestionSelection() {
      // 将选中的题目添加到试卷中
      this.selectedQuestions.forEach(question => {
        this.formData.selectedQuestions.push(question)
      })
      this.questionSelectVisible = false
    },
    removeQuestion(index) {
      this.formData.selectedQuestions.splice(index, 1)
    },
    handleSizeChange(size) {
      this.pageQuery.pageSize = size
      this.getPaperList()
    },
    handleCurrentChange(current) {
      this.pageQuery.pageNum = current
      this.getPaperList()
    }
  }
}
</script>

<style scoped>
.papers-container {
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

.question-select-search {
  margin-bottom: 20px;
}

.question-select-footer {
  margin-top: 20px;
  text-align: right;
}
</style>