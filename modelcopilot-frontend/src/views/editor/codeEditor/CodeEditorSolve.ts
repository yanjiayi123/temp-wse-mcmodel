import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as monaco from 'monaco-editor';
import { registerSysMLLanguage } from '@/views/editor/codeEditor/languages/sysml-v2/syntax';
import { registerFormattingProvider } from '@/views/editor/codeEditor/languages/sysml-v2/formatter';
import {registerTheme} from '@/views/editor/codeEditor/languages/sysml-v2/theme'
import { registerCompletionProvider } from '@/views/editor/codeEditor/languages/sysml-v2/autoComplete'
import { registerLanguageConfiguration } from '@/views/editor/codeEditor/languages/sysml-v2/config'


export const codeEditorSolve = defineStore('codeEditor',{
  // 此处定义各种方法/变量
  state: () => ({
    editorInstance: null as monaco.editor.IStandaloneCodeEditor | null,
    filePath: '', // 文件路径
    fileContent: '', // 文件内容
  }),
  actions: {
    // 初始化编辑器
    initializeEditor(editorEl: HTMLElement) {

      // 注册主题样式
      registerTheme();
      // 注册语言特性
      registerSysMLLanguage();
      registerFormattingProvider()
      registerCompletionProvider();
      registerLanguageConfiguration();

      this.editorInstance = monaco.editor.create(editorEl, {
        value: this.fileContent,
        language: 'sysml',
        theme: 'dark',
        minimap: { enabled: false },
        automaticLayout: true,
        formatOnPaste: true,
        formatOnType: true
      });
    },
    // 销毁编辑器实例
    destroyEditor() {
      if (this.editorInstance) {
        this.editorInstance.dispose();
        this.editorInstance = null;
      }
    },
    // 格式化文档
    async formatDocument() {
      console.log('2')
      if (this.editorInstance) {
        console.log('3')
        await this.editorInstance.getAction('editor.action.formatDocument')?.run();
      }
    },
    // 获取文件路径
    getFilePath(): string {
      return this.filePath; // 返回文件路径
    },
    // 获取文件内容
    getFileContent(): string {
      return this.fileContent; // 返回文件内容
    },
    // 设置文件路径和内容
    setFile(path: string, content: string) {
      this.filePath = path;
      this.fileContent = content;
    },
  },

})