// FileSolve.ts
import { defineStore } from 'pinia'
import type { HistoryProject } from '@/components/history/HistorySolve'
import {ElMessage} from "element-plus";

// 项目基本信息接口
export interface ProjectInfo {
  name?: string // 最初项目名称
  path: string // 项目路径（文件或目录名）
  type: 'file' | 'directory' // 项目类型
  openTime: number // 项目打开时间戳
}

// 目录/结构节点接口
export interface TreeNode {
  struPath?: string, // 结构路径
  name: string, // 显示名称
  type: string, // SysML元素类型
  path: string, // 关联文件路径
  expanded?: boolean, // 新增展开状态
  children?: TreeNode[],
  lineNumber?: number,
  columnNumber?: number,
}

// 结构解析图片接口
export interface Image {
  timestamp: number     // 生成时间戳
  filePath: string      // 关联文件路径
  struPath: string      // 结构路径数组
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
  directoryTree: TreeNode[]
  fileCache: Map<string, string>
  images: Image[]
  permission: FilePermission
}

export const fileSolve = defineStore('file', {
  state: () => ({
    currentProject: null as ProjectInfo | null, // 当前打开的项目
    currentFilePath: null as string | null, // 当前打开的文件
    directoryTree: [] as TreeNode[], // 目录树结构
    fileCache: new Map<string, string>(), // 文件内容缓存
    images: [] as Image[], // 文件/结构解析图片集合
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
            name: handle.name.replace(/\.[^/.]+$/, ""),
            path: handle.name,
            type: 'file',
            openTime: Date.now()
          }
          await this.buildFileTree() // 构建单文件目录树
          await this.readFileContent(`/${handle.name}`)
        } else {
          this.directoryHandle = await window.showDirectoryPicker()
          this.currentProject = {
            name: this.directoryHandle.name.replace(/\.[^/.]+$/, ""),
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
    ): Promise<TreeNode[]> {
      const items: TreeNode[] = []
      for await (const entry of dirHandle.values()) {
        const itemPath = `${path}/${entry.name}`
        const item: TreeNode = {
          name: entry.name,
          path: itemPath,
          type: entry.kind === 'directory' ? 'directory' : 'file'
        }
        if (entry.kind === 'directory') {
          item.children = await this.traverseDirectory(
              entry as FileSystemDirectoryHandle,
              itemPath
          )
        }
        items.push(item)
      }
      return items
    },

    /* 获取Element UI兼容格式的目录树 */
    getFormattedTree(): TreeNode {
      // 将多个树合并于一个项目树下
      const format = (items: TreeNode[]): TreeNode => {
        return {
          name: this.currentProject?.name? this.currentProject?.name: 'Project',
          path: "",
          type: "directory",
          children: items,
        }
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
     * @param create - 找不到文件则创建文件
     */
    async getFileHandle(filePath: string, create = false) {
      if (this.currentProject?.type === 'file') {
        return this.fileHandle!
      }

      if (!this.directoryHandle) throw new Error('未打开目录')
      const pathSegments = filePath.split('/').filter(p => p)
      let handle = this.directoryHandle
      for (let i = 0; i < pathSegments.length - 1; i++) {
        handle = await handle.getDirectoryHandle(pathSegments[i], { create })
      }
      return handle.getFileHandle(pathSegments[pathSegments.length - 1], { create })
    },

    /**
     * 保存文件修改
     * @param filePath - 相对路径
     * @param content - 新内容
     */
    async saveFile(filePath: string, content: string) {
      if (!await this.checkPermission()) throw new Error('无写入权限')

      try {
        const pathSegments = filePath.split('/').filter(p => p)
        let handle = this.directoryHandle!
        // 自动创建缺失的父目录
        for (let i = 0; i < pathSegments.length - 1; i++) {
          try {
            handle = await handle.getDirectoryHandle(pathSegments[i], { create: true })
          } catch (error) {
            console.error('创建父目录失败:', error)
          }
        }
        const fileHandle = await handle.getFileHandle(pathSegments[pathSegments.length - 1], { create: true })
        const writable = await fileHandle.createWritable()
        await writable.write(content)
        await writable.close()
        this.fileCache.set(filePath, content)
        return true
      } catch (error) {
        ElMessage.error('Cannot find target file.');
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
        // 自动创建缺失的父目录
        for (let i = 0; i < pathSegments.length - 1; i++) {
          try {
            // 尝试获取或创建目录
            handle = await handle.getDirectoryHandle(pathSegments[i], { create: true })
          } catch (error) {
            console.error('创建父目录失败:', error)
          }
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
        ElMessage.error('Cannot find target directory.');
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
        try {
          for (const segment of parentPath) {
            parentHandle = await parentHandle.getDirectoryHandle(segment)
          }
        } catch (error) {
          console.warn('父目录不存在，刷新目录树')
          await this.buildDirectoryTree()
          return false
        }
        // 删除前获取节点类型
        const targetNode = this.directoryTree.find(node => node.path === path)
        const isDirectory = targetNode?.type === 'directory'
        await parentHandle.removeEntry(name, { recursive: true })
        await this.buildDirectoryTree()
        // 清理缓存
        this.clearFileCache(path)
        if (isDirectory) {
          const dirPath = path.endsWith('/') ? path : `${path}/`
          this.fileCache.forEach((_, key) => {
            if (key.startsWith(dirPath)) {
              this.fileCache.delete(key)
            }
          })
        }
        return true
      } catch (error) {
        ElMessage.error('Cannot find target file.');
        console.error('删除失败:', error)
        return false
      }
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
     * 添加结构解析图片
     * @param filePath - 文件路径(null表示项目整体结构)
     * @param struPath - 结构路径
     * @param svgData - SVG数据
     */
    addImage(filePath: string, struPath: string, svgData: string) {
      this.images.push({
        timestamp: Date.now(),
        filePath,
        struPath: struPath,
        svgData
      })
      // 按时间倒序排列
      this.images.sort((a, b) => b.timestamp - a.timestamp)
    },

    /* 获取图片菜单 */
    getImageList() {
      return [...this.images]
          .sort((a, b) => b.timestamp - a.timestamp)
          .map(img => ({
            timestamp: img.timestamp,
            filePath: img.filePath,
            struPath: img.struPath,
          }));
    },

    /* 通过文件路径、结构路径和时间戳获取文件图片 */
    getImage(filePath: string, struPath: string, timestamp: number) {
      const image = this.images.find(
          img => img.filePath === filePath && img.struPath === struPath && img.timestamp === timestamp)
      if (image) return image
    },

    /**
     * 从历史项目恢复完整状态
     * @param project - 历史项目
     */
    async restoreFromHistory(project: HistoryProject) {
      if (!project) throw new Error('找不到指定历史项目')
      
      try {
        const validSnapshot = {
          ...project.snapshot,
          fileCache: new Map(project.snapshot.fileCache)
        }

        // 根据原始项目类型执行不同恢复流程
        if (validSnapshot.project.type === 'file') {
          // 单文件项目恢复流程
          const [fileHandle] = await window.showOpenFilePicker()
          this.fileHandle = fileHandle
          this.directoryHandle = null  // 清除目录句柄
          
          // 写入单个文件
          const writable = await fileHandle.createWritable()
          await writable.write(validSnapshot.fileCache.values().next().value || '')
          await writable.close()
        } else {
          // 目录项目恢复流程
          const dirHandle = await window.showDirectoryPicker()
          this.directoryHandle = dirHandle
          this.fileHandle = null  // 清除文件句柄
          
          // 清空并写入目录
          await this.cleanDirectory(dirHandle)
          await this.writeHistoryToDirectory(dirHandle, validSnapshot)
        }

        // 统一更新项目状态
        this.currentProject = {
          name: project.projectName,
          path: validSnapshot.project.path,
          type: validSnapshot.project.type,
          openTime: project.timestamp
        }

        // 构建对应类型的目录结构
        validSnapshot.project.type === 'file' 
          ? await this.buildFileTree() 
          : await this.buildDirectoryTree()
        this.currentFilePath = null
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

      // 递归写入目录结构
      async function writeDirectory(
        dirHandle: FileSystemDirectoryHandle,
        items: TreeNode[]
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
        const writable = await handle.createWritable()
        await writable.write(fileCache.values().next().value || '')
        await writable.close()
      }
    },
    
    // 清理缓存
    clearFileCache(path: string) {
      this.fileCache.delete(path)
    },

    // 新增的创建项目方法
    async createNewProject(projectName: string, templateType: string) {
      try {
        const dirHandle = await window.showDirectoryPicker({ mode: 'readwrite' });
        const projectHandle = await dirHandle.getDirectoryHandle(projectName, { create: true });
        // 创建样例文件
        if (templateType) {
          await this.createSampleFiles(projectHandle, templateType);
        }
        // 初始化项目状态
        this.directoryHandle = projectHandle;
        this.currentProject = {
          name: projectName,
          path: projectName,
          type: 'directory',
          openTime: Date.now()
        };
        await this.buildDirectoryTree();
        await this.requestPermission();
        return true;
      } catch (error) {
        console.error('Project creation failed:', error);
        return false;
      }
    },

    // 新增的样例文件创建方法
    async createSampleFiles(handle: FileSystemDirectoryHandle, type: string) {
      const samples: { [key: string]: Array<[string, string]> } = {
        '1': [], // 空模板
        '2': [['Camera.sysml', '// The template is from \n' +
        '// \'https://github.com/Systems-Modeling/SysML-v2-Release/tree/master/sysml/src/examples/Camera%20Example\'\n' +
        'part def Camera {\n\tprivate import PictureTaking::*;\n\t\n' +
        '\tperform action takePicture[*] :> PictureTaking::takePicture;\n\t\n\tpart focusingSubsystem {\n' +
        '\t\tperform takePicture.focus;\n\t}\n\t\n\tpart imagingSubsystem {\n\t\tperform takePicture.shoot;\n\t}\n' +
        '\t\n}'], ['PictureTaking.sysml', '// The template is from \n' +
        '// \'https://github.com/Systems-Modeling/SysML-v2-Release/tree/master/sysml/src/examples/Camera%20Example\'\n' +
        'package PictureTaking {\n\tpart def Exposure;\n\t\n' +
        '\taction def Focus { out xrsl: Exposure; }\n\taction def Shoot { in xsf: Exposure; }\t\n\t\t\n' +
        '\taction takePicture {\t\t\n\t\taction focus: Focus[1];\n\t\tflow focus.xrsl to shoot.xsf;\n' +
        '\t\taction shoot: Shoot[1];\n\t}\n}']], // 相机模板
        '3': [
          ['/lib/Core.sysml', 'package Core;'],
          ['/lib/Interfaces.sysml', 'package Interfaces;']
        ], // TODO:手电筒模板
        '4': [
          ['/lib/Core.sysml', 'package Core;'],
          ['/lib/Interfaces.sysml', 'package Interfaces;']
        ], // TODO:房屋模板
      }
      const files = samples[type] || samples['1']
      for (const [filePath, content] of files) {
        const pathSegments = filePath.split('/').filter(p => p)
        let currentHandle = handle
        // 递归创建目录结构
        for (let i = 0; i < pathSegments.length - 1; i++) {
          currentHandle = await currentHandle.getDirectoryHandle(pathSegments[i], { create: true })
        }
        // 创建文件并写入内容
        const fileName = pathSegments[pathSegments.length - 1]
        const fileHandle = await currentHandle.getFileHandle(fileName, { create: true })
        const writable = await fileHandle.createWritable()
        await writable.write(content)
        await writable.close()
      }
    }
  }
})