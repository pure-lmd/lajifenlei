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
        <el-table-column prop="viewCount" label="阅读量" width="80" />
        <el-table-column prop="published" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.published ? 'success' : 'warning'">
              {{ row.published ? '已发布' : '草稿' }}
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

    <!-- 发布/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑内容' : '发布内容'"
      width="600px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="可回收物" value="可回收物" />
            <el-option label="有害垃圾" value="有害垃圾" />
            <el-option label="厨余垃圾" value="厨余垃圾" />
            <el-option label="其他垃圾" value="其他垃圾" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="contentType">
          <el-radio-group v-model="form.contentType">
            <el-radio value="ARTICLE">文章</el-radio>
            <el-radio value="VIDEO">视频</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload
            class="image-uploader"
            :http-request="uploadImage"
            :show-file-list="false"
            accept="image/*"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="uploaded-image" />
            <el-icon v-else class="uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item v-if="form.contentType === 'VIDEO'" label="视频">
          <el-upload
            :http-request="uploadVideo"
            :show-file-list="false"
            accept="video/*"
          >
            <video v-if="form.videoUrl" :src="form.videoUrl" controls class="uploaded-video" />
            <el-button v-else type="primary">上传视频</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="请输入内容"
          />
        </el-form-item>
        <el-form-item label="是否发布">
          <el-switch v-model="form.published" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getAllContents, publishContent, deleteContent, uploadCoverImage } from '@/api/knowledge'
import request from '@/utils/request'

const loading = ref(false)
const contents = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = ref({
  title: '',
  category: '',
  contentType: 'ARTICLE',
  content: '',
  coverImage: '',
  videoUrl: '',
  published: true
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  contentType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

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

const showPublishDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  isEdit.value = true
  form.value = {
    ...row,
    coverImage: row.coverImage || ''
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    console.log('提交的数据:', form.value)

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

const resetForm = () => {
  form.value = {
    title: '',
    category: '',
    contentType: 'ARTICLE',
    content: '',
    coverImage: '',
    videoUrl: '',
    published: true
  }
  formRef.value?.resetFields()
}

const uploadImage = async ({ file }) => {
  try {
    const res = await uploadCoverImage(file)
    if (res.code === 200) {
      form.value.coverImage = res.data.url
      ElMessage.success('封面上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败：' + (error.message || '未知错误'))
  }
}

const uploadVideo = async ({ file }) => {
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await request({
      url: '/knowledge/admin/upload/video',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    if (res.code === 200) {
      form.value.videoUrl = res.data.url
      ElMessage.success('视频上传成功')
    } else {
      ElMessage.error(res.message || '上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败：' + (error.message || '未知错误'))
  }
}

const getCategoryType = (category) => {
  const types = {
    '可回收物': 'primary',
    '有害垃圾': 'danger',
    '厨余垃圾': 'warning',
    '其他垃圾': 'info'
  }
  return types[category] || 'info'
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

onMounted(() => {
  loadContents()
})
</script>

<style scoped>
.knowledge-management-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.image-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.uploaded-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
}

.uploaded-video {
  max-width: 300px;
  max-height: 200px;
}

.uploader-icon {
  font-size: 28px;
  color: #8c939d;
}
</style>
