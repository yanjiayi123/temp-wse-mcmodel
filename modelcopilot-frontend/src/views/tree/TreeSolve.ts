// treeSolve.ts
import { defineStore } from 'pinia'
import {type TreeNode} from '@/components/file/FileSolve'
import { fileSolve } from '@/components/file/FileSolve'
import { menuSolve } from '@/views/menu/MenuSolve'
import {codeEditorSolve} from "@/views/editor/codeEditor/CodeEditorSolve";
import {historySolve} from "@/components/history/HistorySolve";
import { changeProjectFile } from '@/views/menu/api'
import {ref} from "vue";

export const treeSolve = defineStore('tree', {
  state: () => ({
    directoryTree: [] as TreeNode[], // 目录树
    structureTree: [] as TreeNode[], // 结构树
    outlineTree: [] as TreeNode[], // 大纲树(其路径预计为行数)
    currentDirectoryNode: null as TreeNode | null, // 目录树当前节点
    currentStructureNode: null as TreeNode | null, // 结构树当前节点
    currentOutlineNode: null as TreeNode | null, // 大纲树当前节点
    activeLowerTree: 'structure' as 'structure' | 'outline', // 下树(结构树与大纲树)切换标签
    expandedPaths: new Set<string>(), // 展开路径记录
    canVisualPartial: false as boolean, // 可否部分结构可视化(防止结构路径与文件不匹配)
    selectedNodes: new Set<string>(), // 选中的节点路径集合
    lastSelectedNode: null as string | null, // 最后选中的节点路径
    copiedNodes: [] as TreeNode[], // 复制的节点列表
  }),
  actions: {
    // 数据重置
    cleanState() {
      this.directoryTree = []
      this.currentDirectoryNode = null
      this.structureTree = []
      this.currentStructureNode = null
      this.expandedPaths = new Set<string>()
      this.canVisualPartial = false
      this.copiedNodes = []
      this.selectedNodes.clear()
      this.lastSelectedNode = null
    },

    // 目录树更新 
    updateDirectoryTree(newTree: TreeNode[]) {
      if (!fileSolve().currentProject) return
      // 保留现有展开状态
      const preserveExpansion = (oldNodes: TreeNode[], newNodes: TreeNode[]) => {
        newNodes.forEach(node => {
          if (this.expandedPaths.has(node.path)) {
            node.expanded = true
          }
          if (node.children) {
            preserveExpansion(oldNodes, node.children)
          }
        })
      }
      // 创建根节点（路径为''，名称为项目名）
      const rootNode: TreeNode = {
        name: fileSolve().currentProject?.name || 'project',
        path: '',
        type: 'directory',
        children: newTree
      }
      const oldTree = this.directoryTree
      this.directoryTree = [rootNode]
      preserveExpansion(oldTree, newTree)
    },
    // 结构树更新
    updateStructureTree(tree: TreeNode[]) {
      const addPaths = (nodes: TreeNode[], parentPath = ''): TreeNode[] => {
        return nodes.map(node => ({
          ...node,
          struPath: `${parentPath}/${node.name}`,
          children: node.children ? addPaths(node.children, `${parentPath}/${node.name}`) : []
        }))
      }
      this.structureTree = addPaths(tree)
      this.currentStructureNode = null
    },

    // 获取当前文件路径
    getCurrentFilePath() {
      if (this.currentDirectoryNode) {
        return ([fileSolve().currentProject?.name].concat(this.currentDirectoryNode?.path.split('/'))).filter(Boolean).join('>')
      }
      return ''
    },

    // 目录树右键操作
    handleDirectoryAction(actionType: 'createFile' | 'createFolder' | 'delete' | 'copy' | 'paste', path: string, selectedNodePaths?: Set<string>) {
      const fileStore = fileSolve()
      if (fileStore.currentProject && 'type' in fileStore.currentProject && fileStore.currentProject.type === 'file') return
      
      switch(actionType) {
        case 'createFile':
          menuSolve().newFile(path)
          break
        case 'createFolder':
          menuSolve().newFolder(path)
          break
        case 'delete':
          if (selectedNodePaths && selectedNodePaths.size > 0) {
            // 多选删除
            this.deleteSelectedNodes(selectedNodePaths)
          } else {
            // 单个删除
            menuSolve().deleteItem(path)
          }
          break
        case 'copy':
          if (selectedNodePaths && selectedNodePaths.size > 0) {
            // 多选复制
            const nodesToCopy = Array.from(selectedNodePaths)
              .map(path => this.findNodeByPath(this.directoryTree, path))
              .filter((node): node is TreeNode => node !== null)
            this.copyNodes(nodesToCopy)
          } else {
            // 单个复制
            const nodeToCopy = this.findNodeByPath(this.directoryTree, path)
            if (nodeToCopy) {
              this.copyNodes([nodeToCopy])
            }
          }
          break
        case 'paste':
          const targetNode = this.findNodeByPath(this.directoryTree, path)
          if (targetNode) {
            this.pasteNodes(targetNode)
          }
          break
      }
    },
    // 编译当前项目
    compileProject() {
      const menuStore = menuSolve()
      menuStore.compileProject()
    },
    // 结构树部分元素可视化
    visualizeStructure(elementPath: string[], path: string) {
      const menuStore = menuSolve()
      menuStore.visualStructure(elementPath, path)
    },

    // 树节点点击处理
    async handleDirectoryClick(node: TreeNode) {
      if (!this.currentDirectoryNode || node != this.currentDirectoryNode) {
        await menuSolve().openFile(node.path, node.type)
        this.currentDirectoryNode = node
      }
    },
    async handleStructureClick(node: TreeNode) {
      const findNodeInDirectory = (nodes: TreeNode[]): TreeNode | undefined => {
        for (const n of nodes) {
          if (n.path === node.path) return n
          if (n.children) {
            const found = findNodeInDirectory(n.children)
            if (found) return found
          }
        }
      }
      this.currentStructureNode = node
      if (!this.currentDirectoryNode || this.currentDirectoryNode.path !== node.path) {
        const targetNode = findNodeInDirectory(this.directoryTree)
        if (targetNode) {
          this.currentDirectoryNode = targetNode
          await menuSolve().openFile(node.path)
        } else return
      }
      await codeEditorSolve().navigateToLineCol(node.lineNumber || 1, node.columnNumber || 1)
    },

    closeCurrentFile() {
      this.outlineTree = []
      this.currentDirectoryNode = null
    },

    // 右键结构树时不显示visual提示
    struCannotVisual() {
      menuSolve().addOutput('info',
          'Only non-root nodes can be visualized when files have not been modified.')
    },

    // 移动节点方法
    async moveNodes(sourceNodes: TreeNode[], targetNode: TreeNode) {
      const fileStore = fileSolve()
      try {
        // 确保目标节点是文件夹
        if (targetNode.type !== 'directory') {
          menuSolve().addOutput('error', 'Can only move items into folders.')
          return
        }
        // 处理每个源节点
        for (const sourceNode of sourceNodes) {
          await this.moveSingleNode(sourceNode, targetNode)
        }
        // 更新目录树
        await fileStore.buildDirectoryTree()
        // 更新树视图
        this.updateDirectoryTree(fileStore.directoryTree[0]?.children || [])
        menuSolve().addOutput('success', `Successfully moved ${sourceNodes.length} item(s) to "${targetNode.name}"`)
      } catch (error) {
        console.error('Move operation failed:', error)
        menuSolve().addOutput('error', 'Failed to move items. Please try again.')
      }
    },

    // 移动单个节点
    async moveSingleNode(sourceNode: TreeNode, targetNode: TreeNode) {
      const fileStore = fileSolve()
      // 计算新的路径
      const newPath = targetNode.path === '' 
        ? `/${sourceNode.name}` 
        : `${targetNode.path}/${sourceNode.name}`
      // 查找源节点在fileNodes中的对应项
      // 优先通过ID查找，如果找不到再通过路径查找
      let sourceFileNode = fileStore.fileNodes.find(node => node.id === sourceNode.id)
      if (!sourceFileNode) {
        sourceFileNode = fileStore.fileNodes.find(node => 
          node.filePath === sourceNode.path
        )
      }
      if (!sourceFileNode) {
        throw new Error(`Source node not found: ${sourceNode.path}`)
      }
      // 查找目标文件夹在fileNodes中的对应项
      const targetFileNode = fileStore.fileNodes.find(node => 
        node.filePath === targetNode.path && node.type === 'folder'
      )
      if (!targetFileNode) {
        throw new Error(`Target folder not found: ${targetNode.path}`)
      }
      // 更新源节点的父节点关系
      const oldParentId = sourceFileNode.parents[0]
      const newParentId = targetFileNode.id
      // 从旧父节点移除
      if (oldParentId) {
        const oldParent = fileStore.fileNodes.find(node => node.id === oldParentId)
        if (oldParent) {
          oldParent.children = oldParent.children.filter(id => id !== sourceFileNode!!.id)
          await changeProjectFile(fileStore.FOF2PND(oldParent, 'modify'))
        }
      }
      // 更新源节点的父节点
      sourceFileNode.parents = [newParentId]
      // 更新源节点及其所有子节点的路径
      await this.updateNodePaths(sourceFileNode, sourceNode.path, newPath)
      // 将源节点添加到新父节点
      fileStore.insertChildInOrder(targetFileNode, sourceFileNode)
      await changeProjectFile(fileStore.FOF2PND(targetFileNode, 'modify'))
      // 更新源节点
      await changeProjectFile(fileStore.FOF2PND(sourceFileNode, 'modify'))
    },
    // 更新节点及其子节点的路径
    async updateNodePaths(fileNode: any, oldPath: string, newPath: string) {
      const fileStore = fileSolve()
      // 更新当前节点路径
      fileNode.filePath = newPath
      // 同步到后端
      await changeProjectFile(fileStore.FOF2PND(fileNode, 'modify'))
      // 如果是文件夹，递归更新所有子节点
      if (fileNode.type === 'folder') {
        for (const childId of fileNode.children) {
          const childNode = fileStore.fileNodes.find(node => node.id === childId)
          if (childNode) {
            const childOldPath = childNode.filePath
            const childNewPath = childNode.filePath.replace(oldPath, newPath)
            await this.updateNodePaths(childNode, childOldPath, childNewPath)
          }
        }
      }
      // 更新文件缓存
      if (fileNode.type === 'file') {
        const content = fileStore.fileCache.get(oldPath)
        if (content !== undefined) {
          fileStore.fileCache.delete(oldPath)
          fileStore.fileCache.set(newPath, content)
        }
      }
    },

    // 顶部菜单按钮操作
    // 新建文件
    newFile() {
      menuSolve().newFile(this.currentDirectoryNode?this.currentDirectoryNode.path:'')
    },
    // 新建文件夹
    newFolder() {
      menuSolve().newFolder(this.currentDirectoryNode?this.currentDirectoryNode.path:'')
    },
    // 上传文件夹
    uploadFolder() { 
      menuSolve().uploadFolder()
    },
    // 历史项目选择
    showHistory() {
      historySolve().showHistoryProject()
    },
    // 下载当前项目
    downloadProject() {
      fileSolve().exportProjectAsZip()
    },

    // 复制节点
    copyNodes(nodes: TreeNode[]) {
      this.copiedNodes = [...nodes]
      menuSolve().addOutput('info', `Copied ${nodes.length} item(s)`)
    },

    // 粘贴节点到目标文件夹
    async pasteNodes(targetNode: TreeNode) {
      if (this.copiedNodes.length === 0) {
        menuSolve().addOutput('error', 'No items to paste')
        return
      }

      if (targetNode.type !== 'directory') {
        menuSolve().addOutput('error', 'Can only paste into folders')
        return
      }

      try {
        // 为每个复制的节点创建新文件/文件夹
        for (const copiedNode of this.copiedNodes) {
          await this.pasteSingleNode(copiedNode, targetNode)
        }
        
        // 更新目录树
        await fileSolve().buildDirectoryTree()
        this.updateDirectoryTree(fileSolve().directoryTree[0]?.children || [])
        
        menuSolve().addOutput('success', `Pasted ${this.copiedNodes.length} item(s) to "${targetNode.name}"`)
      } catch (error) {
        console.error('Paste operation failed:', error)
        menuSolve().addOutput('error', 'Failed to paste items. Please try again.')
      }
    },

    // 粘贴单个节点
    async pasteSingleNode(copiedNode: TreeNode, targetNode: TreeNode) {
      const fileStore = fileSolve()
      
      // 生成新的文件名（避免重名）
      let newName = copiedNode.name
      let counter = 1
      while (await this.checkNameExists(newName, targetNode.path)) {
        const nameParts = copiedNode.name.split('.')
        if (nameParts.length > 1) {
          const ext = nameParts.pop()
          newName = `${nameParts.join('.')}_${counter}.${ext}`
        } else {
          newName = `${copiedNode.name}_${counter}`
        }
        counter++
      }

      // 计算新路径
      const newPath = targetNode.path === '' 
        ? `/${newName}` 
        : `${targetNode.path}/${newName}`

      // 查找目标文件夹在fileNodes中的对应项
      const targetFileNode = fileStore.fileNodes.find(node => 
        node.filePath === targetNode.path && node.type === 'folder'
      )
      if (!targetFileNode) {
        throw new Error(`Target folder not found: ${targetNode.path}`)
      }

      // 创建新节点
      const newNode: any = {
        id: crypto.randomUUID(),
        type: copiedNode.type === 'directory' ? 'folder' : 'file',
        filePath: newPath,
        content: '',
        parents: [targetFileNode.id],
        children: []
      }

      // 如果是文件，需要复制内容
      if (copiedNode.type === 'file') {
        const originalContent = await fileStore.readFileContent(copiedNode.path)
        newNode.content = originalContent || ''
        fileStore.fileCache.set(newPath, newNode.content)
      }

      // 添加到fileNodes
      fileStore.fileNodes.push(newNode)

      // 更新父节点关系
      fileStore.insertChildInOrder(targetFileNode, newNode)
      await changeProjectFile(fileStore.FOF2PND(targetFileNode, 'modify'))

      // 同步到后端
      await changeProjectFile(fileStore.FOF2PND(newNode, 'add'))

      // 如果是文件夹，递归复制子节点
      if (copiedNode.type === 'directory' && copiedNode.children) {
        for (const childNode of copiedNode.children) {
          await this.pasteSingleNode(childNode, { ...copiedNode, path: newPath })
        }
      }
    },

    // 检查名称是否已存在
    async checkNameExists(name: string, parentPath: string): Promise<boolean> {
      const fileStore = fileSolve()
      const checkPath = parentPath === '' ? `/${name}` : `${parentPath}/${name}`
      return fileStore.fileNodes.some(node => node.filePath === checkPath)
    },

    // 多选删除
    async deleteSelectedNodes(selectedNodePaths: Set<string>) {
      if (selectedNodePaths.size === 0) {
        menuSolve().addOutput('error', 'No items selected for deletion')
        return
      }

      try {
        // 获取所有选中的节点
        const nodesToDelete = Array.from(selectedNodePaths)
          .map(path => this.findNodeByPath(this.directoryTree, path))
          .filter((node): node is TreeNode => node !== null)

        if (nodesToDelete.length === 0) {
          menuSolve().addOutput('error', 'Selected items not found')
          return
        }

        // 删除每个节点
        for (const node of nodesToDelete) {
          await fileSolve().deleteItem(node.path)
        }

        // 更新目录树
        await fileSolve().buildDirectoryTree()
        this.updateDirectoryTree(fileSolve().directoryTree[0]?.children || [])

        menuSolve().addOutput('success', `Successfully deleted ${nodesToDelete.length} item(s)`)
      } catch (error) {
        console.error('Delete operation failed:', error)
        menuSolve().addOutput('error', 'Failed to delete items. Please try again.')
      }
    },

    // 根据路径查找节点
    findNodeByPath(nodes: TreeNode[], path: string): TreeNode | null {
      for (const node of nodes) {
        if (node.path === path) return node
        if (node.children) {
          const found = this.findNodeByPath(node.children, path)
          if (found) return found
        }
      }
      return null
    },
  }
})