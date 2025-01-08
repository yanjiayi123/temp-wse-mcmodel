// 用于管理文件内容处理
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useEditorStore = defineStore('editor', () => {
  const currentContent = ref('')
  const currentFilePath = ref('')
  const currentImage = ref('')
  const currentStructurePath = ref('')
  const errorMessage = ref('')

  const setContent = (content: string = '') => {
    currentContent.value = content
    // console.log('store中的content已更新:', content)
  }

  const setFilePath = (path: string = '') => {
    currentFilePath.value = path
    // console.log('store中的filePath已更新:', path)
  }

  const setCurrentImage = (imageData: string) => {
    currentImage.value = imageData;
  }

  const setStructurePath = (path: string = '') => {
    currentStructurePath.value = path
    // console.log('store中的structurePath已更新:', path)
  }

  const setErrorMessage = (message: string = '') => {
    errorMessage.value = message
  }

  return {
    currentContent,
    currentFilePath,
    currentStructurePath,
    errorMessage,
    currentImage,
    setContent,
    setFilePath,
    setStructurePath,
    setErrorMessage,
    setCurrentImage
  }
}) 