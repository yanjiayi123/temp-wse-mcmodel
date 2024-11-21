// 用于管理文件系统
import { defineStore } from 'pinia'
import { ref } from 'vue'

interface FileContent {
  content: string
  path: string
  lastModified: number
}

export const useFileSystemStore = defineStore('fileSystem', () => {
  const fileContents = ref<Map<string, FileContent>>(new Map())
  
  // 保存单个文件
  const saveFile = (path: string, content: string) => {
    fileContents.value.set(path, {
      content,
      path,
      lastModified: Date.now()
    })
    console.log('文件已保存到store:', path)
  }
  
  // 获取文件内容
  const getFile = (path: string): FileContent | undefined => {
    return fileContents.value.get(path)
  }
  
  // 更新文件内容
  const updateFile = (path: string, content: string) => {
    const file = fileContents.value.get(path)
    if (file) {
      file.content = content
      file.lastModified = Date.now()
      console.log('文件已更新:', path)
    }
  }

  // 清理所有文件
  const clearFiles = () => {
    fileContents.value.clear()
    console.log('文件存储已清理')
  }

  // 返回所有方法
  return {
    fileContents,
    saveFile,
    getFile,
    updateFile,
    clearFiles
  }
}) 