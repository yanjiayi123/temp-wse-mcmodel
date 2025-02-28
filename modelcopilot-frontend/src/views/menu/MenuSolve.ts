import { defineStore } from 'pinia'
import { type TreeNode, fileSolve } from '@/components/file/FileSolve'
import { historySolve } from '@/components/history/HistorySolve'
import type { HistorySnapshot } from '@/components/file/FileSolve'
import { treeSolve } from "@/views/tree/TreeSolve";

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
      //await this.openFileTest()
      //await this.openDireTest()
      //console.log(await fileSolve().getImportFiles())
      console.log("end test")
    },

    // 打开文件夹项目测试
    async openDireTest() {
      const fileStore = fileSolve()
      // 打开目录
      await fileStore.openFileOrDirectory('directory')
      // 获取目录树
      let tree = fileStore.getFormattedTree()
      console.log("目录树如下：")
      console.log(tree)
      // 读取文件内容
      let content = await fileStore.readFileContent('/ModelCopilot.sysml')
      console.log("ModelCopilot.sysml内容如下：")
      console.log(content)
      // 修改文件
      await fileStore.requestPermission()
      await fileStore.saveFile('/ModelCopilot.sysml', 'new content')
      content = await fileStore.readFileContent('/ModelCopilot.sysml')
      console.log("修改后内容如下：")
      console.log(content)
      // 新建文件夹
      await fileStore.createItem('/newDire', 'directory')
      tree = fileStore.getFormattedTree()
      console.log("新建文件夹后目录树如下：")
      console.log(tree)
      // 新建文件
      await fileStore.createItem('/newDire/newFile.sysml', 'file')
      await fileStore.deleteItem('/newDire/model.sysml')
      tree = fileStore.getFormattedTree()
      console.log("新建文件后目录树如下：")
      console.log(tree)
      // 删除文件
      await fileStore.deleteItem('/newDire/newFile.sysml')
      tree = fileStore.getFormattedTree()
      console.log("删除文件后目录树如下：")
      console.log(tree)
      // 删除文件夹
      await fileStore.deleteItem('/newDire')
      tree = fileStore.getFormattedTree()
      console.log("删除文件夹后目录树如下：")
      console.log(tree)
    },

    // 打开单个文件项目测试
    async openFileTest() {
      const fileStore = fileSolve()
      // 打开目录
      await fileStore.openFileOrDirectory('file')
      // 获取目录树
      const tree = fileStore.getFormattedTree()
      console.log("目录树如下：")
      console.log(tree)
      // 修改文件
      await fileStore.requestPermission()
      await fileStore.saveFile('/ModelCopilot.sysml', 'new content')
      const content = await fileStore.readFileContent('/ModelCopilot.sysml')
      console.log("修改后内容如下：")
      console.log(content)
    },

    // 编译当前项目(后端)
    async compileProject() {
    // TODO: 将当前项目传递至后端编译，赋值结构树，清除图片、大纲树，增加报错栏
    },

    // 编译当前文件(后端)
    async compileModel() {
    // TODO
    },

    // 可视化当前文件(后端)
    async visualModel() {
    // TODO
    },

    // 部分结构可视化(后端)
    async visualStructure(elementPath: string[], path: string) {
    // TODO: 部分元素编译可视化，赋值到图片模块并增加图片历史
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