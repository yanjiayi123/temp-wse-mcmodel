// treeSolve.ts
import { defineStore } from 'pinia'
import {type TreeNode} from '@/components/file/FileSolve'
import { fileSolve } from '@/components/file/FileSolve'

export const treeSolve = defineStore('tree', {
  state: () => ({
    directoryTree: [] as TreeNode[], // 目录树
    structureTree: [] as TreeNode[], // 结构树
    outlineTree: [] as TreeNode[], // 大纲树(其路径预计为行数)
    currentDirectoryNode: null as any, // 目录树当前节点
    currentStructureNode: null as any, // 结构树当前节点
    currentOutlineNode: null as any, // 大纲树当前节点
    activeLowerTree: 'structure' as 'structure' | 'outline' // 下树(结构树与大纲树)切换标签
  }),
  actions: {
    // 目录树更新 
    updateDirectoryTree(tree: TreeNode[]) {
      this.directoryTree = tree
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
    },
    // 大纲树更新
    updateOutlineTree(tree: TreeNode[]) {
      this.outlineTree = tree
    },
    // 测试样例数据生成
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
    // 目录树右键操作
    handleDirectoryAction(actionType: 'createFile' | 'createFolder' | 'delete', path: string) {
      const fileStore = fileSolve()
      if (fileStore.currentProject?.type === 'file') return
      console.log(path)
      switch(actionType) {
        case 'createFile':
          // TODO: 弹窗输入新文件名称，在目录树中寻找当前节点(通过menu在文件系统确认当前路径是否为目录，若为空则直接定位根目录)最近祖辈文件夹(包括自己，根部视为文件夹)，拼接路径，通过menu调用文件系统的创建文件，赋值目录树
          break
        case 'createFolder':
          // TODO: 弹窗输入新文件夹名称，在目录树中寻找当前节点(通过menu在文件系统确认当前路径是否为目录，若为空则直接定位根目录)最近祖辈文件夹(包括自己，根部视为文件夹)，拼接路径，通过menu调用文件系统的创建文件夹，赋值目录树
          break
        case 'delete':
          // TODO: 通过menu调用文件系统的删除文件或文件夹，赋值目录树(如果当前文件被删，清除图片、结构树、大纲树，重写报错栏)
          break
      }
    },
    // 编译当前项目
    compileProject() {
      // TODO: 通过menu调用文件系统将当前项目传递至后端编译，赋值结构树，清除图片、大纲树，增加报错栏
    },
    // 结构树部分元素可视化
    visualizeStructure(elementPath: string[], path: string) {
      // TODO: 通过menu将被点击节点所在文件与元素路径传递到后端接口，进行部分元素编译可视化，赋值到图片模块并增加图片历史
      console.log(elementPath, path)
    },

    // 树节点点击处理
    handleDirectoryClick(node: TreeNode) {
      // TODO: (如果不是目录节点)提取节点的文件路径，通过menu提取文件内容，(如果为不同文件)赋值内容与路径到编辑模块，清除图片、结构树、大纲树，重写报错栏
    },
    handleStructureClick(node: TreeNode) {
      // TODO: 提取节点的文件路径，通过menu提取文件内容，(如果为不同文件)赋值内容与路径到编辑模块，清除图片、结构树、大纲树，重写报错栏
    },
    handleOutlineClick(node: TreeNode) {
      // TODO: 通过menu控制编辑模块跳转到对应行
    },

    // 顶部菜单按钮操作
    newFile() { 
      /* TODO：弹窗输入新文件名称，在目录树中寻找当前节点(通过menu在文件系统确认当前路径是否为目录，若为空则直接定位根目录)最近祖辈文件夹(包括自己，根部视为文件夹)，拼接路径，通过menu调用文件系统的创建文件，赋值目录树 */ 
    },
    newFolder() { 
      /* TODO：弹窗输入新文件夹名称，在目录树中寻找当前节点(通过menu在文件系统确认当前路径是否为目录，若为空则直接定位根目录)最近祖辈文件夹(包括自己，根部视为文件夹)，拼接路径，通过menu调用文件系统的创建文件夹，赋值目录树 */ 
    },
    uploadFile() { 
      /* TODO：通过menu调用文件系统的打开文件，赋值目录树，清除图片、结构树、大纲树、报错栏 */ 
    },
    uploadFolder() { 
      /* TODO：通过menu调用文件系统的打开文件夹，赋值目录树，清除图片、结构树、大纲树、报错栏 */ 
    },
    showHistory() { 
      /* TODO：通过menu调用历史系统的历史菜单，弹窗显示历史菜单，点击选择历史项目，调用历史系统与文件系统的恢复历史项目，赋值目录树，清除图片、结构树、大纲树、报错栏 */ 
    },
    saveProject() { 
      /* TODO：通过menu调用文件系统的保存当前项目 */ 
    }
  }
})