// 用于管理文件系统
import { defineStore } from 'pinia'
import { ref } from 'vue'

interface FileContent {
  content: string
  path: string
  lastModified: number
  handle?: FileSystemFileHandle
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
  
  // 更新文件内容并写入本地
  const updateFile = async (path: string, content: string) => {
    try {
      const file = fileContents.value.get(path)
      console.log('file1:', file)
      if (!file) {
        throw new Error(`文件不存在: ${path}`)
      }

      // 更新内存中的内容
      file.content = content
      file.lastModified = Date.now()
      console.log('file2:', file)
      // 如果有文件句柄,则写入本地文件
      console.log('file22:', file.handle)
      if (file.handle) {
        console.log('file23:', file.handle)
      }
      if (file.handle && 'createWritable' in file.handle) {
        try {
          // 请求写入权限
          console.log('file4')
          const permissionState = await file.handle.queryPermission({ mode: 'readwrite' })
          if (permissionState === 'denied') {
            console.log('file5')
            const newPermissionState = await file.handle.requestPermission({ mode: 'readwrite' })
            if (newPermissionState === 'denied') {
              console.log('file6')
              throw new Error('没有文件写入权限')
            }
          }
          console.log('file7')
          const writable = await file.handle.createWritable()
          console.log('file8')
          await writable.write(content)
          console.log('file9')
          await writable.close()
          console.log('file10')
          console.log('文件已保存到本地:', path)
        } catch (error) {
          if (error instanceof Error) {
            throw new Error(`写入文件失败: ${error.message}`);
          } else {
            throw new Error('写入文件失败: 未知错误');
          }
        }
      }
    } catch (error) {
      console.error('更新文件失败:', error)
      throw error
    }
  }

  // 清理所有文件
  const clearFiles = () => {
    fileContents.value.clear()
    console.log('文件存储已清理')
  }

  // 保存文件句柄
  const saveFileHandle = (path: string, handle: FileSystemFileHandle) => {
    const file = fileContents.value.get(path)
    if (file) {
      file.handle = handle
    }
  }

  // 返回所有方法
  return {
    fileContents,
    saveFile,
    getFile,
    updateFile,
    clearFiles,
    saveFileHandle
  }
}) 