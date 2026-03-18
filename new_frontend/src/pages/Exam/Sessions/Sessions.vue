<template>
  <div class="sessions-container">
    <h2>场次管理</h2>
    
    <!-- 操作区 -->
    <div class="operation-bar">
      <el-button type="primary" @click="openCreateDialog">新增场次</el-button>
    </div>
    
    <!-- 搜索区 -->
    <div class="search-bar">
      <el-select v-model="searchForm.status" placeholder="状态" style="width: 120px; margin-right: 10px">
        <el-option label="全部状态" value="" />
        <el-option label="未开始" value="0" />
        <el-option label="进行中" value="1" />
        <el-option label="已结束" value="2" />
      </el-select>
      <el-input
        v-model="searchForm.keyword"
        placeholder="场次标题"
        style="width: 300px; margin-right: 10px"
        clearable
      />
      <el-button type="primary" @click="getSessionList">搜索</el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="sessionList" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="场次标题" />
      <el-table-column prop="paperTitle" label="试卷" width="150" />
      <el-table-column prop="startTime" label="开始时间" width="180" />
      <el-table-column prop="endTime" label="结束时间" width="180" />
      <el-table-column prop="durationMinutes" label="考试时长(分钟)" width="150" />
      <el-table-column prop="isPublic" label="是否公开" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.isPublic === 1 ? 'success' : 'info'">
            {{ scope.row.isPublic === 1 ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteSession(scope.row.id)">删除</el-button>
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
      width="600px"
    >
      <el-form :model="formData" label-width="120px">
        <el-form-item label="场次标题">
          <el-input v-model="formData.title" placeholder="请输入场次标题" style="width: 100%" />
        </el-form-item>
        <el-form-item label="选择试卷">
          <el-select v-model="formData.paperId" placeholder="选择试卷" style="width: 100%">
            <el-option v-for="paper in paperList" :key="paper.id" :label="paper.title" :value="paper.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="formData.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="formData.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="考试时长(分钟)">
          <el-input-number v-model="formData.durationMinutes" :min="5" :max="300" :step="5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="是否公开">
          <el-switch v-model="formData.isPublic" />
        </el-form-item>
        <el-form-item v-if="formData.id" label="状态">
          <el-select v-model="formData.status" style="width: 100%">
            <el-option label="未开始" value="0" />
            <el-option label="进行中" value="1" />
            <el-option label="已结束" value="2" />
          </el-select>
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
import { createSession, updateSession, deleteSession as deleteSessionApi, getSessionList, getPaperSimple } from '@/api/exam'

export default {
  name: 'Sessions',
  data() {
    return {
      sessionList: [],
      paperList: [],
      total: 0,
      pageQuery: {
        pageNum: 1,
        pageSize: 10
      },
      searchForm: {
        status: '',
        keyword: ''
      },
      dialogVisible: false,
      dialogTitle: '新增场次',
      formData: {
        id: null,
        paperId: '',
        title: '',
        startTime: '',
        endTime: '',
        durationMinutes: 90,
        isPublic: 0,
        status: 0
      },
      loading: false
    }
  },
  mounted() {
    this.getPaperList()
    this.getSessionList()
  },
  methods: {
    async getPaperList() {
      try {
        const response = await getPaperSimple()
        this.paperList = response.data || []
      } catch (error) {
        console.error('获取试卷列表失败', error)
      }
    },
    async getSessionList() {
      this.loading = true
      try {
        const params = {
          ...this.pageQuery,
          ...this.searchForm
        }
        const response = await getSessionList(params)
        this.sessionList = response.data?.rows || []
        this.total = response.data?.total || 0
      } catch (error) {
        console.error('获取场次列表失败', error)
        this.$message.error('获取场次列表失败')
      } finally {
        this.loading = false
      }
    },
    getStatusType(status) {
      const types = { 0: 'info', 1: 'success', 2: 'warning' }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = { 0: '未开始', 1: '进行中', 2: '已结束' }
      return texts[status] || '未知'
    },
    openCreateDialog() {
      this.dialogTitle = '新增场次'
      this.formData = {
        id: null,
        paperId: '',
        title: '',
        startTime: '',
        endTime: '',
        durationMinutes: 90,
        isPublic: 0,
        status: 0
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑场次'
      this.formData = { ...row }
      // 确保isPublic是数字类型
      this.formData.isPublic = Number(this.formData.isPublic)
      // 转换时间格式
      if (row.startTime) {
        this.formData.startTime = new Date(row.startTime)
      }
      if (row.endTime) {
        this.formData.endTime = new Date(row.endTime)
      }
      this.dialogVisible = true
    },
    async submitForm() {
      if (!this.formData.title) {
        this.$message.warning('请输入场次标题')
        return
      }
      if (!this.formData.paperId) {
        this.$message.warning('请选择试卷')
        return
      }
      if (!this.formData.startTime) {
        this.$message.warning('请选择开始时间')
        return
      }
      if (!this.formData.endTime) {
        this.$message.warning('请选择结束时间')
        return
      }
      
      // 转换时间格式为字符串
      const submitData = { ...this.formData }
      // 确保isPublic是数字类型
      submitData.isPublic = Number(submitData.isPublic)
      if (submitData.startTime) {
        submitData.startTime = submitData.startTime.toISOString().slice(0, 19).replace('T', ' ')
      }
      if (submitData.endTime) {
        submitData.endTime = submitData.endTime.toISOString().slice(0, 19).replace('T', ' ')
      }
      
      this.loading = true
      try {
        if (this.formData.id) {
          await updateSession(submitData)
          this.$message.success('更新场次成功')
        } else {
          await createSession(submitData)
          this.$message.success('新增场次成功')
        }
        this.dialogVisible = false
        this.getSessionList()
      } catch (error) {
        console.error('提交场次失败', error)
        this.$message.error('提交场次失败')
      } finally {
        this.loading = false
      }
    },
    async deleteSession(id) {
      this.$confirm('确定要删除该场次吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        this.loading = true
        try {
          await deleteSessionApi(id)
          this.$message.success('删除场次成功')
          this.getSessionList()
        } catch (error) {
          console.error('删除场次失败', error)
          this.$message.error('删除场次失败')
        } finally {
          this.loading = false
        }
      })
    },
    handleSizeChange(size) {
      this.pageQuery.pageSize = size
      this.getSessionList()
    },
    handleCurrentChange(current) {
      this.pageQuery.pageNum = current
      this.getSessionList()
    }
  }
}
</script>

<style scoped>
.sessions-container {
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
</style>