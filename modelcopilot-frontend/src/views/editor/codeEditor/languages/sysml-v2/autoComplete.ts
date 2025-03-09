import * as monaco from 'monaco-editor';
import { sysMLV2keywords } from '@/views/editor/codeEditor/languages/sysml-v2/keywords'
import { getLibrary, type LibraryDto } from '@/views/menu/api'

function findInLibrary(pathParts: string[], node: LibraryDto): LibraryDto | null {
  if (pathParts.length === 0) return node;
  for (const child of node.children) {
    if (child.name === pathParts[0]) {
      const nextNode = child as LibraryDto;
      return findInLibrary(pathParts.slice(1), nextNode);
    }
  }
  return null;
}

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
export function registerCompletionProvider() {
  monaco.languages.registerCompletionItemProvider('sysml', {
    triggerCharacters: ['.', ':', '<', '>', ' '], // 触发补全的字符
    provideCompletionItems: async (model, position) => {

      // 排除注释区域的补全
      if (isInComment(model, position)) {
        return { suggestions: [] };
      }

      const currentLine = model.getLineContent(position.lineNumber);
      const textBeforeCursor = currentLine.substring(0, position.column - 1);
      const wordInfo = model.getWordUntilPosition(position);

      // 检测 :: 分割的路径模式
      const pathMatch = textBeforeCursor.match(/([\w_]+(?:::[\w_]+)*::)$/);
      if (pathMatch) {
        const fullPath = pathMatch[0].slice(0, -2); // 去除末尾的 ::
        const pathParts = fullPath.split('::');
        const libraryRoot = await getLibrary('sysmlv2'); // 获取库结构

        // 递归查找匹配节点
        const targetNode = findInLibrary(pathParts, libraryRoot);
        if (targetNode) {
          // 创建基础建议数组
          const baseSuggestions = targetNode.children.map(child => ({
            label: child.name,
            kind: monaco.languages.CompletionItemKind.Module,
            documentation: `路径: ${fullPath}::${child.name}`,
            insertText: child.name,
            range: {
              startLineNumber: position.lineNumber,
              endLineNumber: position.lineNumber,
              startColumn: wordInfo.startColumn,
              endColumn: wordInfo.endColumn
            }
          }));

          // 添加特殊通配符建议项
          const wildcardSuggestions = [
            {
              label: '*',
              kind: monaco.languages.CompletionItemKind.Operator,
              documentation: '通配符匹配任意单级元素',
              insertText: '*',
              range: {
                startLineNumber: position.lineNumber,
                endLineNumber: position.lineNumber,
                startColumn: wordInfo.startColumn,
                endColumn: wordInfo.endColumn
              }
            },
            {
              label: '**',
              kind: monaco.languages.CompletionItemKind.Operator,
              documentation: '递归通配符匹配多级元素',
              insertText: '**',
              range: {
                startLineNumber: position.lineNumber,
                endLineNumber: position.lineNumber,
                startColumn: wordInfo.startColumn,
                endColumn: wordInfo.endColumn
              }
            }
          ];

          // 生成子节点建议
          return {
            suggestions: [...wildcardSuggestions, ...baseSuggestions]
          };
        } else {
          return { suggestions : []};
        }
      }

      // 生成去重后的建议项
      const suggestions: monaco.languages.CompletionItem[] = Array.from(new Set(sysMLV2keywords))
        .map(keyword => ({
          label: keyword,
          kind: monaco.languages.CompletionItemKind.Keyword,
          documentation: `SysML 关键字: ${keyword}`,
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