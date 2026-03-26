<template>
  <div class="activity-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>活动管理</span>
          <el-button type="primary" @click="showPublishDialog">发布活动</el-button>
        </div>
      </template>

      <el-table :data="activities" v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.activityTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="地点" width="120" />
        <el-table-column label="报名人数" width="80">
          <template #default="{ row }">
            {{ row.maxParticipants > 0 ? `${getRegistrationCount(row)}/${row.maxParticipants}` : getRegistrationCount(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button type="info" size="small" @click="showRegistrationList(row)">名单</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 发布/编辑活动对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑活动' : '发布活动'"
      width="600px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动时间" prop="activityTime">
          <el-date-picker
            v-model="form.activityTime"
            type="datetime"
            placeholder="请选择活动时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="报名截止" prop="registrationDeadline">
          <el-date-picker
            v-model="form.registrationDeadline"
            type="datetime"
            placeholder="请选择报名截止时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="人数限制" prop="maxParticipants">
          <el-input-number v-model="form.maxParticipants" :min="0" :step="1" />
          <span class="form-tip">（0 表示无限制）</span>
        </el-form-item>
        <el-form-item label="海报图片" prop="posterImage">
          <div class="image-uploader">
            <el-upload
              class="image-uploader-drag"
              drag
              :show-file-list="false"
              :before-upload="beforeImageUpload"
              :http-request="handleImageUpload"
              accept="image/*"
            >
              <div v-if="!form.posterImage" class="uploader-placeholder">
                <el-icon class="el-icon--upload"><picture-filled /></el-icon>
                <div class="el-upload__text">
                  将图片拖到此处，或<em>点击上传</em>
                </div>
                <div class="uploader-tip">支持 JPG/PNG 格式，大小不超过 5MB</div>
              </div>
              <img v-else :src="form.posterImage" class="uploaded-image" />
            </el-upload>
            <div v-if="form.posterImage" class="image-actions">
              <el-button type="primary" size="small" @click="showImagePreview">预览</el-button>
              <el-button type="danger" size="small" @click="removeImage">删除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="活动内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入活动内容介绍"
          />
        </el-form-item>
        <el-form-item label="活动状态" prop="status" v-if="isEdit">
          <el-select v-model="form.status" placeholder="请选择活动状态">
            <el-option label="未开始" value="NOT_STARTED" />
            <el-option label="进行中" value="ONGOING" />
            <el-option label="已结束" value="FINISHED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 报名名单对话框 -->
    <el-dialog v-model="registrationDialogVisible" title="报名名单" width="600px">
      <el-table :data="registrationList" v-loading="registrationLoading">
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="username" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column label="报名状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'REGISTERED' ? 'success' : 'info'">
              {{ row.status === 'REGISTERED' ? '已报名' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.registrationTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="imagePreviewVisible" title="图片预览" width="600px" :lock-scroll="false">
      <div class="image-preview-container">
        <img :src="form.posterImage" class="preview-image" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PictureFilled } from '@element-plus/icons-vue'
import { getActivities, publishActivity, updateActivity, deleteActivity, getActivityRegistrations, uploadActivityImage } from '@/api/activity'

const loading = ref(false)
const activities = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const registrationDialogVisible = ref(false)
const registrationLoading = ref(false)
const registrationList = ref([])
const currentActivity = ref(null)

const imagePreviewVisible = ref(false)
const uploadingImage = ref(false)

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const form = ref({
  title: '',
  activityTime: '',
  location: '',
  content: '',
  posterImage: '',
  registrationDeadline: '',
  maxParticipants: 0,
  status: 'NOT_STARTED'
})

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  activityTime: [{ required: true, message: '请选择活动时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  content: [{ required: true, message: '请输入活动内容', trigger: 'blur' }],
  registrationDeadline: [{ required: true, message: '请选择报名截止时间', trigger: 'change' }]
}

// 加载活动列表
const loadActivities = async () => {
  loading.value = true
  try {
    const res = await getActivities()
    if (res.code === 200) {
      activities.value = res.data?.activities || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载活动列表失败')
  } finally {
    loading.value = false
  }
}

// 显示发布对话框
const showPublishDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (row) => {
  isEdit.value = true
  currentActivity.value = row
  form.value = {
    id: row.id,
    title: row.title,
    activityTime: row.activityTime,
    location: row.location,
    content: row.content,
    posterImage: row.posterImage,
    registrationDeadline: row.registrationDeadline,
    maxParticipants: row.maxParticipants,
    status: row.status
  }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const api = isEdit.value ? updateActivity : publishActivity
      const res = await api(form.value)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '编辑成功' : '发布成功')
        dialogVisible.value = false
        loadActivities()
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } catch (error) {
      ElMessage.error('操作失败')
    } finally {
      submitting.value = false
    }
  })
}

// 删除活动
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该活动吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteActivity(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadActivities()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 显示报名名单
const showRegistrationList = async (row) => {
  currentActivity.value = row
  registrationDialogVisible.value = true
  registrationLoading.value = true

  try {
    const res = await getActivityRegistrations(row.id)
    if (res.code === 200) {
      registrationList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载报名名单失败')
  } finally {
    registrationLoading.value = false
  }
}

// 重置表单
const resetForm = () => {
  form.value = {
    title: '',
    activityTime: '',
    location: '',
    content: '',
    posterImage: '',
    registrationDeadline: '',
    maxParticipants: 0,
    status: 'NOT_STARTED'
  }
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '-'
  const date = new Date(datetime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'NOT_STARTED': 'info',
    'ONGOING': 'success',
    'FINISHED': 'danger',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const textMap = {
    'NOT_STARTED': '未开始',
    'ONGOING': '进行中',
    'FINISHED': '已结束',
    'CANCELLED': '已取消'
  }
  return textMap[status] || status
}

// 获取报名人数
const getRegistrationCount = (row) => {
  return row.registeredCount || 0
}

// 图片上传前验证
const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

// 处理图片上传
const handleImageUpload = async (options) => {
  uploadingImage.value = true
  try {
    const res = await uploadActivityImage(options.file)
    if (res.code === 200 && res.data && res.data.url) {
      form.value.posterImage = res.data.url
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败：' + (error.message || '未知错误'))
  } finally {
    uploadingImage.value = false
  }
}

// 预览图片
const showImagePreview = () => {
  imagePreviewVisible.value = true
}

// 删除图片
const removeImage = () => {
  form.value.posterImage = ''
}

onMounted(() => {
  loadActivities()
})
</script>

<style scoped lang="scss">
.activity-management-container {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;

    span {
      font-size: 16px;
      font-weight: 500;
    }
  }

  .form-tip {
    margin-left: 10px;
    font-size: 12px;
    color: #b0c0e0;
  }

  .image-uploader {
    width: 100%;

    .image-uploader-drag {
      width: 100%;

      :deep(.el-upload-dragger) {
        width: 100%;
        height: 180px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 8px;

        &:hover {
          border-color: #409eff;
        }
      }
    }

    .uploader-placeholder {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;

      .el-icon--upload {
        font-size: 48px;
        color: #8c939d;
        margin-bottom: 16px;
      }

      .el-upload__text {
        font-size: 14px;
        color: #606266;

        em {
          color: #409eff;
          font-style: normal;
        }
      }

      .uploader-tip {
        font-size: 12px;
        color: #909399;
        margin-top: 8px;
      }
    }

    .uploaded-image {
      max-width: 100%;
      max-height: 180px;
      object-fit: contain;
      border-radius: 4px;
    }

    .image-actions {
      margin-top: 12px;
      display: flex;
      gap: 10px;
    }
  }

  .image-preview-container {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 300px;

    .preview-image {
      max-width: 100%;
      max-height: 500px;
      object-fit: contain;
    }
  }
}
</style>
