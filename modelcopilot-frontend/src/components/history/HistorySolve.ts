import { defineStore } from 'pinia'
import CryptoJS from 'crypto-js'
import type {ProjectInfo, DirectoryItem, FileImage, StructureImage, FilePermission, StructureNode} from '@/components/file/FileSolve'

export interface HistoryProject {
  id: string;                   // 唯一标识（时间戳+项目名哈希）
  timestamp: number;            // 保存时间戳
  projectName: string;          // 项目名称
  snapshot: {
    project: ProjectInfo
    directoryTree: DirectoryItem[]
    fileCache: Array<[string, string]> 
    fileImages: FileImage[]
    structureImages: StructureImage[]
    permission: FilePermission
    projectStructure: StructureNode
    fileStructures: Array<[string, StructureNode]>
  };
}

export const historySolve = defineStore('history', {
  state: () => ({
    db: null as IDBDatabase | null,  // IndexedDB实例
    maxStoredProjects: 10,          // 最大保存项目数
    historyProjects: [] as HistoryProject[] // 内存中的项目列表
  }),

  actions: {
    /* 初始化IndexedDB连接 */
    async initDB() {
      return new Promise<void>((resolve, reject) => {
        const request = indexedDB.open('HistoryProjectsDB', 1)

        request.onupgradeneeded = (event) => {
          const db = (event.target as IDBOpenDBRequest).result
          // 创建对象存储空间，keyPath使用id作为主键
          if (!db.objectStoreNames.contains('projects')) {
            const store = db.createObjectStore('projects', { keyPath: 'id' })
            // 创建时间戳索引用于排序
            store.createIndex('timestamp', 'timestamp', { unique: false })
          }
        }

        request.onsuccess = (event) => {
          this.db = (event.target as IDBOpenDBRequest).result
          this.loadAllProjects().then(resolve)
        }

        request.onerror = (event) => {
          reject((event.target as IDBOpenDBRequest).error)
        }
      })
    },

    /* 从数据库加载所有项目到内存 */
    async loadAllProjects() {
      if (!this.db) return
      
      return new Promise<void>((resolve, reject) => {
        const transaction = this.db!.transaction('projects', 'readonly')
        const store = transaction.objectStore('projects')
        const request = store.getAll()

        request.onsuccess = () => {
          this.historyProjects = request.result
            .sort((a, b) => b.timestamp - a.timestamp)
            .slice(0, this.maxStoredProjects)
          resolve()
        }

        request.onerror = () => reject(request.error)
      })
    },

    /**
     * 保存当前项目到历史记录
     * @param projectName - 项目名称
     * @param snapshot - 项目快照数据
     */
    async saveProject(projectName: string, snapshot: any) {
      if (!this.db) await this.initDB()

      // 添加类型验证
      const isValidSnapshot = (
        snapshot?.project?.path && 
        Array.isArray(snapshot.directoryTree) &&
        Array.isArray(snapshot.fileCache)
      )
      
      if (!isValidSnapshot) {
        throw new Error('无效的项目快照格式')
      }

      const project: HistoryProject = {
        id: `${snapshot.project.openTime}_${CryptoJS.MD5(projectName)}`,
        timestamp: snapshot.project.openTime,
        projectName,
        snapshot: {
          ...snapshot,
          fileCache: snapshot.fileCache.filter(([k]: [string]) => k), // 过滤空键
          fileStructures: snapshot.fileStructures.filter(([k]: [string]) => k)
        }
      }

      return new Promise<void>((resolve, reject) => {
        // 创建读写事务
        const transaction = this.db!.transaction('projects', 'readwrite')
        const store = transaction.objectStore('projects')
    
        // 添加新项目
        console.log('保存项目：', project)
        store.add(project)
        // 清理超出项目
        const index = store.index('timestamp')  // 获取时间戳索引
        const request = index.openCursor(null, 'prev') // 创建逆序游标（从最新到最旧）
        let count = 0  // 计数器
        // 游标遍历回调
        request.onsuccess = (event) => {
            const cursor = (event.target as IDBRequest<IDBCursorWithValue>).result
            if (cursor) {
                count++  // 计数+1
                if (count > this.maxStoredProjects) {  // 超过最大保存数
                    cursor.delete()  // 删除当前记录
                    cursor.continue() // 继续遍历下一条
                } else {
                    resolve() // 数量达标时完成Promise
                }
            }
        }
        // 错误处理
        request.onerror = () => reject(request.error)
      })
    },

    /* 获取历史项目菜单（按时间倒序） */
    getHistoryMenu() {
      return this.historyProjects.map(proj => ({
        id: proj.id,
        timestamp: proj.timestamp,
        projectName: proj.projectName
      }))
    },

    /**
     * 根据ID获取完整项目数据
     * @param projectId - 项目ID
     */
    async getProjectById(projectId: string) {
      if (!this.db) await this.initDB()

      return new Promise<HistoryProject>((resolve, reject) => {
        const transaction = this.db!.transaction('projects', 'readonly')
        const store = transaction.objectStore('projects')
        const request = store.get(projectId)

        request.onsuccess = () => resolve(request.result)
        request.onerror = () => reject(request.error)
      })
    },

    /**
     * 删除指定历史项目
     * @param projectId - 项目ID
     */
    async deleteProject(projectId: string) {
      if (!this.db) await this.initDB()

      return new Promise<void>((resolve, reject) => {
        const transaction = this.db!.transaction('projects', 'readwrite')
        const store = transaction.objectStore('projects')
        const request = store.delete(projectId)

        request.onsuccess = () => {
          this.historyProjects = this.historyProjects.filter(p => p.id !== projectId)
          resolve()
        }
        request.onerror = () => reject(request.error)
      })
    },

    // 新增通用序列化方法
    sanitizeObject(obj: any): any {
      return JSON.parse(JSON.stringify(obj, (key, value) => {
        // 过滤所有非常规类型
        if (typeof value === 'function' || typeof value === 'symbol') return undefined
        // 处理Map/Set等不可序列化结构
        if (value instanceof Map) return Array.from(value.entries())
        if (value instanceof Set) return Array.from(value)
        return value
      }))
    },

    // 特殊处理目录树结构
    sanitizeTree(items: DirectoryItem[]): DirectoryItem[] {
      return items.map(item => ({
        ...this.sanitizeObject(item),
        children: item.children ? this.sanitizeTree(item.children) : []
      }))
    },

    // 特殊处理结构节点
    sanitizeStructure(node: StructureNode): StructureNode {
      return {
        ...this.sanitizeObject(node),
        children: node.children?.map(c => this.sanitizeStructure(c)) || []
      }
    }
  }
})