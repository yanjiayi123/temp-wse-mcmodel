// FileSolve.ts
import { defineStore } from 'pinia'
import type { HistoryProject } from '@/components/history/HistorySolve'

// 项目基本信息接口
export interface ProjectInfo {
  name?: string // 最初项目名称
  path: string // 项目路径（文件或目录名）
  type: 'file' | 'directory' // 项目类型
  openTime: number // 项目打开时间戳
}

// 目录项结构接口
export interface DirectoryItem {
  name: string  // 显示名称
  path: string  // 相对根目录的完整路径
  type: 'directory' | 'file' // 类型标识
  children?: DirectoryItem[] // 子项（仅目录有效）
}

// 结构节点接口
export interface StructureNode {
  name: string, // 显示名称
  type: string, // SysML元素类型
  path: string, // 关联文件路径（空字符串表示项目级）
  children?: StructureNode[]
}

// 文件解析图片接口
export interface FileImage {
  timestamp: number // 生成时间戳
  filePath: string // 关联文件路径
  svgData: string // SVG base64数据
}

// 结构解析图片接口
export interface StructureImage {
  timestamp: number     // 生成时间戳
  filePath: string | null // 关联文件路径（null表示项目整体）
  structurePath: string // 结构路径数组
  svgData: string       // SVG base64数据
}

// 文件权限接口
export interface FilePermission {
  writable: boolean     // 是否可写
  expiredAt: number     // 权限过期时间戳
}

// 历史快照接口
export interface HistorySnapshot {
  project: ProjectInfo
  directoryTree: DirectoryItem[]
  fileCache: Map<string, string>
  fileImages: FileImage[]
  structureImages: StructureImage[]
  permission: FilePermission
  projectStructure: StructureNode
  fileStructures: Map<string, StructureNode>
}

