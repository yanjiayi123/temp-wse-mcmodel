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
          value: placeholder,  // 设置初始占位符
          language: 'sysml',
          theme: 'vs-dark',
          automaticLayout: true, // 自动布局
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
          keywords: ['action', 'allocation', 'analysis', 'attribute', 'binding', 'calc', 'case', 'comment', 'concern',
            'connection', 'constraint', 'def', 'doc', 'enum', 'flow', 'interface', 'item', 'metadata', 'objective',
            'occurrence', 'package', 'part', 'port', 'ref', 'rendering', 'rep', 'requirement', 'snapshot', 'state',
            'subject', 'succession', 'timeslice', 'transition', 'verification', 'view', 'viewpoint'],
          typeKeywords: ['integer', 'real', 'boolean', 'string'],
          operators: ['=', '!=', '<', '>', '<=', '>='],
          symbols: /[=><!~?:&|+\-*\/^%]+/,
          tokenizer: {
            root: [
              [/[a-zA-Z_$][\w$]*/, {
                cases: {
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
            // 如果匹配到这些正则，下一行将自动增加一个缩进
            increaseIndentPattern: /([{\[(])/,
            // 如果匹配到这些正则，下一行将减少一个缩进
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