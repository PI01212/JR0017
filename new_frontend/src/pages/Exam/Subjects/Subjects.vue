<template>
  <div class="subjects-container">
    <h2>科目管理</h2>
    
    <!-- 操作区 -->
    <div class="operation-bar">
      <el-button type="primary" @click="openCreateDialog">新增科目</el-button>
    </div>
    
    <!-- 搜索区 -->
    <div class="search-bar">
      <el-input
        v-model="searchForm.keyword"
        placeholder="科目名称"
        style="width: 200px"
        clearable
      />
      <el-button type="primary" @click="getSubjectList">搜索</el-button>
    </div>
    
    <!-- 表格 -->
    <el-table :data="subjectList" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="科目名称" />
      <el-table-column prop="code" label="科目代码" width="120" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="isActive" label="状态" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.isActive === 1 ? 'success' : 'info'">
            {{ scope.row.isActive === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteSubject(scope.row.id)">删除</el-button>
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
      width="500px"
    >
      <el-form :model="formData" label-width="80px">
        <el-form-item label="科目名称">
          <el-input v-model="formData.name" placeholder="请输入科目名称" />
        </el-form-item>
        <el-form-item label="科目代码">
          <el-input v-model="formData.code" placeholder="请输入科目代码" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="2"
            placeholder="请输入科目描述"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.isActive" />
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
import { createSubject, getSubjectList, updateSubject, deleteSubject as deleteSubjectApi } from '@/api/exam'

export default {
  name: 'Subjects',
  data() {
    return {
      subjectList: [],
      total: 0,
      pageQuery: {
        pageNum: 1,
        pageSize: 10,
        keyword: ''
      },
      searchForm: {
        keyword: ''
      },
      dialogVisible: false,
      dialogTitle: '新增科目',
      formData: {
        id: null,
        name: ''
      },
      loading: false
    }
  },
  mounted() {
    this.getSubjectList()
  },
  methods: {
    async getSubjectList() {
      this.loading = true
      try {
        const dto = {
          ...this.pageQuery,
          keyword: this.searchForm.keyword
        }
        const response = await getSubjectList(dto)
        this.subjectList = response.data?.rows || []
        this.total = response.data?.total || 0
      } catch (error) {
        console.error('获取科目列表失败', error)
        this.$message.error('获取科目列表失败')
      } finally {
        this.loading = false
      }
    },
    openCreateDialog() {
      this.dialogTitle = '新增科目'
      this.formData = {
        id: null,
        name: '',
        code: '',
        description: '',
        isActive: 1
      }
      this.dialogVisible = true
    },
    openEditDialog(row) {
      this.dialogTitle = '编辑科目'
      this.formData = { ...row }
      // 确保isActive是数字类型
      this.formData.isActive = Number(this.formData.isActive)
      this.dialogVisible = true
    },
    async submitForm() {
      if (!this.formData.name) {
        this.$message.warning('请输入科目名称')
        return
      }
      if (!this.formData.code) {
        this.$message.warning('请输入科目代码')
        return
      }
      
      this.loading = true
      try {
        if (this.formData.id) {
          const dto = {
            id: this.formData.id,
            name: this.formData.name,
            code: this.formData.code,
            description: this.formData.description,
            isActive: Number(this.formData.isActive)
          }
          await updateSubject(dto)
          this.$message.success('更新科目成功')
        } else {
          const subject = {
            name: this.formData.name,
            code: this.formData.code,
            description: this.formData.description,
            isActive: Number(this.formData.isActive)
          }
          await createSubject(subject)
          this.$message.success('新增科目成功')
        }
        this.dialogVisible = false
        this.getSubjectList()
      } catch (error) {
        console.error('提交科目失败', error)
        this.$message.error('提交科目失败')
      } finally {
        this.loading = false
      }
    },
    async deleteSubject(id) {
      this.$confirm('确定要删除该科目吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        this.loading = true
        try {
          await deleteSubjectApi(id)
          this.$message.success('删除科目成功')
          this.getSubjectList()
        } catch (error) {
          console.error('删除科目失败', error)
          this.$message.error('删除科目失败')
        } finally {
          this.loading = false
        }
      })
    },
    handleSizeChange(size) {
      this.pageQuery.pageSize = size
      this.getSubjectList()
    },
    handleCurrentChange(current) {
      this.pageQuery.pageNum = current
      this.getSubjectList()
    }
  }
}
</script>

<style scoped>
.subjects-container {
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