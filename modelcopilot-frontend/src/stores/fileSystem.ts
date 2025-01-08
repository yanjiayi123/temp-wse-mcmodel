// 用于管理文件系统
import { defineStore, acceptHMRUpdate } from 'pinia'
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
  createFile: (path: string, content: string) => Promise<void>;
  createFolder: (path: string) => Promise<void>;
  deleteNode: (path: string) => Promise<void>;
  writeFile: (path: string, content: string) => Promise<void>;
  deleteFromFS: (path: string) => Promise<void>;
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
        console.log("更新file", file)
        
        // 如果有文件句柄,则写入本地文件
        console.log("file.handle", file.handle)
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

  const toggleViewMode = (view?: 'file' | 'structure') => {
    if (view) {
      viewMode.value = view
    }
  }

  const setViewMode = (view: 'file' | 'model') => {
    viewMode.value = view === 'file' ? 'file' : 'structure'
  }

  const createFile = async (path: string, content: string, handle: FileSystemFileHandle) => {
    console.log("createFilePath", path)
    fileContents.value.set(path, { content, path, lastModified: Date.now(), handle })
    const file = fileContents.value.get(path)
    if (file) {
      file.handle = handle
    }
    if (currentHandle.value) {
      // 实际写入文件系统
      await writeFile(path, content)
    }
  }

  const createFolder = async (path: string) => {
    console.log('进入createFolder函数，路径:', path)
    
    try {
      if (!(currentHandle.value instanceof FileSystemDirectoryHandle)) {
        throw new Error('无效的目录句柄')
      }

      // 分割路径
      const parts = path.split('/')
      let current = currentHandle.value

      // 递归创建文件夹
      for (const part of parts) {
        if (part) {
          console.log('正在创建文件夹:', part)
          current = await current.getDirectoryHandle(part, { create: true })
        }
      }

      // 创建测试文件
      const testFilePath = `${path}/test.sysml`
      console.log('正在创建测试文件:', testFilePath)
      const testFileHandle = await current.getFileHandle('test.sysml', { create: true })
      
      // 写入空内容
      const writable = await testFileHandle.createWritable()
      await writable.write('')
      await writable.close()

      // 保存文件信息和句柄
      fileContents.value.set(testFilePath, {
        content: '',
        path: testFilePath,
        lastModified: Date.now(),
        handle: testFileHandle
      })

      // 更新 formData
      const currentFormData = formData.value || new FormData()
      const testFile = new File([''], 'test.sysml', { type: 'text/plain' })
      currentFormData.append('files[]', testFile, testFilePath)
      formData.value = currentFormData

      console.log('文件夹创建成功')
      return true
    } catch (error) {
      console.error('创建文件夹失败:', error)
      throw error
    }
  }

  const deleteNode = async (path: string) => {
    // 如果是文件夹，删除所有子文件
    const toDelete = Array.from(fileContents.value.keys())
      .filter(p => p.startsWith(path))
    
    toDelete.forEach(p => fileContents.value.delete(p))
    
    if (currentHandle.value) {
      // 实际从文件系统中删除
      await deleteFromFS(path)
    }
  }

  const writeFile = async (path: string, content: string) => {
    if (currentHandle.value && currentHandle.value instanceof FileSystemDirectoryHandle) {
      const parts = path.split('/')
      let current = currentHandle.value
      
      // 创建必要的文件夹
      for (let i = 0; i < parts.length - 1; i++) {
        current = await current.getDirectoryHandle(parts[i], { create: true })
      }
      
      // 创建文件
      const fileHandle = await current.getFileHandle(parts[parts.length - 1], { create: true })
      const writable = await fileHandle.createWritable()
      await writable.write(content)
      await writable.close()
    }
  }

  const deleteFromFS = async (path: string) => {
    if (currentHandle.value && currentHandle.value instanceof FileSystemDirectoryHandle) {
      const parts = path.split('/')
      let current = currentHandle.value
      
      try {
        // 遍历到目标路径
        for (let i = 0; i < parts.length - 1; i++) {
          current = await current.getDirectoryHandle(parts[i])
        }
        
        // 删除文件或文件夹
        await current.removeEntry(parts[parts.length - 1], { recursive: true })
      } catch (error) {
        console.error('删除失败:', error)
      }
    }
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
    setViewMode,
    formData,
    currentHandle,
    viewMode,
    setFormData,
    getFormData,
    setCurrentHandle,
    getCurrentHandle,
    toggleViewMode,
    createFile,
    createFolder,
    deleteNode,
    writeFile,
    deleteFromFS
  }
})

// 添加热重载支持
if (import.meta.hot) {
  import.meta.hot.accept(acceptHMRUpdate(useFileSystemStore, import.meta.hot))
} 