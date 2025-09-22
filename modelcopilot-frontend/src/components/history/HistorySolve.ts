import { defineStore } from 'pinia'
import { menuSolve } from "@/views/menu/MenuSolve"
import { historyProjectList, getProject } from "@/views/menu/api"
import {fileSolve} from "@/components/file/FileSolve";
import {outputSolve} from "@/views/output/OutputSolve";
import {treeSolve} from "@/views/tree/TreeSolve";
import {diagramSolve} from "@/views/diagram/DiagramSolve";

export const historySolve = defineStore('history', {
  state: () => ({
    historyDialogVisible: false,
    historyList: [] as Array<{id: string; projectName: string; timestamp: number}>,
    selectedHistoryId: '',
  }),
  actions: {
    // 展示历史项目列表
    async showHistoryProject() {
      const result = await historyProjectList()
      if (result.message) {
        menuSolve().addOutput('error', result.message)
        return
      }
      this.historyList = result.projects.map(item => ({
        id: item.id,
        projectName: item.name,
        timestamp: item.createdAt,
      })).sort((a, b) => b.timestamp - a.timestamp)// 按时间倒序
      this.selectedHistoryId = ''
      this.historyDialogVisible = true
    },

    // 恢复指定历史项目
    async implyHistoryProject() {
      if (!this.selectedHistoryId) return
      const result = await getProject(this.selectedHistoryId)
      if (result.message) {
        menuSolve().addOutput('error', result.message)
        return
      }
      treeSolve().cleanState()
      fileSolve().currentProject = {
        id: result.id,
        name: result.name,
        openTime: result.createdAt
      }
      fileSolve().fileCache = new Map<string, string>()
      fileSolve().fileNodes = result.files.map(item => ({
        id: item.fileId || crypto.randomUUID(),
        type: item.type as 'file' | 'folder',
        filePath: item.filePath || '',
        content: item.content || '',
        parents: item.parents || [],
        children: item.children || []
      }))
      fileSolve().images = result.diagrams.map(item => ({
        id: item.diagramId || crypto.randomUUID(),
        timestamp: item.createdAt || Date.now(),
        filePath: item.filePath || '',
        struPath: item.struPath || '',
        viewType: item.viewType || '',
        svgData: item.data || ''
      }))
      this.historyDialogVisible = false
      await fileSolve().buildDirectoryTree()
      await menuSolve().uploadSame()
    },
    // 删除指定历史项目

  }
})