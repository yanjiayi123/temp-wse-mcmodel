// treeSolve.ts
import { defineStore } from 'pinia'
import {type TreeNode} from '@/components/file/FileSolve'
import { fileSolve } from '@/components/file/FileSolve'
import { menuSolve } from '@/views/menu/MenuSolve'
import {codeEditorSolve} from "@/views/editor/codeEditor/CodeEditorSolve";
import {historySolve} from "@/components/history/HistorySolve";
import { changeProjectFile } from '@/views/menu/api'

export const treeSolve = defineStore('tree', {
  state: () => ({
    directoryTree: [] as TreeNode[], // 目录树
    structureTree: [] as TreeNode[], // 结构树
    outlineTree: [] as TreeNode[], // 大纲树(其路径预计为行数)
    currentDirectoryNode: null as TreeNode | null, // 目录树当前节点
    currentStructureNode: null as TreeNode | null, // 结构树当前节点
    currentOutlineNode: null as TreeNode | null, // 大纲树当前节点
    activeLowerTree: 'structure' as 'structure' | 'outline', // 下树(结构树与大纲树)切换标签
    expandedPaths: new Set<string>(), // 新增展开路径记录
    canVisualPartial: false as boolean, // 可否部分结构可视化(防止结构路径与文件不匹配)
  }),
  actions: {
    // 目录树更新 
    updateDirectoryTree(newTree: TreeNode[]) {
      if (!fileSolve().currentProject) return
      // 保留现有展开状态
      const preserveExpansion = (oldNodes: TreeNode[], newNodes: TreeNode[]) => {
        newNodes.forEach(node => {
          if (this.expandedPaths.has(node.id!!)) {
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
    handleDirectoryAction(actionType: 'createFile' | 'createFolder' | 'delete', path: string) {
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
          menuSolve().deleteItem(path)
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
      if (sourceFileNode) {
        console.log(`Source node details:`, {
          id: sourceFileNode.id,
          path: sourceFileNode.filePath,
          type: sourceFileNode.type
        })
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
  }
})