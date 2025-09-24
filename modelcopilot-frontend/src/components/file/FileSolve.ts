// FileSolve.ts
import {defineStore} from 'pinia'
import {templates} from '@/components/file/Template'
import {menuSolve} from "@/views/menu/MenuSolve"
import {
  changeProjectDiagram,
  changeProjectFile,
  deleteProject,
  type ProjectDiagramDto,
  type ProjectDto,
  type ProjectNodeDto,
  uploadProject,
  ViewType,
} from "@/views/menu/api"
import {treeSolve} from "@/views/tree/TreeSolve";
import {codeEditorSolve} from "@/views/editor/codeEditor/CodeEditorSolve";
import {outputSolve} from "@/views/output/OutputSolve";
import {diagramSolve} from "@/views/diagram/DiagramSolve";

// 将字符串转换为 ViewType 枚举
export function toViewType(value: string): ViewType {
  const key = (value || '').trim().toUpperCase()
  switch (key) {
    case 'ALL':
      return ViewType.ALL
    case 'ACTION':
      return ViewType.ACTION
    case 'STATE':
      return ViewType.STATE
    case 'STRUCTURE':
      return ViewType.STRUCTURE
    default:
      return ViewType.GENERAL
  }
}

// 项目基本信息接口
export interface ProjectInfo {
  id?: string // 项目id(从后端获取)
  name: string // 项目名称
  openTime: number // 项目打开时间戳
}

export interface FileOrFolder {
  id: string // 节点id(从前端定义)
  type: 'file' | 'folder'
  filePath: string
  content: string
  parents: string[]
  children: string[]
}

// 目录/结构节点接口
export interface TreeNode {
  id?: string, // 对应的文件节点id
  struPath?: string, // 结构路径
  name: string, // 显示名称
  type: string, // file/directory/project/后端返回的元素类型
  path: string, // 关联文件路径
  expanded?: boolean, // 展开状态
  children?: TreeNode[],
  lineNumber?: number,
  columnNumber?: number,
}

// 结构解析图片接口
export interface Image {
  id: string // 图片id(从前端定义)
  timestamp: number     // 生成时间戳
  filePath: string      // 关联文件路径
  struPath: string      // 结构路径数组
  viewType: ViewType      // 视图类型
  svgData: string       // SVG 字符串
}

// 文件权限接口
export interface FilePermission {
  writable: boolean     // 是否可写
  expiredAt: number     // 权限过期时间戳
}

