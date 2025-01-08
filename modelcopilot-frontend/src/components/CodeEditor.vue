<template>
  <div class="editor-wrapper">
    <div class="editor-toolbar">
      <button class="format-btn" @click="formatCode">Format</button>
    </div>
    <div ref="editorContainer" class="editor-container"></div>
    <div class="resize-handle-horizontal" @mousedown="startResizeHorizontal"></div>
    <div class="output-container" v-show="activeTab">
      <div class="output-tabs">
        <div 
          class="tab error-tab" 
          :class="{ active: activeTab === 'error' }"
          @click="toggleTab('error')"
        >
          Error
        </div>
        <div 
          class="tab output-tab" 
          :class="{ active: activeTab === 'output' }"
          @click="toggleTab('output')"
        >
          Output
        </div>
      </div>
      <div v-if="activeTab === 'error'" class="error-message">
        {{ editorStore.errorMessage }}
      </div>
      <div v-if="activeTab === 'output'" class="output-message">
        <!-- 输出内容 -->
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineExpose, defineComponent, onMounted, ref, watch, onUnmounted, onBeforeUnmount } from 'vue';
import * as monaco from 'monaco-editor';
import { useFileSystemStore } from '../stores/fileSystem';
import { useEditorStore } from '../stores/editor';
import { createCompletionProvider } from '../utils/ImportPrompt';
import { registerSysMLLanguage, registerCustomTheme, registerLanguageConfiguration, registerFormattingProvider } from '../utils/CodeFormat';
export default defineComponent({
  name: 'CodeEditor',
  setup() {
    const editorContainer = ref<HTMLElement | null>(null);
    let editor: monaco.editor.IStandaloneCodeEditor | null = null;
    const placeholder = `// Start typing SysML v2 code here...`;
    let cachedContent = ''; // 用于暂存编辑器内容
    const fileSystemStore = useFileSystemStore()
    const editorStore = useEditorStore()
    const activeTab = ref<'error' | 'output' | null>(null)

    // 格式化代码的方法
    const formatCode = () => {
      editor?.getAction('editor.action.formatDocument')?.run();
    };

    // 监听编辑器内容变化
    const handleContentChange = () => {
      if (editor) {
        const content = editor.getValue()
        const path = editorStore.currentFilePath
        if (path) {
          try {
            fileSystemStore.updateFile(path, content)
            
            // 更新 formData 中的文件内容
            const formData = fileSystemStore.getFormData()
            if (formData) {
              // 删除旧的文件
              const entries = Array.from(formData.entries())
              for (let i = entries.length - 1; i >= 0; i--) {
                const [key, value] = entries[i]
                if (value instanceof File && (value.webkitRelativePath === path || value.name === path)) {
                  formData.delete(key)
                }
              }
              
              // 添加新的文件
              const file = new File([content], path.split('/').pop() || '', { type: 'text/plain' })
              formData.append('files[]', file, path)
              fileSystemStore.setFormData(formData)
            }
          } catch (error) {
            console.error('Save File Failure:', error)
          }
        }
      }
    }

    // 暴露设置内容的方法
    const setContent = (content: string = '') => {
      if (editor) {
        editor.setValue(content)
      }
    }

    // 监听路径变化
    watch(() => editorStore.currentFilePath, (newPath) => {
      if (!newPath) {
        // 如果没有选中文件，清空编辑器
        setContent('')
      } else {
        // 从 fileSystem 获取新路径的文件内容
        const fileData = fileSystemStore.getFile(newPath)
        if (fileData) {
          setContent(fileData.content)
        } else {
          setContent('')
        }
      }
    })

    onMounted(() => {
      if (editorContainer.value) {
        editor = monaco.editor.create(editorContainer.value, {
          value: placeholder,
          language: 'sysml',
          theme: 'vs-dark',
          automaticLayout: true,
          formatOnPaste: true, // 粘贴时自动格式化
          formatOnType: true,  // 输入时自动格式化
        });

        // 将光标移到第一行的起始位置
        editor.setPosition({ lineNumber: 1, column: 1 });
        let isPlaceholderRemoved = false;

        // 监听编辑器内容变化，保存到缓存
        editor.onDidChangeModelContent(() => {
          if (editor) {
            cachedContent = editor.getValue();
          }
        });

        // 监听编辑器获得焦点时的事件
        editor.onDidFocusEditorText(() => {
          if (!isPlaceholderRemoved && editor) {
            const model = editor.getModel();
            const currentValue = model?.getValue();

            if (currentValue === placeholder) {
              // 清除占位符
              model?.setValue(cachedContent || '');
              editor?.setPosition({ lineNumber: 1, column: 1 });
              isPlaceholderRemoved = true;
            }
          }
        });

        // 注册所有格式化相关功能
        registerSysMLLanguage()
        registerCustomTheme()
        registerLanguageConfiguration()
        registerFormattingProvider()

        // 监听内容变化
        editor.onDidChangeModelContent(() => {
          handleContentChange()
        })

        // 从 store 加载初始内容
        const path = editorStore.currentFilePath
        if (path) {
          const file = fileSystemStore.getFile(path)
          if (file) {
            setContent(file.content)
          }
        }

        // 保存注册的提供者以便后续清理
        let completionProvider: monaco.IDisposable | null = null

        // 注册自动完成功能
        const registerCompletionProvider = () => {
          if (completionProvider) {
            completionProvider.dispose() // 清理之前的注册
          }

          completionProvider = createCompletionProvider(fileSystemStore)
        }

        // 注册提供者
        registerCompletionProvider()

        // 在组件卸载时清理注册的提供者
        onBeforeUnmount(() => {
          if (completionProvider) {
            completionProvider.dispose()
          }
        })
      }
    });

    // 在组件卸载时清理
    onUnmounted(() => {
      if (editor) {
        editor.dispose()
      }
    })

    const toggleTab = (tab: 'error' | 'output') => {
      // 直接切换到选中的标签，不会关闭
      activeTab.value = tab;
    }

    // 监听错误消息变化，自动显示错误标签
    watch(() => editorStore.errorMessage, (newMessage) => {
      if (newMessage) {
        activeTab.value = 'error'
      }
    })

    // 添加新的状态
    const outputHeight = ref(150) // 默认输出框高度
    const isResizingHorizontal = ref(false)
    const startY = ref(0)
    const startHeight = ref(0)

    // 开始调整大小
    const startResizeHorizontal = (e: MouseEvent) => {
      isResizingHorizontal.value = true
      startY.value = e.clientY
      startHeight.value = outputHeight.value
      
      document.addEventListener('mousemove', handleMouseMoveHorizontal)
      document.addEventListener('mouseup', stopResizeHorizontal)
    }

    // 处理鼠标移动
    const handleMouseMoveHorizontal = (e: MouseEvent) => {
      if (!isResizingHorizontal.value) return
      
      const dy = e.clientY - startY.value
      const newHeight = startHeight.value - dy
      
      // 添加最小和最大高度限制
      if (newHeight >= 100 && newHeight <= window.innerHeight * 0.6) {
        outputHeight.value = newHeight
      }
    }

    // 停止调整大小
    const stopResizeHorizontal = () => {
      isResizingHorizontal.value = false
      document.removeEventListener('mousemove', handleMouseMoveHorizontal)
      document.removeEventListener('mouseup', stopResizeHorizontal)
    }

    return {
      editorContainer,
      formatCode,
      setContent,
      editorStore,
      activeTab,
      toggleTab,
      outputHeight,
      startResizeHorizontal
    };
  },
});
defineExpose({
  defineComponent,
  formatCode,
})
</script>

