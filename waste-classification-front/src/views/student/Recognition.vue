<template>
  <div class="recognition-container">
    <el-row :gutter="20">
      <!-- 左侧上传区域 -->
      <el-col :span="12">
        <el-card class="upload-card">
          <template #header>
            <span>上传图片</span>
          </template>
          
          <el-upload
            ref="uploadRef"
            class="upload-wrapper"
            drag
            :http-request="customUpload"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="handleSuccess"
            :on-error="handleError"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              将图片拖到此处，或<em>点击上传</em>
            </div>

            <template #tip>
              <div class="el-upload__tip">
                支持 JPG/PNG/JPEG 格式，单张图片不超过 5MB
              </div>
            </template>
          </el-upload>
          
          <!-- 预览区域 -->
          <div v-if="previewImage" class="preview-area">
            <el-image
              :src="previewImage"
              fit="contain"
              class="preview-image"
              :preview-src-list="[previewImage]"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><picture-filled /></el-icon>
                  <span>图片加载失败</span>
                </div>
              </template>
            </el-image>
          </div>
        </el-card>
        
        <!-- 打卡和答题入口 -->
        <el-card class="points-card" style="margin-top: 20px;">
          <template #header>
            <span>获取积分</span>
          </template>
          
          <div class="points-actions">
            <el-button type="primary" @click="handleCheckIn" :disabled="hasCheckedIn">
              {{ hasCheckedIn ? '今日已打卡' : '每日打卡' }}
            </el-button>
            <el-button type="success" @click="dialogVisible = true" :disabled="hasMaxQuiz">
              分类答题
            </el-button>
          </div>

          <div class="points-info">
            <div class="info-item">
              <span class="label">当前积分：</span>
              <span class="value">{{ pointsStore.balance }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧识别结果 -->
      <el-col :span="12">
        <el-card class="result-card">
          <template #header>
            <span>识别结果</span>
          </template>
          
          <el-empty v-if="!recognitionResult" description="请上传垃圾图片进行识别" />
          
          <div v-else class="result-content">
            <div class="result-header">
              <el-tag :type="getResultType(recognitionResult.type)" size="large">
                {{ recognitionResult.type }}
              </el-tag>
              <div class="points-gained">
                <el-icon><Coin /></el-icon>
                +{{ recognitionResult.pointsEarned }} 积分
              </div>
            </div>
            
            <div class="result-body">
              <div class="result-section">
                <div class="section-title">投放建议</div>
                <p>{{ recognitionResult.suggestion }}</p>
              </div>
              
              <div class="result-section">
                <div class="section-title">注意事项</div>
                <p>{{ recognitionResult.notice }}</p>
              </div>
              
              <div class="result-section">
                <div class="section-title">置信度</div>
                <el-progress 
                  :percentage="recognitionResult.confidence" 
                  :color="confidenceColor"
                />
              </div>
            </div>
            
            <div class="result-footer">
              <el-button type="primary" @click="$router.push('/student/records')">
                查看识别记录
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 答题对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="垃圾分类知识答题"
      width="600px"
    >
      <div v-if="currentQuestion" class="quiz-content">
        <div class="question-info">
          第 {{ currentQuestionIndex + 1 }} / {{ questions.length }} 题
        </div>
        
        <div class="question-text">{{ currentQuestion.question }}</div>
        
        <el-radio-group v-model="selectedAnswer" class="question-options">
          <el-radio
            v-for="option in currentQuestion.options"
            :key="option.key"
            :label="option.key"
          >
            {{ option.value }}
          </el-radio>
        </el-radio-group>
      </div>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAnswer">提交答案</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { usePointsStore } from '@/stores/points'
import { uploadImage } from '@/api/recognition'
import { dailyCheckIn, getQuizQuestions, submitQuiz, getPointsBalance, getPointsRecords } from '@/api/points'
import { ElMessage } from 'element-plus'
import { UploadFilled, Coin, PictureFilled } from '@element-plus/icons-vue'

const pointsStore = usePointsStore()
const uploadRef = ref(null)
const uploading = ref(false)

// 上传相关
const previewImage = ref('')

// 识别结果
const recognitionResult = ref(null)

// 打卡和答题
const hasCheckedIn = ref(false)
const hasMaxQuiz = ref(false)
const dialogVisible = ref(false)
const questions = ref([])
const currentQuestionIndex = ref(0)
const selectedAnswer = ref('')
const quizAnswers = ref([])

const beforeUpload = (file) => {
  const validTypes = ['image/jpeg', 'image/png', 'image/jpg']
  const maxSize = 5 * 1024 * 1024

  if (!validTypes.includes(file.type)) {
    ElMessage.error('只能上传 JPG/PNG 格式的图片')
    return false
  }

  if (file.size > maxSize) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }

  return true
}

// 自定义上传
const customUpload = async (options) => {
  const { file, onSuccess, onError } = options
  uploading.value = true

  try {
    const response = await uploadImage(file)
    console.log('上传响应:', response)

    if (response.code === 200) {
      const imageData = response.data
      const imageUrl = imageData.imageUrl || ''
      previewImage.value = imageUrl

      recognitionResult.value = {
        type: imageData.wasteType,
        confidence: imageData.confidence || 85,
        pointsEarned: imageData.pointsEarned || 2,
        suggestion: imageData.suggestion,
        notice: imageData.note
      }

      pointsStore.addRecord({
        points: recognitionResult.value.pointsEarned,
        source: '识别垃圾',
        time: new Date().toISOString()
      })

      ElMessage.success('识别成功！获得 ' + recognitionResult.value.pointsEarned + ' 积分')

      if (onSuccess) onSuccess(response)
    } else {
      ElMessage.error(response.message || '识别失败')
      if (onError) onError(new Error(response.message))
    }
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error('上传失败：' + (error.message || '请重试'))
    if (onError) onError(error)
  } finally {
    uploading.value = false
  }
}