export const fileSolve = defineStore('file', {
  state: () => ({
    fileNodes: [] as FileOrFolder[], // 文件系统扁平化(数据库格式)
    currentProject: null as ProjectInfo | null, // 当前打开的项目
    currentFilePath: null as string | null, // 当前打开的文件
    directoryTree: [] as TreeNode[], // 目录树结构
    fileCache: new Map<string, string>(), // 文件内容缓存
    images: [] as Image[], // 文件/结构解析图片集合
    directoryHandle: null as FileSystemDirectoryHandle | null, // 目录句柄
  }),

  actions: {
    // 打开(上传)目录
    async openDirectory() {
      try {
        this.directoryHandle = await window.showDirectoryPicker()
        if (this.directoryHandle) {
          // 大小验证
          const { totalSize, maxFileSize, maxFilePath } =
              await this.calculateDirectorySize(this.directoryHandle);
          if (totalSize > 1024 * 1024 * 1024) {
            menuSolve().addOutput('error', 'The total size of the project cannot exceed 1GB.')
            return
          }
          if (maxFileSize > 100 * 1024 * 1024) {
            menuSolve().addOutput('error', 'The size of a single file('+ maxFilePath +') cannot exceed 100MB.')
            return
          }
          this.currentProject = {
            name: this.directoryHandle.name,
            openTime: Date.now()
          }
          this.fileCache = new Map<string, string>()
          this.fileNodes = await this.generateFileNodes()
          // 转换文件节点为DTO格式并上传
          await this.uploadCurrentProject()
          await this.buildDirectoryTree()
        }
        return true
      } catch (error) {
        console.error('打开文件失败:', error)
        return false
      }
    },

    // 删除项目
    async deleteProject(id: string) {
      if (this.currentProject?.id == id) {
        fileSolve().currentProject = null
        treeSolve().cleanState()
        fileSolve().fileCache = new Map<string, string>()
        outputSolve().setProblems([])
        diagramSolve().updateImageList([])
        codeEditorSolve().clearAllOpenedFiles()
      }
      const result = await deleteProject(id)
      if (result.message) {
        menuSolve().addOutput('error', result.message)
        return false
      } else return true
    },

    // 目录大小计算方法
    async calculateDirectorySize(handle: FileSystemDirectoryHandle) {
      let totalSize = 0
      let maxFileSize = 0
      let maxFilePath = ''
      const traverse = async (dirHandle: FileSystemDirectoryHandle) => {
        for await (const entry of dirHandle.values()) {
                      if (entry.kind === 'file') {
              const file = await (entry as FileSystemFileHandle).getFile();
            totalSize += file.size;
            if (file.size > maxFileSize) {
              maxFileSize = file.size;
              maxFilePath = file.name
            }
                      } else if (entry.kind === 'directory') {
              await traverse(entry as FileSystemDirectoryHandle);
          }
        }
      };
      await traverse(handle);
      return { totalSize, maxFileSize, maxFilePath };
    },

    /* 构建完整目录树(文件夹项目) */
    async buildDirectoryTree() {
      this.directoryTree = await this.traverseDirectory()
    },

    // 文件系统扁平化
    async generateFileNodes(): Promise<FileOrFolder[]> {
      if (!this.directoryHandle) return []
      const nodes: FileOrFolder[] = []
      let hasRemove = false
      // 递归遍历
      const traverse = async (
        handle: FileSystemDirectoryHandle | FileSystemFileHandle,
        parents: string[] = []
      ): Promise<string> => {
        const isFile = handle.kind === 'file'
        const typedHandle = isFile ? handle as FileSystemFileHandle : handle as FileSystemDirectoryHandle
        const id = crypto.randomUUID()
        const filePath = await this.getRelativePath(handle)
        
        // 创建基础节点
        const node: FileOrFolder = {
          id,
          type: isFile ? 'file' : 'folder',
          filePath,
          content: '',
          parents: [...parents],
          children: []
        }
        if (isFile) {
          // 读取文件内容
          const file = await (handle as FileSystemFileHandle).getFile()
          node.content = await file.text()
        } else {
          // 处理子节点
          const children: string[] = []
          for await (const entry of (handle as FileSystemDirectoryHandle).values()) {
            const path = await this.getRelativePath(handle)
            const name = entry.name
            // 后缀格式检查
            if (entry.kind == 'file' && !(name.endsWith('.txt') || name.endsWith('.sysml') || name.endsWith('.kerml'))) {
              hasRemove = true
              continue
            }
            // 文件名检查
            /*if (name.length > 50) {
              hasRemove = true
              continue
            }*/
            const childId = await traverse(entry as FileSystemDirectoryHandle | FileSystemFileHandle, [...parents, id])
            children.push(childId)
          }
          node.children = children
        }
        nodes.push(node)
        return id
      }
      // 从根目录开始遍历
      await traverse(this.directoryHandle, [])
      if (hasRemove) {
        menuSolve().addOutput('info', 'Some files have been removed due to format(only sysml,kerml,txt allowed) restrictions.')
      }
      return nodes
    },

    // 按字典序将子节点插入到父节点的children数组中
    insertChildInOrder(parent: FileOrFolder, newChild: FileOrFolder) {
      const newChildName = newChild.filePath.split('/').pop() || '';
      
      // 如果没有子节点，直接添加
      if (parent.children.length === 0) {
        parent.children.push(newChild.id);
        return;
      }
      
      // 找到合适的插入位置
      let insertIndex = parent.children.length;
      for (let i = 0; i < parent.children.length; i++) {
        const childId = parent.children[i];
        const childNode = this.fileNodes.find(n => n.id === childId);
        if (!childNode) continue;
        
        const childName = childNode.filePath.split('/').pop() || '';
        
        // 比较规则：目录优先，然后按名称字典序
        const shouldInsertHere = this.shouldInsertBefore(newChild.type, newChildName, childNode.type, childName);
        
        if (shouldInsertHere) {
          insertIndex = i;
          break;
        }
      }
      
      parent.children.splice(insertIndex, 0, newChild.id);
    },

    // 判断是否应该在指定位置之前插入
    shouldInsertBefore(newType: string, newName: string, existingType: string, existingName: string): boolean {
      // 目录优先于文件
      if (newType === 'folder' && existingType === 'file') return true;
      if (newType === 'file' && existingType === 'folder') return false;
      
      // 同类型按名称字典序比较
      return newName.localeCompare(existingName) < 0;
    },

    // 将文件节点数组转换为ID字典结构
    convertNodeToDict(): { [key: string]: FileOrFolder } {
      return this.fileNodes.reduce((acc, node) => {
        acc[node.id] = {
          ...node,
          // 深拷贝子节点数组避免引用问题
          children: [...node.children],
          parents: [...node.parents]
        };
        return acc;
      }, {} as { [key: string]: FileOrFolder });
    },

    //获取相对路径
    async getRelativePath(handle: FileSystemHandle): Promise<string> {
      if (!this.directoryHandle) return ''
      const root = await this.directoryHandle.resolve(handle)
      if (!root) return ''
      return root.length>0?`/${root.join('/')}` : ''
    },

    // 从nodeDict生成目录树结构
    async traverseDirectory(): Promise<TreeNode[]> {
      // 找到所有根节点（没有父节点的节点）
      const nodeDict = this.convertNodeToDict()
      const rootNodes = Object.values(nodeDict)
          .filter(node => node.parents.length === 0);
      
      // 递归构建树结构
      const buildTree = (nodeId: string): TreeNode => {
        const node = nodeDict[nodeId];
        const pathSegments = node.filePath.split('/').filter(p => p);
        
        // 获取有效的子节点并构建TreeNode
        const childNodes = node.children
          .filter(childId => nodeDict[childId] != null)
          .map(childId => buildTree(childId));
        
        // 按照字典序排序子节点：目录优先，然后按名称排序
        childNodes.sort((a, b) => {
          // 目录优先
          if (a.type === 'directory' && b.type === 'file') return -1;
          if (a.type === 'file' && b.type === 'directory') return 1;
          // 同类型按名称字典序排序
          return a.name.localeCompare(b.name);
        });
        
        return {
          id: node.id,
          name: pathSegments[pathSegments.length - 1] || node.filePath,
          path: node.filePath,
          type: node.type === 'folder' ? 'directory' : 'file',
          children: childNodes
        };
      };
      
      // 对根节点也进行排序
      const rootTreeNodes = rootNodes.map(rootNode => buildTree(rootNode.id));
      rootTreeNodes.sort((a, b) => {
        // 目录优先
        if (a.type === 'directory' && b.type === 'file') return -1;
        if (a.type === 'file' && b.type === 'directory') return 1;
        // 同类型按名称字典序排序
        return a.name.localeCompare(b.name);
      });
      
      return rootTreeNodes;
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
      // 从fileNodes中查找匹配的文件节点
      const fileNode = this.fileNodes.find(node =>
          node.type === 'file' && node.filePath === filePath)
      if (fileNode) {
        this.fileCache.set(filePath, fileNode.content)
        return fileNode.content
      } else {
        console.error('读取文件失败')
        return null
      }
    },

    /**
     * 保存文件修改
     * @param filePath - 相对路径
     * @param content - 新内容
     */
    async saveFile(filePath: string, content: string) {
      const fileNode = this.fileNodes.find(node =>
          node.type === 'file' && node.filePath === filePath
      );
      const newSize = new Blob([content]).size;
      if (newSize > 100 * 1024 * 1024) {
        menuSolve().addOutput('error', 'The size of current file has exceeded 100MB.')
        menuSolve().addOutput('warning', 'Excess content will not be able to be stored.')
        return
      }
      if (fileNode) {
        // 计算新旧内容大小差
        const oldSize = new Blob([fileNode.content]).size
        const sizeDelta = newSize - oldSize;
        // 计算当前项目总大小
        const currentTotalSize = this.fileNodes
            .filter(n => n.type === 'file')
            .reduce((sum, node) => sum + new Blob([node.content]).size, 0)
        // 验证总大小限制
        if (currentTotalSize + sizeDelta > 1024 * 1024 * 1024) {
          menuSolve().addOutput('error', 'The total size of the project cannot exceed 1GB.')
          menuSolve().addOutput('warning', 'Excess content will not be able to be stored.')
          return
        }
        fileNode.content = content;
        this.fileCache.set(filePath, content)
        await changeProjectFile(this.FOF2PND(fileNode, 'modify'))
        return true;
      }
      console.error('保存文件失败: 文件不存在');
      return false;
    },

    /**
     * 创建新文件/目录
     * @param path - 完整相对路径
     * @param type - 创建类型
     */
    async createItem(path: string, type: 'file' | 'directory') {
      const pathSegments = path.split('/').filter(p => p)
      const name = pathSegments.pop()
      
      // 检查是否已存在同名文件/文件夹
      const existingNode = this.fileNodes.find(n => n.filePath === path)
      if (existingNode) {
        console.error(`${type === 'file' ? '文件' : '文件夹'}已存在: ${path}`)
        return false
      }
      
      // 查找父节点
      let parentId = ''
      const parentPath = pathSegments.length>0?`/${pathSegments.join('/')}` : ''
      const parentNode = this.fileNodes.find(n =>
          n.type === 'folder' && n.filePath === parentPath
      )
      if (!parentNode) {
        console.error('父目录不存在')
        return false
      }
      parentId = parentNode.id
      // 创建新节点
      const newNode: FileOrFolder = {
        id: crypto.randomUUID(),
        type: type == 'file'?'file':'folder',
        filePath: path,
        content: '',
        parents: parentId ? [parentId] : [],
        children: []
      }
      // 更新父节点关系
      if (parentId) {
        const parent = this.fileNodes.find(n => n.id === parentId)
        if (parent && parent.type === 'folder') {
          // 按字典序插入新节点ID到合适位置
          this.insertChildInOrder(parent, newNode)
          await changeProjectFile(this.FOF2PND(parent, 'modify'))
        }
      }
      // 添加新节点到数组
      this.fileNodes.push(newNode)
      // 更新缓存（如果是文件）
      if (type === 'file') this.fileCache.set(path, '')
      await changeProjectFile(this.FOF2PND(newNode, 'add'))
      // 重建目录树
      await this.buildDirectoryTree()
      return true
    },

    // FileOrFolder转换到ProjectNodeDto
    FOF2PND(fof: FileOrFolder, action: string) {
      const pnd: ProjectNodeDto = {
        action: action,
        projectId: this.currentProject?.id,
        fileId: fof.id,
        type: fof.type,
        parents: fof.parents,
        children: fof.children,
        filePath: fof.filePath,
        content: fof.content,
        language: '',
        version: '',
        extensions: []
      }
      return pnd
    },

    // Image转换到ProjectDiagramDto
    IMG2PDD(image: Image, action: string) {
      const pdd: ProjectDiagramDto = {
        action: action,
        projectId: this.currentProject?.id,
        diagramId: image.id,
        filePath: image.filePath,
        struPath: image.struPath,
        viewType: image.viewType,
        data: image.svgData,
        createdAt: image.timestamp
      }
      return pdd
    },

    /**
     * 删除文件/目录
     * @param path - 完整相对路径
     */
    async deleteItem(path: string) {
      // 查找目标节点
      const targetNode = this.fileNodes.find(n => n.filePath === path)
      if (!targetNode) {
        console.error('目标文件不存在')
        return false
      }
      // 收集所有需要删除的节点ID（包含子节点）
      const deleteIds = new Set<string>()
      const collectChildren = (nodeId: string) => {
        deleteIds.add(nodeId)
        const node = this.fileNodes.find(n => n.id === nodeId)
        if (node?.type === 'folder') {
          node.children.forEach(childId => collectChildren(childId))
        }
      };
      collectChildren(targetNode.id);
      // 从fileNodes中移除所有相关节点
      this.fileNodes = this.fileNodes.filter(n => !deleteIds.has(n.id))
      // 更新父节点关系
      if (targetNode.parents.length > 0) {
        const parentId = targetNode.parents[0];
        const parent = this.fileNodes.find(n => n.id === parentId)
        if (parent && parent.type === 'folder') {
          parent.children = parent.children.filter(id => id !== targetNode.id)
          await changeProjectFile(this.FOF2PND(parent, 'modify'))
        }
      }
      // 清理缓存（处理目录时需要清理所有子文件缓存）
      if (targetNode.type === 'folder') {
        const dirPath = path.endsWith('/') ? path : `${path}/`
        this.fileCache.forEach((_, key) => {
          if (key.startsWith(dirPath)) {
            this.fileCache.delete(key)
          }
        });
      }
      this.clearFileCache(path)
      for (const deleteId of deleteIds) {
        await changeProjectFile({action: 'delete', projectId: this.currentProject?.id, fileId: deleteId, extensions:[]})
      }
      // 更新目录树
      await this.buildDirectoryTree();
      return true;
    },

    // 文件/文件夹重命名
    async renameItem() {
      const name = menuSolve().renameDialog.name
      const ext = menuSolve().renameDialog.fileExtension
      const path = menuSolve().renameDialog.path
      const type = menuSolve().renameDialog.type
      let newPath = ''
      if (type == 'file') newPath = path.split('/').slice(0,-1).join('/') + `/${name}.${ext}`
      else newPath = path.split('/').slice(0,-1).join('/') + `/${name}`
      // 查找目标节点
      const targetNode = this.fileNodes.find(n => n.filePath === path)
      if (!targetNode) {
        console.error('目标文件不存在')
        return false
      }
      // 收集所有需要路径重命名的节点ID
      const renameIds = new Set<string>()
      const collectChildren = (nodeId: string) => {
        renameIds.add(nodeId)
        const node = this.fileNodes.find(n => n.id === nodeId)
        if (node?.type === 'folder') {
          node.children.forEach(childId => collectChildren(childId))
        }
      }
      collectChildren(targetNode.id)
      // 更新fileNodes,同步数据库
      for (const id of renameIds) {
        const node = this.fileNodes.find(n => n.id === id)
        if (node) {
          node.filePath = node.filePath.replace(path, newPath)
          await changeProjectFile(this.FOF2PND(node, 'modify'))
        }
      }
      // 清理缓存
      this.fileCache.forEach((_, key) => {
        if (key.startsWith(path)) {
          this.fileCache.delete(key)
        }
      })
      // 同步树目录
      await this.buildDirectoryTree()
      // 同步编辑目录
      // 1. 获取编辑器store
      const editorStore = codeEditorSolve()
      // 2. 遍历 openedFilesNode，更新 filePath 和 name
      editorStore.openedFilesNode.forEach(node => {
        if (node.path.startsWith(path)) {
          // 只要是被重命名的文件或其子文件，都要同步
          node.path = node.path.replace(path, newPath)
          // 更新显示名称
          const nameArr = node.path.split('/')
          node.name = nameArr[nameArr.length - 1]
        }
      })
      // 3. 如果当前打开的文件是被重命名的，也要同步 filePath
      if (editorStore.filePath.startsWith(path)) {
        editorStore.filePath = editorStore.filePath.replace(path, newPath)
      }
      
      // 同步结构树 - 更新所有相关节点的路径
      const treeStore = treeSolve()
      let isFirst = true
      const updateStructureTreePaths = (nodes: TreeNode[]) => {
        nodes.forEach(node => {
          // 如果节点的path与重命名的路径相同，更新路径
          if (node.path === path) {
            node.path = newPath
            // 如果是根节点且路径相同，同时更新名称
            if (isFirst) {
              node.name = newPath.split('/').pop()?.split('.').at(0) || node.name
            }
          }
          // 如果节点的path以重命名的路径开头，更新路径
          else if (node.path.startsWith(path + '/')) {
            node.path = node.path.replace(path, newPath)
          }
          isFirst = false
          // 递归处理子节点
          if (node.children) {
            updateStructureTreePaths(node.children)
          }
        })
      }
      
      // 更新结构树中的所有相关节点
      updateStructureTreePaths(treeStore.structureTree)
      
      // 强制刷新目录树
      treeSolve().updateDirectoryTree(this.directoryTree[0]?.children || [])
      menuSolve().renameDialog.visible = false
    },

    /**
     * 添加结构解析图片
     * @param filePath - 文件路径(null表示项目整体结构)
     * @param struPath - 结构路径
     * @param viewType - 视图类型
     * @param svgData - SVG数据
     * @param id - 图片id
     */
    async addImage(filePath: string, struPath: string, viewType: ViewType, svgData: string, id?: string) {
      const image: Image = {
        id: id?id: crypto.randomUUID(),
        timestamp: Date.now(),
        filePath: filePath,
        viewType: viewType,
        struPath: struPath,
        svgData: svgData
      }
      this.images.push(image)
      await changeProjectDiagram(this.IMG2PDD(image, 'add'))
      // 按时间倒序排列
      this.images.sort((a, b) => b.timestamp - a.timestamp)
    },

    // 删除图片
    async deleteImage(id: string) {
      this.images = this.images.filter(image => image.id !== id)
      await changeProjectDiagram({action: 'delete', projectId: this.currentProject?.id, diagramId: id, viewType: ViewType.GENERAL})
    },

    // 获取图片菜单
    getImageList() {
      return [...this.images]
          .sort((a, b) => b.timestamp - a.timestamp)
          .map(img => ({
            id: img.id,
            timestamp: img.timestamp,
            filePath: img.filePath,
            struPath: img.struPath,
            viewType: img.viewType,
          }));
    },

    // 通过id获取文件图片
    getImage(id: string) {
      const image = this.images.find(
          img => img.id === id)
      if (image) return image
    },
  
    
    // 清理缓存
    clearFileCache(path: string) {
      this.fileCache.delete(path)
    },

    async uploadCurrentProject() {
      // 转换文件节点为DTO格式并上传
      const projectDto: ProjectDto = {
        name: this.currentProject!!.name,
        createdAt: this.currentProject!!.openTime,
        files: this.fileNodes.map(node => (this.FOF2PND(node, ''))),
        diagrams: []
      }
      const result = await uploadProject(projectDto)
      if (result.message) {
        menuSolve().addOutput('error', result.message)
      } else {
        this.currentProject!!.id = result.id
      }
    },

    // 创建项目方法
    async createNewProject(projectName: string, templateType: string) {
      // 初始化项目结构
      this.currentProject = {
        name: projectName,
        openTime: Date.now()
      }
      // 创建基础项目节点
      const rootNode: FileOrFolder = {
        id: crypto.randomUUID(),
        type: 'folder',
        filePath: '',
        content: '',
        parents: [],
        children: []
      }
      this.fileNodes = [rootNode]
      // 创建模板文件
      if (templateType) await this.createSampleFiles(templateType)
      // 转换文件节点为DTO格式并上传
      await this.uploadCurrentProject()
      // 构建目录树
      await this.buildDirectoryTree()
      return true
    },

    // 样例文件创建方法
    async createSampleFiles(type: string) {
      const samples = templates;
      const files = samples[type] || samples['1'];
      for (const [filePath, content] of files) {
        const pathSegments = filePath.split('/').filter(p => p);
        // 当前父节点ID初始化为根节点ID
        let currentParentId = this.fileNodes[0].id;
        // 从根节点开始构建路径（rootPath为空时）
        for (let i = 0; i < pathSegments.length; i++) {
          const isFile = i === pathSegments.length - 1
          const currentPath = pathSegments.slice(0, i + 1).length>0?`/${pathSegments.slice(0, i + 1).join('/')}` : ''
          // 检查节点是否已存在
          const existingNode = this.fileNodes.find(n => n.filePath === currentPath);
          if (existingNode) {
            currentParentId = existingNode.id;
            continue;
          }
          // 创建新节点
          const newNode: FileOrFolder = {
            id: crypto.randomUUID(),
            type: isFile ? 'file' : 'folder',
            filePath: currentPath,
            content: isFile ? content : '',
            parents: [currentParentId],
            children: []
          };
          // 更新父节点
          const parentNode = this.fileNodes.find(n => n.id === currentParentId);
          if (parentNode && parentNode.type === 'folder') {
            parentNode.children.push(newNode.id);
          }
          this.fileNodes.push(newNode);
          currentParentId = newNode.id;
          // 更新文件缓存
          if (isFile) this.fileCache.set(currentPath, content);
        }
      }
    },

    /**
     * 导出全部项目文件为ZIP压缩包
     */
    async exportProjectAsZip() {
        const JSZip = (await import('jszip')).default;
        const zip = new JSZip();
        
        // 创建所有文件夹结构（包含空文件夹）
        this.fileNodes.forEach(node => {
            if (node.type === 'folder') {
                const cleanPath = node.filePath.replace(/^\//, '').replace(/\/$/, '');
                if (cleanPath) {
                    // 逐级创建目录结构
                    cleanPath.split('/').reduce((currentFolder, folderName) => {
                        return currentFolder.folder(folderName) || currentFolder;
                    }, zip);
                }
            }
        });

        // 遍历所有文件节点
        this.fileNodes.forEach(node => {
            if (node.type === 'file') {
                // 处理文件路径（移除开头的斜杠）
                const cleanPath = node.filePath.replace(/^\//, '');
                // 创建目录结构
                const pathParts = cleanPath.split('/');
                const fileName = pathParts.pop();
                
                // 在zip中创建目录
                const folder = pathParts.reduce((currentFolder, part) => {
                    return currentFolder.folder(part) || currentFolder;
                }, zip);
                // 添加文件内容
                if (fileName && folder) {
                    folder.file(fileName, node.content);
                }
            }
        });

        // 生成ZIP文件并触发下载
        const content = await zip.generateAsync({ type: 'blob' });
        const url = URL.createObjectURL(content);
        const a = document.createElement('a');
        a.href = url;
        a.download = `${this.currentProject?.name || 'project'}.zip`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(url);
    },
  }
})