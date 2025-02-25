import { defineStore } from 'pinia'
import {type TreeNode, fileSolve} from '@/components/file/FileSolve'
import { historySolve } from '@/components/history/HistorySolve'
import type { HistorySnapshot } from '@/components/file/FileSolve'
import {treeSolve} from "@/views/tree/TreeSolve";

export const menuSolve = defineStore('menu', {
  state: () => ({

  }),
  actions: {
    // 专门用于开发测试的函数，可以点击menu中的测试按钮触发测试，
    // 也可以从其他模块引用该函数，用过其他模块的按钮触发测试，可以自由添加传递参数
    async menuTest(/* 此处用于传递需要的参数 */) {
      console.log("begin test")
      //await this.openFileTest()
      //await this.openDireTest()
      //await this.storeProTest()
      await this.setTreeTest()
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

    // 保存历史项目测试
    async storeProTest() {
      const fileStore = fileSolve()
      const historyStore = historySolve()
      await this.openDireTest()
      // 获取当前项目信息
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
        projectStructure: historyStore.sanitizeStructure(fileStore.projectStructure),
        fileStructures: Array.from(fileStore.fileStructures.entries()).map(([path, struct]) => [
          path, 
          this.sanitizeStructure(struct)
        ])
      }
      console.log('项目快照：', snapshot)

      // 生成项目名称（去除文件扩展名）
      let projectName = fileStore.currentProject.path.replace(/\.[^/.]+$/, "")
      if (fileStore.currentProject.name) {
        projectName = fileStore.currentProject.name
      }

      try {
        await historyStore.saveProject(projectName, snapshot)
        console.log('项目保存成功:', projectName)

        await this.openFileTest()

        // 获取历史项目菜单并找到最早项目
        const historyMenu = historyStore.getHistoryMenu()
        console.log('历史记录：', historyMenu)
        if (historyMenu.length === 0) {
          console.log('历史记录为空')
          return
        }
        
        // 按时间戳升序排列取第一个（最早）
        const sorted = [...historyMenu].sort((a, b) => a.timestamp - b.timestamp)
        const oldestProject = sorted[0]
        console.log('正在恢复最早历史项目:', oldestProject.id)

        // 正式恢复项目
        const project = await historyStore.getProjectById(oldestProject.id)
        const success = await fileStore.restoreFromHistory(project)

        if (success) {
          console.log('项目恢复成功，当前项目:', fileStore.currentProject?.path)
          // 重新加载目录结构
          const tree = fileStore.getFormattedTree()
          console.log("目录树如下：")
          console.log(tree)
        } else {
          console.error('项目恢复失败')
        }
      } catch (error) {
        console.error('操作失败:', error)
      }

      // 修改文件
      await fileStore.requestPermission()
      await fileStore.saveFile('/ModelCopilot.sysml', 'new t')
      const content = await fileStore.readFileContent('/ModelCopilot.sysml')
      console.log("修改后内容如下：")
      console.log(content)
      // 新建文件夹
      await fileStore.createItem('/newDire', 'directory')
      let tree = fileStore.getFormattedTree()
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

    // 树图赋值测试
    async setTreeTest() {
      const fileStore = fileSolve()
      const treeStore = treeSolve()
      // 打开目录
      await fileStore.openFileOrDirectory('directory')
      // 获取目录树
      const tree = fileStore.getFormattedTree()
      console.log("目录树如下：")
      console.log(tree)
      const emptyTrees:TreeNode[] = []
      if (tree.children) {
        treeStore.updateDirectoryTree(tree.children)
      } else {
        treeStore.updateDirectoryTree(emptyTrees)
      }
    },
  }
})