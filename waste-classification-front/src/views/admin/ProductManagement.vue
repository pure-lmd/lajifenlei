<template>
  <div class="product-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>礼品管理</span>
          <div class="header-actions">
            <el-select v-model="filterType" placeholder="全部分类" clearable size="default" @change="filterProducts" style="width: 120px; margin-right: 10px;">
              <el-option label="学习用品" value="study" />
              <el-option label="生活用品" value="daily" />
              <el-option label="运动用品" value="sports" />
              <el-option label="其他" value="other" />
            </el-select>
            <el-button type="primary" @click="showAddDialog">新增商品</el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredProducts" v-loading="loading">
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="imageUrl" label="图片" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="row.imageUrl"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px;"
              :preview-src-list="[row.imageUrl]"
            />
            <span v-else class="no-image">无图�?/span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="分类" width="100">
          <template #default="{ row }">
            {{ getTypeText(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="requiredPoints" label="所需积分" width="100" />
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="description" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="状�? width="80">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">
              {{ row.enabled ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button
              :type="row.enabled ? 'warning' : 'success'"
              size="small"
              @click="toggleStatus(row)"
            >
              {{ row.enabled ? '下架' : '上架' }}
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑商品对话�?-->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '新增商品'"
      width="600px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名�? />
        </el-form-item>
        <el-form-item label="商品分类" prop="type">
          <el-select v-model="form.type" placeholder="请选择商品分类" style="width: 100%">
            <el-option label="学习用品" value="study" />
            <el-option label="生活用品" value="daily" />
            <el-option label="运动用品" value="sports" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="所需积分" prop="requiredPoints">
          <el-input-number v-model="form.requiredPoints" :min="0" :step="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="商品图片" prop="imageUrl">
          <div class="image-uploader">
            <el-upload
              class="image-uploader-drag"
              drag
              :show-file-list="false"
              :before-upload="beforeImageUpload"
              :http-request="handleImageUpload"
              accept="image/*"
            >
              <div v-if="!form.imageUrl" class="uploader-placeholder">
                <el-icon class="el-icon--upload"><picture-filled /></el-icon>
                <div class="el-upload__text">
                  将图片拖到此处，�?em>点击上传</em>
                </div>
                <div class="uploader-tip">支持 JPG/PNG 格式，大小不超过 5MB</div>
              </div>
              <img v-else :src="form.imageUrl" class="uploaded-image" />
            </el-upload>
            <div v-if="form.imageUrl" class="image-actions">
              <el-button type="primary" size="small" @click="showImagePreview">预览</el-button>
              <el-button type="danger" size="small" @click="removeImage">删除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入商品描�?
          />
        </el-form-item>
        <el-form-item label="上架状�? prop="enabled" v-if="isEdit">
          <el-switch v-model="form.enabled" active-text="上架" inactive-text="下架" />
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
        <img :src="form.imageUrl" class="preview-image" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { PictureFilled } from '@element-plus/icons-vue'
import { getAllProducts, saveProduct, deleteProduct, updateProductStatus } from '@/api/product'

const loading = ref(false)
const products = ref([])
const filterType = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const imagePreviewVisible = ref(false)

const form = ref({
  id: null,
  name: '',
  requiredPoints: 0,
  stock: 0,
  type: 'other',
  imageUrl: '',
  description: '',
  enabled: true
})

const rules = {
  name: [{ required: true, message: '请输入商品名�?, trigger: 'blur' }],
  requiredPoints: [{ required: true, message: '请输入所需积分', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存数�?, trigger: 'change' }]
}

// 加载商品列表
const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getAllProducts()
    if (res.code === 200) {
      products.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载商品列表失败')
  } finally {
    loading.value = false
  }
}

// 筛选商�?const filteredProducts = computed(() => {
  if (!filterType.value) return products.value
  return products.value.filter(p => p.type === filterType.value)
})

const filterProducts = () => {
  // 触发 computed 更新
}

// 获取分类文本
const getTypeText = (type) => {
  const typeMap = {
    'study': '学习用品',
    'daily': '生活用品',
    'sports': '运动用品',
    'other': '其他'
  }
  return typeMap[type] || '其他'
}

// 显示新增对话�?const showAddDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

// 显示编辑对话�?const showEditDialog = (row) => {
  isEdit.value = true
  form.value = {
    id: row.id,
    name: row.name,
    requiredPoints: row.requiredPoints,
    stock: row.stock,
    type: row.type || 'other',
    imageUrl: row.imageUrl || '',
    description: row.description || '',
    enabled: row.enabled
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
      const res = await saveProduct(form.value)

      if (res.code === 200) {
        ElMessage.success(isEdit.value ? '编辑成功' : '新增成功')
        dialogVisible.value = false
        loadProducts()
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

// 切换商品状�?const toggleStatus = async (row) => {
  const action = row.enabled ? '下架' : '上架'
  try {
    await ElMessageBox.confirm(`确定�?{action}该商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await updateProductStatus(row.id, !row.enabled)
    if (res.code === 200) {
      ElMessage.success(`${action}成功`)
      loadProducts()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 删除商品
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteProduct(row.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        loadProducts()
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
    name: '',
    requiredPoints: 0,
    stock: 0,
    type: 'other',
    imageUrl: '',
    description: '',
    enabled: true
  }
  if (formRef.value) {
    formRef.value.clearValidate()
  }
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
  const formData = new FormData()
  formData.append('file', options.file)

  try {
    const response = await fetch('/api/mall/admin/upload/image', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: formData
    })

    const res = await response.json()
    if (res.code === 200) {
      // 拼接完整的后端地址
      form.value.imageUrl = 'http://localhost:8081' + res.data.url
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
  form.value.imageUrl = ''
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.product-management-container {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .no-image {
    color: #b0c0e0;
    font-size: 12px;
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
}
</style>
