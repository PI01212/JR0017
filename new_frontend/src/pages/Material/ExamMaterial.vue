<template>
  <div class="material-container">
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="资料标题" prop="title">
          <el-input placeholder="请输入资料标题" v-model="formInline.title" clearable
            @clear="findByLike"></el-input>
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
        <el-table-column prop="title" label="资料标题" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="content" label="资料内容" min-width="300" show-overflow-tooltip></el-table-column>
        <el-table-column label="图片" width="150" align="center">
          <template #default="scope">
            <el-image
              v-if="scope.row.imageUrl"
              :src="scope.row.imageUrl.split(',')[0]"
              fit="cover"
              :preview-src-list="scope.row.imageUrl.split(',')"
              style="width: 80px; height: 60px; cursor: pointer;"
            ></el-image>
            <span v-else>无图片</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center"></el-table-column>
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

    <el-dialog title="添加资料" v-model="addDialog" width="60%" center>
      <el-form :model="addForm" :rules="addrules" ref="addFormRef" label-width="100px" class="demo-ruleForm">
        <el-form-item label="资料标题：" prop="title">
          <el-input v-model="addForm.title"></el-input>
        </el-form-item>
        <el-form-item label="资料内容：" prop="content">
          <el-input type="textarea" :rows="4" v-model="addForm.content"></el-input>
        </el-form-item>
        <el-form-item label="图片：" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            action=""
            :auto-upload="false"
            :on-change="handleImageChange"
            :on-remove="handleImageRemove"
            :file-list="addForm.imageList"
            list-type="picture-card"
          >
            <template #default>
              <el-icon><Plus /></el-icon>
              <div class="el-upload__text">上传图片</div>
            </template>
            <template #file="{file}">
              <div class="image-item">
                <img :src="file.url || file.response" class="image-preview" />
                <span class="image-remove" @click.stop="handleImageRemove(file)">
                  <el-icon><Delete /></el-icon>
                </span>
              </div>
            </template>
          </el-upload>
          <div class="upload-tip">支持上传多张图片，自动以逗号分隔</div>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select v-model="addForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="禁用" :value="0"></el-option>
            <el-option label="启用" :value="1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addMaterial">立即添加</el-button>
          <el-button @click="addDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <el-dialog title="编辑资料" v-model="updateDialog" width="60%" center>
      <el-form :model="updateForm" :rules="updaterules" ref="updateFormRef" label-width="100px" class="demo-ruleForm">
        <el-form-item label="资料ID：" prop="id">
          <el-input v-model="updateForm.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="资料标题：" prop="title">
          <el-input v-model="updateForm.title"></el-input>
        </el-form-item>
        <el-form-item label="资料内容：" prop="content">
          <el-input type="textarea" :rows="4" v-model="updateForm.content"></el-input>
        </el-form-item>
        <el-form-item label="图片：" prop="imageUrl">
          <el-upload
            class="avatar-uploader"
            action=""
            :auto-upload="false"
            :on-change="handleUpdateImageChange"
            :on-remove="handleUpdateImageRemove"
            :file-list="updateForm.imageList"
            list-type="picture-card"
          >
            <template #default>
              <el-icon><Plus /></el-icon>
              <div class="el-upload__text">上传图片</div>
            </template>
            <template #file="{file}">
              <div class="image-item">
                <img :src="file.url || file.response" class="image-preview" />
                <span class="image-remove" @click.stop="handleUpdateImageRemove(file)">
                  <el-icon><Delete /></el-icon>
                </span>
              </div>
            </template>
          </el-upload>
          <div class="upload-tip">支持上传多张图片，自动以逗号分隔</div>
        </el-form-item>
        <el-form-item label="状态：" prop="status">
          <el-select v-model="updateForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="禁用" :value="0"></el-option>
            <el-option label="启用" :value="1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updateMaterial">立即更新</el-button>
          <el-button @click="updateDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { createMaterial, updateMaterial, deleteMaterial, listMaterials, uploadFile } from '@/api/material'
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
        status: null
      },
      addForm: {
        title: '',
        content: '',
        imageUrl: '',
        imageList: [],
        status: 1
      },
      updateForm: {
        id: '',
        title: '',
        content: '',
        imageUrl: '',
        imageList: [],
        status: 1
      },
      addrules: {
        title: [
          { required: true, message: '请输入资料标题', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入资料内容', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
        ]
      },
      updaterules: {
        title: [
          { required: true, message: '请输入资料标题', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入资料内容', trigger: 'blur' }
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
        status: this.formInline.status
      }
      listMaterials(params).then(response => {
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
    handleImageChange(file, fileList) {
      this.uploadImage(file).then(url => {
        // 只保留已上传成功的文件
        const validFiles = fileList.filter(f => f.status === 'success')
        this.addForm.imageList = validFiles.map(f => ({
          ...f,
          url: f.response // response 直接是文件URL
        }))
        this.updateImageUrl(this.addForm)
      })
    },
    handleImageRemove(file) {
      // 从imageList中移除当前文件
      this.addForm.imageList = this.addForm.imageList.filter(f => f.response !== file.response && f.url !== file.url)
      this.updateImageUrl(this.addForm)
    },
    handleUpdateImageChange(file, fileList) {
      this.uploadImage(file).then(url => {
        // 只保留已上传成功的文件
        const validFiles = fileList.filter(f => f.status === 'success')
        this.updateForm.imageList = validFiles.map(f => ({
          ...f,
          url: f.response // response 直接是文件URL
        }))
        this.updateImageUrl(this.updateForm)
      })
    },
    handleUpdateImageRemove(file) {
      // 从imageList中移除当前文件
      this.updateForm.imageList = this.updateForm.imageList.filter(f => f.response !== file.response && f.url !== file.url)
      this.updateImageUrl(this.updateForm)
    },
    uploadImage(file) {
      return new Promise((resolve, reject) => {
        uploadFile(file.raw).then(response => {
          file.status = 'success'
          file.response = response.data // 后端返回的直接是文件URL
          resolve(response.data)
        }).catch(error => {
          file.status = 'fail'
          ElMessage.error('图片上传失败: ' + (error.message || '未知错误'))
          reject(error)
        })
      })
    },
    updateImageUrl(form) {
      form.imageUrl = form.imageList
        .map(item => item.response || item.url) // 优先使用 response
        .filter(Boolean)
        .join(',')
    },
    addMaterial() {
      this.$refs.addFormRef.validate((valid) => {
        if (valid) {
          createMaterial(this.addForm).then(response => {
            ElMessage.success('添加成功')
            this.addDialog = false
            this.resetAddForm()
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
        imageUrl: row.imageUrl || '',
        imageList: (row.imageUrl || '').split(',').filter(Boolean).map(url => ({ 
          url, 
          response: url, // 保持与上传成功的格式一致
          status: 'success' // 标记为已成功
        })),
        status: row.status
      }
      this.updateDialog = true
    },
    updateMaterial() {
      this.$refs.updateFormRef.validate((valid) => {
        if (valid) {
          updateMaterial(this.updateForm).then(response => {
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
      ElMessageBox.confirm(`确定要删除资料 "${row.title}" 吗?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteMaterial(row.id)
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
    },
    resetAddForm() {
      this.addForm = {
        title: '',
        content: '',
        imageUrl: '',
        imageList: [],
        status: 1
      }
      this.$refs.addFormRef.resetFields()
    }
  }
}
</script>

<style lang="scss" scoped>
.material-container {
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

.avatar-uploader {
  margin-bottom: 10px;

  ::v-deep .el-upload--picture-card {
    width: 100px;
    height: 100px;
  }
}

.image-item {
  position: relative;
  width: 100%;
  height: 100%;

  .image-preview {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .image-remove {
    position: absolute;
    top: 5px;
    right: 5px;
    background: rgba(0, 0, 0, 0.5);
    color: white;
    border-radius: 50%;
    width: 20px;
    height: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;

    &:hover {
      background: rgba(0, 0, 0, 0.7);
    }
  }
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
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
