// 用于管理文件内容处理
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useEditorStore = defineStore('editor', () => {
  const currentContent = ref('')
  const currentPath = ref('')

  const setContent = (content: string = '') => {
    currentContent.value = content
    console.log('store中的content已更新:', content)
  }

  const setPath = (path: string = '') => {
    currentPath.value = path
    console.log('store中的path已更新:', path)
  }

  return {
    currentContent,
    currentPath,
    setContent,
    setPath
  }
}) 