import { defineStore } from 'pinia'
import { type TreeNode, fileSolve } from '@/components/file/FileSolve'
import { historySolve } from '@/components/history/HistorySolve'
import type { HistorySnapshot } from '@/components/file/FileSolve'
import { treeSolve } from "@/views/tree/TreeSolve";
import {  compileProject as apiCompileProject, compileFile as apiCompileFile,
  visualizeFile as apiVisualizeFile, visualizePartial as apiVisualizePartial,
  type TextModelsDto, type TreeDto, type TextModelDto, type SysMLV2ModelDto } from './api'

export const menuSolve = defineStore('menu', {
  state: () => ({
    historyDialogVisible: false,
    historyList: [] as Array<{id: string; projectName: string; timestamp: number}>,
    selectedHistoryId: '',
    createDialog: {
      visible: false,
      type: 'file' as 'file' | 'folder',
      parentPath: '',
      name: ''
    },
    imageDialogVisible: false,
    imageList: [] as Array<{timestamp: number; path: string}>,
    selectedImage: { timestamp: 0, path: '' },
    showSettings: false as Boolean,
    logoUrl: new URL('@/assets/logo_white.png', import.meta.url).href,
  }),
  actions: {
    async menuTest() {
      console.log("begin test")
      //console.log(await fileSolve().getImportFiles())
      console.log("end test")
    },

    // 编译当前项目(后端)
    async compileProject() {
      const fileStore = fileSolve()
      if (!fileStore.currentProject) {
        console.error('Please upload a project.')
        return
      }
      try {
        const files = await this.getAllProjectFiles()
        const payload: TextModelsDto = {
          files,
          root: fileStore.currentProject.name?fileStore.currentProject.name:fileStore.currentProject.path
        }
        const response = await apiCompileProject(payload)
        this.handleTreeResponse(response.data)
      } catch (error) {
        console.error('Project compile error:', error)
      }
    },

    // 编译当前文件(后端)
    async compileModel() {
      const currentFile = await this.getCurrentFile()
      if (!currentFile) {
        console.error('Please select a file.')
        return
      }
      try {
        const imports = await this.findImportedFiles(currentFile.path)
        const files = [
          { path: currentFile.path, content: currentFile.content || '' },
          ...imports
        ]
        const payload: TextModelsDto = {
          files,
          root: currentFile.path
        }
        console.log(payload)
        const response = await apiCompileFile(payload)
        console.log(response)
        this.handleTreeResponse(response.data)
      } catch (error) {
        console.error('File compile error:', error)
      }
    },

    // 可视化当前文件(后端)
    async visualModel() {
      const currentFile = await this.getCurrentFile()
      if (!currentFile) {
        console.error('Please select a file.')
        return
      }
      try {
        const imports = await this.findImportedFiles(currentFile.path)
        const files = [
          { path: currentFile.path, content: currentFile.content || '' },
          ...imports
        ]
        const payload: TextModelsDto = {
          files,
          root: currentFile.path
        }
        const response = await apiVisualizeFile(payload)
        this.handleVisualResponse(response.data, null)
      } catch (error) {
        console.error('Visualize error:', error)
      }
    },

    // 部分结构可视化(后端)
    async visualStructure(elementPath: string[], path: string) {
      try {
        const fileStore = fileSolve()
        const targetFile = await fileStore.readFileContent(path)
        const imports = await this.findImportedFiles(path)
        const files: TextModelDto[] = [
          { path, content: targetFile||'' },
          ...imports
        ]
        console.log(elementPath)
        const payload: TextModelsDto = {
          files,
          root: elementPath.join('/')
        }
        const response = await apiVisualizePartial(payload)
        this.handleVisualResponse(response.data, elementPath.join('/'))
      } catch (error) {
        console.error('Structure visualize error:', error)
      }
    },

    // 获取import相关文件
    async findImportedFiles(path: string): Promise<TextModelDto[]> {
      // 实现完整的import解析逻辑(可以考虑直接将target依次与其他文件内容比较，也可以从target提取出import行循环与其他文件比较)
      // 此部分由后端完成
      //const fileStore = fileSolve()
      // 搜索结果
      //const imports: TextModelDto[] = []
      // 核心文件内容
      //const target = await fileStore.readFileContent(path)
      // 临时实现：返回所有其他文件
      const allFiles = await this.getAllProjectFiles()
      return allFiles.filter(f => f.path !== path)
    },

    // 获取所有文件
    async getAllProjectFiles(): Promise<TextModelDto[]> {
      const fileStore = fileSolve()
      const files: TextModelDto[] = []
      const traverse = async (nodes: TreeNode[]) => {
        for (const node of nodes) {
          if (node.type === 'file') {
            const content = await fileStore.readFileContent(node.path)
            files.push({ path: node.path, content: content?content:'' })
          }
          if (node.children) {
            await traverse(node.children)
          }
        }
      }
      if (fileStore.directoryTree.length > 0) {
        await traverse(fileStore.directoryTree)
      }
      return files
    },

    // 获取当前文件
    async getCurrentFile() {
      const fileStore = fileSolve()
      const treeStore = treeSolve()
      if (treeStore.currentDirectoryNode?.type === 'file') {
        return {
          path: treeStore.currentDirectoryNode.path,
          content: await fileStore.readFileContent(treeStore.currentDirectoryNode.path) || ''
        }
      }
      return null
    },

    // 从后端更新结构树
    handleTreeResponse(data: TreeDto) {
      const treeStore = treeSolve()
      if (data.message) {
        console.error('compile error:', data.message)
        // TODO: 更新报错栏
      }
      if (data.root) {
        treeStore.updateStructureTree(this.convertDtoToTree(data.root))
        treeStore.activeLowerTree = 'structure'
        treeStore.canVisualPartial = true
      }
    },

    // 将后端树结构转换为前端树结构
    convertDtoToTree(dto: SysMLV2ModelDto): TreeNode[] {
      return dto.children.map(child => ({
        name: child.name,
        type: child.type,
        path: child.filePath,
        children: this.convertDtoToTree(child)
      }))
    },

    // 从后端更新图片
    handleVisualResponse(data: TreeDto, structurePath: string | null) {
      if (data.message) {
        console.error('visualize error:', data.message)
        // TODO: 更新报错栏
      }
      if (data.images.length > 0) {
        const firstImage = data.images[0]
        // TODO: 更新图片模块
        if (!structurePath) fileSolve().addFileImage(firstImage.imageFilePath, firstImage.imageData)
        else fileSolve().addStructureImage(firstImage.imageFilePath, structurePath, firstImage.imageData)
      }
    },

    // 编程语言切换
    setLanguage(language: string) {
      // TODO: 切换编程语言
      console.log('Set language to:', language)
    },

    // 主题颜色切换
    setThemeColor(color: string) {
      // TODO: 切换主题颜色
      console.log('Set theme color to:', color)
    },

    // 上传文件夹
    async uploadFolder() {
      const fileStore = fileSolve()
      const treeStore = treeSolve()
      await fileStore.openFileOrDirectory('directory')
      const direTree = fileStore.getFormattedTree()
      if (direTree.children) {
        treeStore.updateDirectoryTree(direTree.children)
      } else {
        treeStore.updateDirectoryTree([])
      }
      treeStore.currentDirectoryNode = null
      treeStore.updateStructureTree([])
      treeStore.updateOutlineTree([])
      // TODO: 清除报错栏、图片栏、编辑栏
    },

    // 上传文件
    async uploadFile() {
      const fileStore = fileSolve()
      const treeStore = treeSolve()
      await fileStore.openFileOrDirectory('file')
      const direTree = fileStore.getFormattedTree()
      if (direTree.children) {
        treeStore.updateDirectoryTree(direTree.children)
      } else {
        treeStore.updateDirectoryTree([])
      }
      treeStore.currentDirectoryNode = null
      treeStore.updateStructureTree([])
      treeStore.updateOutlineTree([])
      // TODO: 清除报错栏、图片栏、编辑栏
    },

    // 新建文件
    async newFile(path: String) {
      const fileStore = fileSolve()
      if (fileStore.currentProject?.type !== 'directory') return
      // 解析父目录路径
      const parsedPath = await this.resolveParentPath(path.toString())
      this.createDialog = {
        visible: true,
        type: 'file',
        parentPath: parsedPath,
        name: ''
      }
    },

    // 新建文件夹
    async newFolder(path: String) {
      const fileStore = fileSolve()
      if (fileStore.currentProject?.type !== 'directory') return
      // 解析父目录路径
      const parsedPath = await this.resolveParentPath(path.toString())
      this.createDialog = {
        visible: true,
        type: 'folder',
        parentPath: parsedPath,
        name: ''
      }
    },

    // 删除文件/文件夹
    async deleteItem(path: String) {
      const fileStore = fileSolve()
      if (!path || fileStore.currentProject?.type !== 'directory') return
      try {
        await fileStore.deleteItem(path.toString())
        const treeStore = treeSolve()
        const direTree = fileStore.getFormattedTree()
        if (direTree.children) {
          treeStore.updateDirectoryTree(direTree.children)
        }
        if ((treeStore.currentDirectoryNode &&
          treeStore.currentDirectoryNode.path.startsWith(path.toString() + '/')) || 
          (treeStore.currentDirectoryNode &&
            treeStore.currentDirectoryNode.path === path.toString())) {
          treeStore.currentDirectoryNode = null
          treeStore.updateStructureTree([])
          treeStore.updateOutlineTree([])
          // TODO: 清除报错栏、图片栏、编辑栏
        }
      } catch (error) {
        console.error('删除操作失败:', error)
      }
    },

    // 获取最近的文件夹路径
    async resolveParentPath(rawPath: string) {
      const fileStore = fileSolve()
      if (!rawPath) return '/'
      // 在目录树中查找路径对应的节点
      const findNode = (nodes: TreeNode[]): TreeNode | undefined => {
        for (const node of nodes) {
          if (node.path === rawPath) return node
          if (node.children) {
            const found = findNode(node.children)
            if (found) return found
          }
        }
      }
      const node = findNode(fileStore.directoryTree)
      // 如果是文件类型则返回父目录
      return node?.type === 'file' 
        ? rawPath.split('/').slice(0, -1).join('/') || '/'
        : rawPath
    },

    // 确认创建操作
    async confirmCreate() {
      const fileStore = fileSolve()
      const { type, parentPath, name } = this.createDialog
      if (!name) return
      try {
        const fullPath = `${parentPath}/${name}`.replace(/\/+/g, '/')
        await fileStore.createItem(fullPath, type === 'file' ? 'file' : 'directory')
        // 更新目录树显示
        const treeStore = treeSolve()
        const direTree = fileStore.getFormattedTree()
        if (direTree.children) {
          treeStore.updateDirectoryTree(direTree.children)
        }
      } catch (error) {
        console.error('创建操作失败:', error)
      } finally {
        this.createDialog = {
          visible: false,
          type: 'file',
          parentPath: '',
          name: ''
        }
      }
    },

    // 点击文件/结构
    async openFile(path: string) {
      // 在目录树中查找路径对应的节点
      const fileStore = fileSolve()
      const treeStore = treeSolve()
      if (!fileStore.currentProject) return
      const findNode = (nodes: TreeNode[]): TreeNode | undefined => {
        for (const node of nodes) {
          if (node.path === path) return node
          if (node.children) {
            const found = findNode(node.children)
            if (found) return found
          }
        }
      }
      const node = findNode(fileStore.directoryTree)
      treeStore.updateStructureTree([])
      treeStore.updateOutlineTree([])
      // TODO: 清除报错栏、图片栏、编辑栏
      if (node?.type === 'file') {
        await fileStore.readFileContent(node.path)
        // TODO: 将文件内容与路径赋值给编辑栏，并生成大纲
      }
    },

    // 点击大纲
    async jumpTo(line: number) {
      // TODO: 编辑框跳转
    },

    // 修改文件内容
    async updateFile(path: string, content: string) {
      if (await fileSolve().readFileContent(path) !== content) treeSolve().canVisualPartial = false
      await fileSolve().saveFile(path, content)
    },

    // 选择历史图片
    async takeDiagrams() {
      const fileStore = fileSolve()
      this.imageList = fileStore.getImageList()
      this.imageDialogVisible = true
      this.selectedImage = { timestamp: 0, path: '' }
    },

    // 确认选择图片
    async confirmSelectImage() {
      if (!this.selectedImage.timestamp || !this.selectedImage.path) return
      try {
        const fileStore = fileSolve()
        const imageData = fileStore.getImage(this.selectedImage.path, this.selectedImage.timestamp)
        // TODO: 调用diagram更新当前图片
        this.imageDialogVisible = false
      } catch (error) {
        console.error('图片加载失败:', error)
      }
    },

    // 保存当前项目
    async saveProject() {
      const fileStore = fileSolve()
      const historyStore = historySolve()
      // 确保数据库已初始化
      if (!historyStore.db) {
        await historyStore.initDB()
      }
      // 确保当前存在项目
      if (!fileStore.currentProject) {
        console.error('没有正在进行的项目')
        return
      }
      // 构建可序列化的项目快照
      const snapshot: HistorySnapshot = {
        project: historyStore.sanitizeObject(fileStore.currentProject),
        directoryTree: historyStore.sanitizeTree(fileStore.directoryTree),
        fileCache: Array.from(fileStore.fileCache.entries()),
        fileImages: fileStore.fileImages.map(img => historyStore.sanitizeObject(img)),
        structureImages: fileStore.structureImages.map(img => historyStore.sanitizeObject(img)),
        permission: historyStore.sanitizeObject(fileStore.permission),
      }
      // 生成项目名称
      let projectName = fileStore.currentProject.path.replace(/\.[^/.]+$/, "")
      if (fileStore.currentProject.name) {
        projectName = fileStore.currentProject.name
      }
      await historyStore.saveProject(projectName, snapshot)
    },

    // 取出历史项目
    async takeHistory() {
      const historyStore = historySolve()
      // 初始化数据库
      if (!historyStore.db) {
        await historyStore.initDB()
      }
      // 最新历史数据弹窗
      await historyStore.loadAllProjects()
      this.historyDialogVisible = true
      this.historyList = historyStore.getHistoryMenu()
        .sort((a, b) => b.timestamp - a.timestamp) // 按时间倒序
    },

    // 恢复历史项目
    async implyHistory() {
      if (!this.selectedHistoryId) return
      const historyStore = historySolve()
      const fileStore = fileSolve()
      const treeStore = treeSolve()
      // 初始化数据库
      if (!historyStore.db) {
        await historyStore.initDB()
      }
      try {
        const project = await historyStore.getProjectById(this.selectedHistoryId)
        const success = await fileStore.restoreFromHistory(project)
        if (success) {
          // 刷新目录树
          const direTree = fileStore.getFormattedTree()
          if (direTree.children) {
            treeStore.updateDirectoryTree(direTree.children)
          } else {
            treeStore.updateDirectoryTree([])
          }
          treeStore.updateStructureTree([])
          treeStore.updateOutlineTree([])
          // TODO: 清除报错栏、图片栏、编辑栏
        }
        this.historyDialogVisible = false
      } catch (error) {
        console.error('恢复失败:', error)
      }
    },
  }
})