import { defineStore } from 'pinia'
import { ref, toRaw, reactive } from 'vue'
import * as monaco from 'monaco-editor';
import { registerSysMLLanguage } from '@/views/editor/codeEditor/languages/sysml-v2/syntax';
import { registerSysmlFormattingProvider } from '@/views/editor/codeEditor/languages/sysml-v2/formatter';
import { registerTheme } from '@/views/editor/codeEditor/languages/sysml-v2/theme'
import { registerSysmlCompletionProvider } from '@/views/editor/codeEditor/languages/sysml-v2/autoComplete'
import { registerSysmlConfiguration } from '@/views/editor/codeEditor/languages/sysml-v2/config'
import { registerImportValidator } from '@/views/editor/codeEditor/languages/sysml-v2/checkImportFilePath'
import { registerKermlLanguage } from '@/views/editor/codeEditor/languages/kerml/syntex'
import { registerKermlConfiguration } from '@/views/editor/codeEditor/languages/kerml/config'
import { registerKermlCompletionProvider } from '@/views/editor/codeEditor/languages/kerml/autoComplete'
import { registerKermlFormattingProvider } from '@/views/editor/codeEditor/languages/kerml/formatter';
import { menuSolve } from '@/views/menu/MenuSolve';
import {type TreeNode} from '@/components/file/FileSolve'
import {treeSolve} from "@/views/tree/TreeSolve";
import  { outputSolve } from '@/views/output/OutputSolve'

