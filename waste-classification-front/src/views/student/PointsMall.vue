<template>
  <div class="mall-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>积分商城</span>
          <div class="header-actions">
            <el-select v-model="filterType" placeholder="全部分类" clearable size="default" @change="loadProducts">
              <el-option label="学习用品" value="study" />
              <el-option label="生活用品" value="daily" />
              <el-option label="运动用品" value="sports" />
              <el-option label="其他" value="other" />
            </el-select>
            <el-input
              v-model="keyword"
              placeholder="搜索商品"
              style="width: 200px; margin-left: 10px;"
              clearable
              @keyup.enter="loadProducts"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </div>
      </template>
      
      <!-- 商品列表 -->
      <el-row :gutter="20" v-loading="loading">
        <el-col :span="8" v-for="product in filteredProducts" :key="product.id">
          <el-card class="product-card" shadow="hover">
            <el-image
              :src="product.imageUrl"
              fit="cover"
              class="product-image"
            />
            
            <div class="product-info">
              <div class="product-title">
                <el-tag size="small" v-if="product.type" style="margin-right: 8px;">{{ getTypeText(product.type) }}</el-tag>
                {{ product.name }}
              </div>
              <div class="product-desc">{{ product.description }}</div>
              
              <div class="product-meta">
                <div class="product-points">
                  <el-icon><Coin /></el-icon>
                  {{ product.requiredPoints }} 积分
                </div>
                <div class="product-stock">
                  库存：{{ product.stock }}
                </div>
              </div>
              
              <el-button
                type="primary"
                style="width: 100%; margin-top: 10px;"
                :disabled="product.stock === 0 || pointsStore.balance < product.requiredPoints"
                @click="handleExchange(product)"
              >
                {{ getButtonText(product) }}
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[6, 12, 24]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadProducts"
        @current-change="loadProducts"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <!-- 兑换确认对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="确认兑换"
      width="500px"
    >
      <div v-if="selectedProduct" class="exchange-info">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="商品名称">
            {{ selectedProduct.name }}
          </el-descriptions-item>
          <el-descriptions-item label="所需积分">
            <span style="color: #F56C6C;">{{ selectedProduct.requiredPoints }} 积分</span>
          </el-descriptions-item>
          <el-descriptions-item label="当前积分">
            <span style="color: #67C23A;">{{ pointsStore.balance }} 积分</span>
          </el-descriptions-item>
          <el-descriptions-item label="商品描述">
            {{ selectedProduct.description }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-alert
          title="兑换说明"
          type="info"
          :closable="false"
          style="margin-top: 15px;"
        >
          <p>1. 兑换成功后积分将自动扣除</p>
          <p>2. 请在"我的订单"中查看兑换进度</p>
          <p>3. 如有问题请联系管理员</p>
        </el-alert>
      </div>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmExchange" :loading="exchanging">
          确认兑换
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { usePointsStore } from '@/stores/points'
import { getProducts, exchangeProduct } from '@/api/product'
import { ElMessage } from 'element-plus'
import { Search, Coin } from '@element-plus/icons-vue'

const pointsStore = usePointsStore()

const loading = ref(false)
const exchanging = ref(false)
const products = ref([])
const filterType = ref('')
const keyword = ref('')
const dialogVisible = ref(false)
const selectedProduct = ref(null)

const pagination = reactive({
  page: 1,
  pageSize: 6,
  total: 0
})

const loadProducts = async () => {
  loading.value = true

  try {
    const res = await getProducts()
    // 后端返回格式：{ code: 200, message: 'success', data: [...] }
    products.value = Array.isArray(res) ? res : (res.data || [])
    pagination.total = products.value.length
  } catch (error) {
    console.error('加载商品失败:', error)
  } finally {
    loading.value = false
  }
}

const filteredProducts = computed(() => {
  let result = products.value

  if (filterType.value) {
    result = result.filter(p => p.type === filterType.value)
  }

  if (keyword.value) {
    result = result.filter(p => p.name.toLowerCase().includes(keyword.value.toLowerCase()))
  }

  return result
})

const getButtonText = (product) => {
  if (product.stock === 0) return '已售罄'
  if (pointsStore.balance < product.requiredPoints) return '积分不足'
  return '立即兑换'
}

const handleExchange = (product) => {
  selectedProduct.value = product
  dialogVisible.value = true
}

const confirmExchange = async () => {
  if (!selectedProduct.value) return

  exchanging.value = true

  try {
    await exchangeProduct({ productId: selectedProduct.value.id })
    ElMessage.success('兑换成功！请前往"我的订单"查看')
    dialogVisible.value = false

    pointsStore.setBalance(pointsStore.balance - selectedProduct.value.requiredPoints)

    loadProducts()
  } catch (error) {
    console.error('兑换失败:', error)
  } finally {
    exchanging.value = false
  }
}

const getTypeText = (type) => {
  const typeMap = {
    'study': '学习用品',
    'daily': '生活用品',
    'sports': '运动用品',
    'other': '其他'
  }
  return typeMap[type] || '其他'
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped lang="scss">
.mall-container {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    .header-actions {
      display: flex;
      align-items: center;
    }
  }
  
  .product-card {
    margin-bottom: 20px;
    
    .product-image {
      width: 100%;
      height: 200px;
      border-radius: 4px;
    }
    
    .product-info {
      padding-top: 15px;
      
      .product-title {
        font-size: 16px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 8px;
      }
      
      .product-desc {
        font-size: 14px;
        color: #606266;
        margin-bottom: 10px;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }
      
      .product-meta {
        display: flex;
        align-items: center;
        justify-content: space-between;
        
        .product-points {
          color: #F56C6C;
          font-size: 18px;
          font-weight: bold;
          display: flex;
          align-items: center;
          
          .el-icon {
            margin-right: 4px;
          }
        }
        
        .product-stock {
          font-size: 12px;
          color: #999;
        }
      }
    }
  }
  
  .exchange-info {
    p {
      margin: 5px 0;
      font-size: 12px;
    }
  }
}
</style>
