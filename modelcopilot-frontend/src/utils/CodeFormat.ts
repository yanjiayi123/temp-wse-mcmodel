import * as monaco from 'monaco-editor'
import { sysMLV2keywords, sysMLV2defKeywords } from '../config'

// 自定义对 SysML v2 的语言支持 (根据实际需求)
export function registerSysMLLanguage() {
  monaco.languages.register({ id: 'sysml' })

  monaco.languages.setMonarchTokensProvider('sysml', {
    keywords: sysMLV2keywords,
    defKeywords: sysMLV2defKeywords,
    operators: ['=', '!=', '<', '>', '<=', '>='],
    symbols: /[=><!~?:&|+\-*\/^%]+/,
    tokenizer: {
      root: [
        [/[a-zA-Z_$][\w$]*/, {
          cases: {
            '@defKeywords': {
              token: 'def-keyword',
              next: '@checkDefKeywords',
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
        [/[a-zA-Z_$][\w$]*/, {
          cases: {
            '@defKeywords': 'def-keyword',
            '@default': { token: 'def-identifier', next: '@pop' },
          }
        }],
        [/"([^"\\]|\\.)*$/, 'def-identifier'],
        [/"/, { token: 'def-identifier', bracket: '@open', next: '@quotedIdentifier' }],
        [/'([^'\\]|\\.)*$/, 'def-identifier'],
        [/'/, { token: 'def-identifier', bracket: '@open', next: '@quotedIdentifier' }],
        [/\s+/, 'white'],
        ['', '', '@pop'],
      ],
      quotedIdentifier: [
        [/[^\\'"]+/, 'def-identifier'],
        [/\\./, 'string.escape'],
        [/["']/, { token: 'def-identifier', bracket: '@close', next: '@pop' }],
      ],
      whitespace: [
        [/[ \t\r\n]+/, ''],
        [/\/\/.*$/, 'comment'],
        [/\/\*/, 'comment', '@comment'],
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
  })
}

// 自定义样式（主题中定义不同的颜色）
export function registerCustomTheme() {
  monaco.editor.defineTheme('vs-dark', {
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

// 添加自动缩进配置
export function registerLanguageConfiguration() {
  monaco.languages.setLanguageConfiguration('sysml', {
    comments: {
      lineComment: '//',
      blockComment: ['/*', '*/'],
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
      { open: '/*', close: '*/' },
    ],
    surroundingPairs: [
      { open: '{', close: '}' },
      { open: '[', close: ']' },
      { open: '(', close: ')' },
      { open: '"', close: '"' },
      { open: "'", close: "'" },
      { open: '/*', close: '*/' },
    ],
    indentationRules: {
      increaseIndentPattern: /([{\[(])/,
      decreaseIndentPattern: /([}\])])/,
    },
  })
}

// 添加 SysML 格式化提供程序
export function registerFormattingProvider() {
  monaco.languages.registerDocumentFormattingEditProvider('sysml', {
    provideDocumentFormattingEdits(model) {
      const text = model.getValue()
      const lines = text.split(/\r?\n/)
      const formatted = []
      let indentLevel = 0
      
      for (let line of lines) {
        let trimmedLine = line.trim()
        trimmedLine = trimmedLine
          .replace(/\s+([{}()\[\];])/g, '$1')
          .replace(/([{}()\[\]])\s+/g, '$1')
          .replace(/\s+/g, ' ')
          .trim()
        
        if (trimmedLine.match(/^[}\])]/) && indentLevel > 0) {
          indentLevel--
        }
        
        if (trimmedLine.length > 0) {
          formatted.push('    '.repeat(indentLevel) + trimmedLine)
        } else {
          formatted.push('')
        }
        
        if (trimmedLine.match(/[{\[(]$/)) {
          indentLevel++
        }
      }
      
      return [{
        range: model.getFullModelRange(),
        text: formatted.join('\n')
      }]
    }
  })
}