export const codeEditorSolve = defineStore('codeEditor',{
  state: () => ({
    editorInstance: null as monaco.editor.IStandaloneCodeEditor | null,
    filePath: '' as string, // 文件路径
    fileContent: '' as string, // 文件内容
    // 添加防抖定时器
    saveTimer: null as ReturnType<typeof setTimeout> | null,
    isEditorInitialized: false, // 标志位，记录编辑器是否已初始化
    isLanguageInitialized: false, //语言是否注册
    isSaving: false, // 标志位，记录是否正在保存
    pendingValidations: new Set<Function>(),
    //打开的文件
    openedFilesNode: [] as TreeNode[]
  }),
  actions: {
    // 初始化编辑器
    initializeEditor(editorEl: HTMLElement, language: string) {
      if (!this.isLanguageInitialized) {
        // 注册主题样式
        registerTheme();
        // 注册语言特性
        registerSysMLLanguage();
        registerKermlLanguage();

        registerSysmlFormattingProvider();
        registerKermlFormattingProvider();

        registerSysmlCompletionProvider();
        registerKermlCompletionProvider();

        registerSysmlConfiguration();
        registerKermlConfiguration();
        this.isLanguageInitialized = true;
      }

      if (this.isEditorInitialized) return; // 如果已经初始化，直接返回

      this.editorInstance = monaco.editor.create(editorEl, {
        value: this.fileContent,
        language: language,
        theme: 'dark',
        minimap: { enabled: false },
        automaticLayout: true,
        formatOnPaste: true,
        formatOnType: true,
        hover: {
          above: false, // 默认在下方显示
          sticky: true, // 使hover框保持显示直到鼠标移开
        },
        fixedOverflowWidgets: true, // 防止溢出部件被截断
        scrollBeyondLastLine: false, // 防止内容过度滚动
      });
      registerImportValidator();


      // 设置标志位为已初始化
      this.isEditorInitialized = true;

      // 添加内容变化监听
      this.setupAutoSave();

    },
    // 新增自动保存逻辑
    setupAutoSave() {
      if (!this.editorInstance) return;
      const model = this.editorInstance.getModel();
      if (!model) return;
      // 监听模型内容变化
      const dispose = model.onDidChangeContent(() => {
        this.handleContentChange();
      });

      // 在销毁时移除监听
      this.editorInstance.onDidDispose(() => {
        dispose.dispose();
      });
    },
    // 防抖处理内容变化
    handleContentChange() {
      if (this.saveTimer) clearTimeout(this.saveTimer);
      this.saveTimer = setTimeout(() => {
        this.saveCurrentContent();
      }, 300); // 300ms防抖间隔
    },

    // 保存当前内容
    async saveCurrentContent() {
      if (!this.editorInstance || this.isSaving) return;
      this.isSaving = true; // 设置标志位为正在保存
      const newContent = toRaw(this.editorInstance).getValue();
      if (newContent === this.fileContent) {
        this.isSaving = false; // 如果内容未变化，重置标志位
        return; // 如果内容未变化，直接返回
      }
      const menuStore = menuSolve();
      try {
        await menuStore.updateFile(this.filePath, newContent);
        this.fileContent = newContent; // 更新本地状态
      } catch (error) {
        console.error('保存失败:', error);
      } finally {
        this.isSaving = false; // 保存完成后重置标志位
      }
    },
    // 修改销毁方法
    destroyEditor() {
      if (this.editorInstance) {
        if (this.saveTimer) clearTimeout(this.saveTimer);
        this.editorInstance.dispose();
        this.editorInstance = null;
        this.isEditorInitialized = false; // 重置标志位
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
    async setFile(path: string, content: string, node: TreeNode | null) {
      // 新增清理步骤
      await this.disposeEditor(); // 强制清理现有编辑器实例

      // 清除所有模型标记
      monaco.editor.getModels().forEach(model => {
        monaco.editor.setModelMarkers(model, 'sysml-import', []);
        //TODO:清理kerml
      });

      // 取消所有验证任务
      this.pendingValidations.forEach(cancelFn => cancelFn());
      this.pendingValidations.clear();

      // 清空问题面板
      const outputStore = outputSolve();
      outputStore.setProblems([]);

      // 强制等待当前保存完成
      if (this.isSaving) {
        await new Promise(resolve => {
          const check = () => {
            if (!this.isSaving) return resolve(true);
            setTimeout(check, 10);
          };
          check();
        });
      }
      if (path != this.filePath) {
        this.isEditorInitialized = false;
      }
      this.filePath = path;
      this.fileContent = content;
      if (node != null) {
        if (!this.openedFilesNode.some(existingNode => existingNode.path === node.path)) {
          this.openedFilesNode.push(node);
        }
      }

      // 设置内容后手动触发验证
      if (this.editorInstance) {
        const model = this.editorInstance.getModel();
        if (model) {
          toRaw(model).setValue(content);
          // 强制触发内容变化事件
          model.onDidChangeContent(() => {});
        }
      }
    },
    disposeEditor() {
      return new Promise<void>((resolve) => {
        if (this.editorInstance) {
          // 取消所有挂起验证
          this.pendingValidations.forEach(cancelFn => {
            if (typeof cancelFn === 'function') {
              cancelFn()
            }
          })
          this.pendingValidations.clear();

          // 强制清除防抖计时器
          if (this.saveTimer) {
            clearTimeout(this.saveTimer);
            this.saveTimer = null;
          }
          // 先取消所有挂起的异步操作
          const editor = toRaw(this.editorInstance);

          // 延迟销毁确保异步操作完成
          setTimeout(() => {
            editor.dispose();
            this.editorInstance = null;
            resolve();
          }, 100);
        } else {
          resolve();
        }
      });
    },

    // 关闭已打开文件
    closeFile(path: string) {
      // 保存当前关闭的是否为正在编辑的文件
      const wasCurrentFile = this.filePath === path;
      
      // 过滤掉指定路径的文件
      this.openedFilesNode = this.openedFilesNode.filter(node => node.path !== path);
      
      // 如果关闭的是当前正在编辑的文件
      if (wasCurrentFile) {
          this.filePath = '';
          this.fileContent = '';
      }
    },

    // 所有打开文件
    clearAllOpenedFiles() {
      this.openedFilesNode = [];
      // 同时清空当前编辑状态
      this.filePath = '';
      this.fileContent = '';
    },

    // 跳转到指定文件的指定行
    async navigateToFileLine(filePath: string, line: number) {
      const menuStore = menuSolve();
      // 如果当前不是目标文件，先打开文件
      if (this.filePath !== filePath) {
        const findNodeInDirectory = (nodes: TreeNode[]): TreeNode | undefined => {
          for (const n of nodes) {
            if (n.path === filePath) return n
            if (n.children) {
              const found = findNodeInDirectory(n.children)
              if (found) return found
            }
          }
        }
        const targetNode = findNodeInDirectory(treeSolve().directoryTree)
        if (targetNode) treeSolve().currentDirectoryNode = targetNode
        await menuStore.openFile(filePath, 'file');
      }
      // 跳转到指定行
      if (this.editorInstance) {
        const model = toRaw(this.editorInstance).getModel();
        if (model) {
          toRaw(this.editorInstance).revealLineInCenter(line);
          toRaw(this.editorInstance).setPosition({
            lineNumber: line,
            column: 1
          });
          toRaw(this.editorInstance).focus();
        }
      }
    },

    // 跳转到指定行和列
    async navigateToLineCol(line: number, column: number) {
      if (!this.editorInstance || this.isSaving) return; // 添加状态检查
      // 跳转到指定行
      if (this.editorInstance) {
        const model = toRaw(this.editorInstance).getModel();
        if (model) {
          toRaw(this.editorInstance).revealLineInCenter(line);
          toRaw(this.editorInstance).setPosition({
            lineNumber: line,
            column: column
          });
          toRaw(this.editorInstance).focus();
        }
      }
    }
  },
})