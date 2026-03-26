import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const usePointsStore = defineStore('points', () => {
  // 状态
  const balance = ref(0)
  const records = ref([])
  
  // 计算属性
  const totalPoints = computed(() => {
    return records.value.reduce((sum, record) => sum + record.points, 0)
  })
  
  // 方法
  function setBalance(newBalance) {
    balance.value = newBalance
  }
  
  function setRecords(newRecords) {
    records.value = newRecords
  }
  
  function addRecord(record) {
    records.value.unshift(record)
    balance.value += record.points
  }
  
  return {
    balance,
    records,
    totalPoints,
    setBalance,
    setRecords,
    addRecord
  }
})
