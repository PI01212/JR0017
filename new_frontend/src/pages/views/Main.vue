<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElCard, ElEmpty, ElTag, ElPagination, ElDialog, ElButton, ElDescriptions, ElDescriptionsItem } from 'element-plus'
import { listNotices, getNoticeById } from '@/api/notice'

const notices = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const showDetailDialog = ref(false)
const currentNotice = ref(null)
const detailLoading = ref(false)

const formatPriority = (priority) => {
  switch (priority) {
    case 0:
      return { label: '普通', type: 'info' }
    case 1:
      return { label: '重要', type: 'warning' }
    case 2:
      return { label: '紧急', type: 'danger' }
    default:
      return { label: '未知', type: 'info' }
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getNotices = async () => {
  loading.value = true
  try {
    const response = await listNotices({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      status: 1
    })
    
    if (response.code === 200) {
      notices.value = response.data?.records || []
      total.value = response.data?.total || 0
    } else {
      ElMessage.error('获取通知列表失败')
    }
  } catch (error) {
    console.error('获取通知列表失败:', error)
    ElMessage.error('获取通知列表失败')
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  getNotices()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  getNotices()
}

const viewNoticeDetail = async (notice) => {
  currentNotice.value = notice
  detailLoading.value = true
  try {
    const response = await getNoticeById(notice.id)
    if (response.code === 200) {
      currentNotice.value = response.data
    } else {
      ElMessage.error('获取通知详情失败')
    }
    showDetailDialog.value = true
  } catch (error) {
    console.error('获取通知详情失败:', error)
    ElMessage.error('获取通知详情失败')
  } finally {
    detailLoading.value = false
  }
}

const truncateContent = (content, maxLength = 100) => {
  if (!content) return ''
  if (content.length <= maxLength) return content
  return content.substring(0, maxLength) + '...'
}

onMounted(() => {
  getNotices()
})
</script>

<template>
  <div class="main-container">
    <div class="page-header">
      <h1>系统通知</h1>
      <p class="subtitle">查看最新的系统公告和重要通知</p>
    </div>

    <div v-loading="loading" element-loading-text="加载中..." class="notice-list-container">
      <div v-if="notices.length > 0" class="notice-list">
        <el-card
          v-for="notice in notices"
          :key="notice.id"
          class="notice-item"
          shadow="hover"
          @click="viewNoticeDetail(notice)"
        >
          <div class="notice-header">
            <div class="notice-title-row">
              <el-tag
                v-if="notice.priority === 2"
                type="danger"
                class="priority-tag"
                effect="dark"
              >
                紧急
              </el-tag>
              <el-tag
                v-else-if="notice.priority === 1"
                type="warning"
                class="priority-tag"
                effect="light"
              >
                重要
              </el-tag>
              <h3 class="notice-title">{{ notice.title }}</h3>
            </div>
            <span class="notice-time">{{ formatDate(notice.createdAt) }}</span>
          </div>
          <p class="notice-content">{{ truncateContent(notice.content) }}</p>
          <div class="notice-footer">
            <el-button type="primary" link size="small" @click.stop="viewNoticeDetail(notice)">
              查看详情 →
            </el-button>
          </div>
        </el-card>
      </div>

      <el-empty v-else description="暂无系统通知" class="empty-state" />

      <div v-if="notices.length > 0" class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="showDetailDialog"
      title="公告详情"
      width="700px"
      :close-on-click-modal="false"
      class="detail-dialog"
    >
      <div v-loading="detailLoading">
        <div v-if="currentNotice" class="detail-content">
          <div class="detail-header">
            <h2>{{ currentNotice.title }}</h2>
            <div class="detail-meta">
              <el-tag :type="formatPriority(currentNotice.priority).type">
                {{ formatPriority(currentNotice.priority).label }}
              </el-tag>
              <span class="detail-time">{{ formatDate(currentNotice.createdAt) }}</span>
            </div>
          </div>
          <div class="detail-body">
            <p>{{ currentNotice.content }}</p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="showDetailDialog = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.main-container {
  padding: 24px;
  min-height: calc(100vh - 64px);
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.page-header {
  text-align: center;
  margin-bottom: 32px;
}

.page-header h1 {
  margin: 0 0 8px 0;
  font-size: 32px;
  color: #1a1a1a;
  font-weight: 600;
}

.subtitle {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.notice-list-container {
  max-width: 900px;
  margin: 0 auto;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notice-item {
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  border-radius: 12px;
}

.notice-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  flex-wrap: wrap;
  gap: 8px;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.priority-tag {
  flex-shrink: 0;
}

.notice-title {
  margin: 0;
  font-size: 18px;
  color: #1a1a1a;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-time {
  color: #999;
  font-size: 13px;
  flex-shrink: 0;
}

.notice-content {
  margin: 0 0 12px 0;
  color: #555;
  font-size: 14px;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.notice-footer {
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.empty-state {
  padding: 60px 0;
}

.pagination-container {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}

.detail-dialog :deep(.el-dialog) {
  border-radius: 12px;
}

.detail-content {
  padding: 8px 0;
}

.detail-header {
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 20px;
  margin-bottom: 20px;
}

.detail-header h2 {
  margin: 0 0 12px 0;
  font-size: 22px;
  color: #1a1a1a;
  font-weight: 600;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.detail-time {
  color: #999;
  font-size: 14px;
}

.detail-body {
  min-height: 100px;
}

.detail-body p {
  margin: 0;
  color: #333;
  font-size: 15px;
  line-height: 1.8;
  white-space: pre-wrap;
}

@media (max-width: 768px) {
  .main-container {
    padding: 16px;
  }

  .page-header h1 {
    font-size: 24px;
  }

  .notice-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .notice-title {
    font-size: 16px;
  }

  .notice-title-row {
    flex-wrap: wrap;
  }
}
</style>
