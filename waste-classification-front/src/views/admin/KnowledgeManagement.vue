<template>
  <div class="knowledge-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>内容管理</span>
          <el-button type="primary" @click="showPublishDialog">发布内容</el-button>
        </div>
      </template>

      <el-table :data="contents" v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.category)">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contentType" label="类型" width="80">
          <template #default="{ row }">
            {{ row.contentType === 'ARTICLE' ? '文章' : '视频' }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="阅读�? width="80" />
        <el-table-column prop="published" label="状�? width="80">
          <template #default="{ row }">
            <el-tag :type="row.published ? 'success' : 'warning'">
              {{ row.published ? '已发�? : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 发布/编辑内容对话�?-->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑内容' : '发布内容'"
      width="700px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="内容标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入内容标�? />
        </el-form-item>
        <el-form-item label="内容分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择垃圾分类" style="width: 100%">
            <el-option label="可回收物" value="可回收物" />
            <el-option label="厨余垃圾" value="厨余垃圾" />
            <el-option label="有害垃圾" value="有害垃圾" />
            <el-option label="其他垃圾" value="其他垃圾" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容类型" prop="contentType">
          <el-radio-group v-model="form.contentType">
            <el-radio label="ARTICLE">文章</el-radio>
            <el-radio label="VIDEO">视频</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <div class="image-uploader">
            <el-upload
              class="image-uploader-drag"
              drag
              :show-file-list="false"
              :before-upload="beforeImageUpload"
              :http-request="handleImageUpload"
              accept="image/*"
            >
              <div v-if="!form.coverImage" class="uploader-placeholder">
                <el-icon class="el-icon--upload"><picture-filled /></el-icon>
                <div class="el-upload__text">
                  将图片拖到此处，�?em>点击上传</em>
                </div>
                <div class="uploader-tip">支持 JPG/PNG 格式，大小不超过 5MB</div>
              </div>
              <img v-else :src="form.coverImage" class="uploaded-image" />
            </el-upload>
            <div v-if="form.coverImage" class="image-actions">
              <el-button type="primary" size="small" @click="showImagePreview">预览</el-button>
              <el-button type="danger" size="small" @click="removeImage">删除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="视频文件" prop="videoFile" v-if="form.contentType === 'VIDEO' && !form.content">
          <div class="video-uploader">
            <el-upload
              class="video-uploader-drag"
              drag
              :show-file-list="false"
              :before-upload="beforeVideoUpload"
              :http-request="handleVideoUpload"
              accept="video/*"
            >
              <div v-if="!form.videoUrl" class="uploader-placeholder">
                <el-icon class="el-icon--upload"><video-camera /></el-icon>
                <div class="el-upload__text">
                  将视频拖到此处，�?em>点击上传</em>
                </div>
                <div class="uploader-tip">支持 MP4/WebM 格式，大小不超过 50MB</div>
              </div>
              <video v-else :src="form.videoUrl" class="uploaded-video" controls />
            </el-upload>
            <div v-if="form.videoUrl" class="video-actions">
              <el-button type="primary" size="small" @click="showVideoPreview">预览</el-button>
              <el-button type="danger" size="small" @click="removeVideo">删除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="内容简�? prop="summary">
          <el-input
            v-model="form.summary"
            type="textarea"
            :rows="2"
            placeholder="请输入内容简介（可选）"
          />
        </el-form-item>
        <el-form-item label="内容详情" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            :placeholder="getPlaceholderText()"
          />
        </el-form-item>
        <el-form-item label="发布状�? prop="published">
          <el-switch v-model="form.published" active-text="发布" inactive-text="草稿" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <!-- 图片预览对话�?-->
    <el-dialog v-model="imagePreviewVisible" title="图片预览" width="600px">
      <div class="image-preview-container">
        <img :src="form.coverImage" class="preview-image" />
      </div>
    </el-dialog>

    <!-- 视频预览对话�?-->
    <el-dialog v-model="videoPreviewVisible" title="视频预览" width="800px">
      <div class="video-preview-container">
        <video :src="form.videoUrl" class="preview-video" controls />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PictureFilled, VideoCamera } from '@element-plus/icons-vue'
import { getAllContents, publishContent, deleteContent, uploadCoverImage } from '@/api/knowledge'

const loading = ref(false)
const contents = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const imagePreviewVisible = ref(false)
const videoPreviewVisible = ref(false)

const form = ref({
  id: null,
  title: '',
  category: '可回收物',
  contentType: 'ARTICLE',
  coverImage: '',
  summary: '',
  content: '',
  videoUrl: '',
  published: false
})

const rules = {
  title: [{ required: true, message: '请输入内容标�?, trigger: 'blur' }],
  category: [{ required: true, message: '请选择内容分类', trigger: 'change' }],
  contentType: [{ required: true, message: '请选择内容类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容详�?, trigger: 'blur' }]
}

// 获取占位符文�?const getPlaceholderText = () => {
  if (form.contentType === 'ARTICLE') {
    return '请输入文章内�?
  } else {
    return form.videoUrl ? '视频已上传，此处可输入补充说明（可选）' : '请输入视频链接或上传视频文件'
  }
}

// 加载内容列表
const loadContents = async () => {
  loading.value = true
  try {
    const res = await getAllContents()
    if (res.code === 200) {
      contents.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载内容列表失败')
  } finally {
    loading.value = false
  }
}

// 显示发布对话�?const showPublishDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

// 显示编辑对话�?const showEditDialog = (row) => {
  isEdit.value = true
  form.value = {
    id: row.id,
    title: row.title,
    category: row.category,
    contentType: row.contentType,
    coverImage: row.coverImage || '',
    summary: row.summary || '',
    content: row.content,
    published: row.published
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
      const res = await publishContent(form.value)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '编辑成功' : '发布成功')
        dialogVisible.value = false
        loadContents()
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

// 删除内容
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该内容吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteContent(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadContents()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 重置表单
const resetForm = () => {
  form.value = {
    id: null,
    title: '',
    category: '可回收物',
    contentType: 'ARTICLE',
    coverImage: '',
    summary: '',
    content: '',
    videoUrl: '',
    published: false
  }
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

// 视频上传前验�?const beforeVideoUpload = (file) => {
  const isVideo = file.type.startsWith('video/')
  const isLt50M = file.size / 1024 / 1024 < 50

  if (!isVideo) {
    ElMessage.error('只能上传视频文件�?)
    return false
  }
  if (!isLt50M) {
    ElMessage.error('视频大小不能超过 50MB�?)
    return false
  }
  return true
}

// 处理视频上传
const handleVideoUpload = async (options) => {
  const formData = new FormData()
  formData.append('file', options.file)

  try {
    const response = await fetch('/api/knowledge/admin/upload/video', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: formData
    })

    const res = await response.json()
    if (res.code === 200) {
      form.value.videoUrl = 'http://localhost:8081' + res.data.url
      form.value.content = 'http://localhost:8081' + res.data.url
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败')
  }
}

// 预览视频
const showVideoPreview = () => {
  videoPreviewVisible.value = true
}

// 删除视频
const removeVideo = () => {
  form.value.videoUrl = ''
  form.value.content = ''
}

// 格式化日期时�?const formatDateTime = (datetime) => {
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

// 获取分类类型
const getCategoryType = (category) => {
  const typeMap = {
    '可回收物': 'success',
    '厨余垃圾': 'warning',
    '有害垃圾': 'danger',
    '其他垃圾': 'info'
  }
  return typeMap[category] || 'info'
}

// 图片上传前验�?const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件�?)
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB�?)
    return false
  }
  return true
}

// 处理图片上传
const handleImageUpload = async (options) => {
  try {
    const formData = new FormData()
    formData.append('file', options.file)

    const response = await fetch('/api/knowledge/admin/upload/cover', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: formData
    })

    const res = await response.json()
    if (res.code === 200) {
      form.value.coverImage = 'http://localhost:8081' + res.data.url
      ElMessage.success('上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败')
  }
}

// 预览图片
const showImagePreview = () => {
  imagePreviewVisible.value = true
}

// 删除图片
const removeImage = () => {
  form.value.coverImage = ''
}

onMounted(() => {
  loadContents()
})
</script>

<style scoped lang="scss">
.knowledge-management-container {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .image-uploader {
    width: 100%;

    .image-uploader-drag {
      width: 100%;
      height: 180px;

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

  .video-uploader {
    width: 100%;

    .video-uploader-drag {
      width: 100%;
      height: 200px;

      :deep(.el-upload-dragger) {
        width: 100%;
        height: 200px;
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

    .uploaded-video {
      max-width: 100%;
      max-height: 300px;
      border-radius: 4px;
    }

    .video-actions {
      margin-top: 12px;
      display: flex;
      gap: 10px;
    }
  }

  .video-preview-container {
    display: flex;
    align-items: center;
    justify-content: center;
    min-height: 400px;

    .preview-video {
      max-width: 100%;
      max-height: 500px;
      border-radius: 4px;
    }
  }
}
</style>
