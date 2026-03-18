<template>
  <div class="notice-container">
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="公告标题" prop="title">
          <el-input placeholder="请输入公告标题" v-model="formInline.title" clearable
            @clear="findByLike"></el-input>
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="formInline.priority" placeholder="请选择优先级" clearable @clear="findByLike">
            <el-option label="普通" :value="0"></el-option>
            <el-option label="重要" :value="1"></el-option>
            <el-option label="紧急" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formInline.status" placeholder="请选择状态" clearable @clear="findByLike">
            <el-option label="禁用" :value="0"></el-option>
            <el-option label="启用" :value="1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="findByLike" :loading="listLoading">查询</el-button>
          <el-button type="primary" icon="Plus" @click="addDialog=true">添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading"
        :height="tableHeight">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="title" label="公告标题" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="content" label="公告内容" min-width="300" show-overflow-tooltip></el-table-column>
        <el-table-column label="优先级" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.priority === 0" type="info">普通</el-tag>
            <el-tag v-else-if="scope.row.priority === 1" type="warning">重要</el-tag>
            <el-tag v-else-if="scope.row.priority === 2" type="danger">紧急</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" align="center"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" icon="Edit" @click="updateClick(scope.row)" plain>
                编辑
              </el-button>
              <el-button type="danger" icon="Delete" @click="deleteClick(scope.row)" plain>
                删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :current-page="pageNum" :page-sizes="[10, 20, 50, 100]" :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper" :total="total"></el-pagination>
      </div>
    </el-card>

    <el-dialog title="添加公告" v-model="addDialog" width="50%" center>
      <el-form :model="addForm" :rules="addrules" ref="addFormRef" label-width="100px" class="demo-ruleForm">
        <el-form-item label="公告标题：" prop="title">
          <el-input v-model="addForm.title"></el-input>
        </el-form-item>
        <el-form-item label="公告内容：" prop="content">
          <el-input type="textarea" :rows="4" v-model="addForm.content"></el-input>
        </el-form-item>
        <el-form-item label="优先级：" prop="priority">
          <el-select v-model="addForm.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="普通" :value="0"></el-option>
            <el-option label="重要" :value="1"></el-option>
            <el-option label="紧急" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addNotice">立即添加</el-button>
          <el-button @click="addDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <el-dialog title="编辑公告" v-model="updateDialog" width="50%" center>
      <el-form :model="updateForm" :rules="updaterules" ref="updateFormRef" label-width="100px" class="demo-ruleForm">
        <el-form-item label="公告ID：" prop="id">
          <el-input v-model="updateForm.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="公告标题：" prop="title">
          <el-input v-model="updateForm.title"></el-input>
        </el-form-item>
        <el-form-item label="公告内容：" prop="content">
          <el-input type="textarea" :rows="4" v-model="updateForm.content"></el-input>
        </el-form-item>
        <el-form-item label="优先级：" prop="priority">
          <el-select v-model="updateForm.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="普通" :value="0"></el-option>
            <el-option label="重要" :value="1"></el-option>
            <el-option label="紧急" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select v-model="updateForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="禁用" :value="0"></el-option>
            <el-option label="启用" :value="1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updateNotice">立即更新</el-button>
          <el-button @click="updateDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { createNotice, updateNotice, deleteNotice, listNotices } from '@/api/notice'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Edit, Delete } from '@element-plus/icons-vue'

export default {
  components: {
    Search,
    Plus,
    Edit,
    Delete
  },
  data() {
    return {
      list: [],
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      tableHeight: '600px',
      addDialog: false,
      updateDialog: false,
      formInline: {
        title: '',
        priority: null,
        status: null
      },
      addForm: {
        title: '',
        content: '',
        priority: 0
      },
      updateForm: {
        id: '',
        title: '',
        content: '',
        priority: 0,
        status: 1
      },
      addrules: {
        title: [
          { required: true, message: '请输入公告标题', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入公告内容', trigger: 'blur' }
        ],
        priority: [
          { required: true, message: '请选择优先级', trigger: 'change' }
        ]
      },
      updaterules: {
        title: [
          { required: true, message: '请输入公告标题', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入公告内容', trigger: 'blur' }
        ],
        priority: [
          { required: true, message: '请选择优先级', trigger: 'change' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    fetchData() {
      this.listLoading = true
      const params = {
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        title: this.formInline.title,
        priority: this.formInline.priority,
        status: this.formInline.status
      }
      listNotices(params).then(response => {
        this.list = response.data?.records || []
        this.total = response.data?.total || 0
      }).catch(error => {
        ElMessage.error('数据加载失败: ' + (error.message || '未知错误'))
        console.error('错误详情:', error)
      }).finally(() => {
        this.listLoading = false
      })
    },
    handleSizeChange(pageSize) {
      this.pageSize = pageSize
      this.fetchData()
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.fetchData()
    },
    findByLike() {
      this.pageNum = 1
      this.fetchData()
    },
    addNotice() {
      this.$refs.addFormRef.validate((valid) => {
        if (valid) {
          createNotice(this.addForm).then(response => {
            ElMessage.success('添加成功')
            this.addDialog = false
            this.$refs.addFormRef.resetFields()
            this.fetchData()
          }).catch(error => {
            ElMessage.error('添加失败: ' + (error.message || '未知错误'))
          })
        } else {
          ElMessage.error('请填写完整信息')
        }
      })
    },
    updateClick(row) {
      this.updateForm = {
        id: row.id,
        title: row.title,
        content: row.content,
        priority: row.priority,
        status: row.status
      }
      this.updateDialog = true
    },
    updateNotice() {
      this.$refs.updateFormRef.validate((valid) => {
        if (valid) {
          updateNotice(this.updateForm).then(response => {
            ElMessage.success('更新成功')
            this.updateDialog = false
            this.fetchData()
          }).catch(error => {
            ElMessage.error('更新失败: ' + (error.message || '未知错误'))
          })
        } else {
          ElMessage.error('请填写完整信息')
        }
      })
    },
    deleteClick(row) {
      ElMessageBox.confirm(`确定要删除公告 "${row.title}" 吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteNotice(row.id)
          .then(response => {
            ElMessage.success('删除成功')
            this.fetchData()
          })
          .catch(error => {
            ElMessage.error('删除失败: ' + (error.message || '未知错误'))
          })
      }).catch(() => {
        ElMessage.info('已取消操作')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.notice-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    ::v-deep .el-card__body {
      padding: 20px;
    }

    .el-form-item {
      margin-bottom: 0;
    }
  }

  .table-card {
    ::v-deep .el-card__body {
      padding: 0;
      color: black;
    }

    .el-table {
      font-size: 14px;

      th {
        background-color: #f5f7fa;
      }
    }

    .pagination-container {
      padding: 16px;
      text-align: right;
    }
  }
}

.el-button-group {
  .el-button {
    margin: 0 3px;

    &:first-child {
      margin-left: 0;
    }

    &:last-child {
      margin-right: 0;
    }
  }
}
</style>
