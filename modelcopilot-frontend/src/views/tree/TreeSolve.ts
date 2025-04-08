// treeSolve.ts
import { defineStore } from 'pinia'
import {type TreeNode} from '@/components/file/FileSolve'
import { fileSolve } from '@/components/file/FileSolve'
import { menuSolve } from '@/views/menu/MenuSolve'
import {codeEditorSolve} from "@/views/editor/codeEditor/CodeEditorSolve";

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
    // 大纲树更新
    updateOutlineTree(tree: TreeNode[]) {
      this.outlineTree = tree
      this.currentOutlineNode = null
    },
    // 样例数据生成
    initSampleData() {
      this.directoryTree = [{
        name: 'src',
        path: '/src',
        type: 'directory',
        children: [
          { name: 'main.ts', path: '/src/main.ts', type: 'file', children: [] }
        ]
      }]

      this.structureTree = [{
        name: 'Component',
        path: 'component',
        type: 'component',
        children: [
          { name: 'Props', path: 'props', type: 'props', children: [] }
        ]
      }]
      this.updateStructureTree(this.structureTree)

      this.outlineTree = [{
        name: 'Chapter 1',
        path: 'chapter1',
        type: 'chapter',
        children: [
          { name: 'Section 1.1', path: 'section1.1', type: 'section', children: [] }
        ]
      }]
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
      if (fileStore.currentProject?.type === 'file') return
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
        await menuSolve().openFile(node.path)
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
        }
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

    // 顶部菜单按钮操作
    // 新建文件
    newFile() {
      menuSolve().newFile(this.currentDirectoryNode?this.currentDirectoryNode.path:'')
    },
    // 新建文件夹
    newFolder() {
      menuSolve().newFolder(this.currentDirectoryNode?this.currentDirectoryNode.path:'')
    },
    // 上传文件
    uploadFile() { 
      menuSolve().uploadFile()
    },
    // 上传文件夹
    uploadFolder() { 
      menuSolve().uploadFolder()
    },
    // 历史项目选择
    showHistory() {
      menuSolve().takeHistory()
    },
    // 保存当前项目至历史项目
    saveProject() { 
      menuSolve().saveProject()
    }
  }
})