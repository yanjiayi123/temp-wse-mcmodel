<!--npm install monaco-editor-->
<!--npm install monaco-editor-webpack-plugin &#45;&#45;save-dev-->
<template>
  <div ref="editorContainer" class="editor-container"></div>
</template>

<script lang="ts">
import { defineComponent, onMounted, ref } from 'vue';
import * as monaco from 'monaco-editor';

export default defineComponent({
  name: 'CodeEditor',
  setup() {
    const editorContainer = ref<HTMLElement | null>(null);
    let editor: monaco.editor.IStandaloneCodeEditor | null = null;
    const placeholder = `// Start typing SysML v2 code here...`;

    onMounted(() => {
      if (editorContainer.value) {
        editor = monaco.editor.create(editorContainer.value, {
          value: placeholder,
          language: 'sysml',
          theme: 'vs-dark',
          automaticLayout: true,
        });

        // 将光标移到第一行的起始位置
        editor.setPosition({ lineNumber: 1, column: 1 });

        // 监听用户输入，当检测到有输入时，删除占位符
        const model = editor.getModel();
        let isPlaceholderRemoved = false;

        editor.onDidChangeModelContent(() => {
          const currentValue = model?.getValue();

          // 当内容包含占位符并且还没有被删除时，清除占位符并保留用户输入的字符
          if (!isPlaceholderRemoved && currentValue && currentValue.includes(placeholder)) {
            const newValue = currentValue.replace(placeholder, ''); // 去除占位符
            model?.setValue(newValue); // 设置新的内容，保留用户输入
            editor?.setPosition({ lineNumber: 1, column: 2 }); // 将光标移动到第一行
            isPlaceholderRemoved = true;  // 标记占位符已被删除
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
              [/\s+/, 'white'],
              ['', '', '@pop'], // 退出状态
            ],
            whitespace: [
              [/[ \t\r\n]+/, ''],
              [/\/\/.*$/, 'comment'],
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
          // rules: [
          //   { token: 'keyword', foreground: '569CD6' },
          //   { token: 'def-keyword', foreground: '569CD6' }, // def关键词高亮
          //   { token: 'def-identifier', foreground: 'DCDCAA', fontStyle: 'bold' }, // def后的第一个标识符高亮
          //   { token: 'bracket', foreground: '#00FF00' }, // 设置所有括号为绿色
          // ],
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
          ],
          surroundingPairs: [
            { open: '{', close: '}' },
            { open: '[', close: ']' },
            { open: '(', close: ')' },
            { open: '"', close: '"' },
            { open: "'", close: "'" },
          ],
          indentationRules: {
            increaseIndentPattern: /([{\[(])/,
            decreaseIndentPattern: /([}\])])/,
          },
        });
      }
    });

    return {
      editorContainer,
    };
  },
});
</script>

<style scoped>
.editor-container {
  width: 100%;
  height: 100%;
  border: 1px solid #ddd;
  border-radius: 4px;
}
</style>