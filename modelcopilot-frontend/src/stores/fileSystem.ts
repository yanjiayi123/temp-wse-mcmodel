// 用于管理文件系统
import { defineStore } from 'pinia'
import { ref } from 'vue'

interface FileContent {
  content: string
  path: string
  lastModified: number
  handle?: FileSystemFileHandle
}

// 添加类型定义
export interface FileSystemStore {
  fileContents: Map<string, FileContent>;
  currentProjectName: string | null;
  clearFiles: () => void;
  saveFile: (path: string, content: string) => void;
  saveFileHandle: (path: string, handle: FileSystemFileHandle) => void;
  getFile: (path: string) => FileContent | undefined;
  updateFile: (path: string, content: string) => Promise<void>;
  setCurrentProjectName: (name: string) => void;
  formData: FormData | null;
  currentHandle: FileSystemDirectoryHandle | FileSystemFileHandle | null;
  viewMode: 'file' | 'structure';
  setFormData: (formData: FormData) => void;
  getFormData: () => FormData | null;
  setCurrentHandle: (handle: FileSystemDirectoryHandle | FileSystemFileHandle) => void;
  getCurrentHandle: () => FileSystemDirectoryHandle | FileSystemFileHandle | null;
  toggleViewMode: () => void;
}

export const useFileSystemStore = defineStore('fileSystem', () => {
  const fileContents = ref<Map<string, FileContent>>(new Map())
  const currentProjectName = ref<string | null>(null)
  const formData = ref<FormData | null>(null)
  const currentHandle = ref<FileSystemDirectoryHandle | FileSystemFileHandle | null>(null)
  const viewMode = ref<'file' | 'structure'>('file')
  
  // 添加设置当前项目名称的方法
  const setCurrentProjectName = (name: string) => {
    currentProjectName.value = name
  }

  // 保存单个文件
  const saveFile = (path: string, content: string) => {
    fileContents.value.set(path, {
      content,
      path,
      lastModified: Date.now()
    })
    // console.log('文件已保存到store:', path)
  }
  
  // 获取文件内容
  const getFile = (path: string): FileContent | undefined => {
    return fileContents.value.get(path)
  }
  
  // 更新文件内容并写入本地
  const updateFile = async (path: string, content: string) => {
    try {
      const file = fileContents.value.get(path)
      if (!file) {
        throw new Error(`文件不存在: ${path}`)
      }

        // 更新内存中的内容
        file.content = content
        file.lastModified = Date.now()
        
        // 如果有文件句柄,则写入本地文件
        if (file.handle && 'createWritable' in file.handle) {
          try {
            // 请求写入权限
            const permissionState = await file.handle.queryPermission({ mode: 'readwrite' })
            if (permissionState === 'denied') {
              const newPermissionState = await file.handle.requestPermission({ mode: 'readwrite' })
              if (newPermissionState === 'denied') {
                throw new Error('没有文件写入权限')
              }
            }

          // 获取完整的文件路径
          const fullPath = file.path || path
          // 直接使用文件句柄创建可写流
          const writable = await file.handle.createWritable()
          await writable.write(content)
          await writable.close()
          console.log('文件已保存到本地:', fullPath)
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

  const setFormData = (newFormData: FormData) => {
    formData.value = newFormData
  }

  const getFormData = (): FormData | null => {
    return formData.value
  }

  const setCurrentHandle = (handle: FileSystemDirectoryHandle | FileSystemFileHandle) => {
    currentHandle.value = handle
  }

  const getCurrentHandle = () => {
    return currentHandle.value
  }

  const toggleViewMode = () => {
    viewMode.value = viewMode.value === 'file' ? 'structure' : 'file'
  }

  // 返回所有方法
  return {
    fileContents,
    currentProjectName,
    setCurrentProjectName,
    saveFile,
    getFile,
    updateFile,
    clearFiles,
    saveFileHandle,
    formData,
    currentHandle,
    viewMode,
    setFormData,
    getFormData,
    setCurrentHandle,
    getCurrentHandle,
    toggleViewMode
  }
}) 