import * as monaco from 'monaco-editor';
import {sysMLV2defKeywords, sysMLV2keywords} from '@/views/editor/codeEditor/languages/sysml-v2/keywords'

// 定义SysML v2关键词和语法规则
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
        [/\/\/\*/, 'comment', '@comment'],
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

