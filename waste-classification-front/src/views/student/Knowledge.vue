<template>
  <div class="knowledge-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类知识</span>
          <el-input
            v-model="keyword"
            placeholder="搜索垃圾分类知识"
            style="width: 300px;"
            clearable
            @keyup.enter="loadKnowledge"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </template>
      
      <!-- 分类筛选 -->
      <el-tabs v-model="activeCategory" @tab-change="loadKnowledge">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="可回收物" name="可回收物" />
        <el-tab-pane label="厨余垃圾" name="厨余垃圾" />
        <el-tab-pane label="有害垃圾" name="有害垃圾" />
        <el-tab-pane label="其他垃圾" name="其他垃圾" />
      </el-tabs>
      
      <!-- 知识列表 -->
      <el-row :gutter="20" v-loading="loading">
        <el-col :span="12" v-for="item in knowledgeList" :key="item.id">
          <el-card class="knowledge-item" shadow="hover" @click="$router.push(`/student/knowledge/${item.id}`)">
            <div class="knowledge-content">
              <!-- 封面图片 -->
              <div v-if="item.coverImage" class="knowledge-cover">
                <el-image
                  :src="item.coverImage"
                  fit="cover"
                  class="cover-img"
                />
              </div>
              <el-tag :type="getCategoryType(item.category)" size="small" style="margin-bottom: 10px;">
                {{ item.category }}
              </el-tag>
              <div class="knowledge-title">{{ item.title }}</div>
              <div class="knowledge-desc">{{ item.summary }}</div>
              <div class="knowledge-meta">
                <span><el-icon><Clock /></el-icon> {{ formatDate(item.createTime) }}</span>
                <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-if="!loading && knowledgeList.length === 0" description="暂无内容" />
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadKnowledge"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getKnowledgeContents } from '@/api/knowledge'
import { Clock, View, Search } from '@element-plus/icons-vue'

const loading = ref(false)
const knowledgeList = ref([])
const keyword = ref('')
const activeCategory = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const getCategoryType = (category) => {
  const typeMap = {
    '可回收物': 'success',
    '厨余垃圾': 'warning',
    '有害垃圾': 'danger',
    '其他垃圾': 'info'
  }
  return typeMap[category] || 'info'
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  return d.toLocaleString('zh-CN')
}

const loadKnowledge = async () => {
  loading.value = true

  try {
    const params = {
      page: pagination.page,
      limit: pagination.pageSize,
      category: activeCategory.value || undefined,
      keyword: keyword.value || undefined
    }

    const res = await getKnowledgeContents(params)
    console.log('知识响应:', res)
    knowledgeList.value = res.data?.contents || res.data || []
    pagination.total = res.data?.total || knowledgeList.value.length
  } catch (error) {
    console.error('加载知识失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadKnowledge()
})
</script>

<style scoped lang="scss">
.knowledge-container {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .knowledge-item {
    margin-bottom: 20px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
    }

    .knowledge-content {
      .knowledge-cover {
        margin-bottom: 15px;
        border-radius: 8px;
        overflow: hidden;
        display: flex;
        align-items: center;
        justify-content: center;
        background: #1a1f3a;

        .cover-img {
          width: 100%;
          height: 250px;
          object-fit: contain;
        }
      }

      .knowledge-title {
        font-size: 16px;
        font-weight: bold;
        color: #ffffff;
        margin-bottom: 10px;
      }

      .knowledge-desc {
        color: #f0f5ff;
        font-size: 14px;
        margin-bottom: 15px;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }

      .knowledge-meta {
        font-size: 12px;
        color: #bbb;
        display: flex;
        gap: 15px;

        span {
          display: flex;
          align-items: center;

          .el-icon {
            margin-right: 4px;
          }
        }
      }
    }
  }
}
</style>
