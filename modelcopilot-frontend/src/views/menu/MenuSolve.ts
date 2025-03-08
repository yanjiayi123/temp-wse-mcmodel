import {defineStore} from 'pinia'
import {fileSolve, type HistorySnapshot, type Image, type TreeNode} from '@/components/file/FileSolve'
import {historySolve} from '@/components/history/HistorySolve'
import {treeSolve} from "@/views/tree/TreeSolve";
import {diagramSolve} from "@/views/diagram/DiagramSolve"
import {outputSolve} from "@/views/output/OutputSolve"
import {
  compileFile as apiCompileFile,
  compileProject as apiCompileProject,
  type SysMLV2ModelDto,
  type TextModelDto,
  type TextModelsDto,
  type TreeDto,
  visualizeFile as apiVisualizeFile,
  visualizePartial as apiVisualizePartial
} from './api'
import {codeEditorSolve} from "@/views/editor/codeEditor/CodeEditorSolve";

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
    imageList: [] as Array<{timestamp: number; filePath: string; struPath: string}>,
    selectedImage: { timestamp: 0, filePath: '', struPath:'' },
    showSettings: false as Boolean,
    logoUrl: new URL('@/assets/logo_white.png', import.meta.url).href,
  }),
  actions: {
    // 开发测试所使用的函数
    menuTest() {
      console.log('test begin')
      const diagramStore = diagramSolve();
      const imageList: Image[] = [
        {
          timestamp: 1,
          filePath: '@/assets/logo_white',
          struPath: 'I do not know',
          svgData: '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 261.76 226.69"><path d="M161.096.001l-30.225 52.351L100.647.001H-.005l130.877 226.688L261.749.001z" fill="#41b883"/><path d="M161.096.001l-30.225 52.351L100.647.001H52.346l78.526 136.01L209.398.001z" fill="#34495e"/></svg>\n'
        },
        {
          timestamp: 1,
          filePath: '@/assets/logo_white',
          struPath: 'I do not know',
          svgData: '<svg xmlns="http://www.w3.org/2000/svg" version="1.1" width="78px" height="62px" style="shape-rendering:geometricPrecision; text-rendering:geometricPrecision; image-rendering:optimizeQuality; fill-rule:evenodd; clip-rule:evenodd" xmlns:xlink="http://www.w3.org/1999/xlink">\n' +
              '    <g><path style="opacity:1" fill="#fefefe" d="M -0.5,-0.5 C 25.5,-0.5 51.5,-0.5 77.5,-0.5C 77.5,20.1667 77.5,40.8333 77.5,61.5C 51.5,61.5 25.5,61.5 -0.5,61.5C -0.5,40.8333 -0.5,20.1667 -0.5,-0.5 Z"/></g>\n' +
              '    <g><path style="opacity:1" fill="#565656" d="M 49.5,8.5 C 51.0739,10.1016 51.7406,12.1016 51.5,14.5C 59.5,15.5 59.5,16.5 51.5,17.5C 50.5,25.5 49.5,25.5 48.5,17.5C 40.5,16.5 40.5,15.5 48.5,14.5C 48.5172,12.4352 48.8505,10.4352 49.5,8.5 Z"/></g>\n' +
              '    <g><path style="opacity:1" fill="#595959" d="M 24.5,10.5 C 25.6751,11.9738 26.6751,13.6404 27.5,15.5C 32.7343,16.6198 32.7343,17.4531 27.5,18C 25.9963,19.4907 25.1629,21.324 25,23.5C 24.4026,19.8169 22.2359,17.6502 18.5,17C 20.0249,15.9914 21.6916,15.4914 23.5,15.5C 23.6287,13.7839 23.962,12.1172 24.5,10.5 Z"/></g>\n' +
              '    <g><path style="opacity:1" fill="#535353" d="M 36.5,21.5 C 37.552,21.3505 38.552,21.5172 39.5,22C 46.6667,29.1667 53.8333,36.3333 61,43.5C 61.7464,46.7894 60.5797,49.2894 57.5,51C 56.1667,51.6667 54.8333,51.6667 53.5,51C 46.3333,43.8333 39.1667,36.6667 32,29.5C 31.3333,28.5 31.3333,27.5 32,26.5C 33.7073,24.9625 35.2073,23.2959 36.5,21.5 Z"/></g>\n' +
              '    <g><path style="opacity:1" fill="#fefffe" d="M 37.5,24.5 C 42.0393,26.5019 42.3726,28.8352 38.5,31.5C 37.0186,30.5197 35.6853,29.353 34.5,28C 35.7101,26.9609 36.7101,25.7942 37.5,24.5 Z"/></g>\n' +
              '    <g><path style="opacity:1" fill="#535353" d="M 19.5,34.5 C 21.3046,35.2371 22.9713,36.2371 24.5,37.5C 29.4959,34.317 30.4959,35.1504 27.5,40C 30.4959,44.8496 29.4959,45.683 24.5,42.5C 20.1393,45.3023 19.4726,44.4689 22.5,40C 21.2423,38.2591 20.2423,36.4258 19.5,34.5 Z"/></g>\n' +
              '</svg>'
        }
      ];
      diagramStore.updateImageList(imageList);
      console.log('test end')
    },

    // 增加输出栏内容
    addOutput(type: string, message: string) {
      outputSolve().setOutputLogs([
        ...outputSolve().outputLogs,
        {
          type: type,
          message: message,
          timestamp: this.formatDateTime(Date.now())
        }
      ])
      outputSolve().activeTab = 'output'
    },

    // 时间格式化方法
    formatDateTime(timestamp: number): string {
      const date = new Date(timestamp);
      const pad = (num: number) => num.toString().padStart(2, '0');
      return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ` +
          `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
    },

    // 错误格式化方法
    formatError(error: unknown): string {
      if (error instanceof Error) {
        return error.message;
      } else if (typeof error === 'string') {
        return error;
      } else if (error && typeof error === 'object' && 'message' in error) {
        return String(error.message);
      }
      return 'Unknown error occurred';
    },

    // 编译当前项目(后端)
    async compileProject() {
      if (!fileSolve().currentProject) {
        console.error('Please upload a project.')
        this.addOutput('opera error', 'Please upload a project.')
        return
      }
      try {
        const files = await this.getAllProjectFiles()
        // 删除路径第一个/符号
        const processedFiles = files.map(file => ({
          ...file,
          path: file.path?.replace(/^\//, '') || ''
        }))
        const payload: TextModelsDto = {
          files: processedFiles,
          struPath: ''
        }
        const response = await apiCompileProject(payload)
        response.root.name = fileSolve().currentProject?.name || 'project'
        response.root.type = 'project'
        response.root.filePath = ''
        this.handleTreeResponse(response)
        this.addOutput('success', 'Project ' + response.root.name + ' compile success.')
      } catch (error) {
        console.error('Project compile error:', error)
        this.addOutput('compile error', this.formatError(error))
      }
    },

    // 编译当前文件(后端)
    async compileModel() {
      const currentFile = await this.getCurrentFile()
      if (!currentFile) {
        console.error('Please select a file.')
        this.addOutput('opera error', 'Please select a file.')
        return
      }
      try {
        const imports = await this.findImportedFiles(currentFile.path||'')
        const files: TextModelDto[] = [
          { path: currentFile.path||'', content: currentFile.content || '' },
          ...imports
        ]
        // 删除路径第一个/符号
        const processedFiles = files.map(file => ({
          ...file,
          path: file.path?.replace(/^\//, '') || ''
        }))
        const payload: TextModelsDto = {
          files: processedFiles,
          struPath: ''
        }
        const response = await apiCompileFile(payload)
        response.root.name = currentFile.path?.split('/').pop()?.split('.')[0] || 'file' // 从路径提取文件名
        response.root.type = 'file'
        response.root.filePath = currentFile.path||''
        this.handleTreeResponse(response)
        this.addOutput('success', 'File ' + currentFile.path||'file' + ' compile success.')
      } catch (error) {
        console.error('File compile error:', error)
        this.addOutput('compile error', this.formatError(error))
      }
    },

    // 可视化当前文件(后端)
    async visualModel() {
      const currentFile = await this.getCurrentFile()
      if (!currentFile) {
        console.error('Please select a file.')
        this.addOutput('opera error', 'Please select a file.')
        return
      }
      try {
        const imports = await this.findImportedFiles(currentFile.path||'')
        const files: TextModelDto[] = [
          { path: currentFile.path||'', content: currentFile.content || '' },
          ...imports
        ]
        // 删除路径第一个/符号
        const processedFiles = files.map(file => ({
          ...file,
          path: file.path?.replace(/^\//, '') || ''
        }))
        const payload: TextModelsDto = {
          files: processedFiles,
          struPath: ''
        }
        const response = await apiVisualizeFile(payload)
        this.handleVisualResponse(response)
        this.addOutput('success', 'File ' + currentFile.path||'file' + ' visualize success.')
      } catch (error) {
        console.error('Visualize error:', error)
        this.addOutput('visualize error', this.formatError(error))
      }
    },

    // 部分结构可视化(后端)
    async visualStructure(elementPath: string[], path: string) {
      try {
        const targetFile = await fileSolve().readFileContent(path)
        const imports = await this.findImportedFiles(path)
        const files: TextModelDto[] = [
          { path, content: targetFile||'' },
          ...imports
        ]
        // 删除路径第一个/符号
        const processedFiles = files.map(file => ({
          ...file,
          path: file.path?.replace(/^\//, '') || ''
        }))
        console.log(elementPath.slice(1).join('/'))
        const payload: TextModelsDto = {
          files: processedFiles,
          struPath: elementPath.slice(1).join('/') // 去除第一个项目/文件名称元素
        }
        const response = await apiVisualizePartial(payload)
        this.handleVisualResponse(response)
        this.addOutput('success', 'Structure ' + payload.struPath + ' in file ' + path + ' visualize success.')
      } catch (error) {
        console.error('Structure visualize error:', error)
        this.addOutput('visualize error', this.formatError(error))
      }
    },

    // 获取目标文件以外的其他所有文件
    async findImportedFiles(path: string): Promise<TextModelDto[]> {
      // 完整的import文件寻找逻辑由后端完成
      const allFiles = await this.getAllProjectFiles()
      return allFiles.filter(f => f.path !== path)
    },

    // 获取所有文件
    async getAllProjectFiles(): Promise<TextModelDto[]> {
      const files: TextModelDto[] = []
      const traverse = async (nodes: TreeNode[]) => {
        for (const node of nodes) {
          if (node.type === 'file') {
            const content = await fileSolve().readFileContent(node.path)
            files.push({ path: node.path, content: content?content:'' })
          }
          if (node.children) {
            await traverse(node.children)
          }
        }
      }
      if (fileSolve().directoryTree.length > 0) {
        await traverse(fileSolve().directoryTree)
      }
      return files
    },

    // 获取当前文件
    async getCurrentFile() {
      if (treeSolve().currentDirectoryNode?.type === 'file') {
        return {
          path: treeSolve().currentDirectoryNode?.path,
          content: await fileSolve().readFileContent(treeSolve().currentDirectoryNode?.path||'') || ''
        }
      }
      return null
    },

    // 从后端更新结构树
    handleTreeResponse(data: TreeDto) {
      if (data.message) {
        console.error('compile error:', data.message)
        this.addOutput('compile error', data.message)
      }
      if (data.root) {
        treeSolve().updateStructureTree(this.convertDtoToTree(data.root))
        treeSolve().activeLowerTree = 'structure'
        treeSolve().canVisualPartial = true
      }
    },

    // 将后端树结构转换为前端树结构
    convertDtoToTree(dto: SysMLV2ModelDto): TreeNode[] {
      return [{
        name: dto.name,
        type: dto.type,
        path: dto.filePath,
        children: dto.children.map(child => ({
          name: child.name,
          type: child.type,
          path: child.filePath,
          children: this.convertDtoToTree(child)
        }))
      }]
    },

    // 从后端更新图片
    handleVisualResponse(data: TreeDto) {
      if (data.message) {
        console.error('visualize error:', data.message)
        this.addOutput('visualize error', data.message)
      }
      const imageList: Image[] = [];
      data.images.forEach((image) => {
        const svgString = this.base64ToSvg(image.imageData)
        const filePath = image.imageFilePath
        const struPath = image.imageStruPath
        const timestamp = Date.now()
        imageList.push({timestamp: timestamp, filePath: filePath, struPath: struPath, svgData: svgString})
        fileSolve().addImage(filePath, struPath, svgString)
      })
      diagramSolve().updateImageList(imageList)
    },

    // svg图片由去前缀的base64字符串转化为svg字符串
    base64ToSvg(base64Str: string) {
      const decoded = atob(base64Str);
      // 创建XML解析器
      const parser = new DOMParser();
      const svgDoc = parser.parseFromString(decoded, "image/svg+xml");
      // 获取SVG根元素
      const svgElement = svgDoc.documentElement;
      // 添加必要的命名空间（如果不存在）
      if (!svgElement.hasAttribute('xmlns')) {
        svgElement.setAttribute('xmlns', 'http://www.w3.org/2000/svg');
      }
      // 转换为标准SVG字符串
      const serializer = new XMLSerializer();
      // 最终得到的格式： <svg xmlns="http://www.w3.org/2000/svg" viewBox="...">...</svg>
      return serializer.serializeToString(svgElement)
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
      await fileSolve().openFileOrDirectory('directory')
      await this.uploadSame()
    },

    // 上传文件
    async uploadFile() {
      await fileSolve().openFileOrDirectory('file')
      await this.uploadSame()
    },

    // 上传文件与文件夹的共性逻辑
    async uploadSame() {
      const direTree = fileSolve().getFormattedTree()
      if (direTree.children) {
        treeSolve().updateDirectoryTree(direTree.children)
      } else {
        treeSolve().updateDirectoryTree([])
      }
      treeSolve().currentDirectoryNode = null
      treeSolve().updateStructureTree([])
      treeSolve().updateOutlineTree([])
      outputSolve().setOutputLogs([])
      outputSolve().setProblems([])
      diagramSolve().updateImageList([])
      codeEditorSolve().clearAllOpenedFiles()
    },

    // 新建文件
    async newFile(path: String) {
      if (fileSolve().currentProject?.type !== 'directory') return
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
      if (fileSolve().currentProject?.type !== 'directory') return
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
      if (!path || fileSolve().currentProject?.type !== 'directory') return
      try {
        await fileSolve().deleteItem(path.toString())
        // 关闭所有被删除路径下的文件
        codeEditorSolve().openedFilesNode
        .filter(node => node.path.startsWith(path.toString() + '/'))
        .forEach(node => codeEditorSolve().closeFile(node.path))
        // 关闭当前文件
        codeEditorSolve().closeFile(path.toString())
        const direTree = fileSolve().getFormattedTree()
        if (direTree.children) {
          treeSolve().updateDirectoryTree(direTree.children)
        }
        if ((treeSolve().currentDirectoryNode &&
          treeSolve().currentDirectoryNode?.path.startsWith(path.toString() + '/')) ||
          (treeSolve().currentDirectoryNode &&
            treeSolve().currentDirectoryNode?.path === path.toString())) {
          treeSolve().currentDirectoryNode = null
          treeSolve().updateOutlineTree([])
          outputSolve().setProblems([])
        }
      } catch (error) {
        console.error('删除操作失败:', error)
        this.addOutput('opera error', this.formatError(error))
      }
    },

    // 获取最近的文件夹路径
    async resolveParentPath(rawPath: string) {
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
      const node = findNode(fileSolve().directoryTree)
      // 如果是文件类型则返回父目录
      return node?.type === 'file' 
        ? rawPath.split('/').slice(0, -1).join('/') || '/'
        : rawPath
    },

    // 确认创建操作
    async confirmCreate() {
      const { type, parentPath, name } = this.createDialog
      if (!name) return
      try {
        const fullPath = `${parentPath}/${name}`.replace(/\/+/g, '/')
        await fileSolve().createItem(fullPath, type === 'file' ? 'file' : 'directory')
        // 更新目录树显示
        const direTree = fileSolve().getFormattedTree()
        if (direTree.children) {
          treeSolve().updateDirectoryTree(direTree.children)
        }
      } catch (error) {
        console.error('创建操作失败:', error)
        this.addOutput('opera error', this.formatError(error))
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
      if (!fileSolve().currentProject) return
      const findNode = (nodes: TreeNode[]): TreeNode | undefined => {
        for (const node of nodes) {
          if (node.path === path) return node
          if (node.children) {
            const found = findNode(node.children)
            if (found) return found
          }
        }
      }
      const node = findNode(fileSolve().directoryTree)
      treeSolve().updateOutlineTree([])
      outputSolve().setProblems([])
      await codeEditorSolve().setFile('', '', null)
      if (node?.type === 'file') {
        await codeEditorSolve().setFile(path, await fileSolve().readFileContent(node.path) || '', node)
        // TODO: 生成大纲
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
      this.imageList = fileSolve().getImageList()
      this.imageDialogVisible = true
      this.selectedImage = { timestamp: 0, filePath: '', struPath: '' }
    },

    // 确认选择图片
    async confirmSelectImage() {
      const timestamp = this.selectedImage.timestamp
      const filePath = this.selectedImage.filePath
      const struPath = this.selectedImage.struPath
      if (timestamp || filePath || struPath) return
      try {
        const imageData = fileSolve().getImage(filePath, struPath, timestamp)
        if (imageData) {
          diagramSolve().updateImageList([{timestamp: timestamp, filePath: filePath, struPath: struPath, svgData: imageData.svgData}])
        }
        this.imageDialogVisible = false
      } catch (error) {
        console.error('diagram loading error:', error)
        this.addOutput('opera error', this.formatError(error))
      }
    },

    // 保存当前项目
    async saveProject() {
      // 确保数据库已初始化
      if (!historySolve().db) {
        await historySolve().initDB()
      }
      // 确保当前存在项目
      if (!fileSolve().currentProject) {
        console.error('Please upload a project.')
        this.addOutput('opera error', 'Please upload a project.')
        return
      }
      // 构建可序列化的项目快照
      const snapshot: HistorySnapshot = {
        project: historySolve().sanitizeObject(fileSolve().currentProject),
        directoryTree: historySolve().sanitizeTree(fileSolve().directoryTree),
        fileCache: Array.from(fileSolve().fileCache.entries()),
        images: fileSolve().images.map(img => historySolve().sanitizeObject(img)),
        permission: historySolve().sanitizeObject(fileSolve().permission),
      }
      // 生成项目名称
      let projectName = fileSolve().currentProject?.path.replace(/\.[^/.]+$/, "")
      if (fileSolve().currentProject?.name) {
        projectName = fileSolve().currentProject?.name
      }
      await historySolve().saveProject(projectName || '', snapshot)
    },

    // 取出历史项目
    async takeHistory() {
      // 初始化数据库
      if (!historySolve().db) {
        await historySolve().initDB()
      }
      // 最新历史数据弹窗
      await historySolve().loadAllProjects()
      this.historyDialogVisible = true
      this.historyList = historySolve().getHistoryMenu()
        .sort((a, b) => b.timestamp - a.timestamp) // 按时间倒序
    },

    // 恢复历史项目
    async implyHistory() {
      if (!this.selectedHistoryId) return
      // 初始化数据库
      if (!historySolve().db) {
        await historySolve().initDB()
      }
      try {
        const project = await historySolve().getProjectById(this.selectedHistoryId)
        const success = await fileSolve().restoreFromHistory(project)
        if (success) {
          // 刷新目录树
          const direTree = fileSolve().getFormattedTree()
          if (direTree.children) {
            treeSolve().updateDirectoryTree(direTree.children)
          } else {
            treeSolve().updateDirectoryTree([])
          }
          treeSolve().updateStructureTree([])
          treeSolve().updateOutlineTree([])
          outputSolve().setOutputLogs([])
          outputSolve().setProblems([])
          diagramSolve().updateImageList([])
          await codeEditorSolve().setFile('', '', null)
        }
        this.historyDialogVisible = false
      } catch (error) {
        console.error('history error:', error)
        this.addOutput('opera error', this.formatError(error))
      }
    },
  }
})