<style scoped>
.editor-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden; /* 防止出现滚动条 */
}

.editor-toolbar {
  padding: 8px;
  background-color: #f5f5f5;
  border-bottom: 1px solid #ddd;
}

.editor-container {
  flex: 1;
  min-height: 0; /* 允许容器缩小 */
  transition: height 0.3s;
}

.editor-container.with-output {
  height: auto;
}

.format-btn {
  background-color: gray;
  color: white;
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  outline: none; 
}

.format-btn:hover {
  background-color: #2196F3;
}

/* 提示框样式 */
.output-container {
  position: relative;
  height: v-bind(outputHeight + 'px');
  min-height: 100px;
  max-height: 60vh;
  border-top: 1px solid #ddd;
  background-color: #f8f8f8;
  display: flex;
  flex-direction: column;
  overflow: hidden; /* 防止出现滚动条 */
}

.output-tabs {
  flex-shrink: 0; /* 防止标签栏被压缩 */
  display: flex;
  gap: 2px;
  padding: 4px 8px 0;
  background-color: #e8e8e8;
}

.tab {
  padding: 4px 12px;
  border-radius: 4px 4px 0 0;
  font-size: 12px;
  cursor: pointer;
  background-color: #f0f0f0;
  border: 1px solid #ddd;
  border-bottom: none;
}

.error-tab {
  color: #ff4444;
}

.error-tab.active {
  background-color: #ffebee;
  border-color: #ffcdd2;
}

.output-tab {
  color: #2196F3;
}

.output-tab.active {
  background-color: #E3F2FD;
  border-color: #90CAF9;
}

.error-message, .output-message {
  flex: 1;
  overflow-y: auto; /* 只在消息内容区域显示滚动条 */
  padding: 10px;
  border-radius: 0 0 4px 4px;
  height: 100px;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.error-message {
  background-color: #ffebee;
}

.output-message {
  background-color: #E3F2FD;
}

.resize-handle-horizontal {
  height: 5px;
  background-color: var(--border-color);
  cursor: row-resize;
  transition: background-color 0.2s;
}

.resize-handle-horizontal:hover {
  background-color: var(--primary-color);
}
</style>