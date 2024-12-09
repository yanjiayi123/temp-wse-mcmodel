<template>
  <div class="editor-wrapper">
    <div class="editor-toolbar">
      <button class="format-btn" @click="formatCode">格式修正</button>
    </div>
    <div ref="editorContainer" class="editor-container"></div>
  </div>
</template>

<script lang="ts">
import { defineComponent, onMounted, ref, watch, onUnmounted, onBeforeUnmount } from 'vue';
import * as monaco from 'monaco-editor';
import { useFileSystemStore } from '../stores/fileSystem';
import { useEditorStore } from '../stores/editor';
import { sysMLV2keywords, sysMLV2defKeywords } from '../config'
import { searchImportElements } from '../utils/ImportPrompt'

export default defineComponent({
  name: 'CodeEditor',
  setup() {
    const editorContainer = ref<HTMLElement | null>(null);
    let editor: monaco.editor.IStandaloneCodeEditor | null = null;
    const placeholder = `// Start typing SysML v2 code here...`;
    let cachedContent = ''; // 用于暂存编辑器内容
    const fileSystemStore = useFileSystemStore()
    const editorStore = useEditorStore()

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
            // console.log(path)
            // console.log(content)
            fileSystemStore.updateFile(path, content)
          } catch (error) {
            console.error('保存文件失败:', error)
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

        // 自定义对 SysML v2 的语言支持 (根据实际需求)
        monaco.languages.register({ id: 'sysml' });

        monaco.languages.setMonarchTokensProvider('sysml', {
          keywords: sysMLV2keywords,
          defKeywords: sysMLV2defKeywords,
          operators: ['=', '!=', '<', '>', '<=', '>='],
          symbols: /[=><!~?:&|+\-*\/^%]+/,
          tokenizer: {
            root: [
              // 关键字
              [/[a-zA-Z_$][\w$]*/, {
                cases: {
                  '@defKeywords': {
                    token: 'def-keyword',
                    next: '@checkDefKeywords', // 进入检查连续defKeywords的状态
                  },
                  '@keywords': 'keyword',
                  '@default': 'identifier',
                },
              }],
              { include: '@whitespace' },
              [/[{}()\[\]]/, '@brackets'],
              [/[<>](?!@symbols)/, '@brackets'],
              [/@symbols/, { cases: { '@operators': 'operator', '@default': '' } }],
              [/\d+/, 'number'],
              [/"/, { token: 'string.quote', bracket: '@open', next: '@string' }],
            ],
            checkDefKeywords: [
              // 如果是连续的 defKeywords，继续保持此状态
              [/[a-zA-Z_$][\w$]*/, {
                cases: {
                  '@defKeywords': 'def-keyword', // 继续高亮 defKeywords
                  '@default': { token: 'def-identifier', next: '@pop' }, // 遇到非 defKeywords，标记下一个标识符
                }
              }],
              // 支持引号包裹的高亮
              [/"([^"\\]|\\.)*$/, 'def-identifier'], // 非闭合的字符串
              [/"/, { token: 'def-identifier', bracket: '@open', next: '@quotedIdentifier' }], // 进入字符串高亮
              [/'([^'\\]|\\.)*$/, 'def-identifier'], // 非闭合的字符串
              [/'/, { token: 'def-identifier', bracket: '@open', next: '@quotedIdentifier' }], // 进入字符串高亮
              [/\s+/, 'white'],
              ['', '', '@pop'], // 退出状态
            ],
            quotedIdentifier: [
              [/[^\\'"]+/, 'def-identifier'], // 标记字符串为 def-identifier 类型
              [/\\./, 'string.escape'],
              [/["']/, { token: 'def-identifier', bracket: '@close', next: '@pop' }], // 关闭字符串
            ],
            whitespace: [
              [/[ \t\r\n]+/, ''],
              [/\/\/.*$/, 'comment'],
              [/\/\*/, 'comment', '@comment'], // 支持多行注释
            ],
            comment: [
              [/[^*]+/, 'comment'],
              [/\*\//, 'comment', '@pop'],
              [/[*]/, 'comment'],
            ],
            string: [
              [/[^\\"]+/, 'string'],
              [/\\./, 'string.escape.invalid'],
              [/"/, { token: 'string.quote', bracket: '@close', next: '@pop' }],
            ],
          },
        });

        // 自定义样式（主题中定义不同的颜色）
        monaco.editor.defineTheme('vs-dark', {
          base: 'vs-dark',
          inherit: true,
          rules: [
            { token: 'keyword', foreground: '#008000', fontStyle: 'bold' }, // keywords 加粗并为绿色
            { token: 'def-keyword', foreground: '#008000', fontStyle: 'bold' }, // def关键词高亮
            { token: 'number', foreground: '#008000' }, // 数字为绿色（不加粗）
            { token: 'def-identifier', foreground: '#608cfa' }, // def 后的单词为蓝色
            { token: 'bracket', foreground: '#FFFFFF' }, // 设置所有括号为白色
          ],
          colors:{
            'editorBracketHighlight.foreground1': '#FFFFFF', // 设置所有括号匹配颜色为统一的白色
            'editorBracketHighlight.foreground2': '#FFFFFF',
            'editorBracketHighlight.foreground3': '#FFFFFF',
            'editorBracketHighlight.foreground4': '#FFFFFF',
            'editorBracketHighlight.foreground5': '#FFFFFF',
            'editorBracketHighlight.foreground6': '#FFFFFF',
          }
        });

        // 添加自动缩进配置
        monaco.languages.setLanguageConfiguration('sysml', {
          comments: {
            lineComment: '//', // 单行注释
            blockComment: ['/*', '*/'], // 多行注释
          },
          brackets: [
            ['{', '}'],
            ['[', ']'],
            ['(', ')'],
          ],
          autoClosingPairs: [
            { open: '{', close: '}' },
            { open: '[', close: ']' },
            { open: '(', close: ')' },
            { open: '"', close: '"' },
            { open: "'", close: "'" },
            { open: '/*', close: '*/' }, // 自动补全多行注释
          ],
          surroundingPairs: [
            { open: '{', close: '}' },
            { open: '[', close: ']' },
            { open: '(', close: ')' },
            { open: '"', close: '"' },
            { open: "'", close: "'" },
            { open: '/*', close: '*/' }, // 自动包裹多行注释
          ],
          indentationRules: {
            increaseIndentPattern: /([{\[(])/,
            decreaseIndentPattern: /([}\])])/,
          },
        });

        // 添加 SysML 格式化提供程序
        monaco.languages.registerDocumentFormattingEditProvider('sysml', {
          provideDocumentFormattingEdits(model) {
            const text = model.getValue();
            const lines = text.split(/\r?\n/);
            const formatted = [];
            let indentLevel = 0;
            
            for (let line of lines) {
              // 移除行首尾空白
              let trimmedLine = line.trim();
              // 处理行内多余空格
              trimmedLine = trimmedLine
                // 处理所有括号和分号周围的空格
                .replace(/\s+([{}()\[\];])/g, '$1')  // 移除符号前的空格
                .replace(/([{}()\[\]])\s+/g, '$1')   // 移除符号后的空格
                // 处理多个连续空格变成单个空格
                .replace(/\s+/g, ' ')
                .trim();
              
              // 处理缩进减少
              if (trimmedLine.match(/^[}\])]/) && indentLevel > 0) {
                indentLevel--;
              }
              
              // 添加缩进后的行
              if (trimmedLine.length > 0) {
                formatted.push('    '.repeat(indentLevel) + trimmedLine);
              } else {
                formatted.push('');
              }
              
              // 处理缩进增加
              if (trimmedLine.match(/[{\[(]$/)) {
                indentLevel++;
              }
            }
            const formattedText = formatted.join('\n');
            return [{
              range: model.getFullModelRange(),
              text: formattedText
            }];
          }
        });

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

          completionProvider = monaco.languages.registerCompletionItemProvider('*', {
            triggerCharacters: [':'],
            provideCompletionItems: (model, position) => {
              const lineContent = model.getLineContent(position.lineNumber)
              const wordUntilPosition = model.getWordUntilPosition(position)
              // console.log('触发自动完成，当前行内容:', lineContent);

              // 检查是否是 import 语句后的双冒号
              const beforeCursor = lineContent.substring(0, position.column - 1)
              const importMatch = beforeCursor.match(/import\s+([^]+)/i)

              if (importMatch) {
                const fullPath = importMatch[1].trim()
                // console.log('检测到 import 语句:', fullPath);
                const elements = fullPath.split('::').filter(e => e.length > 0)
                // console.log('解析的元素序列:', elements);
                const suggestions = searchImportElements(elements, fileSystemStore.fileContents)
                // console.log('获取到的建议:', suggestions);

                return {
                  suggestions: suggestions.map(path => ({
                    label: path,
                    kind: monaco.languages.CompletionItemKind.Reference,
                    detail: '导入路径',
                    insertText: path,
                    range: {
                      startLineNumber: position.lineNumber,
                      endLineNumber: position.lineNumber,
                      startColumn: wordUntilPosition.startColumn,
                      endColumn: wordUntilPosition.endColumn
                    }
                  }))
                }
              }
              // console.log('未检测到 import 语句，返回空建议');
              return { suggestions: [] }
            }
          })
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

    return {
      editorContainer,
      formatCode,
      setContent
    };
  },
});
</script>

<style scoped>
.editor-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.editor-toolbar {
  padding: 8px;
  background-color: #1e1e1e;
  border-bottom: 1px solid #333;
}

.format-btn {
  padding: 4px 12px;
  background-color: #4a4a4a;
  color: #ffffff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.format-btn:hover {
  background-color: #5a5a5a;
}

.editor-container {
  flex: 1;
  border: 1px solid #ddd;
  border-radius: 0 0 4px 4px;
}
</style>