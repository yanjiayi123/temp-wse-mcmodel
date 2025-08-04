import { defineStore } from 'pinia'
import { ref } from 'vue'

export const outputSolve = defineStore('output', {

  state: () => ({
    activeTab: 'problems' as 'problems' | 'output', //output框类别，初始化为problems
    problems: [] as Array<{
      severity: 'error' | 'warning' | 'info';// 自定义信息类型
      message: string;
      line: number; // 信息来源行数
      column: number }>, // 信息来源列数
    outputLogs: [] as Array<{
      type: string;
      message: string;
      timestamp: string; // log时间戳
      filePath?: string; // 文件路径
      line?: number; // 信息来源行数
    }>,
  }),
  actions: {
    // problems 添加
    setProblems(problems: Array<{ severity: 'error' | 'warning' | 'info'; message: string; line: number; column: number }>) {
      this.problems = problems;
    },
    // messages 添加
    setOutputLogs(outputLogs: Array<{ type: string; message: string; timestamp: string; filePath?: string; line?: number }>) {
      this.outputLogs = outputLogs;
    },
  },

})