export const fileSolve = defineStore('file', {
  state: () => ({
    currentProject: null as ProjectInfo | null, // 当前打开的项目
    currentFilePath: null as string | null, // 当前打开的文件
    directoryTree: [] as DirectoryItem[], // 目录树结构
    fileCache: new Map<string, string>(), // 文件内容缓存
    fileImages: [] as FileImage[], // 文件解析图片集合
    structureImages: [] as StructureImage[], // 结构解析图片集合
    projectStructure: {} as StructureNode, // 项目结构
    fileStructures: new Map<string, StructureNode>(), // 文件结构集合
    fileHandle: null as FileSystemFileHandle | null, // 文件句柄(单文件项目)
    directoryHandle: null as FileSystemDirectoryHandle | null, // 目录句柄(文件夹项目)
    permission: { // 当前权限状态
      writable: false,
      expiredAt: 0
    } as FilePermission
  }),

  actions: {
    /**
     * 打开文件或目录
     * @param type - 打开类型：'file' | 'directory'
     */
    async openFileOrDirectory(type: 'file' | 'directory') {
      try {
        if (type === 'file') {
          const [handle] = await window.showOpenFilePicker()
          this.fileHandle = handle
          this.currentProject = {
            path: handle.name,
            type: 'file',
            openTime: Date.now()
          }
          await this.buildFileTree() // 构建单文件目录树
          await this.readFileContent(`/${handle.name}`)
        } else {
          this.directoryHandle = await window.showDirectoryPicker()
          this.currentProject = {
            path: this.directoryHandle.name,
            type: 'directory',
            openTime: Date.now()
          }
          await this.buildDirectoryTree()
        }
        await this.requestPermission() // 自动请求初始权限
      } catch (error) {
        console.error('打开文件失败:', error)
      }
    },

    /* 构建单文件目录树(单文件项目) */
    async buildFileTree() {
      if (!this.fileHandle) return
      this.directoryTree = [{
        name: this.fileHandle.name,
        path: `/${this.fileHandle.name}`,
        type: 'file',
        children: []
      }]
    },

    /* 构建完整目录树(文件夹项目) */
    async buildDirectoryTree() {
      if (!this.directoryHandle) return
      this.directoryTree = await this.traverseDirectory(this.directoryHandle)
    },

    /**
     * 递归遍历目录生成树结构
     * @param dirHandle - 目录句柄
     * @param path - 当前相对路径
     */
    async traverseDirectory(
        dirHandle: FileSystemDirectoryHandle,
        path = ''
    ): Promise<DirectoryItem[]> {
      const items: DirectoryItem[] = []
      for await (const entry of dirHandle.values()) {
        const itemPath = `${path}/${entry.name}`
        const item: DirectoryItem = {
          name: entry.name,
          path: itemPath,
          type: entry.kind === 'directory' ? 'directory' : 'file'
        }
        if (entry.kind === 'directory') {
          item.children = await this.traverseDirectory(
              entry as FileSystemDirectoryHandle,
              itemPath
          )
          // 自动处理空目录显示问题
          if (item.children.length === 0) {
            item.children.push({
              name: 'model.sysml',
              path: `${itemPath}/model.sysml`,
              type: 'file'
            })
          }
        }
        items.push(item)
      }
      return items
    },

    /* 获取Element UI兼容格式的目录树 */
    getFormattedTree(): Array<Record<string, any>> {
      const format = (items: DirectoryItem[]): Array<Record<string, any>> => {
        return items.map(item => ({
          label: item.name,
          path: item.path,
          isDir: item.type === 'directory',
          children: item.children ? format(item.children) : []
        }))
      }
      return format(this.directoryTree)
    },

    /* 设定当前打开的文件 */
    setCurrentFile(filePath: string) {
      this.currentFilePath = filePath
    },

    /**
     * 读取文件内容(带缓存)
     * @param filePath - 相对路径
     */
    async readFileContent(filePath: string) {
      if (this.fileCache.has(filePath)) {
        return this.fileCache.get(filePath)
      }

      try {
        const handle = await this.getFileHandle(filePath)
        const file = await handle.getFile()
        const content = await file.text()
        this.fileCache.set(filePath, content)
        return content
      } catch (error) {
        console.error('读取文件失败:', error)
        return null
      }
    },

    /**
     * 获取文件句柄
     * @param filePath - 相对路径
     */
    async getFileHandle(filePath: string) {
      if (this.currentProject?.type === 'file') {
        return this.fileHandle!
      }

      if (!this.directoryHandle) throw new Error('未打开目录')
      const pathSegments = filePath.split('/').filter(p => p)
      let handle = this.directoryHandle
      for (let i = 0; i < pathSegments.length - 1; i++) {
        handle = await handle.getDirectoryHandle(pathSegments[i])
      }
      return handle.getFileHandle(pathSegments[pathSegments.length - 1])
    },

    /**
     * 保存文件修改
     * @param filePath - 相对路径
     * @param content - 新内容
     */
    async saveFile(filePath: string, content: string) {
      if (!await this.checkPermission()) throw new Error('无写入权限')

      try {
        const handle = await this.getFileHandle(filePath)
        const writable = await handle.createWritable()
        await writable.write(content)
        await writable.close()
        this.fileCache.set(filePath, content)
        return true
      } catch (error) {
        console.error('保存文件失败:', error)
        return false
      }
    },

    /**
     * 创建新文件/目录
     * @param path - 完整相对路径
     * @param type - 创建类型
     */
    async createItem(path: string, type: 'file' | 'directory') {
      if (!await this.checkPermission()) throw new Error('无写入权限')
      if (this.currentProject?.type === 'file') return false
      try {
        const pathSegments = path.split('/').filter(p => p)
        let handle = this.directoryHandle!
        for (let i = 0; i < pathSegments.length - 1; i++) {
          handle = await handle.getDirectoryHandle(pathSegments[i])
        }
        const name = pathSegments[pathSegments.length - 1]
        if (type === 'file') {
          await handle.getFileHandle(name, { create: true })
        } else {
          await handle.getDirectoryHandle(name, { create: true })
        }
        await this.buildDirectoryTree()
        return true
      } catch (error) {
        console.error('创建失败:', error)
        return false
      }
    },

    /**
     * 删除文件/目录
     * @param path - 完整相对路径
     */
    async deleteItem(path: string) {
      if (!await this.checkPermission()) throw new Error('无写入权限')
      if (this.currentProject?.type === 'file') return false
      try {
        const pathSegments = path.split('/').filter(p => p)
        const parentPath = pathSegments.slice(0, -1)
        const name = pathSegments[pathSegments.length - 1]
        let parentHandle = this.directoryHandle!
        for (const segment of parentPath) {
          parentHandle = await parentHandle.getDirectoryHandle(segment)
        }
        await parentHandle.removeEntry(name, { recursive: true })
        await this.buildDirectoryTree()
        // 清理关联的文件结构
        const filePath = path.startsWith('/') ? path : `/${path}`
        this.fileStructures.delete(filePath)
        return true
      } catch (error) {
        console.error('删除失败:', error)
        return false
      }
    },

    /* 设置项目结构数据 */
    setProjectStructure(structure: StructureNode) {
      this.projectStructure = structure
    },

    /**
     * 设置指定文件的文件结构
     * @param filePath - 文件路径
     * @param structure - 文件结构数据
     */
    setFileStructure(filePath: string, structure: StructureNode) {
      this.fileStructures.set(filePath, structure)
    },

    /**
     * 获取指定文件的文件结构
     * @param filePath - 文件路径
     */
    getFileStructure(filePath: string): StructureNode | undefined {
      return this.fileStructures.get(filePath)
    },

    /* 权限有效性检查(同时验证系统权限) */
    async checkPermission() {
      // 检查自定义有效期
      if (!(this.permission.writable && this.permission.expiredAt > Date.now())) {
        return false
      }
      // 验证句柄权限
      if (this.directoryHandle) {
        return await this.directoryHandle.queryPermission({ mode: 'readwrite' }) === 'granted'
      }
      if (this.fileHandle) {
        return await this.fileHandle.queryPermission({ mode: 'readwrite' }) === 'granted'
      }
      return false
    },

    /* 请求文件权限(权限初始化) */
    async requestPermission() {
      try {
        let permission = false
        if (this.directoryHandle) {
          permission = await this.directoryHandle.requestPermission({ mode: 'readwrite' }) === 'granted'
        } else if (this.fileHandle) {
          permission = await this.fileHandle.requestPermission({ mode: 'readwrite' }) === 'granted'
        }
        if (permission) {
          this.permission = {
            writable: true,
            expiredAt: Date.now() + 3600000 // 1小时有效期
          }
        }
        return permission
      } catch (error) {
        console.error('权限请求失败:', error)
        return false
      }
    },

    /**
     * 添加文件可视化图片
     * @param filePath - 文件路径
     * @param svgData - SVG数据
     */
    addFileImage(filePath: string, svgData: string) {
      this.fileImages.push({
        timestamp: Date.now(),
        filePath,
        svgData
      })
      // 按时间倒序排列
      this.fileImages.sort((a, b) => b.timestamp - a.timestamp)
    },

    /**
     * 添加结构解析图片
     * @param filePath - 文件路径(null表示项目整体结构)
     * @param structurePath - 结构路径
     * @param svgData - SVG数据
     */
    addStructureImage(filePath: string | null, structurePath: string, svgData: string) {
      this.structureImages.push({
        timestamp: Date.now(),
        filePath,
        structurePath,
        svgData
      })
      // 按时间倒序排列
      this.structureImages.sort((a, b) => b.timestamp - a.timestamp)
    },

    /* 获取图片菜单 */
    getImageList() {
      return [...this.fileImages, ...this.structureImages]
          .sort((a, b) => b.timestamp - a.timestamp)
          .map(img => ({
            timestamp: img.timestamp,
            path: 'structurePath' in img ? img.structurePath : img.filePath
          }));
    },

    /* 通过文件路径或结构路径和时间戳获取文件图片 */
    getImage(path: string, timestamp: number) {
      const fileImage =  this.fileImages.find(
          img => img.filePath === path && img.timestamp === timestamp)
      if (fileImage) return fileImage
      const strucImage = this.structureImages.find(
          img => img.structurePath === path && img.timestamp === timestamp)
      if (strucImage) return strucImage
    },

    /* 获取所有文件路径(区分当前文件与其他文件)，用于import检查 */
    async getImportFiles() {
      // 获取目录树中所有文件路径
      const getAllFilePaths = (items: DirectoryItem[]): string[] => {
        return items.flatMap(item => {
          if (item.type === 'file') return [item.path]
          if (item.children) return getAllFilePaths(item.children)
          return []
        })
      }
      const allPaths = getAllFilePaths(this.directoryTree)
      const currentPath = this.currentFilePath
      // 并行读取所有文件内容
      const allContents = await Promise.all(
          allPaths.map(async path => ({
            path,
            content: await this.readFileContent(path)
          }))
      )
      // 分离当前文件和其他文件
      const currentFile = allContents.find(f => f.path === currentPath)?.content || null
      const otherFiles = allContents
          .filter(f => f.path !== currentPath)
          .map(f => f.content)
      return {
        currentFile,
        otherFiles
      }
    },

    /**
     * 从历史项目恢复完整状态
     * @param project - 历史项目
     */
    async restoreFromHistory(project: HistoryProject) {
      if (!project) throw new Error('找不到指定历史项目')
      try {
        // 获取新目录句柄
        const handle = await window.showDirectoryPicker()
        // 清空目标目录
        await this.cleanDirectory(handle)
        // 转换数据结构
        const fileCache = new Map(project.snapshot.fileCache)
        const fileStructures = new Map(project.snapshot.fileStructures)
        
        // 创建有效快照
        const validSnapshot = {
          ...project.snapshot,
          fileCache,
          fileStructures
        }
        // 写入文件系统
        await this.writeHistoryToDirectory(handle, validSnapshot)
        // 更新当前项目状态
        this.currentProject = {
          name: project.projectName,
          path: handle.name,
          type: 'directory',
          openTime: project.timestamp
        }
        
        // 重新初始化目录结构
        await this.buildDirectoryTree()
        
        return true
      } catch (error) {
        console.error('项目恢复失败:', error)
        return false
      }
    },

    /**
     * 清空目标目录
     * @param handle - 目录句柄
     */
    async cleanDirectory(handle: FileSystemDirectoryHandle) {
      for await (const entry of handle.values()) {
        if (entry.kind === 'file') {
          await handle.removeEntry(entry.name)
        } else {
          const subDir = await handle.getDirectoryHandle(entry.name)
          await this.cleanDirectory(subDir)
          await handle.removeEntry(entry.name)
        }
      }
    },

    /**
     * 将历史快照写入目录
     * @param handle - 目标目录句柄
     * @param snapshot - 项目快照
     */
    async writeHistoryToDirectory(
      handle: FileSystemDirectoryHandle,
      snapshot: HistorySnapshot
    ) {
      // 转换数组到Map（新增类型转换）
      const fileCache = snapshot.fileCache instanceof Map
        ? snapshot.fileCache
        : new Map(snapshot.fileCache as Array<[string, string]>)

      // 递归写入目录结构（修改内容获取方式）
      async function writeDirectory(
        dirHandle: FileSystemDirectoryHandle,
        items: DirectoryItem[]
      ) {
        for (const item of items) {
          if (item.type === 'directory') {
            const subDir = await dirHandle.getDirectoryHandle(item.name, { create: true })
            if (item.children) {
              await writeDirectory(subDir, item.children)
            }
          } else {
            const fileHandle = await dirHandle.getFileHandle(item.name, { create: true })
            const writable = await fileHandle.createWritable()
            const content = fileCache.get(item.path) || ''
            await writable.write(content)
            await writable.close()
          }
        }
      }

      if (snapshot.project.type === 'directory') {
        await writeDirectory(handle, snapshot.directoryTree)
      } else {
        const fileHandle = await handle.getFileHandle(snapshot.project.path, { create: true })
        const writable = await fileHandle.createWritable()
        const content = fileCache.values().next().value || ''
        await writable.write(content)
        await writable.close()
      }
    }
  }
})