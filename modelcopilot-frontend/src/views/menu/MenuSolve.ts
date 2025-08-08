import {defineStore} from 'pinia'
import {fileSolve, type Image, type TreeNode} from '@/components/file/FileSolve'
import {treeSolve} from "@/views/tree/TreeSolve";
import {diagramSolve} from "@/views/diagram/DiagramSolve"
import {outputSolve} from "@/views/output/OutputSolve"
import {
  type SysMLV2ModelDto,
  type TextModelDto,
  type TextModelsDto,
  type TreeDto,
  compileFile as apiCompileFile,
  compileProject as apiCompileProject,
  visualizeFile as apiVisualizeFile,
  visualizePartial as apiVisualizePartial,
  renameProject as apiRenameProject,
} from './api'
import {codeEditorSolve} from "@/views/editor/codeEditor/CodeEditorSolve";
import {ElMessage} from "element-plus";

// 定义设置的类型
interface Settings {
  themeColor: string;
  viewType: string;
  programLang: {
    sysmlv2: string;
    kerml: string;
  };
}

export const menuSolve = defineStore('menu', {
  state: () => {
    // 从localStorage读取保存的设置
    const savedSettings = localStorage.getItem('userSettings');
    const defaultSettings: Settings = {
      themeColor: 'dark',
      viewType: 'general',
      programLang: {
        sysmlv2: 'Version 2.0 Beta 2.2',
        kerml: 'Version 1.0 Beta 2.2'
      }
    };
    const settings: Settings = savedSettings ?
      { ...defaultSettings, ...JSON.parse(savedSettings) } :
      defaultSettings;

    return {
      createDialog: {
        visible: false,
        type: 'file' as 'file' | 'folder',
        parentPath: '',
        name: '',
        fileExtension: localStorage.getItem('lastUsedExtension') || 'sysml' // 默认使用上次选择的后缀
      },
      renameDialog: {
        visible: false,
        path: '',
        name: '',
        fileExtension: '',
        type: 'file' as 'file' | 'folder',
      },
      renameProjectDialog: {
        visible: false,
        projectId: '',
        projectName: '',
        newName: '',
      },
      isCompiling: false, // 是否正在编译
      imageDialogVisible: false,
      showNewProjectDialog: false,
      imageList: [] as Array<{id: string, timestamp: number; filePath: string; struPath: string, viewType: string}>,
      selectedImage: '',
      showSettings: false as Boolean,
      logoUrl: new URL('@/assets/logo_white.png', import.meta.url).href,
      viewType: settings.viewType,
      programLang: settings.programLang,
      themeColor: settings.themeColor,
      viewTypeList: ['all', 'general', 'state', 'action', 'structure'] as Array<string>,
    }
  },
  getters: {
    // 获取排序后的视图类型列表，all始终在第一位
    sortedViewTypeList: (state) => {
      const list = [...state.viewTypeList];
      // 将all移到第一位
      const allIndex = list.indexOf('all');
      if (allIndex > 0) {
        list.splice(allIndex, 1);
        list.unshift('all');
      }
      // 其余按字母顺序排序
      const others = list.slice(1).sort();
      return ['all', ...others];
    }
  },
  actions: {
    // 增加输出栏内容
    addOutput(type: string, message: string, filePath?: string, line?: number) {
      outputSolve().setOutputLogs([
        ...outputSolve().outputLogs,
        {
          type: type,
          message: message,
          timestamp: this.formatDateTime(Date.now()),
          filePath: filePath,
          line: line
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

    // 递归处理所有返回节点的filePath
    addLeadingSlash(node: SysMLV2ModelDto) {
      if (node.filePath && !node.filePath.startsWith('/')) {
        node.filePath = '/' + node.filePath;
      }
      if (node.children) {
        node.children.forEach(child => this.addLeadingSlash(child));
      }
      return node
    },

    // 编译当前项目(后端)
    async compileProject() {
      this.addOutput('info', 'Project ' + fileSolve().currentProject?.name + ` is being compiled in the ${this.viewType} view.`)
      if (!fileSolve().currentProject) {
        console.error('Please upload a project.')
        this.addOutput('error', 'Please upload a project.')
        return
      }
      try {
        const files = await this.getAllProjectFiles()
        const payload: TextModelsDto = {files: this.processFiles(files), struPath: '', viewType: this.viewType}
        const response = await apiCompileProject(payload)
        response.root = this.addLeadingSlash(response.root)
        response.root.name = fileSolve().currentProject?.name || 'project'
        response.root.type = 'project'
        response.root.filePath = ''
        let noError = true
        if (response.message) {
          noError = this.solveMessage(response.message)
          response.message = ''
        }
        this.handleTreeResponse(response)
        this.handleVisualResponse(response)
        if (noError) this.addOutput('success',
            'Project ' + response.root.name + ' has been compiled successfully.')
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
      }
    },

    // 编译当前文件(后端)
    async compileModel() {
      const currentFile = await this.getCurrentFile()
      if (!currentFile) {
        console.error('Please select a file.')
        ElMessage.warning('Please select a file!')
        this.addOutput('error', 'Please select a file.')
        return
      }
      this.addOutput('info',  'File ' + currentFile?.path + ` is being compiled in the ${this.viewType} view.`)
      try {
        const imports = await this.findImportedFiles(currentFile.path||'')
        const files: TextModelDto[] = [{ path: currentFile.path||'', content: currentFile.content || '' },
          ...imports]
        const payload: TextModelsDto = {files: this.processFiles(files), struPath: '', viewType: this.viewType}
        const response = await apiCompileFile(payload)
        response.root = this.addLeadingSlash(response.root)
        response.root.name = currentFile.path?.split('/').pop()?.split('.')[0] || 'file' // 从路径提取文件名
        response.root.type = 'file'
        response.root.filePath = currentFile.path||''
        let noError = true
        if (response.message) {
          noError = this.solveMessage(response.message)
          response.message = ''
        }
        this.handleTreeResponse(response)
        this.handleVisualResponse(response)
        if (noError) this.addOutput('success',
            'File ' + (currentFile.path||'file') + ' has been compiled successfully.')
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
      }
    },

    // 可视化当前文件(后端)
    async visualModel() {
      const currentFile = await this.getCurrentFile()
      if (!currentFile) {
        console.error('Please select a file.')
        ElMessage.warning('Please select a file!')
        this.addOutput('error', 'Please select a file.')
        return
      }
      this.addOutput('info',  'File ' + currentFile?.path + ` is being visualized in the ${this.viewType} view.`)
      try {
        const imports = await this.findImportedFiles(currentFile.path||'')
        const files: TextModelDto[] = [{ path: currentFile.path||'', content: currentFile.content || '' },
          ...imports]
        const payload: TextModelsDto = {files: this.processFiles(files), struPath: '', viewType: this.viewType}
        const response = await apiVisualizeFile(payload)
        response.root = this.addLeadingSlash(response.root)
        let noError = true
        if (response.message) {
          noError = this.solveMessage(response.message)
          response.message = ''
        }
        if (this.handleVisualResponse(response) && noError) this.addOutput('success',
            'File ' + (currentFile.path||'file') + ' has been visualized successfully.')
      } catch (error) {
        this.addOutput('error', this.formatError(error))
      }
    },

    // 部分结构可视化(后端)
    async visualStructure(elementPath: string[], path: string) {
      this.addOutput('info', 'Structure ' + elementPath.slice(1).join('/') + ` is being visualized in the ${this.viewType} view.`)
      try {
        const targetFile = await fileSolve().readFileContent(path)
        const imports = await this.findImportedFiles(path)
        const files: TextModelDto[] = [{ path, content: targetFile||'' },
          ...imports]
        const payload: TextModelsDto = {
          files: this.processFiles(files),
          struPath: elementPath.slice(1).join('/'), // 去除第一个项目/文件名称元素
          viewType: this.viewType
        }
        const response = await apiVisualizePartial(payload)
        response.root = this.addLeadingSlash(response.root)
        let noError = true
        if (response.message) {
          noError = this.solveMessage(response.message)
          response.message = ''
        }
        if (this.handleVisualResponse(response) && noError) this.addOutput('success',
            'Structure ' + payload.struPath + ' in file ' + path + ' has been visualized successfully.')
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
      }
    },

    // 对于后端文件特殊修改：删除路径第一个/符号, 增加语言与版本
    processFiles(files: TextModelDto[]) {
      return files.map(file => ({
        ...file,
        path: file.path?.replace(/^\//, '') || '',
        language: file.path?.endsWith('.sysml') ? 'sysmlv2' : file.path?.endsWith('.kerml') ? 'kerml' : '',
        version: file.path?.endsWith('.sysml') ? this.programLang.sysmlv2 : file.path?.endsWith('.kerml') ? this.programLang.kerml : ''
      }))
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
      if (data.root.children.length > 0) {
        treeSolve().updateStructureTree(this.convertDtoToTree(data.root))
        treeSolve().activeLowerTree = 'structure'
        treeSolve().canVisualPartial = true
      } else {
        treeSolve().updateStructureTree([])
        treeSolve().activeLowerTree = 'structure'
        treeSolve().canVisualPartial = true
      }
    },

    // 处理报错信息
    solveMessage(message: string) {
      let noError = true
      message.slice(0, message.length-1).split('\n').forEach(msg => {
        if (msg.startsWith('[')) {
          const locEnd = msg.indexOf(']');
          const location = msg.slice(1, locEnd);
          const errorMsg = msg.slice(locEnd + 2);
          const parts = location.split(/,\s+|\s+/);
          if (parts.length >= 3) {
            const filePath = '/' + parts.slice(1, parts.length - 2).filter(Boolean).join(' ');
            const lineNumber = parts[parts.length - 1]; // 提取行号
            this.addOutput('error', errorMsg, filePath, Number(lineNumber))
            noError = false
          } else if (location == "Warning") {
            this.addOutput('warning', errorMsg)
          } else {
            this.addOutput('error', errorMsg)
            noError = false
          }
        } else {
          this.addOutput('error', msg);
          noError = false
        }
      });
      return noError
    },

    // 将后端树结构转换为前端树结构
    convertDtoToTree(dto: SysMLV2ModelDto): TreeNode[] {
      const convertNode = (node: SysMLV2ModelDto): TreeNode => ({
        name: node.name,
        type: node.type,
        path: node.filePath,
        children: node.children.map(child => convertNode(child)),
        lineNumber: node.lineNumber,
        columnNumber: node.columnNumber,
      });
      
      return [convertNode(dto)];
    },

    // 从后端更新图片
    handleVisualResponse(data: TreeDto) {
      const imageList: Image[] = [];
      data.images.forEach((image) => {
        const svgString = this.base64ToSvg(image.imageData)
        const filePath = image.imageFilePath
        const struPath = image.imageStruPath
        const viewType = image.viewType
        const timestamp = Date.now()
        const id = crypto.randomUUID()
        imageList.push({id: id, timestamp: timestamp, filePath: filePath, struPath: struPath, viewType: viewType, svgData: svgString})
        fileSolve().addImage(filePath, struPath, viewType, svgString, id)
      })
      diagramSolve().updateImageList(imageList)
      return true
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

    // 编程语言版本切换
    setLanguage(language: string, version: string) {
      if (language == 'sysml') {
        this.programLang.sysmlv2 = version
      } else if (language == 'kerml') {
        this.programLang.kerml = version
      }
      this.saveSettings();
    },

    // 主题颜色切换
    setThemeColor(color: string) {
      this.themeColor = color;
      this.saveSettings();
    },

    // 视图类型切换
    setViewType(type: string) {
      this.viewType = type;
      this.saveSettings();
    },

    // 使用指定viewtype编译文件夹
    async compileItemWithViewType(path: string, viewType: string) {
      this.isCompiling = true
      this.addOutput('info', `Folder ${path || fileSolve().currentProject?.name} is being compiled in the ${viewType} view.`)
      try {
        let files = (await this.getAllProjectFiles())
        if (path != '') {
          files = files.filter(file => file.path.startsWith(path))
        }
        const payload: TextModelsDto = {files: this.processFiles(files), struPath: '', viewType: viewType}
        const response = await apiCompileProject(payload)
        response.root = this.addLeadingSlash(response.root)
        response.root.name = path.split('/').at(path.split('/').length-1) || 'structure'
        response.root.type = 'project'
        response.root.filePath = path
        console.log(response)
        let noError = true
        if (response.message) {
          noError = this.solveMessage(response.message)
          response.message = ''
        }
        this.handleTreeResponse(response)
        this.handleVisualResponse(response)
        if (noError) this.addOutput('success',
            `Folder ${path || fileSolve().currentProject?.name} has been compiled successfully.`)
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
      } finally {
        this.isCompiling = false
      }
    },

    // 上传文件夹
    async uploadFolder() {
      if (await fileSolve().openDirectory()) await this.uploadSame()
    },

    // 新建项目
    async newProject(projectName: string, templateType: string) {
      await fileSolve().createNewProject(projectName, templateType)
      await this.uploadSame()
    },

    // 上传文件与文件夹的共性逻辑
    async uploadSame() {
      const direTree = fileSolve().directoryTree[0]
      if (direTree.children) {
        treeSolve().updateDirectoryTree(direTree.children)
      } else {
        treeSolve().updateDirectoryTree([])
      }
      treeSolve().currentDirectoryNode = null
      treeSolve().updateStructureTree([])
      fileSolve().fileCache = new Map<string, string>()
      outputSolve().setProblems([])
      diagramSolve().updateImageList([])
      codeEditorSolve().clearAllOpenedFiles()
    },

    // 新建文件
    async newFile(path: String) {
      // 必须先创建项目
      if (fileSolve().currentProject == null) {
        this.addOutput('info', "Please create/upload a project first.")
        return
      }
      // 解析父目录路径
      const parsedPath = await this.resolveParentPath(path.toString())
      this.createDialog = {
        visible: true,
        type: 'file',
        parentPath: parsedPath,
        name: '',
        fileExtension: this.createDialog.fileExtension
      }
    },

    // 新建文件夹
    async newFolder(path: String) {
      // 必须先创建项目
      if (fileSolve().currentProject == null) {
        this.addOutput('info', "Please create/upload a project first.")
        return
      }
      // 解析父目录路径
      const parsedPath = await this.resolveParentPath(path.toString())
      this.createDialog = {
        visible: true,
        type: 'folder',
        parentPath: parsedPath,
        name: '',
        fileExtension: this.createDialog.fileExtension
      }
    },

    // 删除文件/文件夹
    async deleteItem(path: String) {
      try {
        await fileSolve().deleteItem(path.toString())
        // 关闭所有被删除路径下的文件
        codeEditorSolve().openedFilesNode
        .filter(node => node.path.startsWith(path.toString() + '/'))
        .forEach(node => codeEditorSolve().closeFile(node.path))
        // 关闭当前文件
        codeEditorSolve().closeFile(path.toString())
        const direTree = fileSolve().directoryTree[0]
        if (direTree.children) {
          treeSolve().updateDirectoryTree(direTree.children)
        }
        if ((treeSolve().currentDirectoryNode &&
          treeSolve().currentDirectoryNode?.path.startsWith(path.toString() + '/')) ||
          (treeSolve().currentDirectoryNode &&
            treeSolve().currentDirectoryNode?.path === path.toString())) {
          treeSolve().currentDirectoryNode = null
          outputSolve().setProblems([])
        }
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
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

    // 保存文件后缀选择
    saveFileExtension(extension: string) {
      localStorage.setItem('lastUsedExtension', extension)
      this.createDialog.fileExtension = extension
    },

    // 确认创建操作
    async confirmCreate() {
      const { type, parentPath, name, fileExtension } = this.createDialog
      if (!name) return
      try {
        let fullPath = `${parentPath}/${name}`.replace(/\/+/g, '/')
        // 如果是文件且选择了后缀，则添加后缀
        if (type === 'file' && fileExtension && !name.endsWith(`.${fileExtension}`)) {
          fullPath = `${fullPath}.${fileExtension}`
        }
        
        const success = await fileSolve().createItem(fullPath, type === 'file' ? 'file' : 'directory')
        if (!success) {
          // 如果创建失败（通常是因为重名），显示错误信息
          this.addOutput('error', `${type === 'file' ? 'File' : 'Folder'} already exists: ${fullPath}`)
          ElMessage.error(`${type === 'file' ? 'File' : 'Folder'} already exists: ${fullPath}`)
          return // 不关闭对话框，让用户重新输入
        }
        
        // 创建成功，更新目录树显示
        const direTree = fileSolve().directoryTree[0]
        if (direTree.children) {
          treeSolve().updateDirectoryTree(direTree.children)
        }
        
        this.addOutput('success', `${type === 'file' ? 'File' : 'Folder'} created successfully: ${fullPath}`)
        
        // 关闭对话框
        this.createDialog = {
          visible: false,
          type: 'file',
          parentPath: '',
          name: '',
          fileExtension: this.createDialog.fileExtension
        }
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
      }
    },

    // 点击文件/结构
    async openFile(path: string, type?: string) {
      // 在目录树中查找路径对应的节点
      if (!fileSolve().currentProject) return
      const findNode = (nodes: TreeNode[]): TreeNode | undefined => {
        for (const node of nodes) {
          if (node.path === path) {
            if (type) {
              if (node.type == type) return node
            } else return node
          }
          if (node.children) {
            const found = findNode(node.children)
            if (found) return found
          }
        }
      }
      const node = findNode(fileSolve().directoryTree)
      outputSolve().setProblems([])
      await codeEditorSolve().setFile('', '', null)
      if (node?.type === 'file') {
        await codeEditorSolve().setFile(path, await fileSolve().readFileContent(node.path) || '', node)
      }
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
      this.selectedImage = ''
    },

    // 确认选择图片
    async confirmSelectImage() {
      if (!this.selectedImage) return
      try {
        const imageData = fileSolve().getImage(this.selectedImage)
        if (imageData) {
          diagramSolve().updateImageList([imageData])
        }
        this.imageDialogVisible = false
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
      }
    },

    // 保存设置到localStorage
    saveSettings() {
      const settings: Settings = {
        themeColor: this.themeColor,
        viewType: this.viewType,
        programLang: this.programLang
      };
      localStorage.setItem('userSettings', JSON.stringify(settings));
    },

    // 重命名项目
    async renameProject(projectId: string, newName: string) {
      try {
        const response = await apiRenameProject(projectId, newName)
        if (!response.message) {
          this.addOutput('success', `Project renamed successfully to: ${newName}.`)
          // 如果当前项目被重命名，更新当前项目名称
          const currentProject = fileSolve().currentProject
          if (currentProject && currentProject.id === projectId) {
            currentProject.name = newName
          }
          if (fileSolve().directoryTree.length>0)fileSolve().directoryTree[0].name = newName
          if (treeSolve().directoryTree.length>0)treeSolve().directoryTree[0].name = newName
          if (treeSolve().structureTree.length>0)treeSolve().structureTree[0].name = newName
          return true
        } else {
          this.addOutput('error', response.message)
          return false
        }
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
        return false
      }
    },

    // 打开重命名项目对话框
    openRenameProjectDialog(projectId: string, projectName: string) {
      this.renameProjectDialog = {
        visible: true,
        projectId: projectId,
        projectName: projectName,
        newName: projectName,
      }
    },

    // 确认重命名项目
    async confirmRenameProject() {
      const { projectId, newName } = this.renameProjectDialog
      if (!newName || newName.trim() === '') {
        this.addOutput('error', 'Project name cannot be empty')
        return
      }
      
      const success = await this.renameProject(projectId, newName.trim())
      if (success) {
        // 关闭对话框
        this.renameProjectDialog = {
          visible: false,
          projectId: '',
          projectName: '',
          newName: '',
        }
      }
    },

    // 关闭当前项目
    async closeCurrentProject() {
      try {
        // 清除当前项目状态
        fileSolve().currentProject = null
        fileSolve().directoryTree = []
        fileSolve().fileCache = new Map<string, string>()
        fileSolve().images = []
        fileSolve().directoryHandle = null
        
        // 清除树形结构
        treeSolve().directoryTree = []
        treeSolve().structureTree = []
        treeSolve().currentDirectoryNode = null
        treeSolve().currentStructureNode = null
        treeSolve().expandedPaths = new Set<string>()
        treeSolve().canVisualPartial = false
        
        // 清除输出和图表
        outputSolve().setProblems([])
        outputSolve().setOutputLogs([])
        diagramSolve().updateImageList([])
        
        // 关闭所有打开的文件
        codeEditorSolve().clearAllOpenedFiles()
        
        this.addOutput('info', 'Current project has been closed.')
      } catch (error) {
        console.error(error)
        this.addOutput('error', this.formatError(error))
      }
    },
  }
})