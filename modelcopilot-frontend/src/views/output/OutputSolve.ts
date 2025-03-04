import { defineStore } from 'pinia'
import { ref } from 'vue'

export const outputSolve = defineStore('output', {

  state: () => ({
    activeTab: 'problems' as 'problems' | 'output',
    problems: [] as Array<{
      severity: 'error' | 'warning' | 'info';
      message: string;
      line: number;
      column: number }>,
    outputLogs: [] as Array<{
      type: string;
      message: string;
      timestamp: string }>,
  }),
  actions: {
    setProblems(problems: Array<{ severity: string; message: string; line: number; column: number }>) {
      this.problems = problems;
    },
    setOutputLogs(outputLogs: Array<{ type: string; message: string; timestamp: string }>) {
      this.outputLogs = outputLogs;
    },
  },

})