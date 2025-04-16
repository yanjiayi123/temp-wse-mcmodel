import * as monaco from "monaco-editor";

// 注册主题样式
export function registerTheme() {
  //浅色主题（未采用）
  monaco.editor.defineTheme('light', {
    base: 'vs',
    inherit: true,
    rules: [
      { token: 'keyword', foreground: '#008000', fontStyle: 'bold' },
      { token: 'def-keyword', foreground: '#008000', fontStyle: 'bold' },
      { token: 'number', foreground: '#008000' },
      { token: 'def-identifier', foreground: '#170dfc' },
      { token: 'bracket', foreground: '#000000' },
    ],
    colors: {
      'editorBracketHighlight.foreground1': '#000000',
      'editorBracketHighlight.foreground2': '#000000',
      'editorBracketHighlight.foreground3': '#000000',
      'editorBracketHighlight.foreground4': '#000000',
      'editorBracketHighlight.foreground5': '#000000',
      'editorBracketHighlight.foreground6': '#000000',
    }
  })
//深色主题
  monaco.editor.defineTheme('dark', {
    base: 'vs-dark',
    inherit: true,
    rules: [
      { token: 'keyword', foreground: '#008000', fontStyle: 'bold' },
      { token: 'def-keyword', foreground: '#008000', fontStyle: 'bold' },
      { token: 'number', foreground: '#008000' },
      { token: 'def-identifier', foreground: '#608cfa' },
      { token: 'bracket', foreground: '#FFFFFF' },
    ],
    colors: {
      'editorBracketHighlight.foreground1': '#FFFFFF',
      'editorBracketHighlight.foreground2': '#FFFFFF',
      'editorBracketHighlight.foreground3': '#FFFFFF',
      'editorBracketHighlight.foreground4': '#FFFFFF',
      'editorBracketHighlight.foreground5': '#FFFFFF',
      'editorBracketHighlight.foreground6': '#FFFFFF',
    }
  })
}
