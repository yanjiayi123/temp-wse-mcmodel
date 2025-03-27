import * as monaco from 'monaco-editor';
import {kermlDefKeywords, kermlKeywords} from '@/views/editor/codeEditor/languages/kerml/keywords'

// 定义kerml关键词和语法规则
export function registerKermlLanguage() {
    monaco.languages.register({ id: 'kerml' })

    monaco.languages.setMonarchTokensProvider('kerml', {
        keywords: kermlKeywords,
        defKeywords: kermlDefKeywords,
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
                        '@keywords': { token: 'keyword', next: '@pop' },
                        '@default': { token: 'def-identifier', next: '@pop' },
                    }
                }],
                [/"([^"\\]|\\.)*$/, 'def-identifier'],
                [/"/, { token: 'def-identifier', bracket: '@open', next: '@quotedIdentifier' }],
                [/'([^'\\]|\\.)*$/, 'def-identifier'],
                [/'/, { token: 'def-identifier', bracket: '@open', next: '@quotedIdentifier' }],
                // 遇到空白字符时保持状态（不退出）
                [/[ \t]+/, 'white'],
                // 遇到换行或结束符时退出状态
                [/[\r\n]/, 'white', '@pop'],
                ['', '', '@pop']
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


