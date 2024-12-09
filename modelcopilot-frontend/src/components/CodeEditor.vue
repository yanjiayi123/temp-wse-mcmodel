<!--npm install monaco-editor-->
<!--npm install monaco-editor-webpack-plugin &#45;&#45;save-dev-->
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
            console.log(path)
            console.log(content)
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
          keywords: ['about', 'abstract', 'accept', 'action', 'actor', 'after', 'alias', 'all', 'allocate', 'allocation',
            'analysis', 'and', 'as', 'assert', 'assign', 'assume', 'at', 'attribute', 'bind', 'binding', 'by',
            'calc', 'case', 'comment', 'concern', 'connect', 'connection', 'constraint', 'decide', 'def', 'default',
            'defined', 'dependency', 'derived', 'do', 'doc', 'else', 'end', 'entry', 'enum', 'event', 'exhibit',
            'exit', 'expose', 'filter', 'first', 'flow', 'for', 'fork', 'frame', 'from', 'hastype', 'if', 'implies',
            'import', 'in', 'include', 'individual', 'inout', 'interface', 'istype', 'item', 'join', 'language',
            'library', 'locale', 'loop', 'merge', 'message', 'meta', 'metadata', 'nonunique', 'not', 'objective',
            'occurrence', 'of', 'or', 'ordered', 'out', 'package', 'parallel', 'part', 'perform', 'port', 'private',
            'protected', 'public', 'readonly', 'redefines', 'ref', 'references', 'render', 'rendering', 'rep',
            'require', 'requirement', 'return', 'satisfy', 'send', 'snapshot', 'specializes', 'stakeholder',
            'standard', 'state', 'subject', 'subsets', 'succession', 'then', 'timeslice', 'to', 'transition',
            'until', 'use', 'variant', 'variation', 'verification', 'verify', 'via', 'view', 'viewpoint', 'when',
            'while', 'xor'],
          defKeywords: [
            'action', 'allocation', 'analysis', 'attribute', 'binding', 'calc', 'case', 'comment', 'concern',
            'connection', 'constraint', 'def', 'doc', 'enum', 'flow', 'interface', 'item', 'metadata', 'objective',
            'occurrence', 'package', 'part', 'port', 'ref', 'rendering', 'rep', 'requirement', 'snapshot', 'state',
            'subject', 'succession', 'timeslice', 'transition', 'verification', 'view', 'viewpoint'],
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

        // 配置 Monaco 编辑器的自动完成功能
        const defKeywords = [
          'action', 'allocation', 'analysis', 'attribute', 'binding', 'calc', 'case', 'comment', 'concern',
          'connection', 'constraint', 'def', 'doc', 'enum', 'flow', 'interface', 'item', 'metadata', 'objective',
          'occurrence', 'package', 'part', 'port', 'ref', 'rendering', 'rep', 'requirement', 'snapshot', 'state',
          'subject', 'succession', 'timeslice', 'transition', 'verification', 'view', 'viewpoint'
        ]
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
              console.log('触发自动完成，当前行内容:', lineContent);

              // 检查是否是 import 语句后的双冒号
              const beforeCursor = lineContent.substring(0, position.column - 1)
              const importMatch = beforeCursor.match(/import\s+([^]+)/i)
              
              if (importMatch) {
                const fullPath = importMatch[1].trim()
                console.log('检测到 import 语句:', fullPath);
                const elements = fullPath.split('::').filter(e => e.length > 0)
                console.log('解析的元素序列:', elements);
                const suggestions = searchImportElements(elements, fileSystemStore.fileContents)
                console.log('获取到的建议:', suggestions);
                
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
              console.log('未检测到 import 语句，返回空建议');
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

    interface ElementInfo {
      name: string;
      path: string;  // 使用双冒号分隔的路径
      type: string;  // 存储元素的类型信息
    }

    // 搜索import文件
    const searchFileContent = (searchFileName: string, keywords: string[]): ElementInfo[] => {
      const suggestions: ElementInfo[] = []
      const files = fileSystemStore.fileContents

      for (const [path, fileContent] of files.entries()) {
        const fileName = path.split('/').pop()?.split('.')[0]
        if (fileName === searchFileName) {
          const content = fileContent.content
          let stack: Array<{ name: string; type: string }> = []
          let currentStatement = ''
          
          // 按行处理文件内容
          const lines = content.split('\n')
          for (let i = 0; i < lines.length; i++) {
            const trimmedLine = lines[i].trim()
            
            // 处理右大括号
            if (trimmedLine === '}') {
              if (currentStatement) {
                processStatement(currentStatement, stack, suggestions, keywords)
                currentStatement = ''
              }
              stack.pop()
              continue
            }
            
            // 收集当前语句
            if (trimmedLine.length > 0) {
              // 如果当前行以左大括号结尾，处理当前语句
              if (trimmedLine.endsWith('{')) {
                currentStatement += ' ' + trimmedLine.slice(0, -1).trim()
                processStatement(currentStatement, stack, suggestions, keywords)
                currentStatement = ''
                continue
              }
              
              // 如果是单独的左大括号，处理之前收集的语句
              if (trimmedLine === '{') {
                if (currentStatement) {
                  processStatement(currentStatement, stack, suggestions, keywords)
                  currentStatement = ''
                }
                continue
              }
              
              // 如果是带分号的行，处理完整语句
              if (trimmedLine.includes(';')) {
                currentStatement += ' ' + trimmedLine
                processStatement(currentStatement, stack, suggestions, keywords)
                currentStatement = ''
                continue
              }
              
              // 其他情况，累积到当前语句
              currentStatement += ' ' + trimmedLine
            }
          }
          
          // 处理最后一个未处理的语句
          if (currentStatement) {
            processStatement(currentStatement, stack, suggestions, keywords)
          }
        }
      }

      return suggestions
    }

    // 处理单个语句的辅助函数
    const processStatement = (statement: string, 
                            stack: Array<{ name: string; type: string }>, 
                            suggestions: ElementInfo[], 
                            keywords: string[]) => {
      const words = statement.trim().split(/\s+/)
      const keywordSequence = words.filter(word => keywords.includes(word))
      
      if (keywordSequence.length > 0) {
        const lastKeywordIndex = words.findIndex((word, index) => 
          keywords.includes(word) && 
          !keywords.includes(words[index + 1] || '')
        )

        if (lastKeywordIndex !== -1 && lastKeywordIndex + 1 < words.length) {
          const name = words[lastKeywordIndex + 1].replace(/[;=].*$/, '')
          
          if (name && !keywords.includes(name)) {
            // 只有当是结构性关键字时才加入栈
            if (keywordSequence.includes('package') || 
                keywordSequence.includes('part') || 
                keywordSequence.includes('def')) {
              stack.push({ 
                name,
                type: keywordSequence.join(' ')
              })
            }
            
            // 构建完整路径
            const currentFilePath = [...stack.map(item => item.name), name].join('::')
            
            // 只有当元素在某个结构内部时才添加到建议列表
            if (stack.length > 0) {
              // 检查是否已经存在相同路径的建议
              const existingSuggestion = suggestions.findIndex(s => s.path === currentFilePath)
              if (existingSuggestion === -1) {
                suggestions.push({
                  name,
                  path: currentFilePath,
                  type: keywordSequence.join(' ')
                })
              }
            }
          }
        }
      }
    }

    // 搜索导入元素
    function searchImportElements(elements: string[], files: Map<string, {content: string}>): string[] {
      // console.log('开始搜索导入元素:', elements);
      const suggestions: string[] = []
      
      for (const [filePath, fileData] of files) {
        // console.log('正在处理文件:', filePath);
        const content = fileData.content.replace(/\r?\n/g, ' ')
        let currentLevel = 0
        let currentPosition = 0
        let lockedRanges: Array<{start: number, end: number}> = []
        
        // 第一轮搜索：查找第一个元素
        while (currentPosition < content.length) {
          if (content[currentPosition] === '{') {
            currentLevel++
            // 如果找到了匹配的元素，这个左括号就是我们要找的范围起始点
            if (currentLevel === 1 && content.slice(0, currentPosition).includes(elements[0])) {
              const startPos = currentPosition + 1
              const endPos = findMatchingBracket(content, currentPosition)
              
              // 如果有多个元素，递归查找嵌套范围
              if (elements.length > 1) {
                // console.log('开始查找嵌套范围，元素序列:', elements);
                const nextRanges = findNestedRanges(
                  content,
                  startPos,
                  endPos,
                  elements.slice(1)
                )
                lockedRanges.push(...nextRanges)
              } else {
                lockedRanges.push({
                  start: startPos,
                  end: endPos
                })
              }
              
              // 如果找到了范围，处理并立即返回结果
              if (lockedRanges.length > 0) {
                // console.log('找到的锁定范围数量:', lockedRanges.length);
                for (const range of lockedRanges) {
                  // console.log('处理锁定范围内容:', content.slice(range.start, range.end).trim());
                  const paths = searchInRange(content, range.start, range.end, [])
                  // console.log('在范围内找到的路径:', paths);
                  suggestions.push(...paths)
                }
                
                const uniqueSuggestions = [...new Set(suggestions)]
                // console.log('最终建议列表:', uniqueSuggestions);
                return uniqueSuggestions
              }
              
              currentPosition = endPos + 1
              continue
            }
          } else if (content[currentPosition] === '}') {
            currentLevel--
          }
          currentPosition++
        }
      }
      
      const uniqueSuggestions = [...new Set(suggestions)]
      // console.log('最终建议列表:', uniqueSuggestions);
      return uniqueSuggestions
    }

    // 递归查找嵌套范围
    function findNestedRanges(content: string, start: number, end: number, elements: string[]): Array<{start: number, end: number}> {
      // console.log('开始查找嵌套范围, 剩余元素:', elements);
      // console.log('当前搜索范围内容:', content.slice(start, end).trim());
      const ranges: Array<{start: number, end: number}> = []
      let currentPosition = start
      let currentLevel = 0
      
      while (currentPosition < end) {
        if (content[currentPosition] === '{') {
          currentLevel++
          if (currentLevel === 1) {
            const beforeBracket = content.slice(start, currentPosition)
            if (beforeBracket.includes(elements[0])) {
              const nextStartPos = currentPosition + 1
              const nextEndPos = findMatchingBracket(content, currentPosition)
              
              // console.log('找到嵌套元素:', elements[0]);
              // console.log('嵌套范围:', nextStartPos, '到', nextEndPos);
              // console.log('嵌套范围内容:', content.slice(nextStartPos, nextEndPos).trim());
              
              if (elements.length === 1) {
                ranges.push({
                  start: nextStartPos,
                  end: nextEndPos
                })
              } else {
                // 继续递归查找下一级元素
                const nextRanges = findNestedRanges(
                  content,
                  nextStartPos,
                  nextEndPos,
                  elements.slice(1)
                )
                ranges.push(...nextRanges)
              }
              currentPosition = nextEndPos + 1
              continue
            }
          }
        } else if (content[currentPosition] === '}') {
          currentLevel--
        }
        currentPosition++
      }
      
      // console.log('嵌套范围搜索完成，找到的范围数量:', ranges.length);
      return ranges
    }

    // 在指定范围内搜索后续元素
    function searchInRange(content: string, start: number, end: number, remainingElements: string[], parentPath: string = ''): string[] {
      console.log('开始范围搜索, 剩余元素:', remainingElements, '父路径:', parentPath);
      console.log('搜索范围内容:', content.slice(start, end).trim());
      const paths: string[] = []
      let currentLevel = 0
      let currentPosition = start
      let currentParentPath = parentPath
      
      const defKeywords = [
        'action', 'allocation', 'analysis', 'attribute', 'binding', 'calc', 'case', 'comment', 'concern',
        'connection', 'constraint', 'def', 'doc', 'enum', 'flow', 'interface', 'item', 'metadata', 'objective',
        'occurrence', 'package', 'part', 'port', 'ref', 'rendering', 'rep', 'requirement', 'snapshot', 'state',
        'subject', 'succession', 'timeslice', 'transition', 'verification', 'view', 'viewpoint'
      ]
      
      const defKeywordsPattern = defKeywords.join('|')
      const elementPattern = new RegExp(`^\\b(${defKeywordsPattern})\\s+([a-zA-Z0-9_]+)(?:\\s*[={]|\\s*$|\\s*;|\\s+)`)
      
      while (currentPosition < end) {
        // 跳过空白字符
        while (currentPosition < end && /\s/.test(content[currentPosition])) {
          currentPosition++
        }
        
        if (content[currentPosition] === '{') {
          currentLevel++
        } else if (content[currentPosition] === '}') {
          currentLevel--
          if (currentLevel < 0) {
            // console.log('遇到未匹配的右括号，提前结束搜索');
            break
          }
        } else if (currentLevel === 0) {
          // 正则表达式以匹配更宽松的模式，包括可选的分号和等号
          const restContent = content.slice(currentPosition, end)
          const match = restContent.match(elementPattern)
          
          if (match) {
            const elementName = match[2]
            const elementType = match[1]
            // console.log('找到元素:', elementName, '类型:', elementType);
            
            // 所有类型都作为高级元素处理
            currentParentPath = currentParentPath ? `${currentParentPath}::${elementName}` : elementName
            
            // 构建当前元素的完整路径
            const currentPath = currentParentPath
            
            if (remainingElements.length === 0) {
              if (!paths.includes(currentPath)) {
                console.log('已找到完整路径，添加建议:', currentPath);
                paths.push(currentPath)
              }
            }
            
            // 查找下一个左括号位置
            const searchStart = currentPosition + match[0].length
            let bracketPos = -1
            let tempPos = searchStart
            
            while (tempPos < end) {
              if (content[tempPos] === '{') {
                bracketPos = tempPos
                break
              } else if (!/\s/.test(content[tempPos]) && content[tempPos] !== ';') {
                break
              }
              tempPos++
            }
            
            if (bracketPos !== -1 && bracketPos < end) {
              const endPos = findMatchingBracket(content, bracketPos)
              // 递归搜索时传递当前路径作为父路径
              const subPaths = searchInRange(
                content,
                bracketPos + 1,
                endPos,
                remainingElements.length > 0 ? remainingElements.slice(1) : [],
                currentParentPath
              )
              console.log('子路径搜索结果:', subPaths);
              paths.push(...subPaths)
              currentPosition = endPos + 1
              continue
            }
            currentPosition += match[0].length
          } else {
            currentPosition++
          }
        } else {
          currentPosition++
        }
      }
      
      console.log('范围搜索完成，返回路径:', paths);
      return paths
    }

    // 查找匹配的右括号位置
    function findMatchingBracket(content: string, openPos: number): number {
      let level = 1
      let pos = openPos + 1
      
      while (pos < content.length && level > 0) {
        if (content[pos] === '{') {
          level++
        } else if (content[pos] === '}') {
          level--
        }
        pos++
      }
      
      return pos - 1
    }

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