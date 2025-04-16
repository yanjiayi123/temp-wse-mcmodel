import * as monaco from 'monaco-editor';
import { kermlKeywords } from '@/views/editor/codeEditor/languages/kerml/keywords'

// 判断当前光标是否处于注释区域
export function isInComment(model: monaco.editor.ITextModel, position: monaco.Position): boolean {
    // 获取当前模型的完整内容
    const text = model.getValue();
    // 获取当前模型的语言ID
    const languageId = model.getLanguageId();
    // 对整个文本进行语法分析
    const tokens = monaco.editor.tokenize(text, languageId);

    // 根据Token判断光标是否在注释中
    const lineTokens = tokens[position.lineNumber - 1];
    for (let i = 0; i < lineTokens.length; i++) {
        const token = lineTokens[i];
        const tokenType = token.type;
        const tokenOffset = token.offset;
        if (tokenType.startsWith('comment')) {
            if (lineTokens.length == 1) {
                return true;
            } else if (lineTokens.length > 1) {
                if (i == 0) {
                    if (position.column - 1 < lineTokens[i + 1].offset) {
                        return true;
                    }
                } else if (i == lineTokens.length - 1) {
                    if (position.column - 1 >= tokenOffset) {
                        return true;
                    }
                } else {
                    if (position.column - 1 >= tokenOffset && position.column - 1 < lineTokens[i + 1].offset) {
                        return true;
                    }
                }
            }
        }
    }
    return false; // 光标不在注释中
}

// 注册代码补全提供程序
export function registerKermlCompletionProvider() {
    monaco.languages.registerCompletionItemProvider('kerml', {
        triggerCharacters: [':', ' '], // 触发补全的字符
        provideCompletionItems: (model, position) => {

            // 排除注释区域的补全
            if (isInComment(model, position)) {
                return { suggestions: [] };
            }

            const wordInfo = model.getWordUntilPosition(position);
            const currentLine = model.getLineContent(position.lineNumber);

            // 生成去重后的建议项
            const suggestions: monaco.languages.CompletionItem[] = Array.from(new Set(kermlKeywords))
                .map(keyword => ({
                    label: keyword,
                    kind: monaco.languages.CompletionItemKind.Keyword,
                    documentation: `kerml 关键字: ${keyword}`,
                    insertText: keyword,
                    range: {
                        startLineNumber: position.lineNumber,
                        endLineNumber: position.lineNumber,
                        startColumn: wordInfo.startColumn,
                        endColumn: wordInfo.endColumn
                    }
                }));

            // 添加上下文敏感建议（自动去重）
            const contextSuggestion = {
                label: 'attributes',
                kind: monaco.languages.CompletionItemKind.Snippet,
                insertText: 'attributes {\n\t$0\n}',
                insertTextRules: monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet,
                detail: '块属性定义模板',
                documentation: '插入属性定义代码块',
                range: {
                    startLineNumber: position.lineNumber,
                    endLineNumber: position.lineNumber,
                    startColumn: wordInfo.startColumn,
                    endColumn: wordInfo.endColumn
                }
            };

            // 检查是否已存在同名建议项
            if (/block\s+\w+\s*\{?$/.test(currentLine) && !suggestions.some(s => s.label === 'attributes')) {
                suggestions.push(contextSuggestion);
            }

            return { suggestions };
        }
    });
}