const handleSuccess = () => {
  // 已在 customUpload 中处理
}

const handleError = () => {
  // 已在 customUpload 中处理
}

const getResultType = (type) => {
  const typeMap = {
    '可回收物': 'success',
    '厨余垃圾': 'warning',
    '有害垃圾': 'danger',
    '其他垃圾': 'info'
  }
  return typeMap[type] || 'info'
}

const confidenceColor = computed(() => {
  if (!recognitionResult.value) return '#409EFF'
  const confidence = recognitionResult.value.confidence
  if (confidence >= 80) return '#67C23A'
  if (confidence >= 60) return '#E6A23C'
  return '#F56C6C'
})

// 打卡
const handleCheckIn = async () => {
  try {
    const res = await dailyCheckIn()
    pointsStore.addRecord({
      points: res.points,
      source: '每日打卡',
      time: new Date().toISOString()
    })
    try {
      const balanceRes = await getPointsBalance()
      pointsStore.setBalance(balanceRes)
    } catch (e) {
      console.error('获取积分失败:', e)
    }
    ElMessage.success('打卡成功！获得 ' + res.points + ' 积分')
    hasCheckedIn.value = true
    window.location.reload()
  } catch (error) {
    console.error('打卡失败:', error)
  }
}

// 加载题目
const loadQuestions = async () => {
  try {
    const res = await getQuizQuestions({ limit: 5 })
    questions.value = res.questions || res
    currentQuestionIndex.value = 0
    quizAnswers.value = []
  } catch (error) {
    console.error('加载题目失败:', error)
  }
}

// 提交答案
const submitAnswer = async () => {
  if (!selectedAnswer.value) {
    ElMessage.warning('请选择答案')
    return
  }

  quizAnswers.value.push({
    questionId: questions.value[currentQuestionIndex.value].id,
    answer: selectedAnswer.value
  })

  if (currentQuestionIndex.value >= questions.value.length - 1) {
    try {
      const res = await submitQuiz({ answers: quizAnswers.value })
      ElMessage.success('答题完成！获得 ' + res.points + ' 积分')
      pointsStore.addRecord({
        points: res.points,
        source: '分类答题',
        time: new Date().toISOString()
      })
      dialogVisible.value = false
      hasMaxQuiz.value = true
    } catch (error) {
      console.error('提交失败:', error)
    }
  } else {
    currentQuestionIndex.value++
    selectedAnswer.value = ''
  }
}

const currentQuestion = computed(() => {
  return questions.value[currentQuestionIndex.value]
})

// 初始化
onMounted(async () => {
  try {
    const recordsRes = await getPointsRecords({ limit: 10 })
    const today = new Date().toDateString()
    const records = recordsRes.data?.content || recordsRes.data?.records || []
    const hasTodayCheckIn = records.some(record =>
      record.source === '每日打卡' && new Date(record.time).toDateString() === today
    )
    hasCheckedIn.value = !!hasTodayCheckIn
  } catch (error) {
    console.error('检查打卡状态失败:', error)
  }
  
  await loadQuestions()
})
</script>

<style scoped lang="scss">
.recognition-container {
  .upload-card,
  .result-card,
  .points-card {
    height: 100%;
  }
  
  .upload-wrapper {
    width: 100%;

    :deep(.el-upload-dragger) {
      width: 100%;
      height: 200px;
    }
  }

  .preview-area {
    margin-top: 20px;
    width: 100%;

    .preview-image {
      width: 100%;
      height: 300px;
      border-radius: 4px;
      display: block;
      
      :deep(.el-image__inner) {
        object-fit: contain;
        max-width: 100%;
        max-height: 100%;
      }
    }

    .image-error {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 40px;
      color: #999;
      font-size: 14px;

      .el-icon {
        font-size: 40px;
        margin-bottom: 10px;
      }
    }
  }
  
  .points-actions {
    display: flex;
    gap: 10px;
    margin-bottom: 15px;
  }
  
  .points-info {
    .info-item {
      display: flex;
      justify-content: space-between;
      padding: 8px 0;
      border-bottom: 1px solid #f0f0f0;
      
      &:last-child {
        border-bottom: none;
      }
      
      .label {
        color: #606266;
      }
      
      .value {
        font-weight: bold;
        color: #409EFF;
      }
    }
  }
  
  .result-content {
    .result-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 20px;
      
      .el-tag {
        padding: 10px 20px;
        font-size: 16px;
      }
      
      .points-gained {
        color: #67C23A;
        font-size: 18px;
        font-weight: bold;
        display: flex;
        align-items: center;
        
        .el-icon {
          margin-right: 4px;
        }
      }
    }
    
    .result-body {
      .result-section {
        margin-bottom: 20px;
        
        .section-title {
          font-weight: bold;
          color: #303133;
          margin-bottom: 10px;
        }
        
        p {
          color: #606266;
          line-height: 1.6;
        }
      }
    }
  }
  
  .quiz-content {
    .question-info {
      color: #999;
      margin-bottom: 10px;
    }
    
    .question-text {
      font-size: 16px;
      font-weight: bold;
      margin-bottom: 20px;
    }
    
    .question-options {
      display: flex;
      flex-direction: column;
      gap: 10px;
    }
  }
}
</style>
